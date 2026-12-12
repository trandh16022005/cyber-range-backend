package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.dto.ArenaTelemetryReceipt;
import com.cyberrange.backend.arena.repository.ArenaSessionRepository;
import com.cyberrange.backend.arena.repository.ArenaTelemetryRepository;
import com.cyberrange.backend.arena.runtime.ArenaTelemetryRecord;
import com.cyberrange.backend.arena.runtime.ArenaTelemetryService;
import com.cyberrange.backend.arena.runtime.ArenaTelemetrySeverity;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.event.entity.Event;
import com.cyberrange.backend.event.repository.EventRepository;
import com.cyberrange.backend.evidence.entity.Evidence;
import com.cyberrange.backend.evidence.repository.EvidenceRepository;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

@Service
public class ArenaTelemetryPersistenceService {

    private final MatchRepository matches;
    private final ArenaSessionRepository sessions;
    private final ArenaTelemetryRepository telemetry;
    private final ArenaTelemetryService generator;
    private final ArenaMatchIntegrationService integration;
    private final ArenaReadinessGuard readiness;
    private final EventRepository events;
    private final EvidenceRepository evidence;
    private final JsonMapper json;

    @org.springframework.beans.factory.annotation.Autowired
    private com.cyberrange.backend.match.service.MatchClockService clock;

    public ArenaTelemetryPersistenceService(
            MatchRepository matches,
            ArenaSessionRepository sessions,
            ArenaTelemetryRepository telemetry,
            ArenaTelemetryService generator,
            ArenaMatchIntegrationService integration,
            ArenaReadinessGuard readiness,
            EventRepository events,
            EvidenceRepository evidence,
            JsonMapper json
    ) {
        this.matches = matches;
        this.sessions = sessions;
        this.telemetry = telemetry;
        this.generator = generator;
        this.integration = integration;
        this.readiness = readiness;
        this.events = events;
        this.evidence = evidence;
        this.json = json;
    }

    @Transactional
    public List<ArenaTelemetryReceipt> generateAndPersist(
            long matchId,
            String scenarioCode,
            long sequence
    ) {
        Match match = matches.findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Match not found"));

        if (!integration.supports(match)) {
            throw new BusinessException(
                    "Arena runtime is not enabled for this match");
        }

        if (match.isArchived()
                || match.getStatus() != MatchStatus.RUNNING
                || !match.isArenaReserved()) {
            throw new BusinessException(
                    "Match must be running with an active arena");
        }

        var session = sessions.findByMatchIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Arena session not found"));

        if (clock.isExpired(match, clock.nowFor(match))) {
            throw new BusinessException(
                    "Match duration has expired");
        }

        readiness.requireReady(matchId);

        var records = generator.generate(
                matchId,
                scenarioCode,
                sequence
        );

        var receipts =
                new ArrayList<ArenaTelemetryReceipt>();

        for (var record : records) {

            if (!session.id().equals(record.sessionId())
                    || record.matchId() != matchId
                    || !record.simulated()) {
                throw new BusinessException(
                        "Invalid Arena telemetry correlation");
            }

            if (match.getRunningSince() == null
                    || record.timestamp().isBefore(
                            match.getRunningSince())) {
                throw new BusinessException(
                        "Telemetry outside active match interval");
            }

            receipts.add(persist(match, record));
        }

        return List.copyOf(receipts);
    }

    private ArenaTelemetryReceipt persist(
            Match match,
            ArenaTelemetryRecord record
    ) {
        var existing = telemetry.find(
                record.id(),
                record.sessionId()
        );

        if (existing.isPresent()) {
            return existing.get();
        }

        var data = json.createObjectNode();

        data.put(
                "telemetryId",
                record.id().toString()
        );

        data.put(
                "arenaSessionId",
                record.sessionId().toString()
        );

        data.put("matchId", record.matchId());
        data.put("simulated", true);
        data.put("message", record.message());

        data.set(
                "attributes",
                json.valueToTree(record.attributes())
        );

        Event event = events.saveAndFlush(
                new Event(
                        match.getExercise(),
                        null,
                        null,
                        "ARENA_" + record.type().name(),
                        record.severity().name(),
                        record.timestamp(),
                        record.source(),
                        data
                )
        );

        Long evidenceId = null;

        if (record.severity()
                != ArenaTelemetrySeverity.INFO) {

            Evidence item = evidence.saveAndFlush(
                    new Evidence(
                            match.getExercise(),
                            event,
                            "ARENA_TELEMETRY",
                            data
                    )
            );

            evidenceId = item.getId();
        }

        telemetry.insert(
                record.id(),
                record.sessionId(),
                event.getId(),
                evidenceId
        );

        return new ArenaTelemetryReceipt(
                record.id(),
                event.getId(),
                evidenceId,
                false
        );
    }
}
