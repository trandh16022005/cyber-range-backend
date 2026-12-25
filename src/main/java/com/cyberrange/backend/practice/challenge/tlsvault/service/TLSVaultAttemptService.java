package com.cyberrange.backend.practice.challenge.tlsvault.service;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.practice.entity.PracticeLab;
import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.entity.PracticeLabProgress;

import com.cyberrange.backend.practice.repository.PracticeLabRepository;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;
import com.cyberrange.backend.practice.repository.PracticeLabProgressRepository;

import com.cyberrange.backend.user.entity.User;
import com.cyberrange.backend.user.repository.UserRepository;

import com.cyberrange.backend.practice.challenge.tlsvault.dataset.TLSVaultDatasetGenerator;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultSession;

@Service
@Transactional
public class TLSVaultAttemptService {

    public static final String LAB_SLUG =
            "cryptography-tlsvault";

    private final PracticeLabRepository labRepository;
    private final PracticeLabAttemptRepository attemptRepository;
    private final PracticeLabProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final TLSVaultDatasetGenerator generator;
    private final TLSVaultSessionCodec codec;

    public TLSVaultAttemptService(
            PracticeLabRepository labRepository,
            PracticeLabAttemptRepository attemptRepository,
            PracticeLabProgressRepository progressRepository,
            UserRepository userRepository,
            TLSVaultDatasetGenerator generator,
            TLSVaultSessionCodec codec
    ) {
        this.labRepository = labRepository;
        this.attemptRepository = attemptRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
        this.generator = generator;
        this.codec = codec;
    }

    @Transactional(readOnly = true)
    public Optional<PracticeLabAttempt> getCurrentAttempt(
            Long userId
    ) {
        requireStudent(userId, false);

        PracticeLab lab = requireLab();

        return findLatest(userId, lab.getId());
    }

    public PracticeLabAttempt start(Long userId) {

        User user = requireStudent(userId, true);
        PracticeLab lab = requireLab();

        return findLatest(userId, lab.getId())
                .orElseGet(() -> createAttempt(user, lab));
    }

    public PracticeLabAttempt reset(
            Long userId,
            Long attemptId,
            Long revision
    ) {
        User user = requireStudent(userId, true);
        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentForUpdate(
                        userId,
                        lab.getId(),
                        attemptId,
                        revision,
                        false
                );

        if (attempt.isActive()) {
            attempt.abandon();
            attemptRepository.saveAndFlush(attempt);
        }

        return createAttempt(user, lab);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public PracticeLabAttempt requireActiveAttemptForUpdate(
            Long userId,
            Long attemptId,
            Long revision
    ) {
        requireStudent(userId, true);

        PracticeLab lab = requireLab();

        return requireCurrentForUpdate(
                userId,
                lab.getId(),
                attemptId,
                revision,
                true
        );
    }

    private PracticeLabAttempt createAttempt(
            User user,
            PracticeLab lab
    ) {
        if (attemptRepository.findActiveAttemptForUpdate(
                user.getId(),
                lab.getId()
        ).isPresent()) {
            throw new BusinessException(
                    "An active TLSVault attempt already exists."
            );
        }

        TLSVaultSession session =
                TLSVaultSession.initial(generator.generate());

        PracticeLabAttempt attempt =
                new PracticeLabAttempt(
                        lab,
                        user,
                        lab.getMaxScore(),
                        codec.encode(session)
                );

        attempt = attemptRepository.saveAndFlush(attempt);

        PracticeLabProgress progress =
                progressRepository.findProgressForUpdate(
                        user.getId(),
                        lab.getId()
                ).orElseGet(() ->
                        new PracticeLabProgress(lab, user)
                );

        progress.registerAttempt(attempt.getStartedAt());

        progressRepository.save(progress);

        return attempt;
    }

    private PracticeLabAttempt requireCurrentForUpdate(
            Long userId,
            Long labId,
            Long attemptId,
            Long revision,
            boolean activeRequired
    ) {
        if (attemptId == null || attemptId <= 0
                || revision == null || revision < 0) {
            throw new BusinessException(
                    "Invalid TLSVault attempt or revision."
            );
        }

        PracticeLabAttempt latest =
                findLatest(userId, labId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "TLSVault attempt not found."
                                )
                        );

        if (!Objects.equals(latest.getId(), attemptId)) {
            throw new BusinessException(
                    "Attempt is no longer current. Refresh your session."
            );
        }

        PracticeLabAttempt attempt =
                attemptRepository.findOwnedAttemptForUpdate(
                        attemptId,
                        userId,
                        labId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "TLSVault attempt not found."
                        )
                );

        if (activeRequired && !attempt.isActive()) {
            throw new BusinessException(
                    "This TLSVault attempt has already ended."
            );
        }

        TLSVaultSession session =
                codec.decode(attempt.getResultData());

        if (session.state().revision() != revision) {
            throw new BusinessException(
                    "Session has changed. Refresh and try again."
            );
        }

        return attempt;
    }

    private Optional<PracticeLabAttempt> findLatest(
            Long userId,
            Long labId
    ) {
        return attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        labId
                );
    }

    private PracticeLab requireLab() {

        PracticeLab lab =
                labRepository
                        .findBySlugAndStatusAndCategory_Status(
                                LAB_SLUG,
                                "PUBLISHED",
                                "ACTIVE"
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "TLSVault practice lab not found."
                                )
                        );

        var configuration = lab.getConfiguration();

        Object version = configuration.get("version");

        if (!"TLSVAULT".equals(
                    configuration.get("workspaceType"))
                || !(version instanceof Number number)
                || number.doubleValue() != 1
                || !"SIMULATION".equals(lab.getLabType())
                || lab.getMaxScore().compareTo(
                        BigDecimal.valueOf(100)
                ) != 0) {

            throw new BusinessException(
                    "Invalid TLSVault lab configuration."
            );
        }

        return lab;
    }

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

        if (!"STUDENT".equals(user.getRole().getName())) {
            throw new BusinessException(
                    "TLSVault is available to students only."
            );
        }

        return user;
    }
}
