package com.cyberrange.backend.practice.challenge.eduvault.data;

import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultMission;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultMissionType;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class EduVaultMissionData {

    private static final List<EduVaultMission> MISSIONS =
            createMissions();

    private EduVaultMissionData() {
    }

    private static List<EduVaultMission> createMissions() {

        List<EduVaultMission> missions = List.of(

                createPrivacyMission(),

                createGradeIntegrityMission(),

                createAccessControlMission()
        );

        validateMissions(missions);

        return missions;
    }

    // =========================================================
    // MISSION 1 - STUDENT DATA PRIVACY
    // =========================================================

    private static EduVaultMission createPrivacyMission() {

        return new EduVaultMission(

                1,

                EduVaultMissionType.STUDENT_DATA_PRIVACY,

                "EV-MISSION-001",

                "Student Data Privacy",

                """
                A privacy review has been initiated following
                concerns about the protection of personal
                student information in the academic system.

                Review the available security records and
                determine whether sensitive information
                is adequately protected.
                """,

                "Investigate student privacy concerns and "
                        + "validate appropriate data protection.",

                "HIGH",

                List.of(
                        "students",
                        "accounts",
                        "roles",
                        "permissions",
                        "audit_logs",
                        "security_alerts"
                ),

                List.of(
                        "Review relevant security alerts.",
                        "Identify sensitive student data fields.",
                        "Examine account responsibilities.",
                        "Review applicable privacy policies.",
                        "Collect relevant audit evidence."
                ),

                List.of(
                        "Validate sensitive data classification.",
                        "Verify appropriate data visibility.",
                        "Confirm authorized access boundaries.",
                        "Document privacy protection findings."
                )
        );
    }

    // =========================================================
    // MISSION 2 - ACADEMIC GRADE INTEGRITY
    // =========================================================

    private static EduVaultMission
    createGradeIntegrityMission() {

        return new EduVaultMission(

                2,

                EduVaultMissionType.ACADEMIC_GRADE_INTEGRITY,

                "EV-MISSION-002",

                "Academic Grade Integrity",

                """
                The academic administration department has
                requested an integrity review of academic
                results and supporting documentation.

                Compare academic records with their history
                and approval documentation to establish
                whether the recorded results are trustworthy.
                """,

                "Verify academic result integrity and "
                        + "validate the approved review process.",

                "HIGH",

                List.of(
                        "students",
                        "lecturers",
                        "courses",
                        "enrollments",
                        "grades",
                        "grade_history",
                        "grade_change_requests",
                        "accounts",
                        "audit_logs",
                        "security_alerts"
                ),

                List.of(
                        "Review academic integrity alerts.",
                        "Examine academic result records.",
                        "Verify grade calculation consistency.",
                        "Compare historical grade snapshots.",
                        "Review academic approval documentation.",
                        "Collect relevant integrity evidence."
                ),

                List.of(
                        "Verify academic calculation rules.",
                        "Confirm supporting academic records.",
                        "Validate approval responsibilities.",
                        "Verify the approved academic baseline.",
                        "Document integrity review findings."
                )
        );
    }

    // =========================================================
    // MISSION 3 - DATABASE ACCESS CONTROL
    // =========================================================

    private static EduVaultMission
    createAccessControlMission() {

        return new EduVaultMission(

                3,

                EduVaultMissionType.DATABASE_ACCESS_CONTROL,

                "EV-MISSION-003",

                "Database Access Control",

                """
                EduVault University is conducting a review
                of database access governance.

                Evaluate account responsibilities, assigned
                roles and documented permissions against
                the institution's academic security policy.
                """,

                "Evaluate database access governance and "
                        + "validate least-privilege policies.",

                "HIGH",

                List.of(
                        "accounts",
                        "roles",
                        "permissions",
                        "audit_logs",
                        "security_alerts",
                        "grade_change_requests"
                ),

                List.of(
                        "Review database access alerts.",
                        "Examine account-role relationships.",
                        "Review documented role permissions.",
                        "Compare permissions with responsibilities.",
                        "Evaluate separation of duties.",
                        "Collect relevant access control evidence."
                ),

                List.of(
                        "Validate least-privilege policies.",
                        "Verify academic approval boundaries.",
                        "Confirm separation of responsibilities.",
                        "Verify security monitoring coverage.",
                        "Document access governance findings."
                )
        );
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    private static void validateMissions(
            List<EduVaultMission> missions
    ) {

        if (missions.size() != EduVaultData.TOTAL_MISSIONS) {

            throw new IllegalStateException(
                    "Unexpected EduVault mission count."
            );
        }

        Set<String> missionCodes = new HashSet<>();

        Set<EduVaultMissionType> missionTypes =
                new HashSet<>();

        for (int i = 0; i < missions.size(); i++) {

            EduVaultMission mission = missions.get(i);

            if (mission.missionNumber() != i + 1) {

                throw new IllegalStateException(
                        "Invalid mission sequence."
                );
            }

            if (!missionCodes.add(mission.missionCode())) {

                throw new IllegalStateException(
                        "Duplicate mission code."
                );
            }

            if (!missionTypes.add(mission.missionType())) {

                throw new IllegalStateException(
                        "Duplicate mission type."
                );
            }

            for (String table : mission.relatedTables()) {

                if (!EduVaultVirtualDatabase.tableExists(table)) {

                    throw new IllegalStateException(
                            "Mission references unknown table: "
                                    + table
                    );
                }
            }
        }
    }

    // =========================================================
    // PUBLIC ACCESS
    // =========================================================

    public static List<EduVaultMission> missions() {
        return MISSIONS;
    }

    public static int totalMissions() {
        return MISSIONS.size();
    }

    public static Optional<EduVaultMission> findByNumber(
            int missionNumber
    ) {

        return MISSIONS.stream()
                .filter(mission ->
                        mission.missionNumber()
                                == missionNumber
                )
                .findFirst();
    }

    public static Optional<EduVaultMission> findByType(
            EduVaultMissionType missionType
    ) {

        return MISSIONS.stream()
                .filter(mission ->
                        mission.missionType() == missionType
                )
                .findFirst();
    }

    public static Optional<EduVaultMission> findByCode(
            String missionCode
    ) {

        return MISSIONS.stream()
                .filter(mission ->
                        mission.missionCode().equals(missionCode)
                )
                .findFirst();
    }
}
