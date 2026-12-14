package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SshObservationQueryService {

    private final JdbcClient jdbc;

    private final SshInteractiveSessionRepository sessions;

    private final SshAuthenticationObservationRepository observations;

    private final SshInteractiveAuthorization authorization;

    public SshObservationQueryService(

            JdbcClient jdbc,

            SshInteractiveSessionRepository sessions,

            SshAuthenticationObservationRepository observations,

            SshInteractiveAuthorization authorization

    ) {

        this.jdbc = jdbc;
        this.sessions = sessions;
        this.observations = observations;
        this.authorization = authorization;
    }

    // ==========================================
    // SEARCH OBSERVATIONS
    // ==========================================

    public SshObservationPageResponse search(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            String source,

            String account,

            SshAuthenticationOutcome outcome,

            int page,

            int size

    ) {

        requireAccess(
                sessionId,
                actorId,
                authenticatedRole
        );

        if (page < 0
                || size < 1
                || size > SshInteractiveConstants.MAX_PAGE_SIZE) {

            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        source = normalize(source);

        account = normalize(account);

        long total = countFiltered(
                sessionId,
                source,
                account,
                outcome
        );

        var records = observations.search(
                sessionId,
                source,
                account,
                outcome,
                page,
                size
        );

        long totalPages =
                total / size
                        + (total % size == 0 ? 0 : 1);

        return new SshObservationPageResponse(

                sessionId,

                records,

                page,

                size,

                total,

                totalPages,

                (long) page + 1 < totalPages,

                true
        );
    }

    // ==========================================
    // FILTERED COUNT
    // ==========================================

    private long countFiltered(

            UUID sessionId,

            String source,

            String account,

            SshAuthenticationOutcome outcome

    ) {

        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM public.ssh_interactive_observations
                WHERE session_id = :sessionId
                """);

        if (source != null) {
            sql.append(" AND source_label = :source");
        }

        if (account != null) {
            sql.append(" AND account_label = :account");
        }

        if (outcome != null) {
            sql.append(" AND outcome = :outcome");
        }

        var query = jdbc.sql(sql.toString())
                .param("sessionId", sessionId);

        if (source != null) {
            query.param("source", source);
        }

        if (account != null) {
            query.param("account", account);
        }

        if (outcome != null) {
            query.param("outcome", outcome.name());
        }

        return query.query(Long.class).single();
    }

    // ==========================================
    // SESSION STATISTICS
    // ==========================================

    public SshObservationStatisticsResponse statistics(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        requireAccess(
                sessionId,
                actorId,
                authenticatedRole
        );

        return jdbc.sql("""
                SELECT
                    COUNT(*) AS total,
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
                    COUNT(DISTINCT account_label) AS accounts,
                    COUNT(DISTINCT source_label) AS sources,
                    MIN(observed_at) AS first_observation,
                    MAX(observed_at) AS last_observation
                FROM public.ssh_interactive_observations
                WHERE session_id = :sessionId
                """)
                .param("sessionId", sessionId)
                .query((rs, rowNumber) -> {

                    OffsetDateTime first = rs.getObject(
                            "first_observation",
                            OffsetDateTime.class
                    );

                    OffsetDateTime last = rs.getObject(
                            "last_observation",
                            OffsetDateTime.class
                    );

                    return new SshObservationStatisticsResponse(

                            sessionId,

                            rs.getLong("total"),

                            rs.getLong("accepted"),

                            rs.getLong("failed"),

                            rs.getLong("disconnected"),

                            rs.getLong("denied"),

                            rs.getLong("accounts"),

                            rs.getLong("sources"),

                            first == null
                                    ? null : first.toInstant(),

                            last == null
                                    ? null : last.toInstant(),

                            true
                    );
                })
                .single();
    }

    // ==========================================
    // AUTHORIZATION
    // ==========================================

    private void requireAccess(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        var session = sessions.findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        authorization.requireInvestigation(
                session.exerciseId(),
                actorId,
                authenticatedRole
        );

        if (session.status() == SshInteractiveStatus.CANCELLED) {

            throw new BusinessException(
                    "Interactive session is cancelled"
            );
        }

        var accessRole = authorization.resolve(
                session.exerciseId(),
                actorId,
                authenticatedRole
        );

        if (accessRole == SshInteractiveAccessRole.BLUE
                && session.status() != SshInteractiveStatus.RUNNING
                && session.status() != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Observations are not available before session start"
            );
        }
    }

    private String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = value.trim();

        if (normalized.length() > 100) {

            throw new IllegalArgumentException(
                    "Filter value exceeds maximum length"
            );
        }

        return normalized;
    }
}
