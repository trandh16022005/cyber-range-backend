package com.cyberrange.backend.arena.repository;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaStatus;
import com.cyberrange.backend.arena.enums.ArenaType;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import tools.jackson.databind.json.JsonMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ArenaSessionRepository {

    private final JdbcClient db;
    private final JsonMapper json;

    public ArenaSessionRepository(
            JdbcClient db,
            JsonMapper json
    ) {
        this.db = db;
        this.json = json;
    }

    public Optional<ArenaSession> findByMatchId(
            long matchId
    ) {
        return db.sql("""
                SELECT *
                FROM public.competition_arena_sessions
                WHERE match_id = :matchId
                """)
                .param("matchId", matchId)
                .query(this::map)
                .optional();
    }

    public Optional<ArenaSession> findByMatchIdForUpdate(
            long matchId
    ) {
        return db.sql("""
                SELECT *
                FROM public.competition_arena_sessions
                WHERE match_id = :matchId
                FOR UPDATE
                """)
                .param("matchId", matchId)
                .query(this::map)
                .optional();
    }

    public Optional<ArenaSession> findActive() {
        return db.sql("""
                SELECT *
                FROM public.competition_arena_sessions
                WHERE status <> 'RELEASED'
                """)
                .query(this::map)
                .optional();
    }

    private ArenaSession map(
            ResultSet rs,
            int row
    ) throws SQLException {

        String health = rs.getString("health");

        return new ArenaSession(
                rs.getObject("id", UUID.class),
                rs.getLong("match_id"),
                ArenaType.valueOf(
                        rs.getString("arena_type")),
                ArenaStatus.valueOf(
                        rs.getString("status")),
                rs.getBoolean("desired_running"),
                health == null
                        ? null
                        : json.readTree(health),
                instant(rs, "heartbeat_at"),
                rs.getLong("revision"),
                instant(rs, "created_at"),
                instant(rs, "updated_at"),
                instant(rs, "released_at")
        );
    }

    private static Instant instant(
            ResultSet rs,
            String column
    ) throws SQLException {

        OffsetDateTime value =
                rs.getObject(column, OffsetDateTime.class);

        return value == null
                ? null
                : value.toInstant();
    }

    public ArenaSession create(
            long matchId,
            ArenaType type
    ) {
        db.sql("""
                INSERT INTO public.competition_arena_sessions
                    (id, match_id, arena_type,
                     status, desired_running)
                VALUES
                    (:id, :matchId, :type,
                     'PREPARING', TRUE)
                """)
                .param("id", UUID.randomUUID())
                .param("matchId", matchId)
                .param("type", type.name())
                .update();

        return findByMatchId(matchId).orElseThrow();
    }

    public boolean updateState(
            long matchId,
            long revision,
            ArenaStatus status,
            boolean desiredRunning
    ) {
        return db.sql("""
                UPDATE public.competition_arena_sessions
                SET status = :status,
                    desired_running = :desiredRunning,
                    updated_at = CURRENT_TIMESTAMP,
                    released_at = CASE
                        WHEN :status = 'RELEASED'
                        THEN CURRENT_TIMESTAMP
                        ELSE NULL
                    END,
                    revision = revision + 1
                WHERE match_id = :matchId
                  AND revision = :revision
                  AND status <> 'RELEASED'
                """)
                .param("matchId", matchId)
                .param("revision", revision)
                .param("status", status.name())
                .param("desiredRunning", desiredRunning)
                .update() == 1;
    }

    public boolean updateHealth(
            long matchId,
            long revision,
            ArenaStatus status,
            String healthJson,
            Instant checkedAt
    ) {
        return db.sql("""
                UPDATE public.competition_arena_sessions
                SET status = :status,
                    health = CAST(:health AS jsonb),
                    heartbeat_at = :checkedAt,
                    updated_at = CURRENT_TIMESTAMP,
                    revision = revision + 1
                WHERE match_id = :matchId
                  AND revision = :revision
                  AND desired_running = TRUE
                  AND status IN (
                      'PREPARING', 'READY', 'DEGRADED'
                  )
                  AND (
                      heartbeat_at IS NULL
                      OR heartbeat_at <= :checkedAt
                  )
                """)
                .param("matchId", matchId)
                .param("revision", revision)
                .param("status", status.name())
                .param("health", healthJson)
                .param(
                        "checkedAt",
                        checkedAt.atOffset(
                                java.time.ZoneOffset.UTC)
                )
                .update() == 1;
    }
}
