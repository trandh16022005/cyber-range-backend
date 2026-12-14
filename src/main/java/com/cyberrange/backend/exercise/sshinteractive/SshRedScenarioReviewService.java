package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SshRedScenarioReviewService {

    private final SshInteractiveSessionRepository sessions;

    private final SshRedScenarioReviewRepository reviews;

    private final SshInteractiveAuthorization authorization;

    private final SshDefensiveCaseLibrary caseLibrary;

    public SshRedScenarioReviewService(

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
    // INITIALIZE PERSONAL REVIEWS
    // ==========================================

    public List<SshRedScenarioReview> initialize(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        var session = requireRedSession(
                sessionId,
                actorId,
                authenticatedRole
        );

        Instant now = requireActive(session);

        for (var item : caseLibrary.findAll()) {

            reviews.initialize(
                    sessionId,
                    actorId,
                    item.code(),
                    now
            );
        }

        return reviews.findByActor(
                sessionId,
                actorId
        );
    }

    // ==========================================
    // LIST PERSONAL REVIEWS
    // ==========================================

    @Transactional(readOnly = true)
    public List<SshRedScenarioReview> getMyReviews(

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

        requireRedRole(
                session,
                actorId,
                authenticatedRole
        );

        if (session.status()
                != SshInteractiveStatus.RUNNING
                && session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Reviews are not available in this session state"
            );
        }

        return reviews.findByActor(
                sessionId,
                actorId
        );
    }

    // ==========================================
    // SAVE DRAFT
    // ==========================================

    public SshRedScenarioReview saveDraft(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            String caseCode,

            SshRedSaveDraftRequest request

    ) {

        var session = requireRedSession(
                sessionId,
                actorId,
                authenticatedRole
        );

        requireActive(session);

        requireCase(caseCode);

        if (request == null) {

            throw new BusinessException(
                    "Review request is required"
            );
        }

        String findings =
                normalizeText(request.findings());

        String recommendation =
                normalizeText(request.recommendation());

        long expectedRevision =
                validateRevision(
                        request.expectedRevision()
                );

        var review = requireReview(
                sessionId,
                actorId,
                caseCode
        );

        requireRevision(
                review,
                expectedRevision
        );

        if (review.status()
                != SshRedReviewStatus.NOT_STARTED
                && review.status()
                != SshRedReviewStatus.IN_REVIEW) {

            throw new BusinessException(
                    "Submitted reviews cannot be edited"
            );
        }

        Instant now = requireActive(session);

        requireTimestamp(review, now);

        boolean updated = reviews.saveDraft(

                sessionId,

                actorId,

                caseCode,

                findings,

                recommendation,

                expectedRevision,

                now
        );

        if (!updated) {

            throw new BusinessException(
                    "Concurrent review modification"
            );
        }

        return requireReview(
                sessionId,
                actorId,
                caseCode
        );
    }

    // ==========================================
    // SUBMIT REVIEW
    // ==========================================

    public SshRedScenarioReview submit(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            String caseCode,

            SshRedSubmitReviewRequest request

    ) {

        var session = requireRedSession(
                sessionId,
                actorId,
                authenticatedRole
        );

        requireActive(session);

        requireCase(caseCode);

        if (request == null) {

            throw new BusinessException(
                    "Submission request is required"
            );
        }

        long expectedRevision =
                validateRevision(
                        request.expectedRevision()
                );

        var review = requireReview(
                sessionId,
                actorId,
                caseCode
        );

        requireRevision(
                review,
                expectedRevision
        );

        if (review.status()
                != SshRedReviewStatus.IN_REVIEW) {

            throw new BusinessException(
                    "Review must be IN_REVIEW before submission"
            );
        }

        normalizeText(review.findings());

        normalizeText(review.recommendation());

        Instant now = requireActive(session);

        requireTimestamp(review, now);

        boolean updated = reviews.submit(

                sessionId,

                actorId,

                caseCode,

                expectedRevision,

                now
        );

        if (!updated) {

            throw new BusinessException(
                    "Review submission conflict"
            );
        }

        return requireReview(
                sessionId,
                actorId,
                caseCode
        );
    }

    // ==========================================
    // SESSION LOCK & AUTHORIZATION
    // ==========================================

    private SshInteractiveSession requireRedSession(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        var session = sessions
                .findByIdForUpdate(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        requireRedRole(
                session,
                actorId,
                authenticatedRole
        );

        return session;
    }

    private void requireRedRole(

            SshInteractiveSession session,

            long actorId,

            String authenticatedRole

    ) {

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
    }

    // ==========================================
    // SESSION DEADLINE GUARD
    // ==========================================

    private Instant requireActive(
            SshInteractiveSession session
    ) {

        Instant now = Instant.now()
                .truncatedTo(ChronoUnit.MICROS);

        if (session.status()
                != SshInteractiveStatus.RUNNING
                || session.startedAt() == null
                || now.isBefore(session.startedAt())
                || !session.acceptsActions(now)) {

            throw new BusinessException(
                    "Interactive session is not accepting reviews"
            );
        }

        return now;
    }

    // ==========================================
    // CASE VALIDATION
    // ==========================================

    private void requireCase(String caseCode) {

        if (caseLibrary.findByCode(caseCode).isEmpty()) {

            throw new ResourceNotFoundException(
                    "Security review case not found"
            );
        }
    }

    // ==========================================
    // REVIEW OWNERSHIP
    // ==========================================

    private SshRedScenarioReview requireReview(

            UUID sessionId,

            long actorId,

            String caseCode

    ) {

        return reviews.findForUpdate(

                sessionId,

                actorId,

                caseCode

        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Personal review not initialized"
                )
        );
    }

    // ==========================================
    // REVISION VALIDATION
    // ==========================================

    private long validateRevision(Long value) {

        if (value == null || value < 0) {

            throw new BusinessException(
                    "Invalid expected revision"
            );
        }

        return value;
    }

    private void requireRevision(

            SshRedScenarioReview review,

            long expectedRevision

    ) {

        if (review.revision() != expectedRevision) {

            throw new BusinessException(
                    "Review revision conflict. Reload review."
            );
        }
    }

    private void requireTimestamp(

            SshRedScenarioReview review,

            Instant now

    ) {

        if (now.isBefore(review.updatedAt())) {

            throw new BusinessException(
                    "Invalid review update timestamp"
            );
        }
    }

    // ==========================================
    // TEXT VALIDATION
    // ==========================================

    private String normalizeText(String value) {

        if (value == null || value.isBlank()) {

            throw new BusinessException(
                    "Review content must not be blank"
            );
        }

        String normalized = value.strip();

        if (normalized.length() > 4000) {

            throw new BusinessException(
                    "Review content exceeds maximum length"
            );
        }

        return normalized;
    }
}
