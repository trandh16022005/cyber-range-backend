package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalFlagSubmissionResult;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.entity.PracticeLabProgress;

import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;
import com.cyberrange.backend.practice.repository.PracticeLabProgressRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

@Service
@Transactional
public class OSIVaultFinalCompletionService {

    private final OSIVaultAttemptService attemptService;

    private final OSIVaultAttemptStateService stateService;

    private final OSIVaultFinalFlagEngine flagEngine;

    private final PracticeLabAttemptRepository attemptRepository;

    private final PracticeLabProgressRepository progressRepository;

    public OSIVaultFinalCompletionService(
            OSIVaultAttemptService attemptService,
            OSIVaultAttemptStateService stateService,
            OSIVaultFinalFlagEngine flagEngine,
            PracticeLabAttemptRepository attemptRepository,
            PracticeLabProgressRepository progressRepository
    ) {

        this.attemptService =
                Objects.requireNonNull(attemptService);

        this.stateService =
                Objects.requireNonNull(stateService);

        this.flagEngine =
                Objects.requireNonNull(flagEngine);

        this.attemptRepository =
                Objects.requireNonNull(attemptRepository);

        this.progressRepository =
                Objects.requireNonNull(progressRepository);
    }

    // ==================================================
    // ISSUE FINAL FLAG
    // ==================================================

    public FinalFlagIssueResponse issueFlag(
            Long userId,
            Long attemptId,
            Long revision
    ) {

        validateRequest(
                userId,
                attemptId,
                revision
        );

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

        requireVaultAuthorized(session);

        boolean alreadyIssued =
                session.finalFlagIssued();

        OSIVaultFinalProgress issuedProgress =
                flagEngine.issueFlag(
                        dataset,
                        session
                );

        OSIVaultSession updatedSession =
                session.withFinalProgress(
                        issuedProgress
                );

        validateFlagIssuance(
                session,
                updatedSession,
                alreadyIssued
        );

        String issuedFlag =
                flagEngine.requireIssuedFlag(
                        dataset,
                        updatedSession
                );

        // Reopening an issued flag must not
        // increment revision or modify persistence.

        if (!alreadyIssued) {

            stateService.updateSession(
                    attempt,
                    session.revision(),
                    updatedSession
            );

            attemptRepository.saveAndFlush(attempt);
        }

        return new FinalFlagIssueResponse(

                attempt.getId(),

                updatedSession.revision(),

                issuedFlag,

                alreadyIssued,

                updatedSession.totalScore(),

                updatedSession.maximumScore(),

                true,

                false
        );
    }

    // ==================================================
    // SUBMIT FINAL FLAG
    // ==================================================

