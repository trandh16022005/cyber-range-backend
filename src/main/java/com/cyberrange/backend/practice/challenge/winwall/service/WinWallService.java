package com.cyberrange.backend.practice.challenge.winwall.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.practice.challenge.winwall.data.WinWallData;
import com.cyberrange.backend.practice.challenge.winwall.dto.WinWallRequests.*;
import com.cyberrange.backend.practice.challenge.winwall.dto.WinWallResponses.*;
import com.cyberrange.backend.practice.challenge.winwall.model.WinWallRule;
import com.cyberrange.backend.practice.challenge.winwall.model.WinWallSession;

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

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.UnaryOperator;

@Service
@Transactional
public class WinWallService {

    private static final String FLAG_DIGEST_KEY = "flagDigest";

    private final PracticeLabRepository labRepository;
    private final PracticeLabAttemptRepository attemptRepository;
    private final PracticeLabProgressRepository progressRepository;
    private final UserRepository userRepository;

    private final WinWallSessionCodec codec;
    private final WinWallSessionMapper mapper;
    private final WinWallFlagService flagService;

    public WinWallService(
            PracticeLabRepository labRepository,
            PracticeLabAttemptRepository attemptRepository,
            PracticeLabProgressRepository progressRepository,
            UserRepository userRepository,
            WinWallSessionCodec codec,
            WinWallSessionMapper mapper,
            WinWallFlagService flagService
    ) {
        this.labRepository = labRepository;
        this.attemptRepository = attemptRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
        this.codec = codec;
        this.mapper = mapper;
        this.flagService = flagService;
    }

    // ==================================================
    // WORKSPACE
    // ==================================================

    @Transactional(readOnly = true)
    public WorkspaceResponse getWorkspace(Long userId) {

        requireUser(userId, false);

        PracticeLab lab = requireLab();

        return new WorkspaceResponse(
                WinWallData.LAB_SLUG,
                WinWallData.WORKSPACE_TYPE,
                WinWallData.WORKSPACE_VERSION,
                WinWallData.CHALLENGE_NAME,
                lab.getEstimatedMinutes(),
                lab.getMaxScore(),
                true,
                WinWallData.OBJECTIVES
        );
    }

    // ==================================================
    // SESSION
    // ==================================================

