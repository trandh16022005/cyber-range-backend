package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class OSIVaultWorkspaceService {

    private final OSIVaultAttemptService attemptService;

    private final OSIVaultAttemptStateService stateService;

    private final OSIVaultSessionMapper sessionMapper;

    private final OSIVaultMissionContentService contentService;

    public OSIVaultWorkspaceService(
            OSIVaultAttemptService attemptService,
            OSIVaultAttemptStateService stateService,
            OSIVaultSessionMapper sessionMapper,
            OSIVaultMissionContentService contentService
    ) {

        this.attemptService = attemptService;
        this.stateService = stateService;
        this.sessionMapper = sessionMapper;
        this.contentService = contentService;
    }

    // ==================================================
    // SESSION
    // ==================================================

    @Transactional(readOnly = true)
    public OSIVaultSessionResponse getSession(
            Long userId
    ) {

        return attemptService
                .getCurrentAttempt(userId)
                .map(this::toResponse)
                .orElseGet(() ->
                        sessionMapper.toResponse(
                                null,
                                OSIVaultSession.initial()
                        )
                );
    }

    // ==================================================
    // START
    // ==================================================

    public OSIVaultSessionResponse start(
            Long userId
    ) {

        PracticeLabAttempt attempt =
                attemptService.start(userId);

        return toResponse(attempt);
    }

    // ==================================================
    // RESET
    // ==================================================

    public OSIVaultSessionResponse reset(
            Long userId,
            Long attemptId,
            Long revision
    ) {

        PracticeLabAttempt attempt =
                attemptService.reset(
                        userId,
                        attemptId,
                        revision
                );

        return toResponse(attempt);
    }

    // ==================================================
    // MISSION CONTENT
    // ==================================================

    @Transactional(readOnly = true)
    public OSIVaultMissionContent getMissionContent(
            Long userId,
            Long attemptId,
            String missionId
    ) {

        if (missionId == null || missionId.isBlank()) {

            throw new BusinessException(
                    "Mission identifier is required."
            );
        }

        PracticeLabAttempt attempt =
                attemptService
                        .getCurrentAttempt(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "OSIVault attempt not found."
                                )
                        );

        if (!Objects.equals(
                attempt.getId(),
                attemptId
        )) {

            throw new BusinessException(
                    "Attempt is no longer current."
            );
        }

        OSIVaultAttemptState state =
                stateService.readState(attempt);

        OSIVaultMissionProgress progress;

        try {

            progress =
                    state.session()
                            .requireMission(missionId);

        } catch (IllegalArgumentException exception) {

            throw new BusinessException(
                    "Unknown OSIVault mission."
            );
        }

        if (progress.status()
                == OSIVaultMissionStatus.LOCKED) {

            throw new BusinessException(
                    "This mission is locked."
            );
        }

        if (!attempt.isActive()
                && !progress.completed()) {

            throw new BusinessException(
                    "This attempt has already ended."
            );
        }

        return contentService.getContent(
                state.dataset(),
                state.session(),
                missionId
        );
    }

    private OSIVaultSessionResponse toResponse(
            PracticeLabAttempt attempt
    ) {

        OSIVaultAttemptState state =
                stateService.readState(attempt);

        return sessionMapper.toResponse(
                attempt,
                state.session()
        );
    }
}
