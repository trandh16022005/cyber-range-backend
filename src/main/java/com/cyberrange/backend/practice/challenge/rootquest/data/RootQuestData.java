package com.cyberrange.backend.practice.challenge.rootquest.data;

import java.math.BigDecimal;

public final class RootQuestData {

    public static final String LAB_SLUG =
            "linux-privilege-escalation-rootquest";

    public static final String CATEGORY_SLUG =
            "linux-security";

    public static final String WORKSPACE_TYPE =
            "LINUX_PRIVILEGE_ESCALATION";

    public static final int WORKSPACE_VERSION = 1;

    public static final String CHALLENGE_NAME =
            "RootQuest - Linux Privilege Escalation";

    public static final String HOSTNAME =
            "novatech-linux";

    public static final String OPERATING_SYSTEM =
            "Ubuntu 24.04 LTS";

    public static final String VULNERABILITY_TYPE =
            "Sudo Misconfiguration";

    public static final int TOTAL_STEPS = 6;

    public static final int TOTAL_HINTS = 3;

    public static final int ESTIMATED_MINUTES = 20;

    public static final BigDecimal MAX_SCORE =
            new BigDecimal("100.00");

    public static final String OBJECTIVE = """
            Complete the guided privilege simulation,
            explore the virtual Linux file system
            and submit the hidden challenge flag.
            """.strip();

    public static final String MISSION_BRIEFING = """
            Welcome to RootQuest.

            You have been assigned a standard user account
            in the NovaTech Linux training environment.

            The scenario concerns a sudo permission
            misconfiguration.

            Complete the six guided simulation stages
            and explore the virtual file system.

            Locate the hidden challenge flag and submit it
            to complete the exercise.

            All actions operate exclusively on simulated
            application state. No operating system commands
            are executed on the host machine.
            """.strip();

    private RootQuestData() {
    }
}