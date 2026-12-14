package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

@Component
public class SshAssessmentRules {

    public static final int RUBRIC_VERSION = 1;

    private static final Map<SshAssessmentRuleType, Integer>
            RULES = Map.ofEntries(

            Map.entry(
                    SshAssessmentRuleType.INITIAL_SCORE,
                    100
            ),

            Map.entry(
                    SshAssessmentRuleType.CORRECT_CLASSIFICATION,
                    10
            ),

            Map.entry(
                    SshAssessmentRuleType.CORRECT_DEFENSIVE_DECISION,
                    20
            ),

            Map.entry(
                    SshAssessmentRuleType.RELEVANT_EVIDENCE,
                    5
            ),

            Map.entry(
                    SshAssessmentRuleType.INCORRECT_CLASSIFICATION,
                    -5
            ),

            Map.entry(
                    SshAssessmentRuleType.INCORRECT_SOURCE_RESTRICTION,
                    -20
            ),

            Map.entry(
                    SshAssessmentRuleType.INCORRECT_ACCOUNT_RESTRICTION,
                    -25
            ),

            Map.entry(
                    SshAssessmentRuleType.INAPPROPRIATE_SERVICE_IMPACT,
                    -30
            ),

            Map.entry(
                    SshAssessmentRuleType.LEGITIMATE_ACCESS_RESTORATION,
                    5
            )
    );

    public int points(
            SshAssessmentRuleType rule
    ) {

        Objects.requireNonNull(rule);

        Integer value = RULES.get(rule);

        if (value == null) {

            throw new IllegalArgumentException(
                    "Unknown assessment rule"
            );
        }

        return value;
    }

    public int version() {

        return RUBRIC_VERSION;
    }

    public Map<SshAssessmentRuleType, Integer> allRules() {

        return RULES;
    }
}
