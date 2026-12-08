package com.cyberrange.backend.practice.challenge.osivault.model;

import java.math.BigDecimal;
import java.util.Objects;

public record OSIVaultMissionSubmissionResult(
        Long attemptId,
        String missionId,
        boolean correct,
        String message,
        long revision,
        BigDecimal totalScore,
        int completedMissions,
        int recoveredLayerKeys,
        String nextMissionId,
        boolean finalChallengeUnlocked
) {

    public OSIVaultMissionSubmissionResult {

        Objects.requireNonNull(attemptId);
        Objects.requireNonNull(missionId);
        Objects.requireNonNull(message);
        Objects.requireNonNull(totalScore);

        if (attemptId <= 0
                || revision < 0
                || completedMissions < 0
                || completedMissions > 21
                || recoveredLayerKeys < 0
                || recoveredLayerKeys > 7) {

            throw new IllegalArgumentException(
                    "Invalid submission result."
            );
        }

        if (totalScore.signum() < 0
                || totalScore.compareTo(
                BigDecimal.valueOf(1000)
        ) > 0) {

            throw new IllegalArgumentException(
                    "Invalid total score."
            );
        }
    }
}
