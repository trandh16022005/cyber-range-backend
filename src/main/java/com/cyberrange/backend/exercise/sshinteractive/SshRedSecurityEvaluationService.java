package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SshRedSecurityEvaluationService {

    private final SshInteractiveSessionRepository sessions;

    private final SshRedScenarioReviewRepository reviews;

    private final SshInteractiveAuthorization authorization;

    private final SshDefensiveCaseLibrary caseLibrary;

    public SshRedSecurityEvaluationService(

            SshInteractiveSessionRepository sessions,

            SshRedScenarioReviewRepository reviews,

            SshInteractiveAuthorization authorization,

            SshDefensiveCaseLibrary caseLibrary

    ) {

        this.sessions = sessions;
        this.reviews = reviews;
        this.authorization = authorization;
        this.caseLibrary = caseLibrary;
    }

    // ==========================================
    // PERSONAL EVALUATION SUMMARY
    // ==========================================

    public SshRedEvaluationSummary getMySummary(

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

        var role = authorization.resolve(

                session.exerciseId(),

                actorId,

                authenticatedRole
        );

        if (role != SshInteractiveAccessRole.RED) {

            throw new AccessDeniedException(
                    "RED participant access required"
            );
        }

        if (session.status()
                != SshInteractiveStatus.RUNNING
                && session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Evaluation is unavailable in this session state"
            );
        }

        var storedReviews = reviews.findByActor(

                sessionId,

                actorId
        );

        var reviewMap =
                new HashMap<String, SshRedScenarioReview>();

        for (var review : storedReviews) {

            if (reviewMap.put(
                    review.caseCode(),
                    review
            ) != null) {

                throw new BusinessException(
                        "Duplicate case review detected"
                );
            }
        }

        var definitions = caseLibrary.findAll();

        var progress =
                new ArrayList<SshRedCaseProgressResponse>();

        int initialized = 0;

        int notStarted = 0;

        int inReview = 0;

        int submitted = 0;

        int reviewed = 0;

        // ======================================
        // BUILD CASE PROGRESS
        // ======================================

        for (var definition : definitions) {

            var review =
                    reviewMap.get(definition.code());

            if (review == null) {

                notStarted++;

                progress.add(
                        new SshRedCaseProgressResponse(

                                definition.code(),

                                definition.title(),

                                definition.category().name(),

                                SshRedReviewStatus
                                        .NOT_STARTED.name(),

                                false,

                                false,

                                0,

                                null,

                                null
                        )
                );

                continue;
            }

            initialized++;

            switch (review.status()) {

                case NOT_STARTED -> notStarted++;

                case IN_REVIEW -> inReview++;

                case SUBMITTED -> submitted++;

                case REVIEWED -> reviewed++;
            }

            boolean completed =
                    review.status()
                            == SshRedReviewStatus.SUBMITTED
                    || review.status()
                            == SshRedReviewStatus.REVIEWED;

            progress.add(
                    new SshRedCaseProgressResponse(

                            definition.code(),

                            definition.title(),

                            definition.category().name(),

                            review.status().name(),

                            true,

                            completed,

                            review.revision(),

                            review.updatedAt(),

                            review.submittedAt()
                    )
            );
        }

        // ======================================
        // CALCULATE COMPLETION
        // ======================================

        int totalCases = definitions.size();

        int completedCases = submitted + reviewed;

        int completionPercentage =
                totalCases == 0
                        ? 0
                        : completedCases * 100 / totalCases;

        boolean allSubmitted =
                totalCases > 0
                        && completedCases == totalCases;

        Instant now = Instant.now();

        boolean canContinue =
                session.status()
                        == SshInteractiveStatus.RUNNING
                && session.startedAt() != null
                && !now.isBefore(session.startedAt())
                && session.acceptsActions(now)
                && !allSubmitted;

        return new SshRedEvaluationSummary(

                session.id(),

                actorId,

                session.status().name(),

                totalCases,

                initialized,

                notStarted,

                inReview,

                submitted,

                reviewed,

                completedCases,

                completionPercentage,

                allSubmitted,

                canContinue,

                true,

                session.remainingMillis(now),

                now,

                progress
        );
    }
}
