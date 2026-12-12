package com.cyberrange.backend.arena.repository;

import com.cyberrange.backend.arena.dto.ArenaTelemetryReceipt;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class ArenaTelemetryRepository {

    private final JdbcClient db;

    public ArenaTelemetryRepository(JdbcClient db) {
        this.db = db;
    }

    public Optional<ArenaTelemetryReceipt> find(
            UUID telemetryId,
            UUID sessionId
    ) {
        return db.sql("""
                SELECT telemetry_id,
                       event_id,
                       evidence_id
                FROM competition_arena_telemetry
                WHERE telemetry_id = :telemetryId
                  AND session_id = :sessionId
                """)
                .param("telemetryId", telemetryId)
                .param("sessionId", sessionId)
                .query((rs, row) ->
                        new ArenaTelemetryReceipt(
                                rs.getObject(
                                        "telemetry_id",
                                        UUID.class
                                ),
                                rs.getLong("event_id"),
                                rs.getObject(
                                        "evidence_id",
                                        Long.class
                                ),
                                true
                        )
                )
                .optional();
    }

    public void insert(
            UUID telemetryId,
            UUID sessionId,
            Long eventId,
            Long evidenceId
    ) {
        db.sql("""
                INSERT INTO competition_arena_telemetry (
                    telemetry_id,
                    session_id,
                    event_id,
                    evidence_id
                )
                VALUES (
                    :telemetryId,
                    :sessionId,
                    :eventId,
                    :evidenceId
                )
                """)
                .param("telemetryId", telemetryId)
                .param("sessionId", sessionId)
                .param("eventId", eventId)
                .param("evidenceId", evidenceId)
                .update();
    }
}
