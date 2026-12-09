package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultFinalHintData;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

@Service
@Transactional
public class OSIVaultFinalHintService {

    private final OSIVaultAttemptService attemptService;

    private final OSIVaultAttemptStateService stateService;

    private final OSIVaultSessionMapper sessionMapper;

    private final PracticeLabAttemptRepository attemptRepository;

    public OSIVaultFinalHintService(
            OSIVaultAttemptService attemptService,
            OSIVaultAttemptStateService stateService,
            OSIVaultSessionMapper sessionMapper,
            PracticeLabAttemptRepository attemptRepository
    ) {

        this.attemptService =
                Objects.requireNonNull(attemptService);

        this.stateService =
                Objects.requireNonNull(stateService);

        this.sessionMapper =
                Objects.requireNonNull(sessionMapper);

        this.attemptRepository =
                Objects.requireNonNull(attemptRepository);
    }

    // ==================================================
    // REVEAL FINAL PHASE HINT
    // ==================================================

    public FinalHintResponse revealFinalHint(
            Long userId,
            Long attemptId,
            Long revision,
            OSIVaultFinalPhase phase,
            int requestedLevel
    ) {

        validateRequest(
                phase,
                requestedLevel
        );

        // Validate ownership, active attempt and revision.
        // Acquire the attempt lock before updating state.

        PracticeLabAttempt attempt =
                attemptService.requireActiveAttemptForUpdate(
                        userId,
                        attemptId,
                        revision
                );

        OSIVaultAttemptState state =
                stateService.readState(attempt);

        OSIVaultSession session =
                state.session();

        requireFinalVaultUnlocked(session);

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        OSIVaultFinalPhaseProgress currentProgress =
                finalProgress.requirePhase(phase);

        boolean alreadyRevealed =
                requestedLevel
                        <= currentProgress.hintsUsed();

        validateHintAccess(
                session,
                phase,
                currentProgress,
                requestedLevel,
                alreadyRevealed
        );

        OSIVaultFinalHintData.HintDefinition definition =
                OSIVaultFinalHintData.require(
                        phase,
                        requestedLevel
                );

        OSIVaultSession updatedSession =
                session;

        // Previously revealed hints are read-only.

        if (!alreadyRevealed) {

            OSIVaultFinalProgress updatedFinalProgress =
                    finalProgress.revealNextHint(
                            phase
                    );

            updatedSession =
                    session.withFinalProgress(
                            updatedFinalProgress
                    );

            validateStateTransition(
                    session,
                    updatedSession,
                    phase,
                    requestedLevel
            );

            stateService.updateSession(
                    attempt,
                    session.revision(),
                    updatedSession
            );

            attemptRepository.saveAndFlush(
                    attempt
            );
        }

        OSIVaultFinalPhaseProgress updatedProgress =
                updatedSession.finalProgress()
                        .requirePhase(phase);

        return new FinalHintResponse(

                phase.name(),

                requestedLevel,

                definition.title(),

                definition.content(),

                alreadyRevealed,

                updatedProgress.hintsUsed(),

                updatedProgress.hintPenalty(),

                updatedProgress.availableScore(),

                sessionMapper.toResponse(
                        attempt,
                        updatedSession
                )
        );
    }

    // ==================================================
    // VALIDATE REQUEST
    // ==================================================

    private void validateRequest(
            OSIVaultFinalPhase phase,
            int requestedLevel
    ) {

        if (phase == null) {

            throw new BusinessException(
                    "Final phase is required."
            );
        }

        if (requestedLevel < 1
                || requestedLevel >
                OSIVaultFinalHintData.MAX_HINTS) {

            throw new BusinessException(
                    "Invalid final hint level."
            );
        }
    }

    // ==================================================
    // VALIDATE FINAL VAULT ACCESS
    // ==================================================

    private void requireFinalVaultUnlocked(
            OSIVaultSession session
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
    }

    // ==================================================
    // VALIDATE HINT ACCESS
    // ==================================================

