package com.cyberrange.backend.practice.challenge.rootquest.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestData;
import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestRewardData;

import com.cyberrange.backend.practice.challenge.rootquest.dto.*;
import com.cyberrange.backend.practice.challenge.rootquest.model.*;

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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class RootQuestService {

    private static final int MAX_HISTORY_ENTRIES = 200;

    private final PracticeLabRepository labRepository;

    private final PracticeLabAttemptRepository attemptRepository;

    private final PracticeLabProgressRepository progressRepository;

    private final UserRepository userRepository;

    private final RootQuestSessionCodec sessionCodec;

    private final RootQuestSessionMapper sessionMapper;

    private final RootQuestExecutionEngine executionEngine;

    private final RootQuestTerminalService terminalService;

    public RootQuestService(
            PracticeLabRepository labRepository,
            PracticeLabAttemptRepository attemptRepository,
            PracticeLabProgressRepository progressRepository,
            UserRepository userRepository,
            RootQuestSessionCodec sessionCodec,
            RootQuestSessionMapper sessionMapper,
            RootQuestExecutionEngine executionEngine,
            RootQuestTerminalService terminalService
    ) {

        this.labRepository = labRepository;
        this.attemptRepository = attemptRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
        this.sessionCodec = sessionCodec;
        this.sessionMapper = sessionMapper;
        this.executionEngine = executionEngine;
        this.terminalService = terminalService;
    }

    // ==================================================
    // CHALLENGE
    // ==================================================

    @Transactional(readOnly = true)
    public RootQuestResponse getChallenge() {

        PracticeLab lab = requireLab();

        return new RootQuestResponse(
                RootQuestData.CHALLENGE_NAME,
                RootQuestData.OBJECTIVE,
                RootQuestData.MISSION_BRIEFING,
                RootQuestData.HOSTNAME,
                RootQuestData.OPERATING_SYSTEM,
                RootQuestData.VULNERABILITY_TYPE,
                RootQuestData.TOTAL_STEPS,
                RootQuestData.TOTAL_HINTS,
                lab.getMaxScore(),
                true
        );
    }

    // ==================================================
    // GET SESSION
    // ==================================================

    @Transactional(readOnly = true)
    public RootQuestSessionResponse getSession(
            Long userId
    ) {

        PracticeLab lab = requireLab();

        return attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        lab.getId()
                )
                .map(attempt ->
                        sessionMapper.toResponse(
                                attempt,
                                readSession(attempt)
                        )
                )
                .orElseGet(() ->
                        sessionMapper.toResponse(
                                null,
                                RootQuestSession.initial()
                        )
                );
    }

    // ==================================================
    // START
    // ==================================================

    public RootQuestSessionResponse start(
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

            return sessionMapper.toResponse(
                    latestAttempt,
                    readSession(latestAttempt)
            );
        }

        return createAttempt(user, lab);
    }

    // ==================================================
    // EXECUTE SIMULATION ACTION
    // ==================================================

    public ExecutionResponse execute(
            Long userId,
            ExecutionRequest request
    ) {

        lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        lab.getId(),
                        request.attemptId()
                );

        requireActive(attempt);

        RootQuestSession session = readSession(attempt);

        requireRevision(
                session,
                request.revision()
        );

        RootQuestExecutionResult result =
                executionEngine.execute(
                        session,
                        request.actionId()
                );

        attempt.updateResultData(
                sessionCodec.encode(result.session())
        );

        return new ExecutionResponse(
                result.successful(),
                result.message(),
                sessionMapper.toResponse(
                        attempt,
                        result.session()
                )
        );
    }

    // ==================================================
    // VIRTUAL TERMINAL
    // ==================================================

    public TerminalResponse terminal(
            Long userId,
            TerminalRequest request
    ) {

        lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        lab.getId(),
                        request.attemptId()
                );

        requireActive(attempt);

        RootQuestSession session = readSession(attempt);

        requireRevision(
                session,
                request.revision()
        );

        TerminalCommandResult result =
                terminalService.execute(
                        session,
                        request.command()
                );

        RootQuestStage nextStage = session.stage();

        if (session.stage() == RootQuestStage.ROOT_ACCESS
                && result.successful()
                && RootQuestRewardData.matchesFlag(
                result.output()
        )) {

            nextStage = RootQuestStage.FLAG_DISCOVERED;
        }

        List<TerminalHistoryEntry> history =
                appendHistory(
                        session,
                        request.command(),
                        result.output(),
                        result.successful()
                );

        RootQuestSession updatedSession =
                new RootQuestSession(
                        session.schemaVersion(),
                        nextStage,
                        session.currentStep(),
                        result.currentDirectory(),
                        history,
                        session.revealedHints(),
                        session.revision() + 1
                );

        attempt.updateResultData(
                sessionCodec.encode(updatedSession)
        );

        return new TerminalResponse(
                result.successful(),
                result.output(),
                sessionMapper.toResponse(
                        attempt,
                        updatedSession
                )
        );
    }

    // ==================================================
    // REVEAL HINT
    // ==================================================

    public HintResponse revealHint(
            Long userId,
            Long attemptId,
            Long revision,
            int number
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

        RootQuestSession session = readSession(attempt);

        requireRevision(session, revision);

        if (number < 1
                || number > RootQuestData.TOTAL_HINTS) {

            throw new BusinessException(
                    "Invalid hint number."
            );
        }

        if (session.revealedHints().contains(number)) {

            return new HintResponse(
                    number,
                    RootQuestRewardData.hint(number),
                    sessionMapper.toResponse(
                            attempt,
                            session
                    )
            );
        }

        if (number != session.revealedHints().size() + 1) {

            throw new BusinessException(
                    "Hints must be revealed in order."
            );
        }

        List<Integer> hints =
                new ArrayList<>(session.revealedHints());

        hints.add(number);

        RootQuestSession updatedSession =
                new RootQuestSession(
                        session.schemaVersion(),
                        session.stage(),
                        session.currentStep(),
                        session.currentDirectory(),
                        session.history(),
                        hints,
                        session.revision() + 1
                );

        attempt.updateResultData(
                sessionCodec.encode(updatedSession)
        );

        return new HintResponse(
                number,
                RootQuestRewardData.hint(number),
                sessionMapper.toResponse(
                        attempt,
                        updatedSession
                )
        );
    }

    // ==================================================
    // SUBMIT FLAG
    // ==================================================

    public FlagSubmissionResponse submit(
            Long userId,
            FlagSubmissionRequest request
    ) {

        lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        lab.getId(),
                        request.attemptId()
                );

        RootQuestSession session = readSession(attempt);

        requireRevision(
                session,
                request.revision()
        );

        requireActive(attempt);

        if (session.stage()
                != RootQuestStage.FLAG_DISCOVERED) {

            throw new BusinessException(
                    "Complete the simulation and discover "
                            + "the flag before submitting."
            );
        }

        if (!RootQuestRewardData.matchesFlag(
                request.flag()
        )) {

            return new FlagSubmissionResponse(
                    false,
                    PracticeLabAttempt.IN_PROGRESS,
                    "Incorrect flag. Please try again.",
                    BigDecimal.ZERO.setScale(2),
                    attempt.getMaxScore(),
                    null
            );
        }

        RootQuestSession completedSession =
                new RootQuestSession(
                        session.schemaVersion(),
                        RootQuestStage.COMPLETED,
                        session.currentStep(),
                        session.currentDirectory(),
                        session.history(),
                        session.revealedHints(),
                        session.revision() + 1
                );

        BigDecimal awardedScore =
                attempt.getMaxScore();

        attempt.complete(
                awardedScore,
                sessionCodec.encode(completedSession)
        );

        PracticeLabProgress progress =
                progressRepository
                        .findProgressForUpdate(
                                userId,
                                lab.getId()
                        )
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Practice progress is missing."
                                )
                        );

        progress.registerCompletion(
                awardedScore,
                attempt.getCompletedAt()
        );

        return new FlagSubmissionResponse(
                true,
                PracticeLabAttempt.COMPLETED,
                "RootQuest completed successfully.",
                awardedScore,
                attempt.getMaxScore(),
                RootQuestRewardData.writeup()
        );
    }

    // ==================================================
    // RESET
    // ==================================================

    public RootQuestSessionResponse reset(
            Long userId,
            ResetRequest request
    ) {

        User user = lockUser(userId);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        lab.getId(),
                        request.attemptId()
                );

        RootQuestSession session = readSession(attempt);

        requireRevision(
                session,
                request.revision()
        );

        if (attempt.isActive()) {

            attempt.abandon();

            attemptRepository.saveAndFlush(attempt);
        }

        return createAttempt(user, lab);
    }

    // ==================================================
    // CREATE ATTEMPT
    // ==================================================

    private RootQuestSessionResponse createAttempt(
            User user,
            PracticeLab lab
    ) {

        RootQuestSession session =
                new RootQuestSession(
                        RootQuestSession.SCHEMA_VERSION,
                        RootQuestStage.IN_PROGRESS,
                        1,
                        "/home/student",
                        List.of(),
                        List.of(),
                        0
                );

        PracticeLabAttempt attempt =
                new PracticeLabAttempt(
                        lab,
                        user,
                        lab.getMaxScore(),
                        sessionCodec.encode(session)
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

        return sessionMapper.toResponse(
                attempt,
                session
        );
    }

    // ==================================================
    // VALIDATION
    // ==================================================

    private PracticeLab requireLab() {

        PracticeLab lab = labRepository
                .findBySlugAndStatusAndCategory_Status(
                        RootQuestData.LAB_SLUG,
                        "PUBLISHED",
                        "ACTIVE"
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "RootQuest practice lab not found."
                        )
                );

        Object workspaceType =
                lab.getConfiguration()
                        .get("workspaceType");

        Object workspaceVersion =
                lab.getConfiguration()
                        .get("version");

        if (!RootQuestData.WORKSPACE_TYPE.equals(
                workspaceType
        )) {

            throw new BusinessException(
                    "Invalid RootQuest workspace type."
            );
        }

        if (!(workspaceVersion instanceof Number number)
                || number.doubleValue()
                != RootQuestData.WORKSPACE_VERSION) {

            throw new BusinessException(
                    "Unsupported RootQuest workspace version."
            );
        }

        if (!"SIMULATION".equals(lab.getLabType())
                || lab.getMaxScore().compareTo(
                RootQuestData.MAX_SCORE
        ) != 0) {

            throw new BusinessException(
                    "Invalid RootQuest lab configuration."
            );
        }

        return lab;
    }

    private User lockUser(Long userId) {

        User user = userRepository
                .findByIdForUpdate(userId)
                .orElseThrow(() ->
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
                    "RootQuest is available to students only."
            );
        }

        return user;
    }

    private PracticeLabAttempt requireCurrentAttempt(
            Long userId,
            Long labId,
            Long attemptId
    ) {

        PracticeLabAttempt latestAttempt =
                attemptRepository
                        .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                                userId,
                                labId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "RootQuest attempt not found."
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
                                "RootQuest attempt not found."
                        )
                );
    }

    private void requireActive(
            PracticeLabAttempt attempt
    ) {

        if (!attempt.isActive()) {

            throw new BusinessException(
                    "This attempt has already ended."
            );
        }
    }

    private void requireRevision(
            RootQuestSession session,
            Long revision
    ) {

        if (revision == null
                || session.revision() != revision) {

            throw new BusinessException(
                    "Session has changed. "
                            + "Refresh and try again."
            );
        }
    }

    private RootQuestSession readSession(
            PracticeLabAttempt attempt
    ) {

        return sessionCodec.decode(
                attempt.getResultData()
        );
    }

    // ==================================================
    // TERMINAL HISTORY
    // ==================================================

    private List<TerminalHistoryEntry> appendHistory(
            RootQuestSession session,
            String command,
            String output,
            boolean successful
    ) {

        VirtualPrivilege privilege =
                session.stage().hasVirtualRootAccess()
                        ? VirtualPrivilege.ROOT
                        : VirtualPrivilege.USER;

        String prompt =
                privilege.getUsername()
                        + "@"
                        + RootQuestData.HOSTNAME
                        + ":"
                        + session.currentDirectory()
                        + privilege.getPromptSymbol();

        List<TerminalHistoryEntry> history =
                new ArrayList<>(session.history());

        long sequence = history.isEmpty()
                ? 1
                : history.getLast().sequence() + 1;

        history.add(
                new TerminalHistoryEntry(
                        sequence,
                        prompt,
                        command,
                        output,
                        successful,
                        Instant.now()
                )
        );

        if (history.size() > MAX_HISTORY_ENTRIES) {

            history = new ArrayList<>(
                    history.subList(
                            history.size() - MAX_HISTORY_ENTRIES,
                            history.size()
                    )
            );
        }

        return history;
    }
}