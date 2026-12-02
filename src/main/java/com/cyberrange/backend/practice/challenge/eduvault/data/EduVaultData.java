package com.cyberrange.backend.practice.challenge.eduvault.data;

import java.math.BigDecimal;

public final class EduVaultData {

    public static final String LAB_SLUG =
            "database-security-eduvault";

    public static final String CATEGORY_SLUG =
            "database-security";

    public static final String WORKSPACE_TYPE =
            "ACADEMIC_DATABASE_SECURITY";

    public static final int WORKSPACE_VERSION = 1;

    public static final String CHALLENGE_NAME =
            "EduVault - Academic Database Security";

    public static final String UNIVERSITY_NAME =
            "EduVault University";

    public static final String SYSTEM_NAME =
            "EduVault Academic Management System";

    public static final String DATABASE_NAME =
            "eduvault_academic_db";

    public static final String DATABASE_ENGINE =
            "PostgreSQL (Virtual Simulation)";

    public static final String ACADEMIC_YEAR =
            "2026-2027";

    public static final String CURRENT_SEMESTER =
            "Semester 1";

    public static final String DIFFICULTY =
            "INTERMEDIATE";

    public static final int ESTIMATED_MINUTES = 45;

    public static final int TOTAL_MISSIONS = 3;

    public static final int TOTAL_HINTS = 3;

    public static final int TOTAL_TABLES = 16;

    public static final int TOTAL_RECORDS = 543;

    public static final BigDecimal MAX_SCORE =
            new BigDecimal("100.00");

    public static final String OBJECTIVE =
            "Investigate academic database security incidents, "
                    + "protect sensitive student information, "
                    + "verify academic grade integrity, "
                    + "and enforce appropriate access control.";

    public static final String MISSION_BRIEFING = """
            EduVault University has identified several security
            incidents affecting its Academic Management System.

            Sensitive student information may have been exposed,
            academic grade records require an integrity review,
            and database access permissions must be evaluated.

            As a Database Security Analyst, your mission is to
            investigate the incidents, collect relevant evidence,
            validate protective measures, and complete the
            academic database security assessment.

            All records and activities belong to an isolated
            virtual academic database containing synthetic data.
            """;

    public static final boolean SIMULATED = true;

    private EduVaultData() {
    }
}
