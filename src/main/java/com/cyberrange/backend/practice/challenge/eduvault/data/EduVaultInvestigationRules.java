package com.cyberrange.backend.practice.challenge.eduvault.data;

import java.util.List;

public final class EduVaultInvestigationRules {

    private EduVaultInvestigationRules() {
    }

    public record ReviewRule(
            int missionNumber,
            String alertType,
            String eventType,
            String reviewResource,
            List<String> supportingTables
    ) {

        public ReviewRule {
            supportingTables = List.copyOf(supportingTables);
        }
    }

    private static final List<ReviewRule> RULES = List.of(

            new ReviewRule(
                    1,
                    "DATA_PRIVACY",
                    "PRIVACY_POLICY_REVIEW",
                    "students",
                    List.of(
                            "students",
                            "permissions"
                    )
            ),

            new ReviewRule(
                    2,
                    "GRADE_INTEGRITY",
                    "GRADE_INTEGRITY_REVIEW",
                    "grades",
                    List.of(
                            "grades",
                            "grade_history",
                            "grade_change_requests"
                    )
            ),

            new ReviewRule(
                    3,
                    "ACCESS_CONTROL",
                    "ACCESS_POLICY_REVIEW",
                    "permissions",
                    List.of(
                            "roles",
                            "permissions",
                            "accounts"
                    )
            )
    );

    public static List<ReviewRule> rules() {
        return RULES;
    }

    public static ReviewRule requireRule(
            int missionNumber
    ) {

        return RULES.stream()
                .filter(rule ->
                        rule.missionNumber() == missionNumber
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown investigation mission."
                        )
                );
    }
}
