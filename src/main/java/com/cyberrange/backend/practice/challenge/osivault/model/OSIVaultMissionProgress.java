package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.Objects;

public record OSIVaultMissionProgress(
        String missionId,
        OSIVaultMissionStatus status,
        int attempts,
        int hintsUsed,
        int hintPenalty,
        int awardedScore
) {

    public OSIVaultMissionProgress {

        Objects.requireNonNull(missionId);
        Objects.requireNonNull(status);

        if (missionId.isBlank()
                || attempts < 0
                || hintsUsed < 0
                || hintPenalty < 0
                || awardedScore < 0) {

            throw new IllegalArgumentException(
                    "Invalid mission progress."
            );
        }

        if (status != OSIVaultMissionStatus.COMPLETED
                && awardedScore != 0) {

            throw new IllegalArgumentException(
                    "Incomplete mission cannot have awarded points."
            );
        }
    }

    public static OSIVaultMissionProgress initial(
            String missionId,
            boolean available
    ) {

        return new OSIVaultMissionProgress(
                missionId,
                available
                        ? OSIVaultMissionStatus.AVAILABLE
                        : OSIVaultMissionStatus.LOCKED,
                0,
                0,
                0,
                0
        );
    }

    public boolean completed() {
        return status == OSIVaultMissionStatus.COMPLETED;
    }

    public boolean accessible() {
        return status == OSIVaultMissionStatus.AVAILABLE
                || status == OSIVaultMissionStatus.IN_PROGRESS;
    }

    public OSIVaultMissionProgress unlock() {

        if (status != OSIVaultMissionStatus.LOCKED) {
            return this;
        }

        return new OSIVaultMissionProgress(
                missionId,
                OSIVaultMissionStatus.AVAILABLE,
                attempts,
                hintsUsed,
                hintPenalty,
                awardedScore
        );
    }

    public OSIVaultMissionProgress recordAttempt() {

        requireAccessible();

        return new OSIVaultMissionProgress(
                missionId,
                OSIVaultMissionStatus.IN_PROGRESS,
                Math.incrementExact(attempts),
                hintsUsed,
                hintPenalty,
                0
        );
    }

    public OSIVaultMissionProgress revealHint(
            int penalty,
            int maxHints,
            int maxScore
    ) {

        requireAccessible();

        if (penalty < 0 || maxHints < 1 || maxScore < 1) {
            throw new IllegalArgumentException(
                    "Invalid hint configuration."
            );
        }

        if (hintsUsed >= maxHints) {
            throw new IllegalStateException(
                    "No additional hints are available."
            );
        }

        return new OSIVaultMissionProgress(
                missionId,
                OSIVaultMissionStatus.IN_PROGRESS,
                attempts,
                Math.incrementExact(hintsUsed),
                (int) Math.min(
                        maxScore,
                        (long) hintPenalty + penalty
                ),
                0
        );
    }

    public OSIVaultMissionProgress complete(
            int maxScore
    ) {

        requireAccessible();

        if (attempts < 1 || maxScore < 1) {
            throw new IllegalStateException(
                    "Mission completion is invalid."
            );
        }

        return new OSIVaultMissionProgress(
                missionId,
                OSIVaultMissionStatus.COMPLETED,
                attempts,
                hintsUsed,
                hintPenalty,
                Math.max(0, maxScore - hintPenalty)
        );
    }

    private void requireAccessible() {

        if (!accessible()) {
            throw new IllegalStateException(
                    "Mission is not accessible."
            );
        }
    }
}
