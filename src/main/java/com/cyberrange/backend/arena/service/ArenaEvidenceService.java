package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.dto.ArenaEvidenceResponse;
import com.cyberrange.backend.arena.repository.ArenaSessionRepository;
import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.match.service.MatchAuthorizationService;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ArenaEvidenceService {

    private final JdbcClient jdbc;
    private final MatchRepository matches;
    private final ArenaSessionRepository sessions;
    private final MatchAuthorizationService authorization;
    private final ArenaMatchIntegrationService integration;

    public ArenaEvidenceService(
            JdbcClient jdbc,
            MatchRepository matches,
            ArenaSessionRepository sessions,
            MatchAuthorizationService authorization,
            ArenaMatchIntegrationService integration
    ) {
        this.jdbc = jdbc;
        this.matches = matches;
        this.sessions = sessions;
        this.authorization = authorization;
        this.integration = integration;
    }

    @Transactional(readOnly = true)
    public List<ArenaEvidenceResponse> list(Long matchId) {

        authorization.requireCurrentUser();

        var match = matches.findById(matchId)
                .orElseThrow(() ->
                        new BusinessException("Match not found"));

        authorization.requireMatchAccess(
                match.getExercise().getId()
        );

        if (!integration.supports(match)) {
            return List.of();
        }

        var session = sessions.findByMatchId(matchId);

        if (session.isEmpty()) {
            return List.of();
        }

        return jdbc.sql("""
                SELECT
                    ev.id AS evidence_id,
                    e.id AS event_id,
                    e.event_type,
                    e.severity,
                    ev.verification_status,
                    e.event_timestamp
                FROM public.competition_arena_telemetry t
                JOIN public.evidence ev
                    ON ev.id = t.evidence_id
                JOIN public.events e
                    ON e.id = t.event_id
                    AND ev.event_id = e.id
                WHERE t.session_id = :sessionId
                    AND ev.exercise_id = :exerciseId
                    AND e.exercise_id = :exerciseId
                    AND ev.evidence_type = 'ARENA_TELEMETRY'
                ORDER BY e.event_timestamp DESC, ev.id DESC
                LIMIT 200
                """)
                .param("sessionId", session.get().id())
                .param("exerciseId", match.getExercise().getId())
                .query((rs, rowNum) ->
                        new ArenaEvidenceResponse(
                                rs.getLong("evidence_id"),
                                rs.getLong("event_id"),
                                rs.getString("event_type"),
                                rs.getString("severity"),
                                rs.getString("verification_status"),
                                rs.getObject(
                                        "event_timestamp",
                                        OffsetDateTime.class
                                ).toInstant()
                        )
                )
                .list();
    }


    @Transactional
    public void verify(
            Long matchId,
            Long evidenceId,
            com.cyberrange.backend.arena.dto.ArenaEvidenceVerifyRequest request
    ) {
        var actor = authorization.requireManager();

        var match = matches.findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException("Match not found"));

        authorization.requireMatchAccess(
                match.getExercise().getId()
        );

        if (!integration.supports(match)
                || match.isArchived()) {
            throw new BusinessException(
                    "Arena verification is unavailable");
        }

        var session = sessions.findByMatchId(matchId)
                .orElseThrow(() ->
                        new BusinessException("Arena session not found"));

        if (evidenceId == null || evidenceId <= 0
                || request == null) {
            throw new IllegalArgumentException(
                    "Invalid verification request");
        }

        String status = request.verificationStatus();
        String comment = request.verificationComment();

        if (!"VERIFIED".equals(status)
                && !"REJECTED".equals(status)) {
            throw new IllegalArgumentException(
                    "Invalid verification status");
        }

        if (comment == null || comment.isBlank()
                || comment.length() > 1000) {
            throw new IllegalArgumentException(
                    "Verification comment is required");
        }

        int updated = jdbc.sql("""
                UPDATE public.evidence ev
                SET verification_status = :status,
                    verified_by = :actorId,
                    verified_at = CURRENT_TIMESTAMP,
                    verification_comment = :comment
                WHERE ev.id = :evidenceId
                    AND ev.exercise_id = :exerciseId
                    AND ev.evidence_type = 'ARENA_TELEMETRY'
                    AND ev.verification_status = 'PENDING'
                    AND EXISTS (
                        SELECT 1
                        FROM public.competition_arena_telemetry t
                        JOIN public.events e
                            ON e.id = t.event_id
                        WHERE t.session_id = :sessionId
                            AND t.evidence_id = ev.id
                            AND t.event_id = ev.event_id
                            AND e.exercise_id = :exerciseId
                    )
                """)
                .param("status", status)
                .param("actorId", actor.getId())
                .param("comment", comment.trim())
                .param("evidenceId", evidenceId)
                .param("exerciseId", match.getExercise().getId())
                .param("sessionId", session.id())
                .update();

        if (updated != 1) {
            throw new BusinessException(
                    "Evidence is unavailable or already reviewed");
        }
    }
}
