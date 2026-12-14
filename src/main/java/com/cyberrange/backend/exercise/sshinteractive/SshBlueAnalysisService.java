package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public class SshBlueAnalysisService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshBlueAnalysisRepository analysis;

    public SshBlueAnalysisService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshBlueAnalysisRepository analysis

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.analysis = analysis;
    }

    // ==========================================
    // ANALYZE ACCOUNTS
    // ==========================================

    public SshBlueAnalysisResponse analyzeAccounts(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            String search,

            int page,

            int size

    ) {

        return analyze(

                sessionId,

                actorId,

                authenticatedRole,

                SshBlueAnalysisDimension.ACCOUNT,

                search,

                page,

                size
        );
    }

    // ==========================================
    // ANALYZE SOURCES
    // ==========================================

    public SshBlueAnalysisResponse analyzeSources(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            String search,

            int page,

            int size

    ) {

        return analyze(

                sessionId,

                actorId,

                authenticatedRole,

                SshBlueAnalysisDimension.SOURCE,

                search,

                page,

                size
        );
    }

    // ==========================================
    // SHARED ANALYSIS LOGIC
    // ==========================================

    private SshBlueAnalysisResponse analyze(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            SshBlueAnalysisDimension dimension,

            String search,

            int page,

            int size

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

        var role = authorization.resolve(

                session.exerciseId(),

                actorId,

                authenticatedRole
        );

        if (session.status()
                == SshInteractiveStatus.CANCELLED) {

            throw new BusinessException(
                    "Interactive session is cancelled"
            );
        }

        if (role == SshInteractiveAccessRole.BLUE
                && session.status()
                    != SshInteractiveStatus.RUNNING
                && session.status()
                    != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Analysis is unavailable before session start"
            );
        }

        if (page < 0
                || size < 1
                || size > SshInteractiveConstants.MAX_PAGE_SIZE) {

            throw new BusinessException(
                    "Invalid pagination parameters"
            );
        }

        String normalizedSearch =
                search == null
                        ? ""
                        : search.strip();

        if (normalizedSearch.length() > 100) {

            throw new BusinessException(
                    "Search text exceeds maximum length"
            );
        }

        long totalElements = analysis.count(

                sessionId,

                dimension,

                normalizedSearch
        );

        var items = analysis.analyze(

                sessionId,

                dimension,

                normalizedSearch,

                page,

                size
        );

        long totalPages =
                totalElements == 0
                        ? 0
                        : (totalElements - 1) / size + 1;

        boolean hasNext =
                (long) page + 1 < totalPages;

        return new SshBlueAnalysisResponse(

                sessionId,

                dimension,

                normalizedSearch,

                page,

                size,

                totalElements,

                totalPages,

                hasNext,

                true,

                Instant.now(),

                items
        );
    }
}
