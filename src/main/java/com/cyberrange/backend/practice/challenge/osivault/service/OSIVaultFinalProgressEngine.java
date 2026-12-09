package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

@Component
public class OSIVaultFinalProgressEngine {

    private final OSIVaultFinalArtifactEngine finalArtifactEngine;

    private final OSIVaultScoringEngine scoringEngine;

    public OSIVaultFinalProgressEngine(
            OSIVaultFinalArtifactEngine finalArtifactEngine,
            OSIVaultScoringEngine scoringEngine
    ) {

        this.finalArtifactEngine =
                Objects.requireNonNull(finalArtifactEngine);

        this.scoringEngine =
                Objects.requireNonNull(scoringEngine);
    }

    // ==================================================
    // APPLY FINAL VALIDATION RESULT
    // ==================================================

    public OSIVaultSession applyValidationResult(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultFinalPhase phase,
            OSIVaultFinalValidationResult validationResult
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);
        Objects.requireNonNull(phase);
        Objects.requireNonNull(validationResult);

        validationResult.requirePhase(phase);

        requireActivePhase(
                session,
                phase
        );

        finalArtifactEngine.validateExistingChain(
                dataset,
                session
        );

        OSIVaultFinalProgress currentFinalProgress =
                session.finalProgress();

        OSIVaultFinalPhaseProgress currentPhaseProgress =
                currentFinalProgress.requirePhase(phase);

        // Record exactly one submission attempt.

        OSIVaultFinalProgress attemptedProgress =
                currentFinalProgress.recordAttempt(
                        phase
                );

        // Incorrect submission:
        // preserve artifacts, score and hint state.

        if (!validationResult.correct()) {

            OSIVaultSession updatedSession =
                    session.withFinalProgress(
                            attemptedProgress
                    );

            validateTransition(
                    session,
                    updatedSession,
                    phase,
                    false
            );

            return updatedSession;
        }

        // Correct submission:
        // calculate the expected awarded score.

        BigDecimal expectedScore =
                calculateAvailableScore(
                        phase,
                        currentPhaseProgress.hintsUsed()
                );

        // Create a verified final artifact.

        OSIVaultFinalArtifact artifact =
                finalArtifactEngine.createVerifiedArtifact(
                        dataset,
                        session,
                        phase,
                        validationResult.verifiedPayload()
                );

        // Complete the phase and attach its artifact
        // within the same immutable state transition.

        OSIVaultFinalProgress completedProgress =
                attemptedProgress.completePhase(
                        phase,
                        artifact
                );

        OSIVaultFinalPhaseProgress completedPhase =
                completedProgress.requirePhase(phase);

        require(
                completedPhase.awardedScore()
                        .compareTo(expectedScore) == 0,
                "Final phase awarded score mismatch."
        );

        // Apply exactly one session revision increment.

        OSIVaultSession updatedSession =
                session.withFinalProgress(
                        completedProgress
                );

        validateTransition(
                session,
                updatedSession,
                phase,
                true
        );

        // Revalidate the final artifact chain.

        finalArtifactEngine.validateExistingChain(
                dataset,
                updatedSession
        );

        if (phase == OSIVaultFinalPhase.VAULT_AUTHORIZATION) {

            finalArtifactEngine.validateCompletedChain(
                    dataset,
                    updatedSession
            );

            require(
                    updatedSession.finalProgress()
                            .vaultAuthorized(),
                    "Final vault authorization is incomplete."
            );
        }

