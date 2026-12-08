package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OSIVaultMissionSubmissionService {

    private final OSIVaultAttemptService attemptService;

    private final OSIVaultAttemptStateService stateService;

    private final OSIVaultMissionValidationService validationService;

    private final OSIVaultMissionProgressEngine progressEngine;

    private final PracticeLabAttemptRepository attemptRepository;

    public OSIVaultMissionSubmissionService(
            OSIVaultAttemptService attemptService,
            OSIVaultAttemptStateService stateService,
            OSIVaultMissionValidationService validationService,
            OSIVaultMissionProgressEngine progressEngine,
            PracticeLabAttemptRepository attemptRepository
    ) {

        this.attemptService = attemptService;
        this.stateService = stateService;
        this.validationService = validationService;
        this.progressEngine = progressEngine;
        this.attemptRepository = attemptRepository;
    }

    // ==================================================
    // SUBMIT MISSION ANSWER
    // ==================================================

    public OSIVaultMissionSubmissionResult submit(
            Long userId,
            Long attemptId,
            Long revision,
            String missionId,
            OSIVaultMissionAnswer answer
    ) {

        if (missionId == null || missionId.isBlank()) {

            throw new BusinessException(
                    "Mission identifier is required."
            );
        }

        if (answer == null) {

            throw new BusinessException(
                    "Mission answer is required."
            );
        }

        PracticeLabAttempt attempt =
                attemptService.requireActiveAttemptForUpdate(
                        userId,
                        attemptId,
                        revision
                );

        OSIVaultAttemptState state =
                stateService.readState(attempt);

        OSIVaultSession session = state.session();

        OSIVaultMissionProgress progress =
                requireMission(session, missionId);

        if (progress.status()
                == OSIVaultMissionStatus.LOCKED) {

            throw new BusinessException(
                    "This mission is locked."
            );
        }

        if (progress.completed()) {

            throw new BusinessException(
                    "This mission is already completed."
            );
        }

        if (session.completed()) {

            throw new BusinessException(
                    "OSIVault session is already completed."
            );
        }

        OSIVaultValidationResult validation =
                validationService.validate(
                        state.dataset(),
                        session,
                        missionId,
                        answer
                );

        OSIVaultSession updatedSession =
                progressEngine.applyValidationResult(
                        state.dataset(),
                        session,
                        missionId,
                        validation
                );

        stateService.updateSession(
                attempt,
                session.revision(),
                updatedSession
        );

        attemptRepository.saveAndFlush(attempt);

        return buildResult(
                attempt,
                missionId,
                validation,
                updatedSession
        );
    }

    // ==================================================
    // BUILD RESULT
    // ==================================================

    private OSIVaultMissionSubmissionResult buildResult(
            PracticeLabAttempt attempt,
            String missionId,
            OSIVaultValidationResult validation,
            OSIVaultSession session
    ) {

        String nextMissionId = missionId;

        if (validation.correct()) {

            OSIVaultMission next =
                    OSIVaultMissionData.next(missionId);

            nextMissionId =
                    next == null ? null : next.id();
        }

        return new OSIVaultMissionSubmissionResult(
                attempt.getId(),
                missionId,
                validation.correct(),
                validation.message(),
                session.revision(),
                session.totalScore(),
                session.completedMissions(),
                session.layerKeys().size(),
                nextMissionId,
                session.finalChallengeUnlocked()
        );
    }

    private OSIVaultMissionProgress requireMission(
            OSIVaultSession session,
            String missionId
    ) {

        try {

            return session.requireMission(missionId);

        } catch (IllegalArgumentException exception) {

            throw new BusinessException(
                    "Unknown OSIVault mission."
            );
        }
    }
}
