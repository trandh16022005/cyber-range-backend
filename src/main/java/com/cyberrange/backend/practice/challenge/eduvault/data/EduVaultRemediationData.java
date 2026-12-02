package com.cyberrange.backend.practice.challenge.eduvault.data;

import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultRemediationAction;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultRemediationType;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultRemediationType.*;

public final class EduVaultRemediationData {

    public static final int TOTAL_ACTIONS = 12;

    private EduVaultRemediationData() {
    }

    private static final List<EduVaultRemediationAction> ACTIONS =
            List.of(

                    // MISSION 1: STUDENT DATA PRIVACY

                    action(
                            "EV-R01",
                            1,
                            SENSITIVE_DATA_CLASSIFICATION,
                            "Sensitive Data Classification",
                            "Classify personal academic information according to its sensitivity.",
                            "students"
                    ),

                    action(
                            "EV-R02",
                            1,
                            PERSONAL_DATA_MASKING,
                            "Personal Data Masking",
                            "Restrict unnecessary exposure of sensitive student information.",
                            "students"
                    ),

                    action(
                            "EV-R03",
                            1,
                            STUDENT_DATA_ACCESS_SCOPE,
                            "Student Data Access Scope",
                            "Restrict student information to authorized academic responsibilities.",
                            "students",
                            "accounts",
                            "roles",
                            "permissions"
                    ),

                    action(
                            "EV-R04",
                            1,
                            PRIVACY_AUDIT_MONITORING,
                            "Privacy Audit Monitoring",
                            "Monitor access to protected student information.",
                            "audit_logs",
                            "security_alerts"
                    ),

                    // MISSION 2: ACADEMIC GRADE INTEGRITY

                    action(
                            "EV-R05",
                            2,
                            GRADE_CALCULATION_VALIDATION,
                            "Grade Calculation Validation",
                            "Verify academic scores and calculated letter grades.",
                            "grades"
                    ),

                    action(
                            "EV-R06",
                            2,
                            GRADE_CHANGE_APPROVAL,
                            "Grade Change Approval",
                            "Require authorized and independent review of grade changes.",
                            "grades",
                            "grade_change_requests",
                            "accounts"
                    ),

                    action(
                            "EV-R07",
                            2,
                            GRADE_HISTORY_PROTECTION,
                            "Grade History Protection",
                            "Preserve traceable academic grade versions.",
                            "grades",
                            "grade_history"
                    ),

                    action(
                            "EV-R08",
                            2,
                            GRADE_AUDIT_MONITORING,
                            "Grade Audit Monitoring",
                            "Monitor academic grade review activities.",
                            "audit_logs",
                            "security_alerts"
                    ),

                    // MISSION 3: DATABASE ACCESS CONTROL

                    action(
                            "EV-R09",
                            3,
                            ROLE_BASED_ACCESS_CONTROL,
                            "Role-Based Access Control",
                            "Enforce access according to assigned academic roles.",
                            "accounts",
                            "roles",
                            "permissions"
                    ),

                    action(
                            "EV-R10",
                            3,
                            LEAST_PRIVILEGE_ENFORCEMENT,
                            "Least Privilege Enforcement",
                            "Restrict permissions to necessary responsibilities.",
                            "roles",
                            "permissions"
                    ),

                    action(
                            "EV-R11",
                            3,
                            SEPARATION_OF_DUTIES,
                            "Separation of Duties",
                            "Separate academic change requests from approval responsibilities.",
                            "accounts",
                            "roles",
                            "permissions",
                            "grade_change_requests"
                    ),

                    action(
                            "EV-R12",
                            3,
                            PERMISSION_AUDIT_MONITORING,
                            "Permission Audit Monitoring",
                            "Monitor database permission review activities.",
                            "audit_logs",
                            "security_alerts"
                    )
            );

    static {
        validate();
    }

    public static List<EduVaultRemediationAction> actions() {
        return ACTIONS;
    }

    public static int totalActions() {
        return ACTIONS.size();
    }

    public static List<EduVaultRemediationAction> actionsForMission(
            int missionNumber
    ) {

        requireMission(missionNumber);

        return ACTIONS.stream()
                .filter(action ->
                        action.missionNumber() == missionNumber
                )
                .toList();
    }

    public static Optional<EduVaultRemediationAction> findByCode(
            String actionCode
    ) {

        return ACTIONS.stream()
                .filter(action ->
                        action.actionCode().equals(actionCode)
                )
                .findFirst();
    }

    public static EduVaultRemediationAction requireAction(
            String actionCode
    ) {

        return findByCode(actionCode)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown remediation action."
                        )
                );
    }

    public static void validate() {

        if (ACTIONS.size() != TOTAL_ACTIONS) {

            throw new IllegalStateException(
                    "Invalid remediation action count."
            );
        }

        Set<String> codes = new HashSet<>();

        Set<EduVaultRemediationType> types =
                new HashSet<>();

        for (var action : ACTIONS) {

            if (!codes.add(action.actionCode())) {

                throw new IllegalStateException(
                        "Duplicate remediation action code."
                );
            }

            if (!types.add(action.remediationType())) {

                throw new IllegalStateException(
                        "Duplicate remediation type."
                );
            }

            var mission = EduVaultMissionData
                    .findByNumber(action.missionNumber())
                    .orElseThrow();

            for (String table : action.affectedTables()) {

                if (!EduVaultVirtualDatabase.tableExists(table)) {

                    throw new IllegalStateException(
                            "Unknown remediation table: " + table
                    );
                }

                if (!mission.relatedTables().contains(table)) {

                    throw new IllegalStateException(
                            "Unrelated remediation table: " + table
                    );
                }
            }
        }

        for (int mission = 1; mission <= 3; mission++) {

            if (actionsForMission(mission).size() != 4) {

                throw new IllegalStateException(
                        "Each mission must contain four actions."
                );
            }
        }
    }

    private static void requireMission(int missionNumber) {

        EduVaultMissionData.findByNumber(missionNumber)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown mission."
                        )
                );
    }

    private static EduVaultRemediationAction action(

            String code,

            int missionNumber,

            EduVaultRemediationType type,

            String title,

            String description,

            String... tables

    ) {

        return new EduVaultRemediationAction(
                code,
                missionNumber,
                type,
                title,
                description,
                List.of(tables)
        );
    }
}
