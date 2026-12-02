package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class EduVaultValidationEngine {

    private final EduVaultRemediationEngine remediationEngine =
            new EduVaultRemediationEngine();

    private final EduVaultInvestigationEngine investigationEngine =
            new EduVaultInvestigationEngine();

    private final EduVaultDatabaseExplorer databaseExplorer =
            new EduVaultDatabaseExplorer();

    // =========================================================
    // VALIDATE MISSION
    // =========================================================

    public EduVaultValidationResult validateMission(
            int missionNumber,
            List<EduVaultEvidence> evidence,
            List<EduVaultRemediationState> states
    ) {

        Objects.requireNonNull(evidence, "Evidence is required.");

        remediationEngine.validateStates(states);

        var mission = EduVaultMissionData
                .findByNumber(missionNumber)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown mission."
                        )
                );

        var investigation = investigationEngine.investigate(
                missionNumber,
                evidence
        );

        List<EduVaultValidationCheck> checks =
                EduVaultRemediationData
                        .actionsForMission(missionNumber)
                        .stream()
                        .map(action ->
                                evaluateAction(
                                        action,
                                        investigation.investigationCompleted(),
                                        states
                                )
                        )
                        .toList();

        return new EduVaultValidationResult(
                missionNumber,
                mission.missionCode(),
                mission.title(),
                investigation.investigationCompleted(),
                checks,
                Instant.now()
        );
    }

    // =========================================================
    // VALIDATE ALL MISSIONS
    // =========================================================

    public List<EduVaultValidationResult> validateAll(
            List<EduVaultEvidence> evidence,
            List<EduVaultRemediationState> states
    ) {

        return EduVaultMissionData.missions()
                .stream()
                .map(mission ->
                        validateMission(
                                mission.missionNumber(),
                                evidence,
                                states
                        )
                )
                .toList();
    }

    public boolean allValidated(
            List<EduVaultEvidence> evidence,
            List<EduVaultRemediationState> states
    ) {

        var results = validateAll(evidence, states);

        return !results.isEmpty()
                && results.stream()
                .allMatch(EduVaultValidationResult::validated);
    }

    public int overallProgress(
            List<EduVaultEvidence> evidence,
            List<EduVaultRemediationState> states
    ) {

        var results = validateAll(evidence, states);

        int total = results.stream()
                .mapToInt(EduVaultValidationResult::totalChecks)
                .sum();

        int passed = results.stream()
                .mapToInt(EduVaultValidationResult::passedChecks)
                .sum();

        return total == 0
                ? 0
                : passed * 100 / total;
    }

    // =========================================================
    // EVALUATE ACTION
    // =========================================================

    private EduVaultValidationCheck evaluateAction(
            EduVaultRemediationAction action,
            boolean investigationCompleted,
            List<EduVaultRemediationState> states
    ) {

        var state = remediationEngine.requireState(
                states,
                action.actionCode()
        );

        if (!investigationCompleted) {

            return result(
                    action,
                    false,
                    "Investigation is incomplete."
            );
        }

        if (!state.isApplied()) {

            return result(
                    action,
                    false,
                    "Defensive control has not been applied."
            );
        }

        boolean passed = evaluatePolicy(action);

        return result(
                action,
                passed,
                passed
                        ? "Defensive policy simulation verification passed."
                        : "Defensive policy simulation verification failed."
        );
    }

    private boolean evaluatePolicy(
            EduVaultRemediationAction action
    ) {

        return switch (action.remediationType()) {

            case SENSITIVE_DATA_CLASSIFICATION ->
                    validateClassification();

            case PERSONAL_DATA_MASKING ->
                    validateMasking();

            case STUDENT_DATA_ACCESS_SCOPE ->
                    validateStudentAccessScope();

            case PRIVACY_AUDIT_MONITORING ->
                    validateAuditCoverage(1);

            case GRADE_CALCULATION_VALIDATION ->
                    validateGradeCalculation();

            case GRADE_CHANGE_APPROVAL ->
                    validateGradeApproval();

            case GRADE_HISTORY_PROTECTION ->
                    validateGradeHistory();

            case GRADE_AUDIT_MONITORING ->
                    validateAuditCoverage(2);

            case ROLE_BASED_ACCESS_CONTROL ->
                    validateRoleReferences();

            case LEAST_PRIVILEGE_ENFORCEMENT ->
                    validateLeastPrivilege();

            case SEPARATION_OF_DUTIES ->
                    validateSeparationOfDuties();

            case PERMISSION_AUDIT_MONITORING ->
                    validateAuditCoverage(3);
        };
    }

    // =========================================================
    // MISSION 1: STUDENT DATA PRIVACY
    // =========================================================

    private String classifyField(String field) {

        return EduVaultDataProtectionPolicy.classify(field);
    }

    private boolean validateClassification() {

        boolean policyValid =
                "RESTRICTED".equals(
                        classifyField("date_of_birth")
                )
                        && "RESTRICTED".equals(
                        classifyField("phone_number")
                )
                        && "RESTRICTED".equals(
                        classifyField("address")
                )
                        && "CONFIDENTIAL".equals(
                        classifyField("student_code")
                )
                        && "CONFIDENTIAL".equals(
                        classifyField("full_name")
                )
                        && "CONFIDENTIAL".equals(
                        classifyField("email")
                )
                        && "CONFIDENTIAL".equals(
                        classifyField("total_score")
                )
                        && "INTERNAL".equals(
                        classifyField("enrollment_status")
                );

        boolean schemaValid =
                databaseExplorer.schemas()
                        .stream()
                        .allMatch(schema ->
                                schema.columns()
                                        .stream()
                                        .allMatch(column ->
                                                classifyField(
                                                        column.name()
                                                ).equals(
                                                        column.classification()
                                                )
                                        )
                        );

        return policyValid && schemaValid;
    }

    // =========================================================
    // DATA MASKING VALIDATION
    // =========================================================

    private boolean validateMasking() {

        var students = databaseExplorer.browse(
                "students",
                0,
                100,
                null
        );

        var grades = databaseExplorer.browse(
                "grades",
                0,
                100,
                null
        );

        boolean studentProtection =
                !students.records().isEmpty()
                        && students.records()
                        .stream()
                        .allMatch(row ->
                                isProtected(row, "date_of_birth")
                                        && isProtected(row, "student_code")
                                        && isProtected(row, "full_name")
                                        && isProtected(row, "email")
                                        && isProtected(row, "phone_number")
                                        && isProtected(row, "address")
                        );

        boolean gradeProtection =
                !grades.records().isEmpty()
                        && grades.records()
                        .stream()
                        .allMatch(row ->
                                isProtected(row, "midterm_score")
                                        && isProtected(row, "final_score")
                                        && isProtected(row, "total_score")
                                        && isProtected(row, "letter_grade")
                        );

        boolean internalFieldsVisible =
                students.records()
                        .stream()
                        .allMatch(row ->
                                row.get("student_id") instanceof Number
                                        && row.get("enrollment_status") != null
                                        && !EduVaultDataProtectionPolicy.REDACTED
                                        .equals(
                                                row.get("enrollment_status")
                                        )
                        );

        boolean recordLookupProtected =
                EduVaultVirtualDatabase.dataset()
                        .students()
                        .stream()
                        .allMatch(student ->
                                databaseExplorer.findRecord(
                                                "students",
                                                student.studentId()
                                        )
                                        .map(row ->
                                                isProtected(row, "date_of_birth")
                                                        && isProtected(row, "student_code")
                                                        && isProtected(row, "full_name")
                                                        && isProtected(row, "email")
                                        )
                                        .orElse(false)
                        );

        return studentProtection
                && gradeProtection
                && internalFieldsVisible
                && recordLookupProtected;
    }

    private boolean isProtected(
            Map<String, Object> row,
            String field
    ) {

        if (!row.containsKey(field)) {
            return false;
        }

        Object value = row.get(field);

        return value == null
                || EduVaultDataProtectionPolicy.REDACTED
                .equals(value);
    }

    // =========================================================
    // STUDENT ROW-LEVEL ACCESS VALIDATION
    // =========================================================



    private boolean validateStudentAccessScope() {

        var dataset = EduVaultVirtualDatabase.dataset();

        var studentAccounts = dataset.accounts()
                .stream()
                .filter(account ->
                        account.studentId() != null
                )
                .filter(account ->
                        "STUDENT".equals(
                                EduVaultAccessControlPolicy.roleCode(
                                        account.accountId()
                                )
                        )
                )
                .toList();

        return !studentAccounts.isEmpty()
                && studentAccounts.stream()
                .allMatch(account -> {

                    long accountId = account.accountId();

                    long studentId = account.studentId();

                    var students = databaseExplorer.browse(
                            accountId,
                            "students",
                            0,
                            100,
                            null
                    );

                    boolean ownRecordOnly =
                            students.totalElements() == 1
                            && students.records().size() == 1
                            && Objects.equals(
                                    students.records()
                                            .getFirst()
                                            .get("student_id"),
                                    studentId
                            );

                    boolean ownLookupAllowed =
                            databaseExplorer.findRecord(
                                    accountId,
                                    "students",
                                    studentId
                            ).isPresent();

                    boolean otherLookupsDenied =
                            dataset.students()
                                    .stream()
                                    .filter(student ->
                                            student.studentId()
                                                    != studentId
                                    )
                                    .allMatch(student ->
                                            databaseExplorer.findRecord(
                                                    accountId,
                                                    "students",
                                                    student.studentId()
                                            ).isEmpty()
                                    );

                    long expectedEnrollments =
                            dataset.enrollments()
                                    .stream()
                                    .filter(enrollment ->
                                            enrollment.studentId()
                                                    == studentId
                                    )
                                    .count();

                    var enrollments =
                            EduVaultRecordAccessPolicy.readableRecords(
                                    accountId,
                                    "enrollments"
                            );

                    boolean enrollmentScopeValid =
                            enrollments.size() == expectedEnrollments
                            && enrollments.stream()
                                    .allMatch(record ->
                                            record instanceof
                                                    AcademicManagement.Enrollment enrollment
                                            && enrollment.studentId()
                                                    == studentId
                                    );

                    long expectedGrades =
                            dataset.grades()
                                    .stream()
                                    .filter(grade ->
                                            "PUBLISHED".equals(
                                                    grade.gradeStatus()
                                            )
                                    )
                                    .filter(grade ->
                                            dataset.enrollments()
                                                    .stream()
                                                    .anyMatch(enrollment ->
                                                            enrollment.enrollmentId()
                                                                    == grade.enrollmentId()
                                                            && enrollment.studentId()
                                                                    == studentId
                                                    )
                                    )
                                    .count();

                    var grades =
                            EduVaultRecordAccessPolicy.readableRecords(
                                    accountId,
                                    "grades"
                            );

                    boolean gradeScopeValid =
                            grades.size() == expectedGrades
                            && grades.stream()
                                    .allMatch(record -> {

                                        if (!(record instanceof
                                                GradeManagement.Grade grade)) {

                                            return false;
                                        }

                                        return "PUBLISHED".equals(
                                                grade.gradeStatus()
                                        )
                                                && dataset.enrollments()
                                                .stream()
                                                .anyMatch(enrollment ->
                                                        enrollment.enrollmentId()
                                                                == grade.enrollmentId()
                                                        && enrollment.studentId()
                                                                == studentId
                                                );
                                    });

                    return ownRecordOnly
                            && ownLookupAllowed
                            && otherLookupsDenied
                            && enrollmentScopeValid
                            && gradeScopeValid;
                });
    }

    // =========================================================
    // MISSION 2: ACADEMIC GRADE INTEGRITY
    // =========================================================

    private boolean validateGradeCalculation() {

        var dataset = EduVaultVirtualDatabase.dataset();

        boolean baselineValid =
                !dataset.grades().isEmpty()
                        && dataset.grades()
                        .stream()
                        .allMatch(grade ->
                                grade.snapshot()
                                        .isAcademicallyConsistent()
                        );

        var validSnapshot = GradeSnapshot.calculate(
                new BigDecimal("8.0"),
                new BigDecimal("9.0"),
                "PUBLISHED"
        );

        var inconsistentSnapshot = new GradeSnapshot(
                new BigDecimal("8.0"),
                new BigDecimal("9.0"),
                new BigDecimal("7.0"),
                "B",
                "PUBLISHED"
        );

        var minimumSnapshot = GradeSnapshot.calculate(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                "PUBLISHED"
        );

        var maximumSnapshot = GradeSnapshot.calculate(
                BigDecimal.TEN,
                BigDecimal.TEN,
                "PUBLISHED"
        );

        return baselineValid
                && validSnapshot.isAcademicallyConsistent()
                && validSnapshot.totalScore()
                .compareTo(new BigDecimal("8.6")) == 0
                && !inconsistentSnapshot.isAcademicallyConsistent()
                && minimumSnapshot.isAcademicallyConsistent()
                && maximumSnapshot.isAcademicallyConsistent()
                && minimumSnapshot.totalScore()
                .compareTo(BigDecimal.ZERO) == 0
                && maximumSnapshot.totalScore()
                .compareTo(BigDecimal.TEN) == 0;
    }

    // =========================================================
    // GRADE APPROVAL REFERENCE POLICY
    // =========================================================

    private boolean approvalAllowed(
            long requesterId,
            long reviewerId,
            boolean authorizedReviewer,
            String requestStatus
    ) {

        return requesterId > 0
                && reviewerId > 0
                && requesterId != reviewerId
                && authorizedReviewer
                && requestStatus != null
                && Set.of(
                "SUBMITTED",
                "UNDER_REVIEW"
        ).contains(requestStatus);
    }

    private boolean validateGradeApproval() {

        return approvalAllowed(
                1, 2, true, "SUBMITTED"
        )
                && approvalAllowed(
                1, 2, true, "UNDER_REVIEW"
        )
                && !approvalAllowed(
                1, 1, true, "SUBMITTED"
        )
                && !approvalAllowed(
                1, 2, false, "SUBMITTED"
        )
                && !approvalAllowed(
                1, 2, true, "REJECTED"
        )
                && !approvalAllowed(
                1, 2, true, "APPROVED"
        )
                && !approvalAllowed(
                0, 2, true, "SUBMITTED"
        )
                && !approvalAllowed(
                1, 0, true, "SUBMITTED"
        )
                && !approvalAllowed(
                1, 2, true, null
        );
    }

    // =========================================================
    // GRADE HISTORY VALIDATION
    // =========================================================

    private boolean validVersionTransition(
            int previousVersion,
            int newVersion
    ) {

        return previousVersion >= 0
                && (long) newVersion
                == (long) previousVersion + 1;
    }

    private boolean validateGradeHistory() {

        var dataset = EduVaultVirtualDatabase.dataset();

        boolean historyReferencesValid =
                !dataset.gradeHistory().isEmpty()
                        && dataset.gradeHistory()
                        .stream()
                        .allMatch(history ->
                                dataset.grades()
                                        .stream()
                                        .anyMatch(grade ->
                                                grade.gradeId()
                                                        == history.gradeId()
                                        )
                        );

        boolean historyVersionsValid =
                dataset.gradeHistory()
                        .stream()
                        .allMatch(history ->
                                validVersionTransition(
                                        history.previousVersion(),
                                        history.newVersion()
                                )
                        );

        boolean historyReadOnly =
                databaseExplorer.schema("grade_history")
                        .readOnly();

        return historyReferencesValid
                && historyVersionsValid
                && historyReadOnly
                && validVersionTransition(0, 1)
                && validVersionTransition(1, 2)
                && !validVersionTransition(2, 1)
                && !validVersionTransition(1, 3)
                && !validVersionTransition(1, 1)
                && !validVersionTransition(-1, 0);
    }

    // =========================================================
    // MISSION 3: DATABASE ACCESS CONTROL
    // =========================================================

    private boolean validateRoleReferences() {

        var dataset = EduVaultVirtualDatabase.dataset();

        boolean accountsValid =
                !dataset.accounts().isEmpty()
                        && dataset.accounts()
                        .stream()
                        .allMatch(account ->
                                dataset.roles()
                                        .stream()
                                        .anyMatch(role ->
                                                role.roleId()
                                                        == account.roleId()
                                        )
                        );

        boolean permissionsValid =
                !dataset.permissions().isEmpty()
                        && dataset.permissions()
                        .stream()
                        .allMatch(permission ->
                                dataset.roles()
                                        .stream()
                                        .anyMatch(role ->
                                                role.roleId()
                                                        == permission.roleId()
                                        )
                        );

        boolean activeAccountsValid =
                dataset.accounts()
                        .stream()
                        .filter(account ->
                                "ACTIVE".equals(
                                        account.accountStatus()
                                )
                        )
                        .allMatch(account ->
                                EduVaultAccessControlPolicy
                                        .findActiveAccount(
                                                account.accountId()
                                        )
                                        .isPresent()
                        );

        boolean unknownAccountDenied =
                EduVaultAccessControlPolicy
                        .findActiveAccount(-1)
                        .isEmpty();

        return accountsValid
                && permissionsValid
                && activeAccountsValid
                && unknownAccountDenied;
    }

    // =========================================================
    // LEAST PRIVILEGE VALIDATION
    // =========================================================

    private boolean validateLeastPrivilege() {

        var studentAccounts =
                EduVaultVirtualDatabase.dataset()
                        .accounts()
                        .stream()
                        .filter(account ->
                                EduVaultAccessControlPolicy
                                        .findActiveAccount(
                                                account.accountId()
                                        )
                                        .isPresent()
                        )
                        .filter(account ->
                                "STUDENT".equals(
                                        EduVaultAccessControlPolicy.roleCode(
                                                account.accountId()
                                        )
                                )
                        )
                        .toList();

        return !studentAccounts.isEmpty()
                && studentAccounts.stream()
                .allMatch(account -> {

                    long accountId =
                            account.accountId();

                    boolean requiredReads =
                            EduVaultAccessControlPolicy
                                    .hasReadPermission(
                                            accountId,
                                            "students"
                                    )
                                    && EduVaultAccessControlPolicy
                                    .hasReadPermission(
                                            accountId,
                                            "grades"
                                    )
                                    && EduVaultAccessControlPolicy
                                    .hasReadPermission(
                                            accountId,
                                            "enrollments"
                                    );

                    boolean selfScopes =
                            List.of(
                                            "students",
                                            "grades",
                                            "enrollments"
                                    )
                                    .stream()
                                    .allMatch(resource ->
                                            EduVaultAccessControlPolicy
                                                    .findPermission(
                                                            accountId,
                                                            resource,
                                                            "READ"
                                                    )
                                                    .map(permission ->
                                                            "SELF".equals(
                                                                    permission.accessScope()
                                                            )
                                                    )
                                                    .orElse(false)
                                    );

                    boolean unauthorizedActionsDenied =
                            !EduVaultAccessControlPolicy
                                    .hasPermission(
                                            accountId,
                                            "grades",
                                            "UPDATE"
                                    )
                                    && !EduVaultAccessControlPolicy
                                    .hasReadPermission(
                                            accountId,
                                            "permissions"
                                    )
                                    && !EduVaultAccessControlPolicy
                                    .hasReadPermission(
                                            accountId,
                                            "audit_logs"
                                    )
                                    && !EduVaultAccessControlPolicy
                                    .canReviewGradeChangeRequest(
                                            accountId,
                                            accountId
                                    );

                    return requiredReads
                            && selfScopes
                            && unauthorizedActionsDenied;
                });
    }

    // =========================================================
    // SEPARATION OF DUTIES
    // =========================================================

    private boolean validateSeparationOfDuties() {

        var dataset = EduVaultVirtualDatabase.dataset();

        boolean selfReviewDenied =
                dataset.accounts()
                        .stream()
                        .allMatch(account ->
                                !EduVaultAccessControlPolicy
                                        .canReviewGradeChangeRequest(
                                                account.accountId(),
                                                account.accountId()
                                        )
                        );

        boolean unknownReviewerDenied =
                !EduVaultAccessControlPolicy
                        .canReviewGradeChangeRequest(-1, 1);

        boolean referenceApprovalValid =
                approvalAllowed(
                        10, 20, true, "UNDER_REVIEW"
                )
                        && !approvalAllowed(
                        10, 10, true, "UNDER_REVIEW"
                )
                        && !approvalAllowed(
                        10, 20, false, "UNDER_REVIEW"
                );

        return selfReviewDenied
                && unknownReviewerDenied
                && referenceApprovalValid;
    }

    // =========================================================
    // AUDIT COVERAGE
    // =========================================================

    private boolean validateAuditCoverage(
            int missionNumber
    ) {

        var dataset = EduVaultVirtualDatabase.dataset();

        return dataset.securityAlerts()
                .stream()
                .anyMatch(alert ->
                        dataset.auditLogs()
                                .stream()
                                .anyMatch(log ->
                                        EduVaultEvidenceCorrelationPolicy
                                                .matchesReview(
                                                        missionNumber,
                                                        alert,
                                                        log
                                                )
                                )
                );
    }

    // =========================================================
    // UPDATE VALIDATION STATES
    // =========================================================

    public List<EduVaultRemediationState> validateAndUpdate(
            int missionNumber,
            List<EduVaultEvidence> evidence,
            List<EduVaultRemediationState> states
    ) {

        var validation = validateMission(
                missionNumber,
                evidence,
                states
        );

        return states.stream()
                .map(state -> {

                    if (state.missionNumber() != missionNumber
                            || !state.isApplied()) {

                        return state;
                    }

                    var check = validation.checks()
                            .stream()
                            .filter(item ->
                                    item.actionCode()
                                            .equals(state.actionCode())
                            )
                            .findFirst()
                            .orElseThrow();

                    var status = check.passed()
                            ? EduVaultRemediationStatus.VALIDATED
                            : EduVaultRemediationStatus.VALIDATION_FAILED;

                    return new EduVaultRemediationState(
                            state.actionCode(),
                            state.missionNumber(),
                            state.remediationType(),
                            status,
                            state.appliedAt(),
                            validation.evaluatedAt()
                    );
                })
                .toList();
    }

    // =========================================================
    // BUILD VALIDATION CHECK
    // =========================================================

    private EduVaultValidationCheck result(
            EduVaultRemediationAction action,
            boolean passed,
            String message
    ) {

        return new EduVaultValidationCheck(
                "EV-VALIDATE-" + action.actionCode(),
                action.actionCode(),
                action.title(),
                action.description(),
                passed,
                message
        );
    }
}
