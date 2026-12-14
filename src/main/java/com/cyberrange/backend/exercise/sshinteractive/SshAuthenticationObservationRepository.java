package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Repository
public class SshAuthenticationObservationRepository {

    private final JdbcClient jdbc;

    private final JdbcTemplate template;

    public SshAuthenticationObservationRepository(
            JdbcClient jdbc,
            JdbcTemplate template
    ) {
        this.jdbc = jdbc;
        this.template = template;
    }

    // ==========================================
    // BATCH INSERT
    // ==========================================

    @Transactional
    public void insertAll(
            UUID sessionId,
            List<SshAuthenticationObservation> observations
    ) {

        Objects.requireNonNull(sessionId);

        var records = List.copyOf(observations);

        if (records.stream().anyMatch(
                item -> !sessionId.equals(item.sessionId())
        )) {
            throw new IllegalArgumentException(
                    "Observation session mismatch"
            );
        }

        if (records.isEmpty()) {
            return;
        }

        template.batchUpdate(
                """
                INSERT INTO public.ssh_interactive_observations (
                    session_id,
                    record_key,
                    observed_at,
                    source_label,
                    account_label,
                    outcome
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                records,
                500,
                (ps, item) -> {

                    ps.setObject(1, item.sessionId());

                    ps.setObject(2, item.recordKey());

                    ps.setObject(
                            3,
                            item.observedAt()
                                    .atOffset(ZoneOffset.UTC)
                    );

                    ps.setString(4, item.sourceLabel());

                    ps.setString(5, item.accountLabel());

                    ps.setString(6, item.outcome().name());
                }
        );
    }

    // ==========================================
    // COUNT OBSERVATIONS
    // ==========================================

    public long countBySessionId(UUID sessionId) {

        return jdbc.sql("""
                SELECT COUNT(*)
                FROM public.ssh_interactive_observations
                WHERE session_id = :sessionId
                """)
                .param("sessionId", sessionId)
                .query(Long.class)
                .single();
    }

    // ==========================================
    // SEARCH & PAGINATION
    // ==========================================

    public List<SshAuthenticationObservation> search(

            UUID sessionId,

            String source,

            String account,

            SshAuthenticationOutcome outcome,

            int page,

            int size

    ) {

        Objects.requireNonNull(sessionId);

        if (page < 0
                || size < 1
                || size > SshInteractiveConstants.MAX_PAGE_SIZE) {

            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        long offset = (long) page * size;

        StringBuilder sql = new StringBuilder("""
                SELECT
                    record_key,
                    session_id,
                    observed_at,
                    source_label,
                    account_label,
                    outcome
                FROM public.ssh_interactive_observations
                WHERE session_id = :sessionId
                """);

        boolean filterSource =
                source != null && !source.isBlank();

        boolean filterAccount =
                account != null && !account.isBlank();

        if (filterSource) {

            sql.append("""
                     AND source_label = :source
                    """);
        }

        if (filterAccount) {

            sql.append("""
                     AND account_label = :account
                    """);
        }

        if (outcome != null) {

            sql.append("""
                     AND outcome = :outcome
                    """);
        }

        sql.append("""
                 ORDER BY observed_at DESC, id DESC
                 LIMIT :size OFFSET :offset
                """);

        var query = jdbc.sql(sql.toString())
                .param("sessionId", sessionId)
                .param("size", size)
                .param("offset", offset);

        if (filterSource) {
            query.param("source", source.trim());
        }

        if (filterAccount) {
            query.param("account", account.trim());
        }

        if (outcome != null) {
            query.param("outcome", outcome.name());
        }

        return query.query(this::map).list();
    }

    // ==========================================
    // VERIFY EVIDENCE OWNERSHIP
    // ==========================================

    public boolean exists(

            UUID sessionId,

            UUID recordKey

    ) {

        return jdbc.sql("""
                SELECT EXISTS (
                    SELECT 1
                    FROM public.ssh_interactive_observations
                    WHERE session_id = :sessionId
                      AND record_key = :recordKey
                )
                """)
                .param("sessionId", sessionId)
                .param("recordKey", recordKey)
                .query(Boolean.class)
                .single();
    }

    // ==========================================
    // ROW MAPPER
    // ==========================================

    public List<SshAuthenticationObservation> findBaseline(
            UUID sessionId,
            java.time.Instant referenceTime
    ) {
        Objects.requireNonNull(sessionId);
        Objects.requireNonNull(referenceTime);

        return jdbc.sql("""
                SELECT
                    record_key,
                    session_id,
                    observed_at,
                    source_label,
                    account_label,
                    outcome
                FROM public.ssh_interactive_observations
                WHERE session_id = :sessionId
                  AND observed_at < :referenceTime
                ORDER BY observed_at, record_key
                LIMIT :limit
                """)
                .param("sessionId", sessionId)
                .param(
                        "referenceTime",
                        referenceTime.atOffset(ZoneOffset.UTC)
                )
                .param(
                        "limit",
                        SshInteractiveConstants.INITIAL_OBSERVATION_COUNT + 1
                )
                .query(this::map)
                .list();
    }

    private SshAuthenticationObservation map(

            ResultSet rs,

            int rowNumber

    ) throws SQLException {

        return new SshAuthenticationObservation(

                rs.getObject("record_key", UUID.class),

                rs.getObject("session_id", UUID.class),

                rs.getObject(
                        "observed_at",
                        OffsetDateTime.class
                ).toInstant(),

                rs.getString("source_label"),

                rs.getString("account_label"),

                SshAuthenticationOutcome.valueOf(
                        rs.getString("outcome")
                )
        );
    }
}
