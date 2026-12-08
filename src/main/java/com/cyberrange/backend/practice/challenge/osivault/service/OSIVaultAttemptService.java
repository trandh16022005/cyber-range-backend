package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultAttemptState;

import com.cyberrange.backend.practice.entity.PracticeLab;
import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.entity.PracticeLabProgress;

import com.cyberrange.backend.practice.repository.PracticeLabRepository;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;
import com.cyberrange.backend.practice.repository.PracticeLabProgressRepository;

import com.cyberrange.backend.user.entity.User;
import com.cyberrange.backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@Transactional
public class OSIVaultAttemptService {

    private final PracticeLabRepository labRepository;

    private final PracticeLabAttemptRepository attemptRepository;

    private final PracticeLabProgressRepository progressRepository;

    private final UserRepository userRepository;

    private final OSIVaultAttemptStateService stateService;

    public OSIVaultAttemptService(
            PracticeLabRepository labRepository,
            PracticeLabAttemptRepository attemptRepository,
            PracticeLabProgressRepository progressRepository,
            UserRepository userRepository,
            OSIVaultAttemptStateService stateService
    ) {

        this.labRepository = labRepository;
        this.attemptRepository = attemptRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
        this.stateService = stateService;
    }

    // ==================================================
    // CURRENT ATTEMPT
    // ==================================================

    @Transactional(readOnly = true)
    public Optional<PracticeLabAttempt> getCurrentAttempt(
            Long userId
    ) {

        requireStudent(userId, false);

        PracticeLab lab = requireLab();

        return findLatestAttempt(
                userId,
                lab.getId()
        );
    }

    // ==================================================
    // START
    // ==================================================

    public PracticeLabAttempt start(Long userId) {

        User user = requireStudent(userId, true);

        PracticeLab lab = requireLab();

        Optional<PracticeLabAttempt> latest =
                findLatestAttempt(
                        userId,
                        lab.getId()
                );

        if (latest.isPresent()) {

            PracticeLabAttempt attempt = latest.get();

            stateService.readState(attempt);

            return attempt;
        }

        return createAttempt(user, lab);
    }

    // ==================================================
    // RESET
    // ==================================================

    public PracticeLabAttempt reset(
            Long userId,
            Long attemptId,
            Long revision
    ) {

        User user = requireStudent(userId, true);

        PracticeLab lab = requireLab();

        PracticeLabAttempt currentAttempt =
                requireCurrentAttemptForUpdate(
                        userId,
                        lab.getId(),
                        attemptId,
                        revision,
                        false
                );

        if (currentAttempt.isActive()) {

            currentAttempt.abandon();

            attemptRepository.saveAndFlush(
                    currentAttempt
            );
        }

        return createAttempt(user, lab);
    }

    // ==================================================
    // CREATE ATTEMPT
    // ==================================================

    private PracticeLabAttempt createAttempt(
            User user,
            PracticeLab lab
    ) {

        if (attemptRepository
                .findActiveAttemptForUpdate(
                        user.getId(),
                        lab.getId()
                )
                .isPresent()) {

            throw new BusinessException(
                    "An active OSIVault attempt already exists."
            );
        }

        OSIVaultAttemptState state =
                stateService.createInitialState();

        PracticeLabAttempt attempt =
                new PracticeLabAttempt(
                        lab,
                        user,
                        lab.getMaxScore(),
                        stateService.encodeState(state)
                );

        attempt = attemptRepository.saveAndFlush(
                attempt
        );

        PracticeLabProgress progress =
                progressRepository
                        .findProgressForUpdate(
                                user.getId(),
                                lab.getId()
                        )
                        .orElseGet(() ->
                                new PracticeLabProgress(
                                        lab,
                                        user
                                )
                        );

        progress.registerAttempt(
                attempt.getStartedAt()
        );

        progressRepository.save(progress);

        return attempt;
    }

    // ==================================================
    // OWNERSHIP AND REVISION
    // ==================================================

