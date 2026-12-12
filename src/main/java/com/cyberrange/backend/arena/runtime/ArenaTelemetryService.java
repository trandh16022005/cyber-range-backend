package com.cyberrange.backend.arena.runtime;

import com.cyberrange.backend.arena.enums.ArenaType;
import com.cyberrange.backend.arena.service.ArenaLifecycleService;
import com.cyberrange.backend.common.exception.BusinessException;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ArenaTelemetryService {

    private final ArenaLifecycleService lifecycle;
    private final BusinessActivityGenerator business;
    private final IncidentTelemetryGenerator incidents;

    public ArenaTelemetryService(
            ArenaLifecycleService lifecycle,
            BusinessActivityGenerator business,
            IncidentTelemetryGenerator incidents
    ) {
        this.lifecycle = lifecycle;
        this.business = business;
        this.incidents = incidents;
    }

    public List<ArenaTelemetryRecord> generate(
            long matchId,
            String scenarioCode,
            long sequence
    ) {
        var session = lifecycle.find(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Arena session not found"));

        if (session.arenaType() != ArenaType.SSH
                || !lifecycle.isReady(matchId)) {
            throw new BusinessException(
                    "SSH Arena is not ready");
        }

        Instant now = Instant.now();

        var records =
                new ArrayList<ArenaTelemetryRecord>();

        records.addAll(
                business.generate(
                        session,
                        sequence,
                        now
                )
        );

        records.addAll(
                incidents.generate(
                        session,
                        scenarioCode,
                        sequence,
                        now
                )
        );

        return List.copyOf(records);
    }
}
