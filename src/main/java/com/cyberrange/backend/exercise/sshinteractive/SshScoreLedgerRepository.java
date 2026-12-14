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
class SshScoreLedgerRepository {

    private final JdbcClient jdbc;

    SshScoreLedgerRepository(
            JdbcClient jdbc
    ) {

        this.jdbc = jdbc;
    }

    private static final String COLUMNS = """
            id,
            session_id,
            actor_id,
            rule_type,
            points,
            deduplication_key,
            reference_id,
            rubric_version,
            reason,
            created_at
            """;

    // ==========================================
    // APPEND SCORE ENTRY
    // ==========================================

    boolean insert(SshScoreEntry entry) {

        int affected = jdbc.sql("""
                INSERT INTO public.ssh_interactive_score_ledger (
                    id,
                    session_id,
                    actor_id,
                    rule_type,
                    points,
                    deduplication_key,
                    reference_id,
                    rubric_version,
                    reason,
                    created_at
                )
                VALUES (
                    :id,
                    :sessionId,
                    :actorId,
                    :ruleType,
                    :points,
                    :deduplicationKey,
                    :referenceId,
                    :rubricVersion,
                    :reason,
                    :createdAt
                )
                ON CONFLICT (
                    session_id,
                    actor_id,
                    deduplication_key
                )
                DO NOTHING
                """)
                .param("id", entry.id())
                .param("sessionId", entry.sessionId())
                .param("actorId", entry.actorId())
                .param("ruleType", entry.ruleType().name())
                .param("points", entry.points())
                .param(
                        "deduplicationKey",
                        entry.deduplicationKey()
                )
                .param(
                        "referenceId",
                        entry.referenceId(),
                        Types.OTHER
                )
                .param(
                        "rubricVersion",
                        entry.rubricVersion()
                )
                .param("reason", entry.reason())
                .param(
                        "createdAt",
                        entry.createdAt()
                                .atOffset(ZoneOffset.UTC)
                )
                .update();

        return affected == 1;
    }

    // ==========================================
    // FIND EXISTING SCORE ENTRY
    // ==========================================

    Optional<SshScoreEntry> findByKey(

            UUID sessionId,

            long actorId,

            String deduplicationKey

    ) {

        String sql = "SELECT " + COLUMNS + """
                FROM public.ssh_interactive_score_ledger
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                  AND deduplication_key = :deduplicationKey
                """;

        return jdbc.sql(sql)

                .param("sessionId", sessionId)

                .param("actorId", actorId)

                .param(
                        "deduplicationKey",
                        deduplicationKey
                )

                .query(this::map)

                .optional();
    }

    // ==========================================
    // SCORE AUDIT HISTORY
    // ==========================================

    List<SshScoreEntry> findByActor(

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

        String sql = "SELECT " + COLUMNS + """
                FROM public.ssh_interactive_score_ledger
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                ORDER BY created_at DESC, id DESC
                LIMIT :size OFFSET :offset
                """;

        return jdbc.sql(sql)

                .param("sessionId", sessionId)

                .param("actorId", actorId)

                .param("size", size)

                .param("offset", (long) page * size)

                .query(this::map)

                .list();
    }

    // ==========================================
    // SCORE AGGREGATION
    // ==========================================

    SshScoreSummary summarize(

            UUID sessionId,

            long actorId,

            int rubricVersion,

            Instant now

    ) {

        return jdbc.sql("""
                SELECT

                    COUNT(*) AS entry_count,

                    COUNT(*) FILTER (
                        WHERE rule_type = 'INITIAL_SCORE'
                    ) AS initial_entries,

                    COUNT(*) FILTER (
                        WHERE rubric_version <> :rubricVersion
                    ) AS incompatible_entries,

                    COALESCE(
                        SUM(points) FILTER (
                            WHERE rule_type = 'INITIAL_SCORE'
                        ),
                        0
                    ) AS initial_score,

                    COALESCE(
                        SUM(points) FILTER (
                            WHERE points > 0
                              AND rule_type <> 'INITIAL_SCORE'
                        ),
                        0
                    ) AS earned_points,

                    COALESCE(
                        SUM(points) FILTER (
                            WHERE points < 0
                        ),
                        0
                    ) AS deducted_points,

                    COALESCE(
                        SUM(points),
                        0
                    ) AS raw_score

                FROM public.ssh_interactive_score_ledger

                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("rubricVersion", rubricVersion)

                .query((rs, rowNum) -> {

                    if (rs.getLong(
                            "incompatible_entries"
                    ) > 0) {

                        throw new IllegalStateException(
                                "Mixed rubric versions"
                        );
                    }

                    long rawScore =
                            rs.getLong("raw_score");

                    return new SshScoreSummary(

                            sessionId,

                            actorId,

                            rs.getLong(
                                    "initial_entries"
                            ) == 1,

                            rs.getLong("initial_score"),

                            rs.getLong("earned_points"),

                            -rs.getLong("deducted_points"),

                            rawScore,

                            Math.max(0L, rawScore),

                            rs.getLong("entry_count"),

                            rubricVersion,

                            now
                    );
                })
                .single();
    }

    // ==========================================
    // ROW MAPPER
    // ==========================================

    private SshScoreEntry map(

            ResultSet rs,

            int rowNumber

    ) throws SQLException {

        return new SshScoreEntry(

                rs.getObject("id", UUID.class),

                rs.getObject("session_id", UUID.class),

                rs.getLong("actor_id"),

                SshAssessmentRuleType.valueOf(
                        rs.getString("rule_type")
                ),

                rs.getInt("points"),

                rs.getString("deduplication_key"),

                rs.getObject("reference_id", UUID.class),

                rs.getInt("rubric_version"),

                rs.getString("reason"),

                rs.getObject(
                        "created_at",
                        OffsetDateTime.class
                ).toInstant()
        );
    }
}
