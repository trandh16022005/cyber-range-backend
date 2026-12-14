package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Repository
public class SshBlueDefensiveDecisionRepository {

    private final JdbcClient jdbc;

    public SshBlueDefensiveDecisionRepository(
            JdbcClient jdbc
    ) {

        this.jdbc = jdbc;
    }

    public boolean evidenceMatches(

            UUID sessionId,

            UUID evidenceKey,

            SshBlueAnalysisDimension dimension,

            String label

    ) {

        String column = switch (dimension) {

            case ACCOUNT -> "account_label";

            case SOURCE -> "source_label";
        };

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM public.ssh_interactive_observations
                    WHERE session_id = :sessionId
                      AND record_key = :evidenceKey
                      AND %s = :label
                )
                """.formatted(column);

        return jdbc.sql(sql)
                .param("sessionId", sessionId)
                .param("evidenceKey", evidenceKey)
                .param("label", label)
                .query(Boolean.class)
                .single();
    }

    public void insert(
            SshBlueDefensiveDecisionResponse item
    ) {

        int affected = jdbc.sql("""
                INSERT INTO
                    public.ssh_interactive_defensive_decisions (
                        id,
                        session_id,
                        actor_id,
                        target_type,
                        target_label,
                        decision,
                        evidence_key,
                        reasoning,
                        created_at
                    )
                VALUES (
                    :id,
                    :sessionId,
                    :actorId,
                    :targetType,
                    :targetLabel,
                    :decision,
                    :evidenceKey,
                    :reasoning,
                    :createdAt
                )
                """)
                .param("id", item.id())
                .param("sessionId", item.sessionId())
                .param("actorId", item.actorId())
                .param("targetType", item.targetType().name())
                .param("targetLabel", item.targetLabel())
                .param("decision", item.decision().name())
                .param("evidenceKey", item.evidenceKey())
                .param("reasoning", item.reasoning())
                .param(
                        "createdAt",
                        item.createdAt()
                                .atOffset(ZoneOffset.UTC)
                )
                .update();

        if (affected != 1) {

            throw new IllegalStateException(
                    "Defensive decision persistence failed"
            );
        }
    }

    public long countByActor(

            UUID sessionId,

            long actorId

    ) {

        return jdbc.sql("""
                SELECT COUNT(*)
                FROM public.ssh_interactive_defensive_decisions
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .query(Long.class)
                .single();
    }

    public List<SshBlueDefensiveDecisionResponse> findByActor(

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
                    id,
                    session_id,
                    actor_id,
                    target_type,
                    target_label,
                    decision,
                    evidence_key,
                    reasoning,
                    created_at

                FROM public.ssh_interactive_defensive_decisions

                WHERE session_id = :sessionId
                  AND actor_id = :actorId

                ORDER BY created_at DESC, id DESC

                LIMIT :size OFFSET :offset
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("size", size)
                .param("offset", (long) page * size)
                .query(this::map)
                .list();
    }

    private SshBlueDefensiveDecisionResponse map(

            ResultSet rs,

            int rowNumber

    ) throws SQLException {

        return new SshBlueDefensiveDecisionResponse(

                rs.getObject("id", UUID.class),

                rs.getObject("session_id", UUID.class),

                rs.getLong("actor_id"),

                SshBlueAnalysisDimension.valueOf(
                        rs.getString("target_type")
                ),

                rs.getString("target_label"),

                SshBlueDefensiveDecisionType.valueOf(
                        rs.getString("decision")
                ),

                rs.getObject("evidence_key", UUID.class),

                rs.getString("reasoning"),

                rs.getObject(
                        "created_at",
                        OffsetDateTime.class
                ).toInstant(),

                true
        );
    }
}
