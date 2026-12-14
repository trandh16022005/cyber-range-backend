package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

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
public class SshInteractiveSessionRepository {

    private static final String COLUMNS = """
            id,
            exercise_id,
            created_by,
            status,
            started_at,
            deadline_at,
            finished_at,
            revision,
            created_at
            """;

    private final JdbcClient jdbc;

    public SshInteractiveSessionRepository(
            JdbcClient jdbc
    ) {
        this.jdbc = jdbc;
    }

    public void insert(SshInteractiveSession session) {

        if (session.status() != SshInteractiveStatus.CREATED
                || session.revision() != 0) {

            throw new IllegalArgumentException(
                    "Expected a newly created session"
            );
        }

        jdbc.sql("""
                INSERT INTO public.ssh_interactive_sessions (
                    id,
                    exercise_id,
                    created_by,
                    status,
                    duration_seconds,
                    revision,
                    created_at
                )
                VALUES (
                    :id,
                    :exerciseId,
                    :createdBy,
                    :status,
                    1200,
                    :revision,
                    :createdAt
                )
                """)
                .param("id", session.id())
                .param("exerciseId", session.exerciseId())
                .param("createdBy", session.createdBy())
                .param("status", session.status().name())
                .param("revision", session.revision())
                .param(
                        "createdAt",
                        timestamp(session.createdAt())
                )
                .update();
    }

    public Optional<SshInteractiveSession> findById(
            UUID sessionId
    ) {

        return jdbc.sql(
                        "SELECT " + COLUMNS + """
                         FROM public.ssh_interactive_sessions
                         WHERE id = :sessionId
                        """
                )
                .param("sessionId", sessionId)
                .query(this::map)
                .optional();
    }

    public Optional<SshInteractiveSession> findByIdForUpdate(
            UUID sessionId
    ) {

        return jdbc.sql(
                        "SELECT " + COLUMNS + """
                         FROM public.ssh_interactive_sessions
                         WHERE id = :sessionId
                         FOR UPDATE
                        """
                )
                .param("sessionId", sessionId)
                .query(this::map)
                .optional();
    }

    public Optional<SshInteractiveSession> findActiveByExerciseId(
            long exerciseId
    ) {

        return jdbc.sql(
                        "SELECT " + COLUMNS + """
                         FROM public.ssh_interactive_sessions
                         WHERE exercise_id = :exerciseId
                         AND status IN (
                             'CREATED',
                             'READY',
                             'RUNNING'
                         )
                        """
                )
                .param("exerciseId", exerciseId)
                .query(this::map)
                .optional();
    }

    public List<SshInteractiveSession> findByExerciseId(
            long exerciseId
    ) {

        return jdbc.sql(
                        "SELECT " + COLUMNS + """
                         FROM public.ssh_interactive_sessions
                         WHERE exercise_id = :exerciseId
                         ORDER BY created_at DESC, id DESC
                        """
                )
                .param("exerciseId", exerciseId)
                .query(this::map)
                .list();
    }

    public List<UUID> findExpiredSessionIds(
            Instant now,
            int limit
    ) {

        if (limit < 1 || limit > 1000) {
            throw new IllegalArgumentException(
                    "Invalid batch limit"
            );
        }

        return jdbc.sql("""
                SELECT id
                FROM public.ssh_interactive_sessions
                WHERE status = 'RUNNING'
                  AND deadline_at <= :now
                ORDER BY deadline_at, id
                LIMIT :limit
                """)
                .param("now", timestamp(now))
                .param("limit", limit)
                .query(UUID.class)
                .list();
    }

    public boolean update(
            SshInteractiveSession session,
            long expectedRevision
    ) {

        if (session.revision()
                != Math.addExact(expectedRevision, 1L)) {

            throw new IllegalArgumentException(
                    "Invalid revision transition"
            );
        }

        int affected = jdbc.sql("""
                UPDATE public.ssh_interactive_sessions
                SET
                    status = :status,
                    started_at = :startedAt,
                    deadline_at = :deadlineAt,
                    finished_at = :finishedAt,
                    revision = :revision
                WHERE id = :id
                  AND revision = :expectedRevision
                  AND status NOT IN (
                      'FINISHED',
                      'CANCELLED'
                  )
                """)
                .param("id", session.id())
                .param("status", session.status().name())
                .param(
                        "startedAt",
                        timestamp(session.startedAt()),
                        Types.TIMESTAMP_WITH_TIMEZONE
                )
                .param(
                        "deadlineAt",
                        timestamp(session.deadlineAt()),
                        Types.TIMESTAMP_WITH_TIMEZONE
                )
                .param(
                        "finishedAt",
                        timestamp(session.finishedAt()),
                        Types.TIMESTAMP_WITH_TIMEZONE
                )
                .param("revision", session.revision())
                .param("expectedRevision", expectedRevision)
                .update();

        return affected == 1;
    }

    private SshInteractiveSession map(
            ResultSet rs,
            int rowNumber
    ) throws SQLException {

        return new SshInteractiveSession(
                rs.getObject("id", UUID.class),
                rs.getLong("exercise_id"),
                rs.getLong("created_by"),
                SshInteractiveStatus.valueOf(
                        rs.getString("status")
                ),
                instant(rs, "started_at"),
                instant(rs, "deadline_at"),
                instant(rs, "finished_at"),
                rs.getLong("revision"),
                instant(rs, "created_at")
        );
    }

    private static OffsetDateTime timestamp(
            Instant instant
    ) {

        return instant == null
                ? null
                : instant.atOffset(ZoneOffset.UTC);
    }

    private static Instant instant(
            ResultSet rs,
            String column
    ) throws SQLException {

        OffsetDateTime value = rs.getObject(
                column,
                OffsetDateTime.class
        );

        return value == null
                ? null
                : value.toInstant();
    }
}
