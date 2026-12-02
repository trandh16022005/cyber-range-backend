package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultInvestigationRules;
import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultVirtualDatabase;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultEvidence;
import com.cyberrange.backend.practice.challenge.eduvault.model.SecurityAuditing.AuditLog;
import com.cyberrange.backend.practice.challenge.eduvault.model.SecurityAuditing.SecurityAlert;

import java.util.Objects;

public final class EduVaultEvidenceCorrelationPolicy {

    private EduVaultEvidenceCorrelationPolicy() {
    }

    // =========================================================
    // ALERT AND AUDIT CORRELATION
    // =========================================================

    public static boolean matchesReview(
            int missionNumber,
            SecurityAlert alert,
            AuditLog log
    ) {

        if (alert == null || log == null) {
            return false;
        }

        var rule = EduVaultInvestigationRules
                .requireRule(missionNumber);

        return rule.alertType().equals(alert.alertType())
                && rule.eventType().equals(log.eventType())
                && rule.reviewResource().equals(
                log.resourceName()
        )
                && Objects.equals(
                alert.sourceLogId(),
                log.logId()
        )
                && "REVIEW_REQUIRED".equals(log.eventStatus())
                && "REVIEW".equals(log.actionType())
                && alert.detectedAt() != null
                && log.eventTimestamp() != null
                && !alert.detectedAt().isBefore(
                log.eventTimestamp()
        )
                && EduVaultAccessControlPolicy
                .canReviewSecurityAlert(log.accountId());
    }

    // =========================================================
    // SUPPORTING EVIDENCE
    // =========================================================

    public static boolean isRelevant(
            int missionNumber,
            EduVaultEvidence evidence
    ) {

        if (evidence == null
                || evidence.missionNumber() != missionNumber) {

            return false;
        }

        return switch (missionNumber) {

            case 1 -> privacyEvidence(evidence);

            case 2 -> gradeIntegrityEvidence(evidence);

            case 3 -> accessControlEvidence(evidence);

            default -> false;
        };
    }

    // =========================================================
    // MISSION 1: STUDENT DATA PRIVACY
    // =========================================================

    private static boolean privacyEvidence(
            EduVaultEvidence evidence
    ) {

        var dataset = EduVaultVirtualDatabase.dataset();

        long id = evidence.recordId();

        return switch (evidence.tableName()) {

            case "students" ->
                    dataset.students()
                            .stream()
                            .anyMatch(student ->
                                    student.studentId() == id
                                            && student.dateOfBirth() != null
                                            && student.studentCode() != null
                            );

            case "permissions" ->
                    dataset.permissions()
                            .stream()
                            .anyMatch(permission ->
                                    permission.permissionId() == id
                                            && "students".equals(
                                            permission.resourceName()
                                    )
                                            && "READ".equals(
                                            permission.actionType()
                                    )
                            );

            default -> false;
        };
    }

    // =========================================================
    // MISSION 2: ACADEMIC GRADE INTEGRITY
    // =========================================================

    private static boolean gradeIntegrityEvidence(
            EduVaultEvidence evidence
    ) {

        var dataset = EduVaultVirtualDatabase.dataset();

        long id = evidence.recordId();

        return switch (evidence.tableName()) {

            case "grades" ->
                    dataset.grades()
                            .stream()
                            .anyMatch(grade ->
                                    grade.gradeId() == id
                            );

            case "grade_history" ->
                    dataset.gradeHistory()
                            .stream()
                            .anyMatch(history ->
                                    history.historyId() == id
                                            && dataset.grades()
                                            .stream()
                                            .anyMatch(grade ->
                                                    grade.gradeId()
                                                            == history.gradeId()
                                            )
                            );

            case "grade_change_requests" ->
                    dataset.gradeChangeRequests()
                            .stream()
                            .anyMatch(request ->
                                    request.requestId() == id
                                            && dataset.grades()
                                            .stream()
                                            .anyMatch(grade ->
                                                    grade.gradeId()
                                                            == request.gradeId()
                                            )
                            );

            default -> false;
        };
    }

    // =========================================================
    // MISSION 3: DATABASE ACCESS CONTROL
    // =========================================================

    private static boolean accessControlEvidence(
            EduVaultEvidence evidence
    ) {

        var dataset = EduVaultVirtualDatabase.dataset();

        long id = evidence.recordId();

        return switch (evidence.tableName()) {

            case "roles" ->
                    EduVaultAccessControlPolicy
                            .findActiveRole(id)
                            .isPresent();

            case "accounts" ->
                    EduVaultAccessControlPolicy
                            .findActiveAccount(id)
                            .isPresent();

            case "permissions" ->
                    dataset.permissions()
                            .stream()
                            .anyMatch(permission ->
                                    permission.permissionId() == id
                                            && EduVaultAccessControlPolicy
                                            .findActiveRole(
                                                    permission.roleId()
                                            )
                                            .isPresent()
                            );

            default -> false;
        };
    }
}
