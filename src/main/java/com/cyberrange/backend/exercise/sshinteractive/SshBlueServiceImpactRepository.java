package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public class SshBlueServiceImpactRepository {

    private final JdbcClient jdbc;

    public SshBlueServiceImpactRepository(
            JdbcClient jdbc
    ) {

        this.jdbc = jdbc;
    }

    private static final String POLICY_CTE = """
            WITH latest_decisions AS (

                SELECT DISTINCT ON (
                    target_type,
                    target_label
                )
                    target_type,
                    target_label,
                    decision

                FROM public.ssh_interactive_defensive_decisions

                WHERE session_id = :sessionId

                ORDER BY
                    target_type,
                    target_label,
                    created_at DESC,
                    id DESC
            ),

            active_restrictions AS (

                SELECT
                    target_type,
                    target_label

                FROM latest_decisions

                WHERE decision = 'RESTRICT'
            )
            """;

    // ==========================================
    // CURRENT SIMULATED POLICY STATE
    // ==========================================

    public SshBluePolicyStateResponse getPolicyState(

            UUID sessionId,

            Instant now

    ) {

        String sql = POLICY_CTE + """
                SELECT

                    COUNT(*) FILTER (
                        WHERE target_type = 'ACCOUNT'
                    ) AS restricted_accounts,

                    COUNT(*) FILTER (
                        WHERE target_type = 'SOURCE'
                    ) AS restricted_sources,

                    (
                        SELECT COUNT(*)
                        FROM public.ssh_interactive_defensive_decisions
                        WHERE session_id = :sessionId
                    ) AS total_decisions

                FROM active_restrictions
                """;

        return jdbc.sql(sql)

                .param("sessionId", sessionId)

                .query((rs, rowNum) ->
                        new SshBluePolicyStateResponse(

                                sessionId,

                                rs.getLong(
                                        "restricted_accounts"
                                ),

                                rs.getLong(
                                        "restricted_sources"
                                ),

                                rs.getLong(
                                        "total_decisions"
                                ),

                                now,

                                true
                        )
                )

                .single();
    }

    // ==========================================
    // HISTORICAL IMPACT ESTIMATION
    // ==========================================

    public ImpactCounts calculateImpact(
            UUID sessionId
    ) {

        String sql = POLICY_CTE + """
                SELECT

                    COUNT(*) AS total_accepted,

                    COUNT(*) FILTER (

                        WHERE EXISTS (

                            SELECT 1

                            FROM active_restrictions p

                            WHERE (
                                p.target_type = 'ACCOUNT'
                                AND p.target_label =
                                    o.account_label
                            )

                            OR (
                                p.target_type = 'SOURCE'
                                AND p.target_label =
                                    o.source_label
                            )
                        )

                    ) AS potentially_affected

                FROM public.ssh_interactive_observations o

                WHERE o.session_id = :sessionId

                  AND o.outcome = 'ACCEPTED'
                """;

        return jdbc.sql(sql)

                .param("sessionId", sessionId)

                .query((rs, rowNum) ->
                        new ImpactCounts(

                                rs.getLong(
                                        "total_accepted"
                                ),

                                rs.getLong(
                                        "potentially_affected"
                                )
                        )
                )

                .single();
    }

    public record ImpactCounts(

            long totalAccepted,

            long potentiallyAffected

    ) {
    }
}