        return updatedSession;
    }

    // ==================================================
    // REVEAL FINAL HINT
    // ==================================================

    public OSIVaultSession revealFinalHint(
            OSIVaultSession session,
            OSIVaultFinalPhase phase,
            int requestedLevel
    ) {

        Objects.requireNonNull(session);
        Objects.requireNonNull(phase);

        session.requireFinalChallengeUnlocked();

        if (requestedLevel < 1
                || requestedLevel >
                OSIVaultFinalPhaseProgress.MAX_HINTS) {

            throw new IllegalArgumentException(
                    "Invalid final hint level."
            );
        }

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        OSIVaultFinalPhaseProgress currentProgress =
                finalProgress.requirePhase(phase);

        // Reopening an existing hint does not
        // modify state or increment revision.

        if (requestedLevel
                <= currentProgress.hintsUsed()) {

            return session;
        }

        requireActivePhase(
                session,
                phase
        );

        if (requestedLevel
                != currentProgress.hintsUsed() + 1) {

            throw new IllegalArgumentException(
                    "Final hints must be revealed sequentially."
            );
        }

        OSIVaultFinalProgress updatedFinalProgress =
                finalProgress.revealNextHint(
                        phase
                );

        OSIVaultFinalPhaseProgress updatedProgress =
                updatedFinalProgress.requirePhase(
                        phase
                );

        BigDecimal expectedAvailableScore =
                calculateAvailableScore(
                        phase,
                        requestedLevel
                );

        BigDecimal expectedPenalty =
                calculateHintPenalty(
                        phase,
                        requestedLevel
                );

        require(
                updatedProgress.availableScore()
                        .compareTo(
                                expectedAvailableScore
                        ) == 0,
                "Final hint available score mismatch."
        );

        require(
                updatedProgress.hintPenalty()
                        .compareTo(expectedPenalty) == 0,
                "Final hint penalty mismatch."
        );

        OSIVaultSession updatedSession =
                session.withFinalProgress(
                        updatedFinalProgress
                );

        require(
                updatedSession.revision()
                        == Math.incrementExact(
                        session.revision()
                ),
                "Invalid final hint revision."
        );

        require(
                updatedSession.totalScore()
                        .compareTo(session.totalScore()) == 0,
                "Final hint cannot modify earned score."
        );

        return updatedSession;
    }

    // ==================================================
    // CALCULATE AVAILABLE FINAL SCORE
    // ==================================================

    public BigDecimal calculateAvailableScore(
            OSIVaultFinalPhase phase,
            int hintsUsed
    ) {

        Objects.requireNonNull(phase);

        validateHintCount(hintsUsed);

        return scoringEngine.calculateAwardedScore(
                phase.getMaxScore(),
                hintsUsed
        );
    }

    // ==================================================
    // CALCULATE FINAL HINT PENALTY
    // ==================================================

    public BigDecimal calculateHintPenalty(
            OSIVaultFinalPhase phase,
            int hintsUsed
    ) {

        Objects.requireNonNull(phase);

        validateHintCount(hintsUsed);

        return scoringEngine.calculatePenalty(
                phase.getMaxScore(),
                hintsUsed
        );
    }

    // ==================================================
    // VALIDATE ACTIVE FINAL PHASE
    // ==================================================

    private void requireActivePhase(
            OSIVaultSession session,
            OSIVaultFinalPhase phase
    ) {

        session.requireFinalChallengeUnlocked();

        if (session.completed()) {

            throw new IllegalStateException(
                    "OSIVault session is already completed."
            );
        }

        OSIVaultFinalPhaseProgress progress =
                session.finalProgress()
                        .requirePhase(phase);

        if (progress.completed()) {

            throw new IllegalStateException(
                    "Final phase is already completed."
            );
        }

        if (!session.isFinalPhaseAccessible(phase)) {

            throw new IllegalStateException(
                    "Final phase is not accessible."
            );
        }

        if (session.finalProgress().hasArtifact(phase)) {

            throw new IllegalStateException(
                    "Final phase artifact already exists."
            );
        }
    }

    // ==================================================
    // VALIDATE FINAL STATE TRANSITION
    // ==================================================

    private void validateTransition(
            OSIVaultSession previous,
            OSIVaultSession updated,
            OSIVaultFinalPhase phase,
            boolean correct
    ) {

        OSIVaultFinalProgress previousFinal =
                previous.finalProgress();

        OSIVaultFinalProgress updatedFinal =
                updated.finalProgress();

        OSIVaultFinalPhaseProgress previousPhase =
                previousFinal.requirePhase(phase);

        OSIVaultFinalPhaseProgress updatedPhase =
                updatedFinal.requirePhase(phase);

        // Revision must increase exactly once.

        require(
                updated.revision()
                        == Math.incrementExact(
                        previous.revision()
                ),
                "Invalid final submission revision."
        );

        // Each submission records exactly one attempt.

        require(
                updatedPhase.attempts()
                        == Math.incrementExact(
                        previousPhase.attempts()
                ),
                "Invalid final submission attempt count."
        );

        // Submission cannot reveal or remove hints.

        require(
                updatedPhase.hintsUsed()
                        == previousPhase.hintsUsed(),
                "Final submission cannot modify hint count."
        );

        require(
                updatedPhase.hintPenalty()
                        .compareTo(
                                previousPhase.hintPenalty()
                        ) == 0,
                "Final submission cannot modify hint penalty."
        );

        // Completed mission state is immutable.

        require(
                updated.missions()
                        .equals(previous.missions()),
                "Final submission cannot modify missions."
        );

        require(
                updated.artifacts()
                        .equals(previous.artifacts()),
                "Final submission cannot modify mission artifacts."
        );

        require(
                updated.layerKeys()
                        .equals(previous.layerKeys()),
                "Final submission cannot modify layer keys."
        );

        // Final flag handling belongs to a separate
        // operation in the submission workflow.

        require(
                Objects.equals(
                        previousFinal.finalFlag(),
                        updatedFinal.finalFlag()
                ),
                "Final submission cannot modify the final flag."
        );

        require(
                previousFinal.flagVerified()
                        == updatedFinal.flagVerified(),
                "Final submission cannot verify the final flag."
        );

        // Preserve all unrelated final phases.

        for (OSIVaultFinalPhase otherPhase :
                OSIVaultFinalPhase.values()) {

            if (otherPhase == phase) {

                continue;
            }

            require(
                    previousFinal.requirePhase(otherPhase)
                            .equals(
                                    updatedFinal.requirePhase(
                                            otherPhase
                                    )
                            ),
                    "Unrelated final phase was modified."
            );
        }

        // Preserve all previously verified final artifacts.

        for (var entry :
                previousFinal.finalArtifacts().entrySet()) {

            require(
                    entry.getValue().equals(
                            updatedFinal.finalArtifacts()
                                    .get(entry.getKey())
                    ),
                    "Previously verified final artifact was modified."
            );
        }

        if (correct) {

            validateCorrectTransition(
                    previous,
                    updated,
                    phase
            );

        } else {

            validateIncorrectTransition(
                    previous,
                    updated,
                    phase
            );
        }
    }

    // ==================================================
    // VALIDATE CORRECT SUBMISSION
    // ==================================================

    private void validateCorrectTransition(
            OSIVaultSession previous,
            OSIVaultSession updated,
            OSIVaultFinalPhase phase
    ) {

        OSIVaultFinalProgress previousFinal =
                previous.finalProgress();

        OSIVaultFinalProgress updatedFinal =
                updated.finalProgress();

        OSIVaultFinalPhaseProgress completedPhase =
                updatedFinal.requirePhase(phase);

        require(
                completedPhase.completed(),
                "Correct submission must complete its phase."
        );

        require(
                updatedFinal.hasArtifact(phase),
                "Completed phase requires a final artifact."
        );

        require(
                updatedFinal.completedPhases()
                        == previousFinal.completedPhases() + 1,
                "Invalid completed final phase count."
        );

        require(
                updatedFinal.finalArtifacts().size()
                        == previousFinal.finalArtifacts().size() + 1,
                "Invalid final artifact count."
        );

        BigDecimal expectedAwardedScore =
                calculateAvailableScore(
                        phase,
                        completedPhase.hintsUsed()
                );

        require(
                completedPhase.awardedScore()
                        .compareTo(expectedAwardedScore) == 0,
                "Invalid awarded final phase score."
        );

        BigDecimal expectedTotalScore =
                previous.totalScore()
                        .add(expectedAwardedScore);

        require(
                updated.totalScore()
                        .compareTo(expectedTotalScore) == 0,
                "Invalid total score after final submission."
        );

        require(
                updated.totalScore()
                        .compareTo(
                                BigDecimal.valueOf(1000)
                        ) <= 0,
                "OSIVault maximum score exceeded."
        );

        switch (phase) {

            case CROSS_LAYER_INTEGRITY -> {

                require(
                        updatedFinal.integrityVerified(),
                        "Cross-layer integrity is not verified."
                );

                require(
                        updated.isFinalPhaseAccessible(
                                OSIVaultFinalPhase
                                        .FINAL_MESSAGE_RECONSTRUCTION
                        ),
                        "Final message reconstruction is not unlocked."
                );
            }

            case FINAL_MESSAGE_RECONSTRUCTION -> {

                require(
                        updatedFinal.messageReconstructed(),
                        "Recovery manifest is not verified."
                );

                require(
                        updated.isFinalPhaseAccessible(
                                OSIVaultFinalPhase
                                        .VAULT_AUTHORIZATION
                        ),
                        "Vault authorization is not unlocked."
                );
            }

            case VAULT_AUTHORIZATION -> {

                require(
                        updatedFinal.vaultAuthorized(),
                        "Vault authorization is incomplete."
                );

                require(
                        updatedFinal.completedPhases() == 3,
                        "All final phases must be completed."
                );

                require(
                        !updated.completed(),
                        "Final flag verification is still required."
                );
            }
        }
    }

    // ==================================================
    // VALIDATE INCORRECT SUBMISSION
    // ==================================================

    private void validateIncorrectTransition(
            OSIVaultSession previous,
            OSIVaultSession updated,
            OSIVaultFinalPhase phase
    ) {

        OSIVaultFinalProgress previousFinal =
                previous.finalProgress();

        OSIVaultFinalProgress updatedFinal =
                updated.finalProgress();

        OSIVaultFinalPhaseProgress updatedPhase =
                updatedFinal.requirePhase(phase);

        require(
                !updatedPhase.completed(),
                "Incorrect submission cannot complete a phase."
        );

        require(
                !updatedFinal.hasArtifact(phase),
                "Incorrect submission cannot create an artifact."
        );

        require(
                updatedPhase.awardedScore()
                        .compareTo(BigDecimal.ZERO) == 0,
                "Incorrect submission cannot award points."
        );

        require(
                updated.totalScore()
                        .compareTo(previous.totalScore()) == 0,
                "Incorrect submission cannot modify total score."
        );

        require(
                updatedFinal.completedPhases()
                        == previousFinal.completedPhases(),
                "Incorrect submission cannot unlock another phase."
        );

        require(
                updatedFinal.finalArtifacts()
                        .equals(previousFinal.finalArtifacts()),
                "Incorrect submission cannot modify final artifacts."
        );

        require(
                updated.isFinalPhaseAccessible(phase),
                "Current final phase must remain accessible."
        );
    }

    // ==================================================
    // INTERNAL VALIDATION HELPERS
    // ==================================================

    private void validateHintCount(
            int hintsUsed
    ) {

        if (hintsUsed < 0
                || hintsUsed >
                OSIVaultFinalPhaseProgress.MAX_HINTS) {

            throw new IllegalArgumentException(
                    "Invalid final hint count."
            );
        }
    }

    private void require(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new IllegalStateException(message);
        }
    }
}