    @Transactional(readOnly = true)
    public SessionResponse getSession(Long userId) {

        requireUser(userId, false);

        PracticeLab lab = requireLab();

        return attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        lab.getId()
                )
                .map(attempt ->
                        mapper.toResponse(
                                attempt,
                                decodeSession(attempt)
                        )
                )
                .orElseGet(() ->
                        mapper.toResponse(
                                null,
                                WinWallSession.initial()
                        )
                );
    }

    // ==================================================
    // START
    // ==================================================

    public SessionResponse start(Long userId) {

        User user = requireUser(userId, true);

        PracticeLab lab = requireLab();

        var latest = attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        lab.getId()
                );

        if (latest.isPresent()) {

            PracticeLabAttempt attempt = latest.get();

            return mapper.toResponse(
                    attempt,
                    decodeSession(attempt)
            );
        }

        return createAttempt(user, lab);
    }

    // ==================================================
    // RESET
    // ==================================================

    public SessionResponse reset(
            Long userId,
            AttemptRequest request
    ) {

        User user = requireUser(userId, true);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt = requireAttempt(
                userId,
                lab.getId(),
                request.attemptId(),
                request.revision(),
                false
        );

        if (attempt.isActive()) {

            attempt.abandon();

            attemptRepository.saveAndFlush(attempt);
        }

        return createAttempt(user, lab);
    }

    // ==================================================
    // PROFILE MANAGEMENT
    // ==================================================

    public SessionResponse updateProfile(
            Long userId,
            ProfileRequest request
    ) {

        return mutate(
                userId,
                request.attemptId(),
                request.revision(),
                session -> {

                    Map<WinWallRule.Profile, Boolean> profiles =
                            new EnumMap<>(
                                    WinWallRule.Profile.class
                            );

                    profiles.putAll(session.profiles());

                    profiles.put(
                            request.profile(),
                            request.enabled()
                    );

                    return session.updateConfiguration(
                            profiles,
                            session.rules()
                    );
                }
        );
    }

    // ==================================================
    // CREATE RULE
    // ==================================================

    public SessionResponse createRule(
            Long userId,
            RuleRequest request
    ) {

        return mutate(
                userId,
                request.attemptId(),
                request.revision(),
                session -> {

                    if (session.rules().size()
                            >= WinWallSession.MAX_RULES) {

                        throw new BusinessException(
                                "Maximum number of rules reached."
                        );
                    }

                    List<WinWallRule> rules =
                            new ArrayList<>(session.rules());

                    WinWallRule rule = new WinWallRule(
                            "WW-USER-" + UUID.randomUUID(),
                            request.name(),
                            request.protocol(),
                            request.localPort(),
                            request.action(),
                            request.profiles(),
                            request.enabled()
                    );

                    rules.add(rule);

                    return session.updateConfiguration(
                            session.profiles(),
                            rules
                    );
                }
        );
    }

    // ==================================================
    // UPDATE RULE
    // ==================================================

    public SessionResponse updateRule(
            Long userId,
            String ruleId,
            RuleRequest request
    ) {

        return mutate(
                userId,
                request.attemptId(),
                request.revision(),
                session -> {

                    List<WinWallRule> rules =
                            new ArrayList<>(session.rules());

                    int index = requireRuleIndex(
                            rules,
                            ruleId
                    );

                    requireEditableRule(rules.get(index));

                    rules.set(
                            index,
                            new WinWallRule(
                                    ruleId,
                                    request.name(),
                                    request.protocol(),
                                    request.localPort(),
                                    request.action(),
                                    request.profiles(),
                                    request.enabled()
                            )
                    );

                    return session.updateConfiguration(
                            session.profiles(),
                            rules
                    );
                }
        );
    }

    // ==================================================
    // ENABLE / DISABLE RULE
    // ==================================================

    public SessionResponse updateRuleStatus(
            Long userId,
            String ruleId,
            RuleStatusRequest request
    ) {

        return mutate(
                userId,
                request.attemptId(),
                request.revision(),
                session -> {

                    List<WinWallRule> rules =
                            new ArrayList<>(session.rules());

                    int index = requireRuleIndex(
                            rules,
                            ruleId
                    );

                    WinWallRule rule = rules.get(index);

                    if (rule.id().startsWith("WW-CORE-")) {

                        throw new BusinessException(
                                "Core rules cannot be modified."
                        );
                    }

                    rules.set(
                            index,
                            rule.withEnabled(request.enabled())
                    );

                    return session.updateConfiguration(
                            session.profiles(),
                            rules
                    );
                }
        );
    }

    // ==================================================
    // REMOVE RULE
    // ==================================================

    public SessionResponse removeRule(
            Long userId,
            String ruleId,
            AttemptRequest request
    ) {

        return mutate(
                userId,
                request.attemptId(),
                request.revision(),
                session -> {

                    List<WinWallRule> rules =
                            new ArrayList<>(session.rules());

                    int index = requireRuleIndex(
                            rules,
                            ruleId
                    );

                    requireEditableRule(rules.get(index));

                    rules.remove(index);

                    return session.updateConfiguration(
                            session.profiles(),
                            rules
                    );
                }
        );
    }

    // ==================================================
    // CONFIGURATION VALIDATION
    // ==================================================

    public ConfigurationResponse checkConfiguration(
            Long userId,
            AttemptRequest request
    ) {

        PracticeLabAttempt attempt = requireActiveAttempt(
                userId,
                request.attemptId(),
                request.revision()
        );

        WinWallSession session = decodeSession(attempt);

        WinWallValidator.Result result =
                WinWallValidator.validate(session);

        WinWallSession updated =
                session.markChecked(result.passed());

        persistSession(attempt, updated, null);

        return new ConfigurationResponse(
                result.passed(),
                result.checks(),
                mapper.toResponse(attempt, updated)
        );
    }

    // ==================================================
    // ISSUE FLAG
    // ==================================================

    public FlagResponse issueFlag(
            Long userId,
            AttemptRequest request
    ) {

        PracticeLabAttempt attempt = requireActiveAttempt(
                userId,
                request.attemptId(),
                request.revision()
        );

        WinWallSession session = decodeSession(attempt);

        requireValidConfiguration(session);

        String flag = flagService.generateFlag();

        String digest = flagService.digest(
                userId,
                attempt.getId(),
                flag
        );

        persistSession(attempt, session, digest);

        return new FlagResponse(flag);
    }

    // ==================================================
    // SUBMIT FLAG
    // ==================================================

    public SubmissionResponse submitFlag(
            Long userId,
            FlagRequest request
    ) {

        PracticeLabAttempt attempt = requireActiveAttempt(
                userId,
                request.attemptId(),
                request.revision()
        );

        WinWallSession session = decodeSession(attempt);

        requireValidConfiguration(session);

        boolean valid = flagService.verify(
                userId,
                attempt.getId(),
                request.flag(),
                readFlagDigest(attempt)
        );

        if (!valid) {

            return new SubmissionResponse(
                    false,
                    "Incorrect or expired flag.",
                    mapper.toResponse(attempt, session)
            );
        }

        WinWallSession completedSession =
                session.markChecked(true);

        attempt.complete(
                WinWallData.MAX_SCORE,
                codec.encode(completedSession)
        );

        attemptRepository.saveAndFlush(attempt);

        PracticeLabProgress progress = progressRepository
                .findProgressForUpdate(
                        userId,
                        attempt.getLab().getId()
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Practice progress is missing."
                        )
                );

        progress.registerCompletion(
                attempt.getScore(),
                attempt.getCompletedAt()
        );

        progressRepository.save(progress);

        return new SubmissionResponse(
                true,
                "Challenge completed successfully.",
                mapper.toResponse(
                        attempt,
                        completedSession
                )
        );
    }

    // ==================================================
    // HINT
    // ==================================================

    public SessionResponse revealHint(
            Long userId,
            AttemptRequest request
    ) {

        PracticeLabAttempt attempt = requireActiveAttempt(
                userId,
                request.attemptId(),
                request.revision()
        );

        WinWallSession session = decodeSession(attempt);

        WinWallSession updated = session.revealHint();

        if (!updated.equals(session)) {

            persistSession(
                    attempt,
                    updated,
                    readFlagDigest(attempt)
            );
        }

        return mapper.toResponse(attempt, updated);
    }

    // ==================================================
    // SESSION MUTATION
    // ==================================================

    private SessionResponse mutate(
            Long userId,
            Long attemptId,
            Long revision,
            UnaryOperator<WinWallSession> operation
    ) {

        PracticeLabAttempt attempt = requireActiveAttempt(
                userId,
                attemptId,
                revision
        );

        WinWallSession current = decodeSession(attempt);

        WinWallSession updated = operation.apply(current);

        persistSession(attempt, updated, null);

        return mapper.toResponse(attempt, updated);
    }

    // ==================================================
    // CREATE ATTEMPT
    // ==================================================

    private SessionResponse createAttempt(
            User user,
            PracticeLab lab
    ) {

        WinWallSession session = WinWallSession.initial();

        PracticeLabAttempt attempt =
                new PracticeLabAttempt(
                        lab,
                        user,
                        lab.getMaxScore(),
                        codec.encode(session)
                );

        attempt = attemptRepository.saveAndFlush(attempt);

        PracticeLabProgress progress = progressRepository
                .findProgressForUpdate(
                        user.getId(),
                        lab.getId()
                )
                .orElseGet(() ->
                        new PracticeLabProgress(lab, user)
                );

        progress.registerAttempt(attempt.getStartedAt());

        progressRepository.save(progress);

        return mapper.toResponse(attempt, session);
    }

    // ==================================================
    // SESSION PERSISTENCE
    // ==================================================

    private WinWallSession decodeSession(
            PracticeLabAttempt attempt
    ) {

        Map<String, Object> data =
                new LinkedHashMap<>(attempt.getResultData());

        data.remove(FLAG_DIGEST_KEY);

        return codec.decode(data);
    }

    private void persistSession(
            PracticeLabAttempt attempt,
            WinWallSession session,
            String flagDigest
    ) {

        Map<String, Object> data =
                new LinkedHashMap<>(codec.encode(session));

        if (flagDigest != null) {

            data.put(FLAG_DIGEST_KEY, flagDigest);
        }

        attempt.updateResultData(data);

        attemptRepository.saveAndFlush(attempt);
    }

    private String readFlagDigest(
            PracticeLabAttempt attempt
    ) {

        Object value = attempt.getResultData()
                .get(FLAG_DIGEST_KEY);

        return value instanceof String digest
                ? digest
                : null;
    }

    // ==================================================
    // USER VALIDATION
    // ==================================================

    private User requireUser(
            Long userId,
            boolean lock
    ) {

        User user = (
                lock
                        ? userRepository.findByIdForUpdate(userId)
                        : userRepository.findById(userId)
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "User not found."
                )
        );

        if (!"ACTIVE".equals(user.getStatus())
                || user.getRole() == null
                || !"STUDENT".equals(
                        user.getRole().getName()
                )) {

            throw new BusinessException(
                    "An active student account is required."
            );
        }

        return user;
    }

    // ==================================================
    // LAB VALIDATION
    // ==================================================

    private PracticeLab requireLab() {

        PracticeLab lab = labRepository
                .findBySlugAndStatusAndCategory_Status(
                        WinWallData.LAB_SLUG,
                        "PUBLISHED",
                        "ACTIVE"
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "WinWall lab is unavailable."
                        )
                );

        Map<String, Object> configuration =
                lab.getConfiguration();

        if (configuration == null
                || !WinWallData.WORKSPACE_TYPE.equals(
                        configuration.get("workspaceType")
                )) {

            throw new BusinessException(
                    "Invalid WinWall workspace configuration."
            );
        }

        Object version = configuration.get("version");

        if (!(version instanceof Number number)
                || number.doubleValue()
                != WinWallData.WORKSPACE_VERSION) {

            throw new BusinessException(
                    "Unsupported WinWall workspace version."
            );
        }

        if (!"SIMULATION".equals(lab.getLabType())
                || lab.getMaxScore() == null
                || lab.getMaxScore().compareTo(
                        WinWallData.MAX_SCORE
                ) != 0) {

            throw new BusinessException(
                    "Invalid WinWall lab settings."
            );
        }

        return lab;
    }

    // ==================================================
    // ATTEMPT VALIDATION
    // ==================================================

    private PracticeLabAttempt requireActiveAttempt(
            Long userId,
            Long attemptId,
            Long revision
    ) {

        requireUser(userId, true);

        PracticeLab lab = requireLab();

        return requireAttempt(
                userId,
                lab.getId(),
                attemptId,
                revision,
                true
        );
    }

    private PracticeLabAttempt requireAttempt(
            Long userId,
            Long labId,
            Long attemptId,
            Long revision,
            boolean activeRequired
    ) {

        PracticeLabAttempt latest = attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        labId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "WinWall attempt not found."
                        )
                );

        if (!Objects.equals(latest.getId(), attemptId)) {

            throw new BusinessException(
                    "The requested attempt is no longer current."
            );
        }

        PracticeLabAttempt attempt = attemptRepository
                .findOwnedAttemptForUpdate(
                        attemptId,
                        userId,
                        labId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "WinWall attempt not found."
                        )
                );

        if (activeRequired && !attempt.isActive()) {

            throw new BusinessException(
                    "The attempt is not active."
            );
        }

        WinWallSession session = decodeSession(attempt);

        if (revision == null
                || session.revision() != revision.longValue()) {

            throw new BusinessException(
                    "Session revision is outdated. Refresh the session."
            );
        }

        return attempt;
    }

    // ==================================================
    // RULE VALIDATION
    // ==================================================

    private int requireRuleIndex(
            List<WinWallRule> rules,
            String ruleId
    ) {

        for (int index = 0; index < rules.size(); index++) {

            if (rules.get(index).id().equals(ruleId)) {

                return index;
            }
        }

        throw new ResourceNotFoundException(
                "Firewall rule not found."
        );
    }

    private void requireEditableRule(WinWallRule rule) {

        if (!rule.id().startsWith("WW-USER-")) {

            throw new BusinessException(
                    "System rules cannot be edited or removed."
            );
        }
    }

    private void requireValidConfiguration(
            WinWallSession session
    ) {

        if (!session.configurationChecked()
                || !WinWallValidator.validate(session).passed()) {

            throw new BusinessException(
                    "Complete and validate the configuration first."
            );
        }
    }
}