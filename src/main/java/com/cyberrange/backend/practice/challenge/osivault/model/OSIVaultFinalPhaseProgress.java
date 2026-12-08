package com.cyberrange.backend.practice.challenge.osivault.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record OSIVaultFinalPhaseProgress(
        OSIVaultFinalPhase phase,
        int attempts,
        int hintsUsed,
        boolean completed,
        BigDecimal awardedScore
) {

    public static final int MAX_HINTS = 3;

    public OSIVaultFinalPhaseProgress {

        Objects.requireNonNull(phase);
        Objects.requireNonNull(awardedScore);

        awardedScore = awardedScore.setScale(
                2,
                RoundingMode.UNNECESSARY
        );

        if (attempts < 0) {
            throw new IllegalArgumentException(
                    "Attempts cannot be negative."
            );
        }

        if (hintsUsed < 0 || hintsUsed > MAX_HINTS) {
            throw new IllegalArgumentException(
                    "Invalid number of hints."
            );
        }

        if (awardedScore.signum() < 0
                || awardedScore.compareTo(
                BigDecimal.valueOf(phase.getMaxScore())
        ) > 0) {

            throw new IllegalArgumentException(
                    "Invalid awarded score."
            );
        }

        if (!completed && awardedScore.signum() != 0) {
            throw new IllegalArgumentException(
                    "Incomplete phase cannot have awarded score."
            );
        }

        if (completed && attempts == 0) {
            throw new IllegalArgumentException(
                    "Completed phase must have an attempt."
            );
        }

        if (completed
                && awardedScore.compareTo(
                calculateScore(phase, hintsUsed)
        ) != 0) {

            throw new IllegalArgumentException(
                    "Awarded score does not match hint penalty."
            );
        }
    }

    public static OSIVaultFinalPhaseProgress initial(
            OSIVaultFinalPhase phase
    ) {

        return new OSIVaultFinalPhaseProgress(
                phase,
                0,
                0,
                false,
                new BigDecimal("0.00")
        );
    }

    public OSIVaultFinalPhaseProgress recordAttempt() {

        requireIncomplete();

        return new OSIVaultFinalPhaseProgress(
                phase,
                Math.incrementExact(attempts),
                hintsUsed,
                false,
                awardedScore
        );
    }

    public OSIVaultFinalPhaseProgress revealNextHint() {

        requireIncomplete();

        if (hintsUsed >= MAX_HINTS) {
            throw new IllegalStateException(
                    "All available hints have been revealed."
            );
        }

        return new OSIVaultFinalPhaseProgress(
                phase,
                attempts,
                hintsUsed + 1,
                false,
                awardedScore
        );
    }

    public OSIVaultFinalPhaseProgress complete() {

        requireIncomplete();

        if (attempts == 0) {
            throw new IllegalStateException(
                    "No submission has been recorded."
            );
        }

        return new OSIVaultFinalPhaseProgress(
                phase,
                attempts,
                hintsUsed,
                true,
                calculateScore(phase, hintsUsed)
        );
    }

    public BigDecimal hintPenalty() {

        return BigDecimal.valueOf(phase.getMaxScore())
                .subtract(calculateScore(phase, hintsUsed))
                .setScale(2, RoundingMode.UNNECESSARY);
    }

    public BigDecimal availableScore() {

        return calculateScore(phase, hintsUsed);
    }

    private static BigDecimal calculateScore(
            OSIVaultFinalPhase phase,
            int hintsUsed
    ) {

        int penaltyPercent = switch (hintsUsed) {
            case 0 -> 0;
            case 1 -> 10;
            case 2 -> 30;
            case 3 -> 60;
            default -> throw new IllegalArgumentException(
                    "Invalid hint level."
            );
        };

        return BigDecimal.valueOf(phase.getMaxScore())
                .multiply(
                        BigDecimal.valueOf(100 - penaltyPercent)
                )
                .movePointLeft(2)
                .setScale(2, RoundingMode.UNNECESSARY);
    }

    private void requireIncomplete() {

        if (completed) {
            throw new IllegalStateException(
                    "Final phase is already completed."
            );
        }
    }
}