    public OSIVaultFinalFlagSubmissionResult submitFlag(
            Long userId,
            Long attemptId,
            Long revision,
            String submittedFlag
    ) {

        validateRequest(
                userId,
                attemptId,
                revision
        );

        validateFlagSubmission(submittedFlag);

        // Lock the current owned active attempt.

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

        requireVaultAuthorized(session);

        if (!session.finalFlagIssued()) {

            throw new BusinessException(
                    "Final flag has not been issued."
            );
        }

        // Validate the server-owned issued flag.

        boolean correct =
                flagEngine.matchesSubmission(
                        dataset,
                        session,
                        submittedFlag
                );

        // Incorrect flag does not change score,
        // progress or completion status.

        if (!correct) {

            return buildResponse(
                    attempt,
                    session,
                    false,
                    "Incorrect final flag."
            );
        }

        // Verify the flag and complete the session.

        OSIVaultFinalProgress verifiedProgress =
                flagEngine.verifyFlag(
                        dataset,
                        session,
                        submittedFlag
                );

        OSIVaultSession completedSession =
                session.withFinalProgress(
                        verifiedProgress
                );

        validateCompletionTransition(
                session,
                completedSession
        );

        flagEngine.validateCompletedFlagState(
                dataset,
                completedSession
        );

        // Lock the existing practice progress record.

        PracticeLabProgress progress =
                progressRepository.findProgressForUpdate(
                                userId,
                                attempt.getLab().getId()
                        )
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "OSIVault practice progress is missing."
                                )
                        );

        // Persist the verified session while the
        // attempt is still active.

        stateService.updateSession(
                attempt,
                session.revision(),
                completedSession
        );

        // Complete the practice attempt using
        // the already persisted result data.

        attempt.complete(
                completedSession.totalScore(),
                attempt.getResultData()
        );

        attemptRepository.saveAndFlush(attempt);

        require(
                attempt.isCompleted(),
                "OSIVault attempt completion failed."
        );

        require(
                attempt.getScore().compareTo(
                        completedSession.totalScore()
                ) == 0,
                "Persisted attempt score mismatch."
        );

        // Update aggregate practice progress.
        // Existing best score is preserved by
        // PracticeLabProgress.registerCompletion().

        progress.registerCompletion(
                attempt.getScore(),
                attempt.getCompletedAt()
        );

        progressRepository.saveAndFlush(progress);

        return buildResponse(
                attempt,
                completedSession,
                true,
                "OSIVault completed successfully."
        );
    }

    // ==================================================
    // VALIDATE REQUEST
    // ==================================================

    private void validateRequest(
            Long userId,
            Long attemptId,
            Long revision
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
    }

    // ==================================================
    // VALIDATE FLAG SUBMISSION
    // ==================================================

    private void validateFlagSubmission(
            String submittedFlag
    ) {

        if (submittedFlag == null
                || submittedFlag.isBlank()) {

            throw new BusinessException(
                    "Final flag is required."
            );
        }

        if (submittedFlag.length() > 256) {

            throw new BusinessException(
                    "Invalid final flag length."
            );
        }
    }

    // ==================================================
    // REQUIRE VAULT AUTHORIZATION
    // ==================================================

    private void requireVaultAuthorized(
            OSIVaultSession session
    ) {

        if (!session.finalChallengeUnlocked()) {

            throw new BusinessException(
                    "Final Vault is locked."
            );
        }

        if (session.completed()) {

            throw new BusinessException(
                    "OSIVault is already completed."
            );
        }

        if (session.completedMissions() != 21
                || session.recoveredLayerKeys() != 7) {

            throw new BusinessException(
                    "All OSI layers must be completed."
            );
        }

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        if (!finalProgress.integrityVerified()
                || !finalProgress.messageReconstructed()
                || !finalProgress.vaultAuthorized()) {

            throw new BusinessException(
                    "Final Vault authorization is incomplete."
            );
        }

        if (session.completedFinalPhases() != 3
                || session.finalArtifactCount() != 3) {

            throw new IllegalStateException(
                    "Final artifact chain is incomplete."
            );
        }
    }

    // ==================================================
    // VALIDATE FLAG ISSUANCE
    // ==================================================

    private void validateFlagIssuance(
            OSIVaultSession previous,
            OSIVaultSession updated,
            boolean alreadyIssued
    ) {

        require(
                updated.finalFlagIssued(),
                "Final flag issuance failed."
        );

        require(
                !updated.finalFlagVerified(),
                "Flag issuance cannot verify the flag."
        );

        require(
                !updated.completed(),
                "Flag issuance cannot complete the attempt."
        );

        validatePreservedProgress(
                previous,
                updated
        );

        if (alreadyIssued) {

            require(
                    updated.equals(previous),
                    "Existing flag issuance cannot modify state."
            );

            require(
                    updated.revision() == previous.revision(),
                    "Existing flag issuance cannot modify revision."
            );

        } else {

            require(
                    updated.revision()
                            == Math.incrementExact(
                            previous.revision()
                    ),
                    "Invalid flag issuance revision."
            );
        }
    }

    // ==================================================
    // VALIDATE COMPLETION TRANSITION
    // ==================================================

    private void validateCompletionTransition(
            OSIVaultSession previous,
            OSIVaultSession updated
    ) {

        require(
                !previous.completed(),
                "Previous session is already completed."
        );

        require(
                previous.finalFlagIssued(),
                "Final flag must be issued before verification."
        );

        require(
                updated.finalFlagIssued(),
                "Final flag cannot be removed."
        );

        require(
                updated.finalFlagVerified(),
                "Final flag verification failed."
        );

        require(
                updated.completed(),
                "OSIVault completion state is invalid."
        );

        require(
                updated.revision()
                        == Math.incrementExact(
                        previous.revision()
                ),
                "Invalid completion revision."
        );

        require(
                Objects.equals(
                        previous.finalProgress().finalFlag(),
                        updated.finalProgress().finalFlag()
                ),
                "Final flag cannot be replaced."
        );

        validatePreservedProgress(
                previous,
                updated
        );

        require(
                updated.totalScore()
                        .add(updated.totalHintPenalty())
                        .compareTo(
                                updated.maximumScore()
                        ) == 0,
                "Final score and hint penalty mismatch."
        );
    }

    // ==================================================
    // VALIDATE PRESERVED PROGRESS
    // ==================================================

    private void validatePreservedProgress(
            OSIVaultSession previous,
            OSIVaultSession updated
    ) {

        require(
                updated.missions()
                        .equals(previous.missions()),
                "Mission progress cannot be modified."
        );

        require(
                updated.artifacts()
                        .equals(previous.artifacts()),
                "Mission artifacts cannot be modified."
        );

        require(
                updated.layerKeys()
                        .equals(previous.layerKeys()),
                "Recovered layer keys cannot be modified."
        );

        require(
                updated.finalProgress()
                        .phases()
                        .equals(
                                previous.finalProgress()
                                        .phases()
                        ),
                "Final phase progress cannot be modified."
        );

        require(
                updated.finalProgress()
                        .finalArtifacts()
                        .equals(
                                previous.finalProgress()
                                        .finalArtifacts()
                        ),
                "Final artifacts cannot be modified."
        );

        require(
                updated.totalScore()
                        .compareTo(previous.totalScore()) == 0,
                "Flag operation cannot modify score."
        );

        require(
                updated.totalHintPenalty()
                        .compareTo(
                                previous.totalHintPenalty()
                        ) == 0,
                "Flag operation cannot modify hint penalty."
        );

        require(
                updated.totalAttempts()
                        == previous.totalAttempts(),
                "Flag operation cannot modify mission attempts."
        );

        require(
                updated.totalHintsUsed()
                        == previous.totalHintsUsed(),
                "Flag operation cannot modify hint count."
        );
    }

    // ==================================================
    // BUILD PUBLIC COMPLETION RESPONSE
    // ==================================================

    private OSIVaultFinalFlagSubmissionResult buildResponse(
            PracticeLabAttempt attempt,
            OSIVaultSession session,
            boolean correct,
            String message
    ) {

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        return new OSIVaultFinalFlagSubmissionResult(

                attempt.getId(),

                correct,

                message,

                attempt.getStatus(),

                session.revision(),

                BigDecimal.valueOf(
                        session.missionScore()
                ),

                BigDecimal.valueOf(700),

                session.finalScore(),

                finalProgress.maximumScore(),

                session.totalScore(),

                session.maximumScore(),

                session.totalHintPenalty(),

                session.completedMissions(),

                21,

                session.recoveredLayerKeys(),

                7,

                session.completedFinalPhases(),

                3,

                session.totalAttempts(),

                session.totalHintsUsed(),

                finalProgress.integrityVerified(),

                finalProgress.messageReconstructed(),

                finalProgress.vaultAuthorized(),

                session.finalFlagIssued(),

                session.finalFlagVerified(),

                session.completed(),

                attempt.getStartedAt(),

                attempt.getCompletedAt()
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

    // ==================================================
    // PUBLIC FLAG ISSUE RESPONSE
    // ==================================================

    public record FinalFlagIssueResponse(

            Long attemptId,

            long revision,

            String flag,

            boolean alreadyIssued,

            BigDecimal totalScore,

            BigDecimal maxScore,

            boolean vaultAuthorized,

            boolean completed

    ) {
    }
}