    @Transactional(
            propagation =
                    org.springframework.transaction.annotation
                            .Propagation.MANDATORY
    )
    public PracticeLabAttempt requireActiveAttemptForUpdate(
            Long userId,
            Long attemptId,
            Long revision
    ) {

        requireStudent(userId, true);

        PracticeLab lab = requireLab();

        return requireCurrentAttemptForUpdate(
                userId,
                lab.getId(),
                attemptId,
                revision,
                true
        );
    }

    private PracticeLabAttempt requireCurrentAttemptForUpdate(
            Long userId,
            Long labId,
            Long attemptId,
            Long revision,
            boolean activeRequired
    ) {

        if (attemptId == null || attemptId <= 0) {

            throw new BusinessException(
                    "Invalid OSIVault attempt identifier."
            );
        }

        PracticeLabAttempt latest =
                findLatestAttempt(userId, labId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "OSIVault attempt not found."
                                )
                        );

        if (!Objects.equals(
                latest.getId(),
                attemptId
        )) {

            throw new BusinessException(
                    "Attempt is no longer current. "
                            + "Refresh your session."
            );
        }

        PracticeLabAttempt attempt =
                attemptRepository
                        .findOwnedAttemptForUpdate(
                                attemptId,
                                userId,
                                labId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "OSIVault attempt not found."
                                )
                        );

        if (activeRequired && !attempt.isActive()) {

            throw new BusinessException(
                    "This OSIVault attempt has already ended."
            );
        }

        OSIVaultAttemptState state =
                stateService.readState(attempt);

        if (revision == null
                || revision < 0
                || state.session().revision() != revision) {

            throw new BusinessException(
                    "Session has changed. "
                            + "Refresh and try again."
            );
        }

        return attempt;
    }

    private Optional<PracticeLabAttempt> findLatestAttempt(
            Long userId,
            Long labId
    ) {

        return attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        labId
                );
    }

    // ==================================================
    // LAB VALIDATION
    // ==================================================

    private PracticeLab requireLab() {

        PracticeLab lab =
                labRepository
                        .findBySlugAndStatusAndCategory_Status(
                                OSIVaultData.LAB_SLUG,
                                "PUBLISHED",
                                "ACTIVE"
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "OSIVault practice lab not found."
                                )
                        );

        Object workspaceType =
                lab.getConfiguration()
                        .get("workspaceType");

        Object version =
                lab.getConfiguration()
                        .get("version");

        if (!OSIVaultData.WORKSPACE_TYPE.equals(
                workspaceType
        )) {

            throw new BusinessException(
                    "Invalid OSIVault workspace type."
            );
        }

        if (!(version instanceof Number number)
                || number.doubleValue()
                != OSIVaultData.WORKSPACE_VERSION) {

            throw new BusinessException(
                    "Unsupported OSIVault workspace version."
            );
        }

        if (!"SIMULATION".equals(lab.getLabType())
                || lab.getMaxScore().compareTo(
                OSIVaultData.MAX_SCORE
        ) != 0) {

            throw new BusinessException(
                    "Invalid OSIVault lab configuration."
            );
        }

        return lab;
    }

    // ==================================================
    // STUDENT VALIDATION
    // ==================================================

    private User requireStudent(
            Long userId,
            boolean lockRequired
    ) {

        if (userId == null || userId <= 0) {

            throw new BusinessException(
                    "Invalid student identifier."
            );
        }

        User user = (
                lockRequired
                        ? userRepository.findByIdForUpdate(userId)
                        : userRepository.findById(userId)
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Student not found."
                )
        );

        if (!"ACTIVE".equals(user.getStatus())) {

            throw new BusinessException(
                    "User account is not active."
            );
        }

        if (!"STUDENT".equals(
                user.getRole().getName()
        )) {

            throw new BusinessException(
                    "OSIVault is available to students only."
            );
        }

        return user;
    }
}
