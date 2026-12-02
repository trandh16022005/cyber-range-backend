package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record EduVaultScoreResult(

        List<EduVaultMissionScore> missionScores

) {

    public EduVaultScoreResult {

        missionScores = List.copyOf(missionScores);

        if (missionScores.size() != 3) {

            throw new IllegalArgumentException(
                    "Exactly three mission scores are required."
            );
        }

        long uniqueMissions = missionScores.stream()
                .map(EduVaultMissionScore::missionNumber)
                .distinct()
                .count();

        if (uniqueMissions != 3) {

            throw new IllegalArgumentException(
                    "Duplicate mission score."
            );
        }

        BigDecimal maximum = missionScores.stream()
                .map(EduVaultMissionScore::maxScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (maximum.compareTo(
                new BigDecimal("100.00")
        ) != 0) {

            throw new IllegalArgumentException(
                    "Invalid maximum lab score."
            );
        }
    }

    public BigDecimal totalScore() {

        return missionScores.stream()
                .map(EduVaultMissionScore::totalScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal maxScore() {

        return missionScores.stream()
                .map(EduVaultMissionScore::maxScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public int progressPercentage() {

        return totalScore()
                .multiply(BigDecimal.valueOf(100))
                .divide(maxScore(), 0, RoundingMode.DOWN)
                .intValueExact();
    }

    public boolean fullScore() {

        return missionScores.stream()
                .allMatch(EduVaultMissionScore::fullScore);
    }

    public EduVaultMissionScore requireMissionScore(
            int missionNumber
    ) {

        return missionScores.stream()
                .filter(score ->
                        score.missionNumber() == missionNumber
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown mission score."
                        )
                );
    }
}
