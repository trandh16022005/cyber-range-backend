package com.cyberrange.backend.practice.challenge.winwall.data;

import com.cyberrange.backend.practice.challenge.winwall.model.WinWallRule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.cyberrange.backend.practice.challenge.winwall.model.WinWallRule.*;

public final class WinWallData {

    public static final String LAB_SLUG =
            "windows-security-winwall";

    public static final String CATEGORY_SLUG =
            "windows-security";

    public static final String WORKSPACE_TYPE =
            "WINDOWS_FIREWALL";

    public static final int WORKSPACE_VERSION = 1;

    public static final String CHALLENGE_NAME =
            "WinWall - Windows Firewall Challenge";

    public static final String DIFFICULTY = "BEGINNER";

    public static final int ESTIMATED_MINUTES = 10;

    public static final int TOTAL_HINTS = 1;

    public static final BigDecimal MAX_SCORE =
            new BigDecimal("100.00");

    public static final String LEGACY_RULE_ID =
            "WW-LEGACY-001";

    public static final String HINT =
            "Review all firewall profiles and inbound rules. "
            + "Check the protocol, action, port and profile "
            + "of each rule. Look for conflicting rules.";

    public static final List<String> OBJECTIVES = List.of(
            "Enable all three firewall profiles.",
            "Block the unauthorized legacy service.",
            "Allow the legitimate internal web service.",
            "Disable the unsafe legacy remote access rule."
    );

    private WinWallData() {
    }

    public static Map<Profile, Boolean> initialProfiles() {

        return Map.of(
                Profile.DOMAIN, true,
                Profile.PRIVATE, true,
                Profile.PUBLIC, false
        );
    }

    public static List<WinWallRule> initialRules() {

        return List.of(
                new WinWallRule(
                        LEGACY_RULE_ID,
                        "Legacy Remote Access",
                        Protocol.TCP,
                        23,
                        Action.ALLOW,
                        Set.of(
                                Profile.DOMAIN,
                                Profile.PRIVATE,
                                Profile.PUBLIC
                        ),
                        true
                ),
                new WinWallRule(
                        "WW-CORE-001",
                        "Core Network Service",
                        Protocol.TCP,
                        443,
                        Action.ALLOW,
                        Set.of(
                                Profile.DOMAIN,
                                Profile.PRIVATE
                        ),
                        true
                ),
                new WinWallRule(
                        "WW-CORE-002",
                        "Internal DNS Service",
                        Protocol.UDP,
                        53,
                        Action.ALLOW,
                        Set.of(
                                Profile.DOMAIN,
                                Profile.PRIVATE
                        ),
                        true
                )
        );
    }
}