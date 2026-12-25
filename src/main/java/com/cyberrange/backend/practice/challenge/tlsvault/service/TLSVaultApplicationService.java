package com.cyberrange.backend.practice.challenge.tlsvault.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.function.Predicate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cyberrange.backend.common.exception.BusinessException;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;
import com.cyberrange.backend.practice.repository.PracticeLabProgressRepository;

import com.cyberrange.backend.practice.challenge.tlsvault.dataset.TLSVaultDataset;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultSession;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.Mission;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.MissionStatus;

import com.cyberrange.backend.practice.challenge.tlsvault.dto.TLSVaultRequests.*;

@Service
@Transactional
public class TLSVaultApplicationService {

    private final TLSVaultAttemptService attempts;
    private final TLSVaultSessionCodec codec;
    private final TLSVaultSessionMapper mapper;
    private final TLSVaultMissionValidator validator;
    private final TLSVaultMissionEngine engine;

    private final PracticeLabAttemptRepository attemptRepository;
    private final PracticeLabProgressRepository progressRepository;

    public TLSVaultApplicationService(
            TLSVaultAttemptService attempts,
            TLSVaultSessionCodec codec,
            TLSVaultSessionMapper mapper,
            TLSVaultMissionValidator validator,
            TLSVaultMissionEngine engine,
            PracticeLabAttemptRepository attemptRepository,
            PracticeLabProgressRepository progressRepository
    ) {
        this.attempts = attempts;
        this.codec = codec;
        this.mapper = mapper;
        this.validator = validator;
        this.engine = engine;
        this.attemptRepository = attemptRepository;
        this.progressRepository = progressRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> current(Long userId) {

        return attempts.getCurrentAttempt(userId)
                .map(this::response)
                .orElseGet(() -> Map.of(
                        "status", "NOT_STARTED",
                        "totalScore", 0,
                        "maxScore", 100,
                        "totalMissions", 3,
                        "completedMissions", 0,
                        "simulated", true,
                        "theme", "LIGHT"
                ));
    }

    public Map<String, Object> start(Long userId) {
        return response(attempts.start(userId));
    }

    public Map<String, Object> reset(
            Long userId,
            AttemptRequest request
    ) {
        return response(attempts.reset(
                userId,
                request.attemptId(),
                request.revision()
        ));
    }

    public Map<String, Object> submitProtocol(
            Long userId,
            ProtocolSubmission request
    ) {
        return submit(
                userId,
                request.attemptId(),
                request.revision(),
                Mission.HTTPS_ANALYSIS,
                dataset -> validator.validateProtocol(
                        dataset, request.answer()
                )
        );
    }

    public Map<String, Object> submitCrypto(
            Long userId,
            CryptoSubmission request
    ) {
        return submit(
                userId,
                request.attemptId(),
                request.revision(),
                Mission.CRYPTOGRAPHIC_RECOVERY,
                dataset -> validator.validateCrypto(
                        dataset, request.answer()
                )
        );
    }

    public Map<String, Object> submitPolicy(
            Long userId,
            PolicySubmission request
    ) {
        return submit(
                userId,
                request.attemptId(),
                request.revision(),
                Mission.SECURE_COMMUNICATION,
                dataset -> validator.validatePolicy(
                        dataset, request.answer()
                )
        );
    }

    public Map<String, Object> useHint(
            Long userId,
            Mission mission,
            HintRequest request
    ) {
        var attempt =
                attempts.requireActiveAttemptForUpdate(
                        userId,
                        request.attemptId(),
                        request.revision()
                );

        var session = codec.decode(attempt.getResultData());

        requireActiveMission(session.state(), mission);

        TLSVaultAttemptState nextState;

        try {
            nextState = engine.useHint(
                    session.state(),
                    mission,
                    request.level()
            );

        } catch (IllegalArgumentException
                 | IllegalStateException exception) {

            throw new BusinessException(
                    "Hint unavailable. Unlock earlier hints first."
            );
        }

        var nextSession = session.withState(nextState);

        if (!nextSession.equals(session)) {
            attempt.updateResultData(codec.encode(nextSession));
            attemptRepository.save(attempt);
        }

        return mapper.toResponse(attempt, nextSession);
    }

    private Map<String, Object> submit(
            Long userId,
            Long attemptId,
            Long revision,
            Mission mission,
            Predicate<TLSVaultDataset> validation
    ) {
        var attempt =
                attempts.requireActiveAttemptForUpdate(
                        userId,
                        attemptId,
                        revision
                );

        var session = codec.decode(attempt.getResultData());

        requireActiveMission(session.state(), mission);

        boolean correct = validation.test(session.dataset());

        var nextState = engine.submit(
                session.state(),
                mission,
                correct
        );

        var nextSession = session.withState(nextState);

        if (nextState.completed()) {

            BigDecimal score =
                    BigDecimal.valueOf(nextState.totalScore());

            attempt.complete(
                    score,
                    codec.encode(nextSession)
            );

            var progress =
                    progressRepository.findProgressForUpdate(
                            userId,
                            attempt.getLab().getId()
                    ).orElseThrow(() ->
                            new IllegalStateException(
                                    "TLSVault progress is missing."
                            )
                    );

            progress.registerCompletion(
                    score,
                    attempt.getCompletedAt()
            );

            progressRepository.save(progress);

        } else {
            attempt.updateResultData(
                    codec.encode(nextSession)
            );
        }

        attemptRepository.saveAndFlush(attempt);

        return Map.of(
                "correct", correct,
                "message", correct
                        ? "Mission completed successfully."
                        : "Review your answer and try again.",
                "session", mapper.toResponse(
                        attempt,
                        nextSession
                )
        );
    }

    private void requireActiveMission(
            TLSVaultAttemptState state,
            Mission mission
    ) {
        var status =
                state.missions()
                     .get(mission.ordinal())
                     .status();

        if (status == MissionStatus.LOCKED
                || status == MissionStatus.COMPLETED) {

            throw new BusinessException(
                    "Mission is not active."
            );
        }
    }

    private Map<String, Object> response(
            PracticeLabAttempt attempt
    ) {
        return mapper.toResponse(
                attempt,
                codec.decode(attempt.getResultData())
        );
    }
}
