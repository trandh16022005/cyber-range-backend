package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultData;
import com.cyberrange.backend.practice.challenge.eduvault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLab;
import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.entity.PracticeLabProgress;

import com.cyberrange.backend.practice.repository.PracticeLabRepository;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;
import com.cyberrange.backend.practice.repository.PracticeLabProgressRepository;

import com.cyberrange.backend.user.entity.User;
import com.cyberrange.backend.user.repository.UserRepository;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;

@Service
@Transactional
public class EduVaultService {

    private final PracticeLabRepository labRepository;

    private final PracticeLabAttemptRepository attemptRepository;

    private final PracticeLabProgressRepository progressRepository;

    private final UserRepository userRepository;

    private final EduVaultSessionCodec sessionCodec;

    private final EduVaultSessionEngine sessionEngine;

    private final EduVaultScoringEngine scoringEngine;

    private final ObjectProvider<EduVaultFlagService> flagServiceProvider;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public EduVaultService(
            PracticeLabRepository labRepository,
            PracticeLabAttemptRepository attemptRepository,
            PracticeLabProgressRepository progressRepository,
            UserRepository userRepository,
            EduVaultSessionCodec sessionCodec,
            EduVaultSessionEngine sessionEngine,
            EduVaultScoringEngine scoringEngine,
            ObjectProvider<EduVaultFlagService> flagServiceProvider
    ) {

        this.labRepository = labRepository;
        this.attemptRepository = attemptRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
        this.sessionCodec = sessionCodec;
        this.sessionEngine = sessionEngine;
        this.scoringEngine = scoringEngine;
        this.flagServiceProvider = flagServiceProvider;
    }

    // =========================================================
    // INTERNAL SESSION SNAPSHOT
    // =========================================================

    public record SessionSnapshot(
            Long attemptId,
            String attemptStatus,
            EduVaultSession session,
            EduVaultScoreResult score
    ) {
    }

    // =========================================================
    // INTERNAL FLAG SUBMISSION RESULT
    // =========================================================

    public record FlagSubmissionResult(
            boolean successful,
            String message,
            SessionSnapshot snapshot
    ) {
    }

    // =========================================================
    // GET SESSION
    // =========================================================

