package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

@Component
public class OSIVaultHintEngine {

    private final OSIVaultScoringEngine scoringEngine;

    public OSIVaultHintEngine(
            OSIVaultScoringEngine scoringEngine
    ) {
        this.scoringEngine = scoringEngine;
    }

    public OSIVaultMissionProgress revealMissionHint(
            OSIVaultMission mission,
            OSIVaultMissionProgress progress,
            int requestedLevel
    ) {

        Objects.requireNonNull(mission);
        Objects.requireNonNull(progress);

        OSIVaultHintLevel hintLevel =
                OSIVaultHintLevel.fromLevel(requestedLevel);

        if (!mission.id().equals(progress.missionId())) {

            throw new IllegalArgumentException(
                    "Mission progress mismatch."
            );
        }

        if (progress.status()
                == OSIVaultMissionStatus.LOCKED) {

            throw new IllegalStateException(
                    "Mission is locked."
            );
        }

        // Previously revealed hints do not incur
        // an additional penalty.
        if (requestedLevel <= progress.hintsUsed()) {
            return progress;
        }

        if (progress.completed()) {

            throw new IllegalStateException(
                    "Mission is already completed."
            );
        }

        if (requestedLevel != progress.hintsUsed() + 1) {

            throw new IllegalStateException(
                    "Hints must be revealed sequentially."
            );
        }

        int penalty = BigDecimal
                .valueOf(mission.maxScore())
                .multiply(
                        BigDecimal.valueOf(
                                hintLevel.getPenaltyPercent()
                        )
                )
                .movePointLeft(2)
                .intValueExact();

        OSIVaultMissionProgress updated =
                progress.revealHint(
                        penalty,
                        OSIVaultHintLevel.values().length,
                        mission.maxScore()
                );

        int expectedPenalty = scoringEngine
                .calculatePenalty(
                        mission.maxScore(),
                        updated.hintsUsed()
                )
                .intValueExact();

        if (updated.hintPenalty() != expectedPenalty) {

            throw new IllegalStateException(
                    "Mission hint penalty mismatch."
            );
        }

        return updated;
    }

    public OSIVaultFinalProgress revealFinalHint(
            OSIVaultFinalProgress progress,
            OSIVaultFinalPhase phase,
            int requestedLevel
    ) {

        Objects.requireNonNull(progress);
        Objects.requireNonNull(phase);

        OSIVaultHintLevel.fromLevel(requestedLevel);

        OSIVaultFinalPhaseProgress phaseProgress =
                progress.requirePhase(phase);

        if (requestedLevel <= phaseProgress.hintsUsed()) {
            return progress;
        }

        if (!progress.isAccessible(phase)) {

            throw new IllegalStateException(
                    "Final phase is not accessible."
            );
        }

        if (requestedLevel
                != phaseProgress.hintsUsed() + 1) {

            throw new IllegalStateException(
                    "Hints must be revealed sequentially."
            );
        }

        OSIVaultFinalProgress updated =
                progress.revealNextHint(phase);

        OSIVaultFinalPhaseProgress updatedPhase =
                updated.requirePhase(phase);

        BigDecimal expectedPenalty =
                scoringEngine.calculatePenalty(
                        phase.getMaxScore(),
                        updatedPhase.hintsUsed()
                );

        if (updatedPhase.hintPenalty()
                .compareTo(expectedPenalty) != 0) {

            throw new IllegalStateException(
                    "Final phase hint penalty mismatch."
            );
        }

        return updated;
    }

    public BigDecimal availableMissionScore(
            OSIVaultMission mission,
            OSIVaultMissionProgress progress
    ) {

        return scoringEngine.calculateAwardedScore(
                mission.maxScore(),
                progress.hintsUsed()
        );
    }

    public BigDecimal availableFinalScore(
            OSIVaultFinalPhaseProgress progress
    ) {

        return scoringEngine.calculateAwardedScore(
                progress.phase().getMaxScore(),
                progress.hintsUsed()
        );
    }
}
