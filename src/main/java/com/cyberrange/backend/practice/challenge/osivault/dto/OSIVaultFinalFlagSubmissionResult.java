package com.cyberrange.backend.practice.challenge.osivault.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

public record OSIVaultFinalFlagSubmissionResult(

        Long attemptId,

        boolean correct,

        String message,

        String status,

        long revision,

        BigDecimal missionScore,

        BigDecimal missionMaxScore,

        BigDecimal finalScore,

        BigDecimal finalMaxScore,

        BigDecimal totalScore,

        BigDecimal maxScore,

        BigDecimal totalHintPenalty,

        int completedMissions,

        int totalMissions,

        int recoveredLayerKeys,

        int totalLayers,

        int completedFinalPhases,

        int totalFinalPhases,

        int totalAttempts,

        int totalHintsUsed,

        boolean integrityVerified,

        boolean messageReconstructed,

        boolean vaultAuthorized,

        boolean finalFlagIssued,

        boolean finalFlagVerified,

        boolean completed,

        Instant startedAt,

        Instant completedAt

) {

    private static final int TOTAL_MISSIONS = 21;

    private static final int TOTAL_LAYERS = 7;

    private static final int TOTAL_FINAL_PHASES = 3;

    private static final int MAX_HINTS_PER_CHALLENGE = 72;

    private static final BigDecimal MISSION_MAX_SCORE =
            new BigDecimal("700.00");

    private static final BigDecimal FINAL_MAX_SCORE =
            new BigDecimal("300.00");

    private static final BigDecimal MAX_SCORE =
            new BigDecimal("1000.00");

    private static final String STATUS_IN_PROGRESS =
            "IN_PROGRESS";

    private static final String STATUS_COMPLETED =
            "COMPLETED";

    // ==================================================
    // VALIDATE RESPONSE
    // ==================================================

    public OSIVaultFinalFlagSubmissionResult {

        Objects.requireNonNull(
                attemptId,
                "Attempt ID is required."
        );

        require(
                attemptId > 0,
                "Invalid attempt ID."
        );

        require(
                message != null && !message.isBlank(),
                "Submission message is required."
        );

        require(
                revision >= 0,
                "Invalid session revision."
        );

        missionScore = normalizeScore(missionScore);

        missionMaxScore = normalizeScore(missionMaxScore);

        finalScore = normalizeScore(finalScore);

        finalMaxScore = normalizeScore(finalMaxScore);

        totalScore = normalizeScore(totalScore);

        maxScore = normalizeScore(maxScore);

        totalHintPenalty = normalizeScore(totalHintPenalty);

        validateScores(
                missionScore,
                missionMaxScore,
                finalScore,
                finalMaxScore,
                totalScore,
                maxScore,
                totalHintPenalty
        );

        validateProgress(
                completedMissions,
                totalMissions,
                recoveredLayerKeys,
                totalLayers,
                completedFinalPhases,
                totalFinalPhases,
                totalAttempts,
                totalHintsUsed
        );

        validateCompletion(
                correct,
                status,
                integrityVerified,
                messageReconstructed,
                vaultAuthorized,
                finalFlagIssued,
                finalFlagVerified,
                completed
        );

        validateTimestamps(
                completed,
                startedAt,
                completedAt
        );
    }

    // ==================================================
    // VALIDATE SCORES
    // ==================================================

    private static void validateScores(
            BigDecimal missionScore,
            BigDecimal missionMaxScore,
            BigDecimal finalScore,
            BigDecimal finalMaxScore,
            BigDecimal totalScore,
            BigDecimal maxScore,
            BigDecimal totalHintPenalty
    ) {

        require(
                missionMaxScore.compareTo(
                        MISSION_MAX_SCORE
                ) == 0,
                "Invalid mission maximum score."
        );

        require(
                finalMaxScore.compareTo(
                        FINAL_MAX_SCORE
                ) == 0,
                "Invalid final maximum score."
        );

        require(
                maxScore.compareTo(MAX_SCORE) == 0,
                "Invalid challenge maximum score."
        );

        require(
                missionScore.compareTo(
                        missionMaxScore
                ) <= 0,
                "Mission score exceeds maximum score."
        );

        require(
                finalScore.compareTo(
                        finalMaxScore
                ) <= 0,
                "Final score exceeds maximum score."
        );

        require(
                totalScore.compareTo(maxScore) <= 0,
                "Total score exceeds maximum score."
        );

        require(
                totalScore.compareTo(
                        missionScore.add(finalScore)
                ) == 0,
                "Total score mismatch."
        );

        require(
                maxScore.compareTo(
                        missionMaxScore.add(finalMaxScore)
                ) == 0,
                "Maximum score mismatch."
        );

        require(
                totalHintPenalty.compareTo(
                        maxScore.multiply(
                                new BigDecimal("0.60")
                        )
                ) <= 0,
                "Maximum hint penalty exceeded."
        );

        // All missions and final phases are completed
        // before the final flag can be submitted.
        // Therefore, earned score plus hint penalty
        // must equal the challenge maximum score.

        require(
                totalScore.add(totalHintPenalty)
                        .compareTo(maxScore) == 0,
                "Score and hint penalty are inconsistent."
        );
    }

    // ==================================================
    // VALIDATE CHALLENGE PROGRESS
    // ==================================================

    private static void validateProgress(
            int completedMissions,
            int totalMissions,
            int recoveredLayerKeys,
            int totalLayers,
            int completedFinalPhases,
            int totalFinalPhases,
            int totalAttempts,
            int totalHintsUsed
    ) {

        require(
                totalMissions == TOTAL_MISSIONS,
                "Invalid total mission count."
        );

        require(
                completedMissions == totalMissions,
                "All missions must be completed."
        );

        require(
                totalLayers == TOTAL_LAYERS,
                "Invalid total layer count."
        );

        require(
                recoveredLayerKeys == totalLayers,
                "All layer keys must be recovered."
        );

        require(
                totalFinalPhases == TOTAL_FINAL_PHASES,
                "Invalid total final phase count."
        );

        require(
                completedFinalPhases == totalFinalPhases,
                "All final phases must be completed."
        );

        require(
                totalAttempts >=
                        TOTAL_MISSIONS + TOTAL_FINAL_PHASES,
                "Invalid total submission attempt count."
        );

        require(
                totalHintsUsed >= 0
                        && totalHintsUsed
                        <= MAX_HINTS_PER_CHALLENGE,
                "Invalid total hint count."
        );
    }

    // ==================================================
    // VALIDATE COMPLETION STATE
    // ==================================================

    private static void validateCompletion(
            boolean correct,
            String status,
            boolean integrityVerified,
            boolean messageReconstructed,
            boolean vaultAuthorized,
            boolean finalFlagIssued,
            boolean finalFlagVerified,
            boolean completed
    ) {

        require(
                integrityVerified,
                "Cross-layer integrity is not verified."
        );

        require(
                messageReconstructed,
                "Final message is not reconstructed."
        );

        require(
                vaultAuthorized,
                "Final Vault is not authorized."
        );

        require(
                finalFlagIssued,
                "Final flag has not been issued."
        );

        require(
                correct == finalFlagVerified,
                "Final flag verification result mismatch."
        );

        require(
                completed == finalFlagVerified,
                "Challenge completion state mismatch."
        );

        if (completed) {

            require(
                    STATUS_COMPLETED.equals(status),
                    "Completed challenge requires COMPLETED status."
            );

        } else {

            require(
                    STATUS_IN_PROGRESS.equals(status),
                    "Incomplete challenge requires IN_PROGRESS status."
            );
        }
    }

    // ==================================================
    // VALIDATE TIMESTAMPS
    // ==================================================

    private static void validateTimestamps(
            boolean completed,
            Instant startedAt,
            Instant completedAt
    ) {

        Objects.requireNonNull(
                startedAt,
                "Attempt start time is required."
        );

        if (completed) {

            Objects.requireNonNull(
                    completedAt,
                    "Attempt completion time is required."
            );

            require(
                    !completedAt.isBefore(startedAt),
                    "Completion time cannot precede start time."
            );

        } else {

            require(
                    completedAt == null,
                    "Incomplete attempt cannot have completion time."
            );
        }
    }

    // ==================================================
    // NORMALIZE SCORE
    // ==================================================

    private static BigDecimal normalizeScore(
            BigDecimal value
    ) {

        Objects.requireNonNull(
                value,
                "Score value is required."
        );

        require(
                value.signum() >= 0,
                "Score cannot be negative."
        );

        return value.setScale(
                2,
                RoundingMode.UNNECESSARY
        );
    }

    // ==================================================
    // INTERNAL VALIDATION HELPER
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
