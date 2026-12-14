package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.UUID;

@Service
@Transactional
class SshInteractiveResultAggregationService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshInteractiveResultRepository results;

    private final SshRedPerformanceEvaluator redEvaluator;

    private final SshRedGradeRepository redGrades;

    private final SshBluePerformanceEvaluator blueEvaluator;

    SshInteractiveResultAggregationService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshInteractiveResultRepository results,

            SshRedPerformanceEvaluator redEvaluator,

            SshRedGradeRepository redGrades,

            SshBluePerformanceEvaluator blueEvaluator

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.results = results;
        this.redEvaluator = redEvaluator;
        this.redGrades = redGrades;
        this.blueEvaluator = blueEvaluator;
    }

    // ==========================================
    // AGGREGATE PARTICIPANT RESULT
    // ==========================================

    public SshInteractiveResult aggregate(

            UUID sessionId,

            long actorId,

            long managerId,

            String authenticatedRole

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

                managerId,

                authenticatedRole
        );

        if (session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Result aggregation requires a finished session"
            );
        }

        var existing = results.find(
                sessionId,
                actorId
        );

        if (existing.isPresent()
                && existing.get().status()
                    == SshInteractiveResultStatus.FINALIZED) {

            throw new BusinessException(
                    "Result has already been finalized"
            );
        }

        var role = authorization.resolve(

                session.exerciseId(),

                actorId,

                "STUDENT"
        );

        if (role == SshInteractiveAccessRole.RED) {

            var summary = aggregateRed(
                    sessionId,
                    actorId
            );

            var status =
                    summary.readyForFinalization()

                    ? SshInteractiveResultStatus.READY

                    : SshInteractiveResultStatus.PENDING_REVIEW;

            persist(

                    sessionId,

                    actorId,

                    "RED",

                    status,

                    summary.normalizedScore(),

                    BigDecimal.valueOf(100),

                    summary.rubricVersion()
            );

        } else if (role == SshInteractiveAccessRole.BLUE) {

            var summary = blueEvaluator.evaluate(

                    sessionId,

                    actorId
            );

            persist(

                    sessionId,

                    actorId,

                    "BLUE",

                    SshInteractiveResultStatus.PROVISIONAL,

                    summary.normalizedScore(),

                    BigDecimal.valueOf(100),

                    summary.rubricVersion()
            );

        } else {

            throw new BusinessException(
                    "Unsupported participant role"
            );
        }

        return results.find(

                sessionId,

                actorId

        ).orElseThrow(() ->
                new IllegalStateException(
                        "Aggregated result not found"
                )
        );
    }

    // ==========================================
    // RED SCORE AGGREGATION
    // ==========================================

    private SshRedGradeAggregation aggregateRed(

            UUID sessionId,

            long actorId

    ) {

        var performance = redEvaluator.evaluate(

                sessionId,

                actorId
        );

        var grades = redGrades.findByActor(

                sessionId,

                actorId
        );

        var gradesByCase =
                new HashMap<String, SshRedGradeResponse>();

        for (var grade : grades) {

            if (!sessionId.equals(grade.sessionId())
                    || grade.actorId() != actorId
                    || grade.reviewerId() <= 0
                    || grade.reviewerId() == actorId) {

                throw new IllegalStateException(
                        "Invalid RED grade scope"
                );
            }

            if (grade.findingsPoints() < 0
                    || grade.findingsPoints() >
                        SshRedAssessmentCriterion
                                .FINDINGS_QUALITY.maxPoints()
                    || grade.riskPoints() < 0
                    || grade.riskPoints() >
                        SshRedAssessmentCriterion
                                .RISK_ANALYSIS.maxPoints()
                    || grade.recommendationPoints() < 0
                    || grade.recommendationPoints() >
                        SshRedAssessmentCriterion
                                .DEFENSIVE_RECOMMENDATION.maxPoints()
                    || grade.completionPoints() !=
                        SshRedAssessmentCriterion
                                .REPORT_COMPLETION.maxPoints()
                    || grade.totalPoints() < 0
                    || grade.totalPoints() > 100) {

                throw new IllegalStateException(
                        "Invalid RED grade points"
                );
            }

            if (grade.comment() == null
                    || grade.comment().isBlank()
                    || grade.comment().length() > 4000
                    || grade.reviewedAt() == null) {

                throw new IllegalStateException(
                        "Invalid RED grade metadata"
                );
            }

            if (grade.rubricVersion()
                    != performance.rubricVersion()) {

                throw new IllegalStateException(
                        "RED rubric version mismatch"
                );
            }

            if (gradesByCase.put(
                    grade.caseCode(),
                    grade
            ) != null) {

                throw new IllegalStateException(
                        "Duplicate RED case grade"
                );
            }
        }

        int gradedCases = 0;

        int manualPoints = 0;

        for (var item : performance.cases()) {

            var grade = gradesByCase.remove(
                    item.caseCode()
            );

            if (grade == null) {

                continue;
            }

            if (!item.submitted()) {

                throw new IllegalStateException(
                        "Grade references an unsubmitted case"
                );
            }

            if (grade.completionPoints()
                    != item.completionPoints()) {

                throw new IllegalStateException(
                        "Completion score mismatch"
                );
            }

            int awardedManualPoints =

                    grade.findingsPoints()

                    + grade.riskPoints()

                    + grade.recommendationPoints();

            if (grade.totalPoints()
                    != grade.completionPoints()
                        + awardedManualPoints) {

                throw new IllegalStateException(
                        "RED grade total mismatch"
                );
            }

            gradedCases++;

            manualPoints += awardedManualPoints;
        }

        if (!gradesByCase.isEmpty()) {

            throw new IllegalStateException(
                    "Unknown RED case grades"
            );
        }

        if (performance.totalCases() <= 0
                || performance.submittedCases() < 0
                || performance.submittedCases()
                    > performance.totalCases()
                || gradedCases < 0
                || gradedCases > performance.submittedCases()) {

            throw new IllegalStateException(
                    "Invalid RED assessment counters"
            );
        }

        int pendingReviewCases =

                performance.submittedCases()
                - gradedCases;

        int totalPoints =

                performance.completionPoints()
                + manualPoints;

        if (totalPoints < 0
                || totalPoints > performance.maxPoints()) {

            throw new IllegalStateException(
                    "Invalid RED aggregate points"
            );
        }

        BigDecimal normalizedScore =

                BigDecimal.valueOf(totalPoints)

                    .divide(

                        BigDecimal.valueOf(
                                performance.totalCases()
                        ),

                        2,

                        RoundingMode.HALF_UP
                    );

        if (normalizedScore.signum() < 0
                || normalizedScore.compareTo(
                        BigDecimal.valueOf(100)
                ) > 0) {

            throw new IllegalStateException(
                    "Invalid normalized RED score"
            );
        }

        return new SshRedGradeAggregation(

                sessionId,

                actorId,

                performance.totalCases(),

                performance.submittedCases(),

                gradedCases,

                pendingReviewCases,

                performance.completionPoints(),

                manualPoints,

                totalPoints,

                performance.maxPoints(),

                normalizedScore,

                pendingReviewCases == 0,

                performance.rubricVersion()
        );
    }

    // ==========================================
    // PERSIST NON-FINAL RESULT
    // ==========================================

    private void persist(

            UUID sessionId,

            long actorId,

            String role,

            SshInteractiveResultStatus status,

            BigDecimal score,

            BigDecimal maxScore,

            int rubricVersion

    ) {

        boolean saved = results.saveDraft(

                sessionId,

                actorId,

                role,

                status,

                score,

                maxScore,

                rubricVersion,

                Instant.now()
                        .truncatedTo(ChronoUnit.MICROS)
        );

        if (!saved) {

            throw new BusinessException(
                    "Result is locked or incompatible"
            );
        }
    }
}
