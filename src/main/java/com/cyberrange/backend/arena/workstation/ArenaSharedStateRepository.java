package com.cyberrange.backend.arena.workstation;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;
import java.util.UUID;

@Repository
public class ArenaSharedStateRepository {

    private final JdbcClient jdbc;
    private final JsonMapper json;

    public ArenaSharedStateRepository(
            JdbcClient jdbc,
            JsonMapper json
    ) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public record Snapshot(
            UUID sessionId,
            JsonNode state,
            long revision
    ) {}

    public Optional<Snapshot> find(UUID sessionId) {

        return jdbc.sql("""
                SELECT session_id, state, revision
                FROM public.arena_shared_states
                WHERE session_id = :sessionId
                """)
                .param("sessionId", sessionId)
                .query((rs, row) -> new Snapshot(
                        rs.getObject("session_id", UUID.class),
                        json.readTree(rs.getString("state")),
                        rs.getLong("revision")
                ))
                .optional();
    }

    public boolean initialize(UUID sessionId) {

        String initialState = """
                {
                    "schemaVersion": 1,
                    "simulated": true,
                    "services": {
                        "authentication": "AVAILABLE",
                        "businessApplication": "AVAILABLE",
                        "logging": "AVAILABLE"
                    },
                    "securityPolicy": {
                        "reviewStatus": "PENDING",
                        "baselineStatus": "UNREVIEWED",
                        "configuration": {
                            "auditLogging": false,
                            "documentReview": false,
                            "backupVerification": false
                        },
                        "practicalVerified": false
                    },
                    "investigation": {
                        "status": "NOT_STARTED",
                        "findings": []
                    },
                    "recovery": {
                        "status": "NOT_STARTED",
                        "verified": false
                    }
                }
                """;

        return jdbc.sql("""
                INSERT INTO public.arena_shared_states (
                    session_id,
                    state
                )
                VALUES (
                    :sessionId,
                    CAST(:state AS jsonb)
                )
                ON CONFLICT (session_id) DO NOTHING
                """)
                .param("sessionId", sessionId)
                .param("state", initialState)
                .update() == 1;
    }

    public boolean update(
            UUID sessionId,
            long expectedRevision,
            JsonNode nextState
    ) {

        if (nextState == null || !nextState.isObject()) {
            throw new IllegalArgumentException(
                    "State must be a JSON object");
        }

        return jdbc.sql("""
                UPDATE public.arena_shared_states
                SET state = CAST(:state AS jsonb),
                    revision = revision + 1,
                    updated_at = NOW()
                WHERE session_id = :sessionId
                  AND revision = :revision
                """)
                .param("sessionId", sessionId)
                .param("revision", expectedRevision)
                .param("state", nextState.toString())
                .update() == 1;
    }
}