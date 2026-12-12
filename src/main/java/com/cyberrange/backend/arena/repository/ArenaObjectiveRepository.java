package com.cyberrange.backend.arena.repository;

import com.cyberrange.backend.arena.dto.ArenaObjectiveResponse;
import com.cyberrange.backend.arena.enums.ArenaObjectiveStatus;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ArenaObjectiveRepository {

    private final JdbcClient db;

    public ArenaObjectiveRepository(JdbcClient db) {
        this.db = db;
    }

    public Optional<ArenaObjectiveResponse> find(
            long matchId, UUID id
    ) {
        return db.sql("""
                SELECT *
                FROM public.arena_objective_submissions
                WHERE match_id = :matchId AND id = :id
                """)
                .param("matchId", matchId)
                .param("id", id)
                .query(this::map)
                .optional();
    }

    public Optional<ArenaObjectiveResponse> findExisting(
            long matchId, long ruleId, long evidenceId
    ) {
        return db.sql("""
                SELECT *
                FROM public.arena_objective_submissions
                WHERE match_id = :matchId
                  AND rule_id = :ruleId
                  AND evidence_id = :evidenceId
                """)
                .param("matchId", matchId)
                .param("ruleId", ruleId)
                .param("evidenceId", evidenceId)
                .query(this::map)
                .optional();
    }

    public List<ArenaObjectiveResponse> list(
            long matchId, String side
    ) {
        return db.sql("""
                SELECT *
                FROM public.arena_objective_submissions
                WHERE match_id = :matchId
                  AND (:side = 'ALL' OR side = :side)
                ORDER BY created_at DESC, id
                LIMIT 200
                """)
                .param("matchId", matchId)
                .param("side", side)
                .query(this::map)
                .list();
    }

    public boolean correlated(
            UUID sessionId, long evidenceId, long eventId
    ) {
        return db.sql("""
                SELECT EXISTS (
                    SELECT 1
                    FROM public.competition_arena_telemetry
                    WHERE session_id = :sessionId
                      AND evidence_id = :evidenceId
                      AND event_id = :eventId
                )
                """)
                .param("sessionId", sessionId)
                .param("evidenceId", evidenceId)
                .param("eventId", eventId)
                .query(Boolean.class)
                .single();
    }

    public void insert(
            UUID id, long matchId, UUID sessionId,
            long ruleId, long evidenceId, long userId,
            String side, String report
    ) {
        db.sql("""
                INSERT INTO public.arena_objective_submissions (
                    id, match_id, session_id, rule_id,
                    evidence_id, submitted_by, side, report
                )
                VALUES (
                    :id, :matchId, :sessionId, :ruleId,
                    :evidenceId, :userId, :side, :report
                )
                """)
                .param("id", id)
                .param("matchId", matchId)
                .param("sessionId", sessionId)
                .param("ruleId", ruleId)
                .param("evidenceId", evidenceId)
                .param("userId", userId)
                .param("side", side)
                .param("report", report)
                .update();
    }

    public int review(
            long matchId, UUID id,
            ArenaObjectiveStatus status,
            long reviewerId, String comment, Long ledgerId
    ) {
        return db.sql("""
                UPDATE public.arena_objective_submissions
                SET status = :status,
                    reviewed_by = :reviewerId,
                    review_comment = :comment,
                    score_ledger_id = :ledgerId,
                    reviewed_at = CURRENT_TIMESTAMP
                WHERE match_id = :matchId
                  AND id = :id
                  AND status = 'PENDING'
                """)
                .param("status", status.name())
                .param("reviewerId", reviewerId)
                .param("comment", comment)
                .param("ledgerId", ledgerId, java.sql.Types.BIGINT)
                .param("matchId", matchId)
                .param("id", id)
                .update();
    }

    private ArenaObjectiveResponse map(
            ResultSet rs, int row
    ) throws SQLException {
        var reviewedAt = rs.getObject(
                "reviewed_at", OffsetDateTime.class);

        return new ArenaObjectiveResponse(
                rs.getObject("id", UUID.class),
                rs.getLong("match_id"),
                rs.getObject("session_id", UUID.class),
                rs.getLong("rule_id"),
                rs.getLong("evidence_id"),
                rs.getLong("submitted_by"),
                rs.getString("side"),
                rs.getString("report"),
                ArenaObjectiveStatus.valueOf(rs.getString("status")),
                rs.getObject("reviewed_by", Long.class),
                rs.getString("review_comment"),
                rs.getObject("score_ledger_id", Long.class),
                rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                reviewedAt == null ? null : reviewedAt.toInstant()
        );
    }
}
