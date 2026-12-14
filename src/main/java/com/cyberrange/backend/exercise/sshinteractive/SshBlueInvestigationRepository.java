package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class SshBlueInvestigationRepository {

    private final JdbcClient jdbc;

    public SshBlueInvestigationRepository(
            JdbcClient jdbc
    ) {

        this.jdbc = jdbc;
    }

    // ==========================================
    // INSERT INVESTIGATION
    // ==========================================

    public void insert(
            SshBlueInvestigationResponse review
    ) {

        String evidenceJson =
                review.evidenceKeys()
                        .stream()
                        .map(key -> "\"" + key + "\"")
                        .collect(
                                Collectors.joining(
                                        ",",
                                        "[",
                                        "]"
                                )
                        );

        int affected = jdbc.sql("""
                INSERT INTO public.ssh_interactive_reviews (
                    id,
                    session_id,
                    actor_id,
                    classification,
                    evidence_keys,
                    reasoning,
                    created_at
                )
                VALUES (
                    :id,
                    :sessionId,
                    :actorId,
                    :classification,
                    CAST(:evidenceKeys AS jsonb),
                    :reasoning,
                    :createdAt
                )
                """)
                .param("id", review.id())
                .param("sessionId", review.sessionId())
                .param("actorId", review.actorId())
                .param(
                        "classification",
                        review.classification().name()
                )
                .param("evidenceKeys", evidenceJson)
                .param("reasoning", review.reasoning())
                .param(
                        "createdAt",
                        review.createdAt()
                                .atOffset(ZoneOffset.UTC)
                )
                .update();

        if (affected != 1) {

            throw new IllegalStateException(
                    "Investigation persistence failed"
            );
        }
    }

    // ==========================================
    // PERSONAL INVESTIGATION HISTORY
    // ==========================================

    public List<SshBlueInvestigationResponse> findByActor(

            UUID sessionId,

            long actorId,

            int page,

            int size

    ) {

        if (page < 0 || size < 1 || size > 200) {

            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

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
                ORDER BY r.created_at DESC, r.id DESC
                LIMIT :size OFFSET :offset
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("size", size)
                .param("offset", (long) page * size)
                .query(this::map)
                .list();
    }

    public long countByActor(

            UUID sessionId,

            long actorId

    ) {

        return jdbc.sql("""
                SELECT COUNT(*)
                FROM public.ssh_interactive_reviews
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .query(Long.class)
                .single();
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
