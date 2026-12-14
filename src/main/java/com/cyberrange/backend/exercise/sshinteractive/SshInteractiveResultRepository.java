package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class SshInteractiveResultRepository {

    private final JdbcClient jdbc;

    SshInteractiveResultRepository(JdbcClient jdbc) {

        this.jdbc = jdbc;
    }

    Optional<SshInteractiveResult> find(

            UUID sessionId,

            long actorId

    ) {

        return jdbc.sql("""
                SELECT *
                FROM public.ssh_interactive_results
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .query(this::map)
                .optional();
    }

    List<SshInteractiveResult> findBySession(

            UUID sessionId

    ) {

        return jdbc.sql("""
                SELECT *
                FROM public.ssh_interactive_results
                WHERE session_id = :sessionId
                ORDER BY participant_role, actor_id
                """)
                .param("sessionId", sessionId)
                .query(this::map)
                .list();
    }

    boolean saveDraft(

            UUID sessionId,

            long actorId,

            String participantRole,

            SshInteractiveResultStatus status,

            BigDecimal score,

            BigDecimal maxScore,

            int rubricVersion,

            Instant now

    ) {

        if (status == SshInteractiveResultStatus.FINALIZED) {

            throw new IllegalArgumentException(
                    "Draft operation cannot finalize results"
            );
        }

        int affected = jdbc.sql("""
                INSERT INTO public.ssh_interactive_results (
                    id,
                    session_id,
                    actor_id,
                    participant_role,
                    status,
                    score,
                    max_score,
                    rubric_version,
                    revision,
                    evaluated_at
                )
                VALUES (
                    :id,
                    :sessionId,
                    :actorId,
                    :participantRole,
                    :status,
                    :score,
                    :maxScore,
                    :rubricVersion,
                    0,
                    :evaluatedAt
                )

                ON CONFLICT (session_id, actor_id)
                DO UPDATE SET

                    status = EXCLUDED.status,

                    score = EXCLUDED.score,

                    max_score = EXCLUDED.max_score,

                    evaluated_at = EXCLUDED.evaluated_at,

                    revision =
                        ssh_interactive_results.revision + 1

                WHERE ssh_interactive_results.status
                        <> 'FINALIZED'

                  AND ssh_interactive_results.participant_role
                        = EXCLUDED.participant_role

                  AND ssh_interactive_results.rubric_version
                        = EXCLUDED.rubric_version
                """)
                .param("id", UUID.randomUUID())
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("participantRole", participantRole)
                .param("status", status.name())
                .param("score", score)
                .param("maxScore", maxScore, Types.NUMERIC)
                .param("rubricVersion", rubricVersion)
                .param(
                        "evaluatedAt",
                        now.atOffset(ZoneOffset.UTC)
                )
                .update();

        return affected == 1;
    }


    boolean finalizeResult(

            UUID sessionId,

            long actorId,

            long managerId,

            long expectedRevision,

            Instant now

    ) {

        return jdbc.sql("""
                UPDATE public.ssh_interactive_results

                SET status = 'FINALIZED',

                    finalized_at = :finalizedAt,

                    finalized_by = :managerId,

                    revision = revision + 1

                WHERE session_id = :sessionId

                  AND actor_id = :actorId

                  AND participant_role = 'RED'

                  AND status = 'READY'

                  AND revision = :expectedRevision

                  AND evaluated_at <= :finalizedAt

                  AND finalized_at IS NULL

                  AND finalized_by IS NULL
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("managerId", managerId)
                .param(
                        "expectedRevision",
                        expectedRevision
                )
                .param(
                        "finalizedAt",
                        now.atOffset(ZoneOffset.UTC)
                )
                .update() == 1;
    }

    private SshInteractiveResult map(

            ResultSet rs,

            int rowNumber

    ) throws SQLException {

        OffsetDateTime finalizedAt =
                rs.getObject(
                        "finalized_at",
                        OffsetDateTime.class
                );

        return new SshInteractiveResult(

                rs.getObject("id", UUID.class),

                rs.getObject("session_id", UUID.class),

                rs.getLong("actor_id"),

                rs.getString("participant_role"),

                SshInteractiveResultStatus.valueOf(
                        rs.getString("status")
                ),

                rs.getBigDecimal("score"),

                rs.getBigDecimal("max_score"),

                rs.getInt("rubric_version"),

                rs.getLong("revision"),

                rs.getObject(
                        "evaluated_at",
                        OffsetDateTime.class
                ).toInstant(),

                finalizedAt == null
                        ? null
                        : finalizedAt.toInstant(),

                rs.getObject("finalized_by", Long.class)
        );
    }
}
