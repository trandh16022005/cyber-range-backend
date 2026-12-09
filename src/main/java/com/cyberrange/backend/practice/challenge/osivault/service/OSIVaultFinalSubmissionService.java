package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalSubmissionResult;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

@Service
@Transactional
public class OSIVaultFinalSubmissionService {

    private final OSIVaultAttemptService attemptService;

    private final OSIVaultAttemptStateService stateService;

    private final OSIVaultFinalValidationService validationService;

    private final OSIVaultFinalProgressEngine progressEngine;

    private final PracticeLabAttemptRepository attemptRepository;

    public OSIVaultFinalSubmissionService(
            OSIVaultAttemptService attemptService,
            OSIVaultAttemptStateService stateService,
            OSIVaultFinalValidationService validationService,
            OSIVaultFinalProgressEngine progressEngine,
            PracticeLabAttemptRepository attemptRepository
    ) {

        this.attemptService =
                Objects.requireNonNull(attemptService);

        this.stateService =
                Objects.requireNonNull(stateService);

        this.validationService =
                Objects.requireNonNull(validationService);

        this.progressEngine =
                Objects.requireNonNull(progressEngine);

        this.attemptRepository =
                Objects.requireNonNull(attemptRepository);
    }

    // ==================================================
    // SUBMIT FINAL PHASE ANSWER
    // ==================================================

    public OSIVaultFinalSubmissionResult submit(
            Long userId,
            Long attemptId,
            Long revision,
            OSIVaultFinalPhase phase,
            OSIVaultMissionAnswer answer
    ) {

        validateRequest(
                userId,
                attemptId,
                revision,
                phase,
                answer
        );

        // Validate ownership, active attempt and revision.
        // Acquire the database lock before reading state.

        PracticeLabAttempt attempt =
                attemptService.requireActiveAttemptForUpdate(
                        userId,
                        attemptId,
                        revision
                );

        OSIVaultAttemptState state =
                stateService.readState(attempt);

        OSIVaultDataset dataset =
                state.dataset();

        OSIVaultSession session =
                state.session();

        // Reject invalid phase access before validation.

        requireActivePhase(
                session,
                phase
        );

        // Validate the submitted answer using
        // the server-owned simulation dataset.

        OSIVaultFinalValidationResult validationResult =
                validationService.validate(
                        dataset,
                        session,
                        phase,
                        answer
                );

        validationResult.requirePhase(phase);

        // Record the submission and apply the result.
        // Correct answers create a verified final artifact.
        // Incorrect answers only update attempt counters.

        OSIVaultSession updatedSession =
                progressEngine.applyValidationResult(
                        dataset,
                        session,
                        phase,
                        validationResult
                );

        validateUpdatedSession(
                session,
                updatedSession,
                phase,
                validationResult.correct()
        );

        // Build the public response before persistence.
        // Never expose the internal verified payload.

        OSIVaultFinalSubmissionResult response =
                buildResponse(
                        attempt,
                        updatedSession,
                        phase,
                        validationResult
                );

        // Persist the updated session atomically.

        stateService.updateSession(
                attempt,
                session.revision(),
                updatedSession
        );

        attemptRepository.saveAndFlush(
                attempt
        );

        return response;
    }

    // ==================================================
    // VALIDATE REQUEST
    // ==================================================

    private void validateRequest(
            Long userId,
            Long attemptId,
            Long revision,
            OSIVaultFinalPhase phase,
            OSIVaultMissionAnswer answer
    ) {

        if (userId == null || userId <= 0) {

            throw new BusinessException(
                    "Invalid user identifier."
            );
        }

        if (attemptId == null || attemptId <= 0) {

            throw new BusinessException(
                    "Invalid attempt identifier."
            );
        }

        if (revision == null || revision < 0) {

            throw new BusinessException(
                    "Invalid session revision."
            );
        }

        if (phase == null) {

            throw new BusinessException(
                    "Final phase is required."
            );
        }

        if (answer == null) {

            throw new BusinessException(
                    "Final phase answer is required."
            );
        }
    }

    // ==================================================
    // VALIDATE FINAL PHASE ACCESS
    // ==================================================

    private void requireActivePhase(
            OSIVaultSession session,
            OSIVaultFinalPhase phase
    ) {

        if (!session.finalChallengeUnlocked()) {

            throw new BusinessException(
                    "Final Vault is locked."
            );
        }

        if (session.completed()) {

            throw new BusinessException(
                    "OSIVault session is already completed."
            );
        }

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        OSIVaultFinalPhaseProgress phaseProgress =
                finalProgress.requirePhase(phase);

        if (phaseProgress.completed()) {

            throw new BusinessException(
                    "Final phase is already completed."
            );
        }

        if (!session.isFinalPhaseAccessible(phase)) {

            throw new BusinessException(
                    "Final phase is not accessible."
            );
        }

        if (finalProgress.vaultAuthorized()) {

            throw new BusinessException(
                    "All final phases are already completed."
            );
        }

        if (finalProgress.hasArtifact(phase)) {

            throw new IllegalStateException(
                    "Unexpected final artifact state."
            );
        }
    }

    // ==================================================
    // VALIDATE UPDATED SESSION
    // ==================================================