    private void validateHintAccess(
            OSIVaultSession session,
            OSIVaultFinalPhase phase,
            OSIVaultFinalPhaseProgress progress,
            int requestedLevel,
            boolean alreadyRevealed
    ) {

        // Completed phases may expose only hints
        // that were previously revealed.

        if (progress.completed()) {

            if (!alreadyRevealed) {

                throw new BusinessException(
                        "Final phase is already completed."
                );
            }

            return;
        }

        if (!session.isFinalPhaseAccessible(phase)) {

            throw new BusinessException(
                    "Final phase is locked."
            );
        }

        // Reopening an existing hint is permitted.

        if (alreadyRevealed) {

            return;
        }

        if (progress.hintsUsed()
                >= OSIVaultFinalHintData.MAX_HINTS) {

            throw new BusinessException(
                    "All final hints have been revealed."
            );
        }

        if (requestedLevel
                != progress.hintsUsed() + 1) {

            throw new BusinessException(
                    "Final hints must be revealed sequentially."
            );
        }
    }

    // ==================================================
    // VALIDATE HINT STATE TRANSITION
    // ==================================================

    private void validateStateTransition(
            OSIVaultSession previous,
            OSIVaultSession updated,
            OSIVaultFinalPhase phase,
            int requestedLevel
    ) {

        OSIVaultFinalPhaseProgress previousProgress =
                previous.finalProgress()
                        .requirePhase(phase);

        OSIVaultFinalPhaseProgress updatedProgress =
                updated.finalProgress()
                        .requirePhase(phase);

        require(
                updated.revision()
                        == Math.incrementExact(
                        previous.revision()
                ),
                "Invalid final hint revision."
        );

        require(
                updatedProgress.hintsUsed()
                        == previousProgress.hintsUsed() + 1,
                "Invalid final hint count."
        );

        require(
                updatedProgress.hintsUsed()
                        == requestedLevel,
                "Final hint level mismatch."
        );

        require(
                updatedProgress.attempts()
                        == previousProgress.attempts(),
                "Revealing a hint cannot modify attempts."
        );

        require(
                updatedProgress.completed()
                        == previousProgress.completed(),
                "Revealing a hint cannot complete a phase."
        );

        require(
                updatedProgress.awardedScore()
                        .compareTo(
                                previousProgress.awardedScore()
                        ) == 0,
                "Revealing a hint cannot modify awarded score."
        );

        require(
                updatedProgress.hintPenalty()
                        .compareTo(
                                previousProgress.hintPenalty()
                        ) > 0,
                "Final hint penalty must increase."
        );

        require(
                updatedProgress.availableScore()
                        .compareTo(
                                previousProgress.availableScore()
                        ) < 0,
                "Available final score must decrease."
        );

        require(
                updated.totalScore()
                        .compareTo(
                                previous.totalScore()
                        ) == 0,
                "Revealing a hint cannot modify earned score."
        );

        require(
                updated.missions()
                        .equals(previous.missions()),
                "Final hint cannot modify mission progress."
        );

        require(
                updated.artifacts()
                        .equals(previous.artifacts()),
                "Final hint cannot modify mission artifacts."
        );

        require(
                updated.layerKeys()
                        .equals(previous.layerKeys()),
                "Final hint cannot modify recovered layer keys."
        );

        require(
                updated.finalProgress()
                        .finalArtifacts()
                        .equals(
                                previous.finalProgress()
                                        .finalArtifacts()
                        ),
                "Final hint cannot modify final artifacts."
        );

        require(
                Objects.equals(
                        updated.finalProgress().finalFlag(),
                        previous.finalProgress().finalFlag()
                ),
                "Final hint cannot modify final flag."
        );

        require(
                updated.finalProgress().flagVerified()
                        == previous.finalProgress().flagVerified(),
                "Final hint cannot verify the final flag."
        );

        // Other final phases must remain unchanged.

        for (OSIVaultFinalPhase otherPhase :
                OSIVaultFinalPhase.values()) {

            if (otherPhase == phase) {

                continue;
            }

            require(
                    updated.finalProgress()
                            .requirePhase(otherPhase)
                            .equals(
                                    previous.finalProgress()
                                            .requirePhase(otherPhase)
                            ),
                    "Unrelated final phase was modified."
            );
        }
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
    // PUBLIC HINT RESPONSE
    // ==================================================

    public record FinalHintResponse(

            String phaseId,

            int level,

            String title,

            String content,

            boolean alreadyRevealed,

            int hintsUsed,

            BigDecimal totalPenalty,

            BigDecimal availableScore,

            OSIVaultSessionResponse session

    ) {
    }
}
