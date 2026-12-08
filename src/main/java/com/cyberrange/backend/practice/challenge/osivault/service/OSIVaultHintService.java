package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class OSIVaultHintService {

    private final OSIVaultAttemptService attemptService;

    private final OSIVaultAttemptStateService stateService;

    private final OSIVaultMissionProgressEngine progressEngine;

    private final OSIVaultSessionMapper sessionMapper;

    private final OSIVaultScoringEngine scoringEngine;

    private final PracticeLabAttemptRepository attemptRepository;

    public OSIVaultHintService(
            OSIVaultAttemptService attemptService,
            OSIVaultAttemptStateService stateService,
            OSIVaultMissionProgressEngine progressEngine,
            OSIVaultSessionMapper sessionMapper,
            OSIVaultScoringEngine scoringEngine,
            PracticeLabAttemptRepository attemptRepository
    ) {

        this.attemptService = attemptService;
        this.stateService = stateService;
        this.progressEngine = progressEngine;
        this.sessionMapper = sessionMapper;
        this.scoringEngine = scoringEngine;
        this.attemptRepository = attemptRepository;
    }

    public HintResponse revealMissionHint(
            Long userId,
            Long attemptId,
            Long revision,
            String missionId,
            int requestedLevel
    ) {

        if (missionId == null || missionId.isBlank()) {

            throw new BusinessException(
                    "Mission identifier is required."
            );
        }

        if (requestedLevel < 1 || requestedLevel > 3) {

            throw new BusinessException(
                    "Invalid hint level."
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

        OSIVaultSession session =
                state.session();

        OSIVaultMission mission;

        try {

            mission =
                    OSIVaultMissionData.require(
                            missionId
                    );

        } catch (IllegalArgumentException exception) {

            throw new BusinessException(
                    "Unknown OSIVault mission."
            );
        }

        OSIVaultMissionProgress currentProgress =
                session.requireMission(missionId);

        if (currentProgress.status()
                == OSIVaultMissionStatus.LOCKED) {

            throw new BusinessException(
                    "This mission is locked."
            );
        }

        boolean alreadyRevealed =
                requestedLevel
                        <= currentProgress.hintsUsed();

        if (!alreadyRevealed
                && currentProgress.completed()) {

            throw new BusinessException(
                    "This mission is already completed."
            );
        }

        if (!alreadyRevealed
                && requestedLevel
                != currentProgress.hintsUsed() + 1) {

            throw new BusinessException(
                    "Hints must be revealed sequentially."
            );
        }

        OSIVaultSession updatedSession =
                progressEngine.revealMissionHint(
                        session,
                        missionId,
                        requestedLevel
                );

        if (!updatedSession.equals(session)) {

            stateService.updateSession(
                    attempt,
                    session.revision(),
                    updatedSession
            );

            attemptRepository.saveAndFlush(
                    attempt
            );
        }

        OSIVaultMissionProgress updatedProgress =
                updatedSession.requireMission(
                        missionId
                );

        OSIVaultHintLevel level =
                OSIVaultHintLevel.fromLevel(
                        requestedLevel
                );

        BigDecimal availableScore =
                scoringEngine.calculateAwardedScore(
                        mission.maxScore(),
                        updatedProgress.hintsUsed()
                );

        return new HintResponse(

                missionId,

                requestedLevel,

                level.getDisplayName(),

                buildHintText(
                        mission,
                        level
                ),

                alreadyRevealed,

                updatedProgress.hintsUsed(),

                BigDecimal.valueOf(
                        updatedProgress.hintPenalty()
                ).setScale(2),

                availableScore,

                sessionMapper.toResponse(
                        attempt,
                        updatedSession
                )
        );
    }

    private String buildHintText(
            OSIVaultMission mission,
            OSIVaultHintLevel level
    ) {

        return switch (level) {

            case CONCEPT ->

                    "Review the purpose of the "
                            + mission.layer().getDisplayName()
                            + " and the objective of "
                            + mission.title() + ".";

            case DIRECTION ->

                    switch (mission.type()) {

                        case INVESTIGATION ->

                                "Compare the supplied records "
                                        + "with the reference "
                                        + "information in the "
                                        + "workspace.";

                        case ANALYSIS ->

                                "Identify relevant relationships "
                                        + "between the supplied "
                                        + "records and their "
                                        + "metadata.";

                        case RECONSTRUCTION ->

                                "Review the verified artifact "
                                        + "from the previous mission "
                                        + "and the required output "
                                        + "format.";
                    };

            case GUIDED ->

                    "Read the mission instructions carefully. "
                            + "Separate relevant records from "
                            + "unrelated records, verify the "
                            + "required format, and check your "
                            + "answer before submitting.";
        };
    }

    public record HintResponse(

            String missionId,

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