    private void validateUpdatedSession(
            OSIVaultSession previous,
            OSIVaultSession updated,
            OSIVaultFinalPhase phase,
            boolean correct
    ) {

        Objects.requireNonNull(updated);

        OSIVaultFinalProgress previousFinal =
                previous.finalProgress();

        OSIVaultFinalProgress updatedFinal =
                updated.finalProgress();

        OSIVaultFinalPhaseProgress previousPhase =
                previousFinal.requirePhase(phase);

        OSIVaultFinalPhaseProgress updatedPhase =
                updatedFinal.requirePhase(phase);

        require(
                updated.revision()
                        == Math.incrementExact(
                        previous.revision()
                ),
                "Invalid final submission revision."
        );

        require(
                updated.finalChallengeUnlocked(),
                "Final Vault cannot become locked."
        );

        require(
                updatedPhase.attempts()
                        == Math.incrementExact(
                        previousPhase.attempts()
                ),
                "Invalid final submission attempt count."
        );

        require(
                updatedPhase.hintsUsed()
                        == previousPhase.hintsUsed(),
                "Final submission cannot modify hints."
        );

        require(
                updatedPhase.completed() == correct,
                "Final submission result mismatch."
        );

        require(
                updated.completedMissions()
                        == previous.completedMissions(),
                "Final submission cannot modify completed missions."
        );

        require(
                updated.missionScore()
                        == previous.missionScore(),
                "Final submission cannot modify mission score."
        );

        require(
                updated.layerKeys()
                        .equals(previous.layerKeys()),
                "Final submission cannot modify recovered keys."
        );

        require(
                updated.artifacts()
                        .equals(previous.artifacts()),
                "Final submission cannot modify mission artifacts."
        );

        require(
                updated.finalFlagIssued()
                        == previous.finalFlagIssued(),
                "Final phase submission cannot issue a flag."
        );

        require(
                updated.finalFlagVerified()
                        == previous.finalFlagVerified(),
                "Final phase submission cannot verify a flag."
        );

        require(
                !updated.completed(),
                "Final flag verification is still required."
        );

        if (correct) {

            validateCorrectSubmission(
                    previous,
                    updated,
                    phase
            );

        } else {

            validateIncorrectSubmission(
                    previous,
                    updated,
                    phase
            );
        }
    }

    // ==================================================
    // VALIDATE CORRECT SUBMISSION
    // ==================================================

    private void validateCorrectSubmission(
            OSIVaultSession previous,
            OSIVaultSession updated,
            OSIVaultFinalPhase phase
    ) {

        OSIVaultFinalProgress updatedFinal =
                updated.finalProgress();

        OSIVaultFinalPhaseProgress phaseProgress =
                updatedFinal.requirePhase(phase);

        require(
                updatedFinal.hasArtifact(phase),
                "Completed final phase requires an artifact."
        );

        require(
                updated.completedFinalPhases()
                        == previous.completedFinalPhases() + 1,
                "Invalid completed final phase count."
        );

        require(
                updated.finalArtifactCount()
                        == previous.finalArtifactCount() + 1,
                "Invalid final artifact count."
        );

        BigDecimal expectedScore =
                progressEngine.calculateAvailableScore(
                        phase,
                        phaseProgress.hintsUsed()
                );

        require(
                phaseProgress.awardedScore()
                        .compareTo(expectedScore) == 0,
                "Invalid final phase awarded score."
        );

        require(
                updated.totalScore().compareTo(
                        previous.totalScore()
                                .add(expectedScore)
                ) == 0,
                "Invalid total score after submission."
        );

        require(
                updated.totalScore()
                        .compareTo(
                                updated.maximumScore()
                        ) <= 0,
                "Challenge maximum score exceeded."
        );
    }

    // ==================================================
    // VALIDATE INCORRECT SUBMISSION
    // ==================================================

    private void validateIncorrectSubmission(
            OSIVaultSession previous,
            OSIVaultSession updated,
            OSIVaultFinalPhase phase
    ) {

        OSIVaultFinalProgress updatedFinal =
                updated.finalProgress();

        require(
                !updatedFinal.hasArtifact(phase),
                "Incorrect submission cannot create an artifact."
        );

        require(
                updated.completedFinalPhases()
                        == previous.completedFinalPhases(),
                "Incorrect submission cannot complete a phase."
        );

        require(
                updatedFinal.finalArtifacts()
                        .equals(
                                previous.finalProgress()
                                        .finalArtifacts()
                        ),
                "Incorrect submission cannot modify final artifacts."
        );

        require(
                updated.totalScore()
                        .compareTo(previous.totalScore()) == 0,
                "Incorrect submission cannot modify total score."
        );

        require(
                updated.isFinalPhaseAccessible(phase),
                "Current final phase must remain accessible."
        );
    }

    // ==================================================
    // BUILD PUBLIC SUBMISSION RESPONSE
    // ==================================================

    private OSIVaultFinalSubmissionResult buildResponse(
            PracticeLabAttempt attempt,
            OSIVaultSession session,
            OSIVaultFinalPhase phase,
            OSIVaultFinalValidationResult validationResult
    ) {

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        OSIVaultFinalPhaseProgress phaseProgress =
                finalProgress.requirePhase(phase);

        return new OSIVaultFinalSubmissionResult(

                attempt.getId(),

                phase,

                validationResult.correct(),

                validationResult.message(),

                session.revision(),

                phaseProgress.attempts(),

                phaseProgress.hintsUsed(),

                phaseProgress.hintPenalty(),

                phaseProgress.awardedScore(),

                BigDecimal.valueOf(
                        phase.getMaxScore()
                ),

                session.finalScore(),

                finalProgress.maximumScore(),

                session.totalScore(),

                session.maximumScore(),

                session.completedFinalPhases(),

                OSIVaultFinalPhase.values().length,

                session.currentFinalPhase(),

                finalProgress.integrityVerified(),

                finalProgress.messageReconstructed(),

                finalProgress.vaultAuthorized(),

                session.finalFlagIssued(),

                session.finalFlagVerified(),

                session.completed()
        );
    }

    // ==================================================
    // INTERNAL VALIDATION HELPER
    // ==================================================

    private void require(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new IllegalStateException(message);
        }
    }
}
