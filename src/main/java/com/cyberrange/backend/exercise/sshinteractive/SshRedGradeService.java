package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@Transactional
class SshRedGradeService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshRedGradeRepository grades;

    private final SshDefensiveCaseLibrary caseLibrary;

    private final SshInteractiveResultRepository results;

    SshRedGradeService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshRedGradeRepository grades,

            SshDefensiveCaseLibrary caseLibrary,

            SshInteractiveResultRepository results

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.grades = grades;
        this.caseLibrary = caseLibrary;
        this.results = results;
    }

    public SshRedGradeResponse grade(

            UUID sessionId,

            UUID reviewId,

            long reviewerId,

            String authenticatedRole,

            SshRedGradeRequest request

    ) {

        var session = sessions
                .findByIdForUpdate(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        authorization.requireManager(
                session.exerciseId(),
                reviewerId,
                authenticatedRole
        );

        if (session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Manual grading requires a finished session"
            );
        }

        validate(request);

        var review = grades.findReviewForUpdate(
                sessionId,
                reviewId
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "RED report not found"
                )
        );


        var existingResult = results.find(

                sessionId,

                review.actorId()
        );

        if (existingResult.isPresent()
                && existingResult.get().status()
                    == SshInteractiveResultStatus.FINALIZED) {

            throw new BusinessException(
                    "Assessment result is finalized"
            );
        }

        if (!"SUBMITTED".equals(review.status())
                || !review.validSubmission()) {

            throw new BusinessException(
                    "Only submitted reports can be graded"
            );
        }

        if (review.actorId() == reviewerId) {

            throw new BusinessException(
                    "Self grading is not allowed"
            );
        }

        var participantRole = authorization.resolve(

                session.exerciseId(),

                review.actorId(),

                "STUDENT"
        );

        if (participantRole
                != SshInteractiveAccessRole.RED) {

            throw new BusinessException(
                    "RED participant required"
            );
        }

        if (caseLibrary.findByCode(
                review.caseCode()
        ).isEmpty()) {

            throw new BusinessException(
                    "Unknown RED case"
            );
        }

        int completionPoints =
                SshRedAssessmentCriterion
                        .REPORT_COMPLETION
                        .maxPoints();

        int totalPoints =
                completionPoints
                + request.findingsPoints()
                + request.riskPoints()
                + request.recommendationPoints();

        Instant now = Instant.now()
                .truncatedTo(ChronoUnit.MICROS);

        var result = new SshRedGradeResponse(

                UUID.randomUUID(),

                sessionId,

                reviewId,

                review.actorId(),

                reviewerId,

                review.caseCode(),

                completionPoints,

                request.findingsPoints(),

                request.riskPoints(),

                request.recommendationPoints(),

                totalPoints,

                1,

                request.comment().strip(),

                now
        );

        if (!grades.insert(result)) {

            throw new BusinessException(
                    "Report has already been graded"
            );
        }

        if (!grades.markReviewed(
                sessionId,
                reviewId,
                now.atOffset(ZoneOffset.UTC)
        )) {

            throw new BusinessException(
                    "Unable to finalize report review"
            );
        }

        return result;
    }

    private void validate(SshRedGradeRequest request) {

        if (request == null) {

            throw new BusinessException(
                    "Grade request is required"
            );
        }

        requireRange(

                request.findingsPoints(),

                SshRedAssessmentCriterion
                        .FINDINGS_QUALITY
                        .maxPoints()
        );

        requireRange(

                request.riskPoints(),

                SshRedAssessmentCriterion
                        .RISK_ANALYSIS
                        .maxPoints()
        );

        requireRange(

                request.recommendationPoints(),

                SshRedAssessmentCriterion
                        .DEFENSIVE_RECOMMENDATION
                        .maxPoints()
        );

        if (request.comment() == null
                || request.comment().isBlank()
                || request.comment().length() > 4000) {

            throw new BusinessException(
                    "Invalid reviewer comment"
            );
        }
    }

    private void requireRange(
            Integer points,
            int maximum
    ) {

        if (points == null
                || points < 0
                || points > maximum) {

            throw new BusinessException(
                    "Assessment points are outside allowed range"
            );
        }
    }
}
