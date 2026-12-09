package com.cyberrange.backend.practice.challenge.osivault.dto;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultFinalPhase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record OSIVaultFinalSubmissionResult(

        Long attemptId,

        OSIVaultFinalPhase phase,

        boolean correct,

        String message,

        long revision,

        int attempts,

        int hintsUsed,

        BigDecimal hintPenalty,

        BigDecimal awardedScore,

        BigDecimal phaseMaxScore,

        BigDecimal finalScore,

        BigDecimal finalMaxScore,

        BigDecimal totalScore,

        BigDecimal maxScore,

        int completedFinalPhases,

        int totalFinalPhases,

        OSIVaultFinalPhase nextPhase,

        boolean integrityVerified,

        boolean messageReconstructed,

        boolean vaultAuthorized,

        boolean finalFlagIssued,

        boolean finalFlagVerified,

        boolean completed

) {

    public OSIVaultFinalSubmissionResult {

        Objects.requireNonNull(
                attemptId,
                "Attempt ID is required."
        );

        Objects.requireNonNull(
                phase,
                "Final phase is required."
        );

        if (attemptId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid attempt ID."
            );
        }

        if (message == null
                || message.isBlank()) {

            throw new IllegalArgumentException(
                    "Submission message is required."
            );
        }

        if (revision < 0 || attempts < 1) {

            throw new IllegalArgumentException(
                    "Invalid submission progress."
            );
        }

        if (hintsUsed < 0 || hintsUsed > 3) {

            throw new IllegalArgumentException(
                    "Invalid final hint count."
            );
        }

        hintPenalty = normalizeScore(hintPenalty);
        awardedScore = normalizeScore(awardedScore);
        phaseMaxScore = normalizeScore(phaseMaxScore);

        finalScore = normalizeScore(finalScore);
        finalMaxScore = normalizeScore(finalMaxScore);

        totalScore = normalizeScore(totalScore);
        maxScore = normalizeScore(maxScore);

        require(
                phaseMaxScore.compareTo(
                        BigDecimal.valueOf(
                                phase.getMaxScore()
                        )
                ) == 0,
                "Invalid phase maximum score."
        );

        require(
                finalMaxScore.compareTo(
                        BigDecimal.valueOf(300)
                ) == 0,
                "Invalid final maximum score."
        );

        require(
                maxScore.compareTo(
                        BigDecimal.valueOf(1000)
                ) == 0,
                "Invalid challenge maximum score."
        );

        require(
                hintPenalty.compareTo(phaseMaxScore) <= 0,
                "Invalid hint penalty."
        );

        require(
                awardedScore.compareTo(
                        phaseMaxScore.subtract(hintPenalty)
                ) <= 0,
                "Invalid awarded score."
        );

        require(
                finalScore.compareTo(finalMaxScore) <= 0,
                "Final score exceeds maximum score."
        );

        require(
                totalScore.compareTo(maxScore) <= 0,
                "Total score exceeds maximum score."
        );

        require(
                finalScore.compareTo(awardedScore) >= 0,
                "Final score cannot be below awarded score."
        );

        require(
                totalScore.compareTo(finalScore) >= 0,
                "Total score cannot be below final score."
        );

        require(
                totalFinalPhases == 3,
                "Invalid final phase count."
        );

        require(
                completedFinalPhases >= 0
                        && completedFinalPhases
                        <= totalFinalPhases,
                "Invalid completed final phase count."
        );

        validateProgress(
                phase,
                correct,
                awardedScore,
                phaseMaxScore,
                hintPenalty,
                completedFinalPhases,
                nextPhase
        );

        validateCompletion(
                completedFinalPhases,
                integrityVerified,
                messageReconstructed,
                vaultAuthorized,
                finalFlagIssued,
                finalFlagVerified,
                completed
        );
    }

    // ==================================================
    // VALIDATE SUBMISSION PROGRESS
    // ==================================================

    private static void validateProgress(
            OSIVaultFinalPhase phase,
            boolean correct,
            BigDecimal awardedScore,
            BigDecimal phaseMaxScore,
            BigDecimal hintPenalty,
            int completedFinalPhases,
            OSIVaultFinalPhase nextPhase
    ) {

        int expectedCompletedPhases =
                correct
                        ? phase.getSequence()
                        : phase.getSequence() - 1;

        require(
                completedFinalPhases
                        == expectedCompletedPhases,
                "Invalid final phase progression."
        );

        if (correct) {

            BigDecimal expectedScore =
                    phaseMaxScore.subtract(
                            hintPenalty
                    );

            require(
                    awardedScore.compareTo(
                            expectedScore
                    ) == 0,
                    "Awarded score mismatch."
            );

        } else {

            require(
                    awardedScore.compareTo(
                            BigDecimal.ZERO
                    ) == 0,
                    "Incorrect submission cannot award points."
            );
        }

        OSIVaultFinalPhase expectedNextPhase =
                correct
                        ? nextAfter(phase)
                        : phase;

        require(
                nextPhase == expectedNextPhase,
                "Invalid next final phase."
        );
    }

    // ==================================================
    // VALIDATE COMPLETION STATE
    // ==================================================

    private static void validateCompletion(
            int completedFinalPhases,
            boolean integrityVerified,
            boolean messageReconstructed,
            boolean vaultAuthorized,
            boolean finalFlagIssued,
            boolean finalFlagVerified,
            boolean completed
    ) {

        require(
                integrityVerified
                        == (completedFinalPhases >= 1),
                "Invalid integrity verification state."
        );

        require(
                messageReconstructed
                        == (completedFinalPhases >= 2),
                "Invalid message reconstruction state."
        );

        require(
                vaultAuthorized
                        == (completedFinalPhases == 3),
                "Invalid vault authorization state."
        );

        require(
                !finalFlagIssued || vaultAuthorized,
                "Final flag requires completed authorization."
        );

        require(
                !finalFlagVerified || finalFlagIssued,
                "Final flag must be issued before verification."
        );

        require(
                completed
                        == (vaultAuthorized
                        && finalFlagVerified),
                "Invalid challenge completion state."
        );
    }

    // ==================================================
    // NEXT FINAL PHASE
    // ==================================================

    private static OSIVaultFinalPhase nextAfter(
            OSIVaultFinalPhase phase
    ) {

        return switch (phase) {

            case CROSS_LAYER_INTEGRITY ->
                    OSIVaultFinalPhase
                            .FINAL_MESSAGE_RECONSTRUCTION;

            case FINAL_MESSAGE_RECONSTRUCTION ->
                    OSIVaultFinalPhase
                            .VAULT_AUTHORIZATION;

            case VAULT_AUTHORIZATION ->
                    null;
        };
    }

    // ==================================================
    // SCORE NORMALIZATION
    // ==================================================

    private static BigDecimal normalizeScore(
            BigDecimal value
    ) {

        Objects.requireNonNull(
                value,
                "Score value is required."
        );

        if (value.signum() < 0) {

            throw new IllegalArgumentException(
                    "Score cannot be negative."
            );
        }

        return value.setScale(
                2,
                RoundingMode.UNNECESSARY
        );
    }

    // ==================================================
    // INTERNAL VALIDATION
    // ==================================================

    private static void require(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new IllegalArgumentException(
                    message
            );
        }
    }
}
