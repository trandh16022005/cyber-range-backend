package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

@Service
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
class SshRedPerformanceEvaluator {

    private static final int RUBRIC_VERSION = 1;

    private static final int COMPLETION_POINTS =
            SshRedAssessmentCriterion
                    .REPORT_COMPLETION
                    .maxPoints();

    private static final int MANUAL_POINTS =
            SshRedAssessmentCriterion
                    .FINDINGS_QUALITY
                    .maxPoints()

            + SshRedAssessmentCriterion
                    .RISK_ANALYSIS
                    .maxPoints()

            + SshRedAssessmentCriterion
                    .DEFENSIVE_RECOMMENDATION
                    .maxPoints();

    private static final int MAX_CASE_POINTS =
            COMPLETION_POINTS + MANUAL_POINTS;

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshDefensiveCaseLibrary caseLibrary;

    private final JdbcClient jdbc;

    SshRedPerformanceEvaluator(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshDefensiveCaseLibrary caseLibrary,

            JdbcClient jdbc

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.caseLibrary = caseLibrary;
        this.jdbc = jdbc;
    }

    // ==========================================
    // EVALUATE FINISHED SESSION
    // ==========================================

    public SshRedPerformanceSummary evaluate(

            UUID sessionId,

            long actorId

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

                "STUDENT"
        );

        if (role != SshInteractiveAccessRole.RED) {

            throw new AccessDeniedException(
                    "RED participant required"
            );
        }

        if (session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "RED evaluation requires a finished session"
            );
        }

        // ======================================
        // LOAD PERSISTED REPORT STATUS
        // ======================================

        var reports = jdbc.sql("""
                SELECT
                    case_code,
                    status,

                    (
                        findings IS NOT NULL
                        AND char_length(
                            btrim(findings)
                        ) > 0
                    ) AS has_findings,

                    (
                        recommendation IS NOT NULL
                        AND char_length(
                            btrim(recommendation)
                        ) > 0
                    ) AS has_recommendation,

                    submitted_at IS NOT NULL
                        AS has_submission

                FROM public.ssh_interactive_red_reviews

                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .query((rs, rowNum) ->
                        new ReportState(

                                rs.getString("case_code"),

                                rs.getString("status"),

                                rs.getBoolean("has_findings"),

                                rs.getBoolean(
                                        "has_recommendation"
                                ),

                                rs.getBoolean(
                                        "has_submission"
                                )
                        )
                )
                .list();

        var reportsByCode =
                new HashMap<String, ReportState>();

        for (var report : reports) {

            if (reportsByCode.put(
                    report.caseCode(),
                    report
            ) != null) {

                throw new IllegalStateException(
                        "Duplicate RED report"
                );
            }
        }

        // ======================================
        // EVALUATE CASE COMPLETION
        // ======================================

        var assessments =
                new ArrayList<SshRedCaseAssessment>();

        int submittedCases = 0;

        int totalCompletionPoints = 0;

        int totalPendingManualPoints = 0;

        var definitions = caseLibrary.findAll();

        if (definitions.isEmpty()) {

            throw new IllegalStateException(
                    "RED case library is empty"
            );
        }

        for (var definition : definitions) {

            var report = reportsByCode.remove(
                    definition.code()
            );

            boolean submitted = report != null

                    && (
                        "SUBMITTED".equals(report.status())
                        || "REVIEWED".equals(report.status())
                    )

                    && report.hasFindings()

                    && report.hasRecommendation()

                    && report.hasSubmission();

            int completionPoints =
                    submitted ? COMPLETION_POINTS : 0;

            int pendingManualPoints =
                    submitted ? MANUAL_POINTS : 0;

            var assessmentStatus = submitted

                    ? SshRedAssessmentStatus.PENDING_REVIEW

                    : SshRedAssessmentStatus.NOT_SUBMITTED;

            if (submitted) {

                submittedCases++;
            }

            totalCompletionPoints +=
                    completionPoints;

            totalPendingManualPoints +=
                    pendingManualPoints;

            assessments.add(

                    new SshRedCaseAssessment(

                            definition.code(),

                            definition.title(),

                            assessmentStatus,

                            submitted,

                            completionPoints,

                            COMPLETION_POINTS,

                            pendingManualPoints,

                            MAX_CASE_POINTS
                    )
            );
        }

        if (!reportsByCode.isEmpty()) {

            throw new IllegalStateException(
                    "Unknown RED case references"
            );
        }

        // ======================================
        // BUILD PROVISIONAL SUMMARY
        // ======================================

        int totalCases =
                definitions.size();

        double provisionalScore =
                (double) totalCompletionPoints
                    / totalCases;

        provisionalScore =
                Math.round(
                        provisionalScore * 100.0
                ) / 100.0;

        return new SshRedPerformanceSummary(

                sessionId,

                actorId,

                totalCases,

                submittedCases,

                totalCases - submittedCases,

                submittedCases,

                totalCompletionPoints,

                totalCases * COMPLETION_POINTS,

                totalPendingManualPoints,

                totalCases * MAX_CASE_POINTS,

                provisionalScore,

                false,

                RUBRIC_VERSION,

                Instant.now(),

                assessments
        );
    }

    private record ReportState(

            String caseCode,

            String status,

            boolean hasFindings,

            boolean hasRecommendation,

            boolean hasSubmission

    ) {
    }
}
