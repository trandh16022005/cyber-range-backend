package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.math.BigDecimal;
import java.util.Objects;

public record EduVaultMissionScore(

        int missionNumber,

        String missionTitle,

        BigDecimal investigationScore,

        BigDecimal remediationScore,

        BigDecimal validationScore,

        BigDecimal flagScore,

        BigDecimal maxScore

) {

    public EduVaultMissionScore {

        if (missionNumber < 1 || missionNumber > 3) {
            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }

        Objects.requireNonNull(missionTitle);

        validateScore(investigationScore);
        validateScore(remediationScore);
        validateScore(validationScore);
        validateScore(flagScore);
        validateScore(maxScore);

        if (maxScore.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Maximum score must be positive."
            );
        }

        BigDecimal total = investigationScore
                .add(remediationScore)
                .add(validationScore)
                .add(flagScore);

        if (total.compareTo(maxScore) > 0) {
            throw new IllegalArgumentException(
                    "Mission score exceeds maximum."
            );
        }
    }

    public BigDecimal totalScore() {

        return investigationScore
                .add(remediationScore)
                .add(validationScore)
                .add(flagScore);
    }

    public boolean fullScore() {

        return totalScore().compareTo(maxScore) == 0;
    }

    private static void validateScore(
            BigDecimal score
    ) {

        Objects.requireNonNull(score);

        if (score.signum() < 0) {

            throw new IllegalArgumentException(
                    "Score cannot be negative."
            );
        }
    }
}
