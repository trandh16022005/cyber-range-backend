package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Repository
class SshBluePerformanceRepository {

    private final JdbcClient jdbc;

    SshBluePerformanceRepository(
            JdbcClient jdbc
    ) {

        this.jdbc = jdbc;
    }

    // ==========================================
    // LOAD PERSISTED INVESTIGATIONS
    // ==========================================

    List<SshBlueInvestigationResponse> findInvestigations(

            UUID sessionId,

            long actorId

    ) {

        return jdbc.sql("""
                SELECT
                    r.id,
                    r.session_id,
                    r.actor_id,
                    r.classification,

                    ARRAY(
                        SELECT value
                        FROM jsonb_array_elements_text(
                            r.evidence_keys
                        ) WITH ORDINALITY AS e(value, ord)
                        ORDER BY ord
                    ) AS evidence_keys,

                    r.reasoning,
                    r.created_at

                FROM public.ssh_interactive_reviews r

                WHERE r.session_id = :sessionId
                  AND r.actor_id = :actorId

                ORDER BY
                    r.created_at ASC,
                    r.id ASC
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .query(this::map)
                .list();
    }

    // ==========================================
    // ROW MAPPER
    // ==========================================

    private SshBlueInvestigationResponse map(

            ResultSet rs,

            int rowNumber

    ) throws SQLException {

        var sqlArray = rs.getArray("evidence_keys");

        List<UUID> evidenceKeys;

        try {

            Object[] values =
                    (Object[]) sqlArray.getArray();

            evidenceKeys = Arrays.stream(values)

                    .map(Object::toString)

                    .map(UUID::fromString)

                    .toList();

        } finally {

            sqlArray.free();
        }

        return new SshBlueInvestigationResponse(

                rs.getObject("id", UUID.class),

                rs.getObject("session_id", UUID.class),

                rs.getLong("actor_id"),

                SshBlueClassification.valueOf(
                        rs.getString("classification")
                ),

                evidenceKeys,

                rs.getString("reasoning"),

                rs.getObject(
                        "created_at",
                        OffsetDateTime.class
                ).toInstant(),

                true
        );
    }
}