    @Transactional(readOnly = true)
    public SessionSnapshot getSession(
            Long userId
    ) {

        requireStudent(userId);

        PracticeLab lab = requireLab();

        return attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        lab.getId()
                )
                .map(attempt ->
                        snapshot(
                                attempt,
                                readSession(attempt)
                        )
                )
                .orElseGet(() ->
                        snapshot(
                                null,
                                sessionEngine.initialize()
                        )
                );
    }

    // =========================================================
    // START
    // =========================================================

    public SessionSnapshot start(
            Long userId
    ) {

        User user = lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt latestAttempt =
                attemptRepository
                        .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                                userId,
                                lab.getId()
                        )
                        .orElse(null);

        if (latestAttempt != null) {

            return snapshot(
                    latestAttempt,
                    readSession(latestAttempt)
            );
        }

        return createAttempt(user, lab);
    }

    // =========================================================
    // COLLECT EVIDENCE
    // =========================================================

    public SessionSnapshot collectEvidence(
            Long userId,
            Long attemptId,
            Long revision,
            int missionNumber,
            String tableName,
            long recordId,
            String observation
    ) {
        EduVaultWorkspaceAccessPolicy.requireReadableRecord(
                new EduVaultDatabaseExplorer(),
                tableName,
                recordId
        );


        return mutate(
                userId,
                attemptId,
                revision,
                session -> sessionEngine.collectEvidence(
                        session,
                        missionNumber,
                        tableName,
                        recordId,
                        observation
                )
        );
    }

    // =========================================================
    // REMOVE EVIDENCE
    // =========================================================

    public SessionSnapshot removeEvidence(
            Long userId,
            Long attemptId,
            Long revision,
            String evidenceId
    ) {

        return mutate(
                userId,
                attemptId,
                revision,
                session -> sessionEngine.removeEvidence(
                        session,
                        evidenceId
                )
        );
    }

    // =========================================================
    // APPLY REMEDIATION
    // =========================================================

    public SessionSnapshot applyRemediation(
            Long userId,
            Long attemptId,
            Long revision,
            String actionCode
    ) {

        return mutate(
                userId,
                attemptId,
                revision,
                session -> sessionEngine.applyRemediation(
                        session,
                        actionCode
                )
        );
    }

    // =========================================================
    // REVERT REMEDIATION
    // =========================================================

    public SessionSnapshot revertRemediation(
            Long userId,
            Long attemptId,
            Long revision,
            String actionCode
    ) {

        return mutate(
                userId,
                attemptId,
                revision,
                session -> sessionEngine.revertRemediation(
                        session,
                        actionCode
                )
        );
    }

    // =========================================================
    // VALIDATE MISSION
    // =========================================================

    public SessionSnapshot validateMission(
            Long userId,
            Long attemptId,
            Long revision,
            int missionNumber
    ) {

        return mutate(
                userId,
                attemptId,
                revision,
                session -> sessionEngine.validateMission(
                        session,
                        missionNumber
                )
        );
    }

    // =========================================================
    // REVEAL HINT
    // =========================================================

    public SessionSnapshot revealHint(
            Long userId,
            Long attemptId,
            Long revision,
            int hintNumber
    ) {

        return mutate(
                userId,
                attemptId,
                revision,
                session -> sessionEngine.revealHint(
                        session,
                        hintNumber
                )
        );
    }

    // =========================================================
    // RESET MISSION
    // =========================================================

    public SessionSnapshot resetMission(
            Long userId,
            Long attemptId,
            Long revision,
            int missionNumber
    ) {

        return mutate(
                userId,
                attemptId,
                revision,
                session -> sessionEngine.resetMission(
                        session,
                        missionNumber
                )
        );
    }

    // =========================================================
    // GET SCORE
    // =========================================================

    @Transactional(readOnly = true)
    public EduVaultScoreResult getScore(
            Long userId
    ) {

        return getSession(userId).score();
    }

    // =========================================================
    // ISSUE FLAG
    // =========================================================

    public String issueFlag(
            Long userId,
            Long attemptId,
            Long revision,
            int missionNumber
    ) {

        lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        lab.getId(),
                        attemptId
                );

        requireActive(attempt);

        EduVaultSession session =
                readSession(attempt);

        requireRevision(session, revision);

        if (!sessionEngine.isMissionEligible(
                session,
                missionNumber
        )) {

            throw new BusinessException(
                    "Mission verification requirements "
                            + "are not satisfied."
            );
        }

        return flagServiceProvider.getObject()
                .issueFlag(
                        session,
                        userId,
                        attempt.getId(),
                        missionNumber
                );
    }

    // =========================================================
    // SUBMIT FLAG
    // =========================================================

    public FlagSubmissionResult submitFlag(
            Long userId,
            Long attemptId,
            Long revision,
            int missionNumber,
            String submittedFlag
    ) {

        lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        lab.getId(),
                        attemptId
                );

        requireActive(attempt);

        EduVaultSession session =
                readSession(attempt);

        requireRevision(session, revision);

        EduVaultFlagService flagService =
                flagServiceProvider.getObject();

        if (!flagService.verifyFlag(
                session,
                userId,
                attempt.getId(),
                missionNumber,
                submittedFlag
        )) {

            return new FlagSubmissionResult(
                    false,
                    "Flag verification failed.",
                    snapshot(attempt, session)
            );
        }

        EduVaultSession updatedSession =
                flagService.submitFlag(
                        session,
                        userId,
                        attempt.getId(),
                        missionNumber,
                        submittedFlag
                );

        // Automatically complete the attempt after
        // all three missions have been verified.

        if (sessionEngine.isCompletionEligible(
                updatedSession
        )) {

            EduVaultSession completedSession =
                    sessionEngine.complete(
                            updatedSession
                    );

            completeAttempt(
                    attempt,
                    completedSession,
                    userId,
                    lab.getId()
            );

            return new FlagSubmissionResult(
                    true,
                    "EduVault completed successfully.",
                    snapshot(
                            attempt,
                            completedSession
                    )
            );
        }

        persistSession(
                attempt,
                session,
                updatedSession
        );

        return new FlagSubmissionResult(
                true,
                "Mission flag verified successfully.",
                snapshot(
                        attempt,
                        updatedSession
                )
        );
    }

    // =========================================================
    // RESET ATTEMPT
    // =========================================================

    public SessionSnapshot reset(
            Long userId,
            Long attemptId,
            Long revision
    ) {

        User user = lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        lab.getId(),
                        attemptId
                );

        EduVaultSession session =
                readSession(attempt);

        requireRevision(session, revision);

        if (attempt.isActive()) {

            attempt.abandon();

            attemptRepository.saveAndFlush(
                    attempt
            );
        }

        return createAttempt(
                user,
                lab
        );
    }

    // =========================================================
    // CENTRAL SESSION MUTATION
    // =========================================================

    private SessionSnapshot mutate(
            Long userId,
            Long attemptId,
            Long revision,
            UnaryOperator<EduVaultSession> operation
    ) {

        Objects.requireNonNull(operation);

        lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        lab.getId(),
                        attemptId
                );

        requireActive(attempt);

        EduVaultSession session =
                readSession(attempt);

        requireRevision(
                session,
                revision
        );

        EduVaultSession updatedSession;

        try {

            updatedSession =
                    operation.apply(session);

        } catch (
                IllegalArgumentException
                | IllegalStateException exception
        ) {

            throw new BusinessException(
                    exception.getMessage()
            );
        }

        persistSession(
                attempt,
                session,
                updatedSession
        );

        return snapshot(
                attempt,
                updatedSession
        );
    }

    // =========================================================
    // CREATE ATTEMPT
    // =========================================================

    private SessionSnapshot createAttempt(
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
                    "An active EduVault attempt already exists."
            );
        }

        EduVaultSession session =
                sessionEngine.start(
                        sessionEngine.initialize()
                );

        PracticeLabAttempt attempt =
                new PracticeLabAttempt(
                        lab,
                        user,
                        lab.getMaxScore(),
                        sessionCodec.encode(session)
                );

        attempt =
                attemptRepository.saveAndFlush(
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

        return snapshot(
                attempt,
                session
        );
    }

    // =========================================================
    // COMPLETE ATTEMPT
    // =========================================================

    private void completeAttempt(
            PracticeLabAttempt attempt,
            EduVaultSession session,
            Long userId,
            Long labId
    ) {

        requireActive(attempt);

        sessionEngine.validateIntegrity(session);

        if (!session.isCompleted()) {

            throw new IllegalStateException(
                    "EduVault session is not completed."
            );
        }

        EduVaultScoreResult result =
                scoringEngine.calculate(session);

        BigDecimal awardedScore =
                result.totalScore();

        if (!result.fullScore()
                || awardedScore.compareTo(
                EduVaultData.MAX_SCORE
        ) != 0
                || awardedScore.compareTo(
                attempt.getMaxScore()
        ) != 0) {

            throw new IllegalStateException(
                    "Invalid EduVault completion score."
            );
        }

        attempt.complete(
                awardedScore,
                sessionCodec.encode(session)
        );

        PracticeLabProgress progress =
                progressRepository
                        .findProgressForUpdate(
                                userId,
                                labId
                        )
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "EduVault progress is missing."
                                )
                        );

        progress.registerCompletion(
                awardedScore,
                attempt.getCompletedAt()
        );

        attemptRepository.save(attempt);

        progressRepository.save(progress);
    }

    // =========================================================
    // PERSIST SESSION
    // =========================================================

    private void persistSession(
            PracticeLabAttempt attempt,
            EduVaultSession previousSession,
            EduVaultSession updatedSession
    ) {

        requireActive(attempt);

        Objects.requireNonNull(previousSession);
        Objects.requireNonNull(updatedSession);

        sessionEngine.validateIntegrity(
                updatedSession
        );

        if (!updatedSession.isActive()) {

            throw new IllegalStateException(
                    "Only active sessions can be updated."
            );
        }

        // Idempotent operation: no state change.

        if (previousSession.equals(
                updatedSession
        )) {

            return;
        }

        long expectedRevision =
                Math.incrementExact(
                        previousSession.revision()
                );

        if (updatedSession.revision()
                != expectedRevision) {

            throw new IllegalStateException(
                    "Invalid session revision transition."
            );
        }

        attempt.updateResultData(
                sessionCodec.encode(
                        updatedSession
                )
        );

        attemptRepository.save(attempt);
    }

    // =========================================================
    // READ PERSISTED SESSION
    // =========================================================

    private EduVaultSession readSession(
            PracticeLabAttempt attempt
    ) {

        Objects.requireNonNull(attempt);

        EduVaultSession session =
                sessionCodec.decode(
                        attempt.getResultData()
                );

        sessionEngine.validateIntegrity(session);

        if (!session.isStarted()) {

            throw new IllegalStateException(
                    "Persisted attempt has an unstarted session."
            );
        }

        if (attempt.isActive()
                && !session.isActive()) {

            throw new IllegalStateException(
                    "Active attempt has an invalid session stage."
            );
        }

        if (attempt.isCompleted()
                != session.isCompleted()) {

            throw new IllegalStateException(
                    "Attempt and session completion mismatch."
            );
        }

        if (attempt.getMaxScore().compareTo(
                EduVaultData.MAX_SCORE
        ) != 0) {

            throw new IllegalStateException(
                    "Invalid attempt maximum score."
            );
        }

        if (attempt.isCompleted()) {

            BigDecimal calculatedScore =
                    scoringEngine.calculate(session)
                            .totalScore();

            if (attempt.getScore() == null
                    || attempt.getScore().compareTo(
                    calculatedScore
            ) != 0) {

                throw new IllegalStateException(
                        "Persisted attempt score mismatch."
                );
            }
        }

        return session;
    }

    // =========================================================
    // BUILD INTERNAL SNAPSHOT
    // =========================================================

    private SessionSnapshot snapshot(
            PracticeLabAttempt attempt,
            EduVaultSession session
    ) {

        EduVaultScoreResult score =
                scoringEngine.calculate(session);

        return new SessionSnapshot(

                attempt == null
                        ? null
                        : attempt.getId(),

                attempt == null
                        ? "NOT_STARTED"
                        : attempt.getStatus(),

                session,

                score
        );
    }

    // =========================================================
    // REQUIRE PUBLISHED LAB
    // =========================================================

    private PracticeLab requireLab() {

        PracticeLab lab =
                labRepository
                        .findBySlugAndStatusAndCategory_Status(
                                EduVaultData.LAB_SLUG,
                                "PUBLISHED",
                                "ACTIVE"
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "EduVault practice lab not found."
                                )
                        );

        Map<String, Object> configuration =
                lab.getConfiguration();

        if (configuration == null) {

            throw new BusinessException(
                    "EduVault configuration is missing."
            );
        }

        if (!EduVaultData.WORKSPACE_TYPE.equals(
                configuration.get("workspaceType")
        )) {

            throw new BusinessException(
                    "Invalid EduVault workspace type."
            );
        }

        Object version =
                configuration.get("version");

        if (!(version instanceof Number number)
                || number.doubleValue()
                != EduVaultData.WORKSPACE_VERSION) {

            throw new BusinessException(
                    "Unsupported EduVault workspace version."
            );
        }

        if (!"SIMULATION".equals(
                lab.getLabType()
        )) {

            throw new BusinessException(
                    "Invalid EduVault lab type."
            );
        }

        if (lab.getMaxScore() == null
                || lab.getMaxScore().compareTo(
                EduVaultData.MAX_SCORE
        ) != 0) {

            throw new BusinessException(
                    "Invalid EduVault maximum score."
            );
        }

        return lab;
    }

    // =========================================================
    // REQUIRE STUDENT
    // =========================================================

    private User requireStudent(
            Long userId
    ) {

        requireUserId(userId);

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found."
                                )
                        );

        validateStudent(user);

        return user;
    }

    // =========================================================
    // LOCK STUDENT
    // =========================================================

    private User lockUser(
            Long userId
    ) {

        requireUserId(userId);

        User user =
                userRepository
                        .findByIdForUpdate(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found."
                                )
                        );

        validateStudent(user);

        return user;
    }

    // =========================================================
    // STUDENT VALIDATION
    // =========================================================

    private void validateStudent(
            User user
    ) {

        if (!"ACTIVE".equals(
                user.getStatus()
        )) {

            throw new BusinessException(
                    "User account is not active."
            );
        }

        if (user.getRole() == null
                || !"STUDENT".equals(
                user.getRole().getName()
        )) {

            throw new BusinessException(
                    "EduVault is available to students only."
            );
        }
    }

    // =========================================================
    // REQUIRE USER ID
    // =========================================================

    private void requireUserId(
            Long userId
    ) {

        if (userId == null || userId <= 0) {

            throw new BusinessException(
                    "Invalid user ID."
            );
        }
    }

    // =========================================================
    // REQUIRE CURRENT OWNED ATTEMPT
    // =========================================================

    private PracticeLabAttempt requireCurrentAttempt(
            Long userId,
            Long labId,
            Long attemptId
    ) {

        if (attemptId == null || attemptId <= 0) {

            throw new BusinessException(
                    "Invalid attempt ID."
            );
        }

        PracticeLabAttempt latestAttempt =
                attemptRepository
                        .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                                userId,
                                labId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "EduVault attempt not found."
                                )
                        );

        if (!Objects.equals(
                latestAttempt.getId(),
                attemptId
        )) {

            throw new BusinessException(
                    "Attempt is no longer current. "
                            + "Refresh your session."
            );
        }

        return attemptRepository
                .findOwnedAttemptForUpdate(
                        attemptId,
                        userId,
                        labId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "EduVault attempt not found."
                        )
                );
    }

    // =========================================================
    // REQUIRE ACTIVE ATTEMPT
    // =========================================================

    private void requireActive(
            PracticeLabAttempt attempt
    ) {

        if (!attempt.isActive()) {

            throw new BusinessException(
                    "This EduVault attempt has already ended."
            );
        }
    }

    // =========================================================
    // REQUIRE REVISION
    // =========================================================

    private void requireRevision(
            EduVaultSession session,
            Long revision
    ) {

        if (revision == null
                || revision < 0
                || session.revision() != revision) {

            throw new BusinessException(
                    "Session has changed. "
                            + "Refresh and try again."
            );
        }
    }
}
