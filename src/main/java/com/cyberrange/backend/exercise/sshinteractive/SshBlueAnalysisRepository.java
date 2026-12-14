package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public class SshBlueAnalysisRepository {

    private final JdbcClient jdbc;

    public SshBlueAnalysisRepository(
            JdbcClient jdbc
    ) {

        this.jdbc = jdbc;
    }

    // ==========================================
    // AGGREGATED ANALYSIS
    // ==========================================

    public List<SshBlueAnalysisItem> analyze(

            UUID sessionId,

            SshBlueAnalysisDimension dimension,

            String search,

            int page,

            int size

    ) {

        String column = dimensionColumn(dimension);

        String relatedColumn =
                dimension == SshBlueAnalysisDimension.ACCOUNT
                        ? "source_label"
                        : "account_label";

        String sql = """
                SELECT
                    %1$s AS identity_label,

                    COUNT(*) AS total_observations,

                    COUNT(*) FILTER (
                        WHERE outcome = 'ACCEPTED'
                    ) AS accepted,

                    COUNT(*) FILTER (
                        WHERE outcome = 'FAILED'
                    ) AS failed,

                    COUNT(*) FILTER (
                        WHERE outcome = 'DISCONNECTED'
                    ) AS disconnected,

                    COUNT(*) FILTER (
                        WHERE outcome = 'DENIED'
                    ) AS denied,

                    COUNT(DISTINCT %2$s)
                        AS distinct_related_identities,

                    MIN(observed_at) AS first_observed_at,

                    MAX(observed_at) AS last_observed_at

                FROM public.ssh_interactive_observations

                WHERE session_id = :sessionId

                  AND (
                      :search = ''
                      OR strpos(
                          lower(%1$s),
                          lower(:search)
                      ) > 0
                  )

                GROUP BY %1$s

                ORDER BY %1$s ASC

                LIMIT :size OFFSET :offset
                """.formatted(column, relatedColumn);

        return jdbc.sql(sql)

                .param("sessionId", sessionId)

                .param("search", search)

                .param("size", size)

                .param("offset", (long) page * size)

                .query(this::map)

                .list();
    }

    // ==========================================
    // COUNT DISTINCT IDENTITIES
    // ==========================================

    public long count(

            UUID sessionId,

            SshBlueAnalysisDimension dimension,

            String search

    ) {

        String column = dimensionColumn(dimension);

        String sql = """
                SELECT COUNT(DISTINCT %1$s)

                FROM public.ssh_interactive_observations

                WHERE session_id = :sessionId

                  AND (
                      :search = ''
                      OR strpos(
                          lower(%1$s),
                          lower(:search)
                      ) > 0
                  )
                """.formatted(column);

        return jdbc.sql(sql)

                .param("sessionId", sessionId)

                .param("search", search)

                .query(Long.class)

                .single();
    }

    // ==========================================
    // ALLOWED DIMENSION COLUMNS
    // ==========================================

    private String dimensionColumn(
            SshBlueAnalysisDimension dimension
    ) {

        return switch (dimension) {

            case ACCOUNT -> "account_label";

            case SOURCE -> "source_label";
        };
    }

    // ==========================================
    // ROW MAPPER
    // ==========================================

    private SshBlueAnalysisItem map(

            ResultSet rs,

            int rowNumber

    ) throws SQLException {

        return new SshBlueAnalysisItem(

                rs.getString("identity_label"),

                rs.getLong("total_observations"),

                rs.getLong("accepted"),

                rs.getLong("failed"),

                rs.getLong("disconnected"),

                rs.getLong("denied"),

                rs.getLong("distinct_related_identities"),

                rs.getObject(
                        "first_observed_at",
                        OffsetDateTime.class
                ).toInstant(),

                rs.getObject(
                        "last_observed_at",
                        OffsetDateTime.class
                ).toInstant()
        );
    }
}
