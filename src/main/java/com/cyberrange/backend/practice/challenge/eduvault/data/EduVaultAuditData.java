package com.cyberrange.backend.practice.challenge.eduvault.data;

import com.cyberrange.backend.practice.challenge.eduvault.model.SecurityAuditing.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.GradeManagement.GradeChangeRequest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class EduVaultAuditData {

    private static final Instant BASE_TIME =
            Instant.parse("2026-11-27T01:00:00Z");

    private static final List<AuditLog> AUDIT_LOGS =
            createAuditLogs();

    private static final List<SecurityAlert> SECURITY_ALERTS =
            createSecurityAlerts();

    private EduVaultAuditData() {
    }

    // =========================================================
    // AUDIT LOGS
    // =========================================================

    private static List<AuditLog> createAuditLogs() {

        List<AuditLog> logs = new ArrayList<>();

        // 40 personal academic record views

        EduVaultAcademicData.students().forEach(student -> {

            addLog(
                    logs,
                    student.studentId(),
                    "ACADEMIC_RECORD_VIEW",
                    "students",
                    student.studentId(),
                    "READ",
                    "SUCCESS",
                    1,
                    Map.of(
                            "scope", "SELF",
                            "channel", "STUDENT_PORTAL",
                            "classification", "PERSONAL"
                    )
            );
        });

        // 20 assigned academic result views

        EduVaultAcademicData.enrollments()
                .stream()
                .limit(20)
                .forEach(enrollment -> {

                    addLog(
                            logs,
                            40L + enrollment.lecturerId(),
                            "GRADE_RECORD_VIEW",
                            "grades",
                            enrollment.enrollmentId(),
                            "READ",
                            "SUCCESS",
                            1,
                            Map.of(
                                    "scope", "ASSIGNED",
                                    "channel", "LECTURER_PORTAL",
                                    "classification", "ACADEMIC"
                            )
                    );
                });

        // 20 academic request document views

        for (GradeChangeRequest request :
                EduVaultGradeData.gradeChangeRequests()) {

            addLog(
                    logs,
                    request.requestedBy(),
                    "REQUEST_DOCUMENT_VIEW",
                    "grade_change_requests",
                    request.requestId(),
                    "READ",
                    "SUCCESS",
                    1,
                    Map.of(
                            "requestCode", request.requestCode(),
                            "requestStatus", request.requestStatus(),
                            "channel", "LECTURER_PORTAL"
                    )
            );
        }

        // 10 routine technical checks

        for (int i = 0; i < 10; i++) {

            addLog(
                    logs,
                    54L,
                    "SYSTEM_HEALTH_CHECK",
                    "database_health",
                    null,
                    "READ",
                    "SUCCESS",
                    0,
                    Map.of(
                            "component",
                            i % 2 == 0
                                    ? "DATABASE"
                                    : "BACKUP_CATALOG",
                            "health", "NORMAL",
                            "classification", "TECHNICAL"
                    )
            );
        }

        // 10 synthetic security review events

        addReviewEvent(
                logs,
                "PRIVACY_POLICY_REVIEW",
                "students",
                "REVIEW_REQUIRED",
                "Privacy classification requires verification."
        );

        addReviewEvent(
                logs,
                "GRADE_INTEGRITY_REVIEW",
                "grades",
                "REVIEW_REQUIRED",
                "Academic record reconciliation is pending."
        );

        addReviewEvent(
                logs,
                "ACCESS_POLICY_REVIEW",
                "permissions",
                "REVIEW_REQUIRED",
                "Role policy documentation requires review."
        );

        addReviewEvent(
                logs,
                "AUDIT_COMPLETENESS_REVIEW",
                "audit_logs",
                "REVIEW_REQUIRED",
                "Audit coverage verification is pending."
        );

        addReviewEvent(
                logs,
                "ACCOUNT_SCOPE_REVIEW",
                "accounts",
                "REVIEW_REQUIRED",
                "Account responsibility review is scheduled."
        );

        addReviewEvent(
                logs,
                "APPROVAL_DOCUMENT_REVIEW",
                "grade_change_requests",
                "REVIEW_REQUIRED",
                "Approval documentation requires reconciliation."
        );

        addReviewEvent(
                logs,
                "DATA_CLASSIFICATION_REVIEW",
                "students",
                "REVIEW_REQUIRED",
                "Sensitive field classification requires review."
        );

        addReviewEvent(
                logs,
                "GRADE_HISTORY_REVIEW",
                "grade_history",
                "REVIEW_REQUIRED",
                "Historical academic records require verification."
        );

        addReviewEvent(
                logs,
                "BACKUP_CATALOG_REVIEW",
                "backup_catalog",
                "SUCCESS",
                "Backup catalog documentation is available."
        );

        addReviewEvent(
                logs,
                "SECURITY_MONITORING_REVIEW",
                "security_alerts",
                "SUCCESS",
                "Security monitoring review completed."
        );

        if (logs.size() != 100) {
            throw new IllegalStateException(
                    "Expected exactly 100 audit logs."
            );
        }

        return List.copyOf(logs);
    }

    private static void addReviewEvent(
            List<AuditLog> logs,
            String eventType,
            String resource,
            String status,
            String description
    ) {

        addLog(
                logs,
                55L,
                eventType,
                resource,
                null,
                "REVIEW",
                status,
                0,
                Map.of(
                        "description", description,
                        "channel", "SECURITY_WORKSPACE",
                        "classification", "AUDIT"
                )
        );
    }

    private static void addLog(
            List<AuditLog> logs,
            long accountId,
            String eventType,
            String resource,
            Long resourceId,
            String action,
            String status,
            int affectedRecords,
            Map<String, String> details
    ) {

        long id = logs.size() + 1L;

        logs.add(
                new AuditLog(
                        id,
                        String.format(
                                Locale.ROOT,
                                "EVT-%04d",
                                id
                        ),
                        accountId,
                        eventType,
                        resource,
                        resourceId,
                        action,
                        status,
                        affectedRecords,
                        details,
                        String.format(
                                Locale.ROOT,
                                "COR-EV-%04d",
                                id
                        ),
                        BASE_TIME.plus(
                                id * 3L,
                                ChronoUnit.MINUTES
                        )
                )
        );
    }

    // =========================================================
    // SECURITY ALERTS
    // =========================================================

    private static List<SecurityAlert> createSecurityAlerts() {

        return List.of(

                alert(
                        1L, 91L,
                        "DATA_PRIVACY",
                        "Student Privacy Review",
                        "Review the protection of personal student information.",
                        "HIGH",
                        "OPEN"
                ),

                alert(
                        2L, 92L,
                        "GRADE_INTEGRITY",
                        "Academic Integrity Review",
                        "Reconcile academic results with supporting records.",
                        "HIGH",
                        "OPEN"
                ),

                alert(
                        3L, 93L,
                        "ACCESS_CONTROL",
                        "Database Access Review",
                        "Evaluate role responsibilities and permission policies.",
                        "HIGH",
                        "OPEN"
                ),

                alert(
                        4L, 94L,
                        "AUDIT_COVERAGE",
                        "Audit Coverage Review",
                        "Verify the completeness of security audit records.",
                        "MEDIUM",
                        "OPEN"
                ),

                alert(
                        5L, 95L,
                        "ACCOUNT_GOVERNANCE",
                        "Account Responsibility Review",
                        "Review account ownership and assigned responsibilities.",
                        "MEDIUM",
                        "OPEN"
                ),

                alert(
                        6L, 96L,
                        "APPROVAL_GOVERNANCE",
                        "Approval Documentation Review",
                        "Verify the completeness of academic approval documents.",
                        "MEDIUM",
                        "OPEN"
                ),

                alert(
                        7L, 97L,
                        "DATA_CLASSIFICATION",
                        "Sensitive Field Review",
                        "Verify the classification of protected academic fields.",
                        "LOW",
                        "OPEN"
                ),

                alert(
                        8L, 98L,
                        "HISTORICAL_RECORDS",
                        "Academic History Review",
                        "Review historical academic record consistency.",
                        "LOW",
                        "OPEN"
                )
        );
    }

    private static SecurityAlert alert(
            long id,
            long sourceLogId,
            String type,
            String title,
            String description,
            String severity,
            String status
    ) {

        AuditLog source = AUDIT_LOGS.stream()
                .filter(log -> log.logId() == sourceLogId)
                .findFirst()
                .orElseThrow();

        return new SecurityAlert(
                id,
                String.format(
                        Locale.ROOT,
                        "ALT-%04d",
                        id
                ),
                type,
                title,
                description,
                severity,
                sourceLogId,
                status,
                source.eventTimestamp().plus(
                        1,
                        ChronoUnit.MINUTES
                )
        );
    }

    // =========================================================
    // PUBLIC DATA ACCESS
    // =========================================================

    public static List<AuditLog> auditLogs() {
        return AUDIT_LOGS;
    }

    public static List<SecurityAlert> securityAlerts() {
        return SECURITY_ALERTS;
    }
}
