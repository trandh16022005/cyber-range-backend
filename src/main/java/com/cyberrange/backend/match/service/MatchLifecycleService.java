package com.cyberrange.backend.match.service;

import com.cyberrange.backend.arena.service.ArenaMatchIntegrationService;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.competition.service.MatchScoreInitializationService;
import com.cyberrange.backend.competition.service.MatchResultFinalizationService;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;
import com.cyberrange.backend.exercise.entity.Exercise;
import com.cyberrange.backend.exercise.repository.ExerciseRepository;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchAction;
import com.cyberrange.backend.match.enums.MatchDurationMode;
import com.cyberrange.backend.match.enums.MatchFinishReason;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.user.entity.User;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;

@Service
public class MatchLifecycleService {

    private final ArenaMatchIntegrationService arenaIntegration;

    private final MatchRepository matches;
    private final ExerciseRepository exercises;
    private final MatchClockService clock;
    private final MatchReservationService reservations;
    private final MatchHistoryService history;
    private final MatchExerciseProjectionService projection;
    private final MatchAuthorizationService authorization;
    private final MatchTeamValidationService teamValidation;
    private final MatchClockCheckpointService checkpoints;
    private final MatchSchedulerGate schedulerGate;
    private final MatchScoreInitializationService competitionInitialization;
    private final MatchResultFinalizationService competitionFinalization;

    public MatchLifecycleService(
            ArenaMatchIntegrationService arenaIntegration,
            MatchRepository matches,
            ExerciseRepository exercises,
            MatchClockService clock,
            MatchReservationService reservations,
            MatchHistoryService history,
            MatchExerciseProjectionService projection,
            MatchAuthorizationService authorization,
            MatchTeamValidationService teamValidation,
            MatchClockCheckpointService checkpoints,
            MatchSchedulerGate schedulerGate,
            MatchScoreInitializationService competitionInitialization,
            MatchResultFinalizationService competitionFinalization
    ) {
        this.matches = matches;
        this.arenaIntegration = arenaIntegration;
        this.exercises = exercises;
        this.clock = clock;
        this.reservations = reservations;
        this.history = history;
        this.projection = projection;
        this.authorization = authorization;
        this.teamValidation = teamValidation;
        this.checkpoints = checkpoints;
        this.schedulerGate = schedulerGate;
        this.competitionInitialization = competitionInitialization;
        this.competitionFinalization = competitionFinalization;
    }

    @Transactional
    public Match create(
            Long exerciseId,
            MatchDurationMode durationMode,
            Long durationSeconds,
            User actor
    ) {
        schedulerGate.requireReady();
        actor = requireManagerActor(actor);

        Exercise exercise = lockExercise(exerciseId);

        if (!"CREATED".equals(exercise.getStatus())) {
            throw new BusinessException(
                    "Exercise must be in CREATED status"
            );
        }

        if (matches.existsByExercise_Id(exerciseId)) {
            throw new BusinessException(
                    "Exercise already has a match"
            );
        }

        validateConfiguration(exercise);

        Instant now = clock.now();

        Match match = new Match(
                exercise,
                durationMode,
                durationSeconds,
                now
        );

        matches.saveAndFlush(match);

        history.record(
                match,
                null,
                MatchAction.CREATE,
                actor,
                null,
                now
        );

        return match;
    }

    @Transactional
    public Match change(
            Long matchId,
            MatchAction action,
            long expectedRevision,
            User actor,
            String reason
    ) {
        schedulerGate.requireReady();

        Objects.requireNonNull(action);
        actor = requireManagerActor(actor);

        if (action == MatchAction.CREATE
                || action == MatchAction.MARK_READY
                || action == MatchAction.TIME_EXPIRED
                || action == MatchAction.RELEASE_ARENA) {
            throw new BusinessException(
                    "Action is reserved for internal lifecycle processing"
            );
        }

        Match match = lockMatch(matchId);

        if (match.getRevision() != expectedRevision) {
            throw new BusinessException(
                    "Match revision changed. Refresh and retry."
            );
        }

        Instant now = clock.nowFor(match);

        if (match.getStatus() == MatchStatus.RUNNING
                && clock.isExpired(match, now)) {
            return apply(
                    match,
                    MatchAction.TIME_EXPIRED,
                    null,
                    "Configured duration elapsed",
                    now
            );
        }

        return apply(
                match,
                action,
                actor,
                reason,
                now
        );
    }

    @Transactional
    public Match markReady(
            Long matchId,
            long expectedRevision,
            String reason
    ) {
        schedulerGate.requireReady();
        Match match = lockMatch(matchId);

        requireRevision(match, expectedRevision);

        return apply(
                match,
                MatchAction.MARK_READY,
                null,
                reason,
                clock.nowFor(match)
        );
    }

    @Transactional
    public Match releaseArena(
            Long matchId,
            long expectedRevision,
            String reason
    ) {
        schedulerGate.requireReady();
        Match match = lockMatch(matchId);

        requireRevision(match, expectedRevision);

        if (match.getStatus() != MatchStatus.FINISHED
                && match.getStatus() != MatchStatus.CANCELLED) {

            throw new BusinessException(
                    "Match status does not allow arena release"
            );
        }

        if (!match.isArenaReserved()) {
            return match;
        }

        return apply(
                match,
                MatchAction.RELEASE_ARENA,
                null,
                reason,
                clock.nowFor(match)
        );
    }

    @Transactional
    public void expireIfDue(Long matchId) {
        schedulerGate.requireReady();
        Match match = lockMatch(matchId);

        Instant now = clock.nowFor(match);

        if (match.getStatus() != MatchStatus.RUNNING
                || !clock.isExpired(match, now)) {
            return;
        }

        apply(
                match,
                MatchAction.TIME_EXPIRED,
                null,
                "Configured duration elapsed",
                now
        );
    }

    @Transactional
    public Match confirmArena(
            Long matchId,
            long expectedRevision,
            boolean ready,
            User actor,
            String reason
    ) {
        schedulerGate.requireReady();

        actor = requireManagerActor(actor);

        Match match = lockMatch(matchId);

        requireRevision(match, expectedRevision);

        if (match.isArchived()) {
            throw new BusinessException(
                    "Archived match cannot be modified"
            );
        }

        if (reason == null || reason.isBlank()) {
            throw new BusinessException(
                    "Arena confirmation reason is required"
            );
        }

        if (ready) {
            validateConfiguration(match.getExercise());
            teamValidation.validate(match.getExercise().getId());
            reservations.requireReserved(match);
        } else {
            if (match.getStatus() != MatchStatus.FINISHED
                    && match.getStatus() != MatchStatus.CANCELLED) {
                throw new BusinessException(
                        "Match status does not allow arena release"
                );
            }

            reservations.requireReserved(match);
        }

        return apply(
                match,
                ready
                        ? MatchAction.MARK_READY
                        : MatchAction.RELEASE_ARENA,
                actor,
                reason,
                clock.nowFor(match)
        );
    }

    private Match apply(
            Match match,
            MatchAction action,
            User actor,
            String reason,
            Instant now
    ) {
        if (match.isArchived()) {
            throw new BusinessException(
                    "Restore archived match before changing lifecycle"
            );
        }

        MatchStatus previous = match.getStatus();
        MatchStatus next = nextStatus(previous, action);

        long elapsed = clock.elapsedMillis(match, now);

        Instant runningSince = match.getRunningSince();
        Instant startedAt = match.getStartedAt();
        Instant finishedAt = match.getFinishedAt();
        Instant reviewedAt = match.getReviewedAt();

        MatchFinishReason finishReason =
                match.getFinishReason();

        boolean reserved = match.isArenaReserved();

        switch (action) {

            case PREPARE -> {
                validateConfiguration(match.getExercise());
                teamValidation.validate(match.getExercise().getId());
                reservations.requireAvailable(match);
                reserved = true;
            }

            case MARK_READY -> {
                reservations.requireReserved(match);
            }

            case START -> {
                validateConfiguration(match.getExercise());
                teamValidation.validate(match.getExercise().getId());
                reservations.requireReserved(match);

                competitionInitialization.initializeIfConfigured(match.getId());

                startedAt = now;
                runningSince = now;
            }

            case PAUSE -> {
                runningSince = null;
            }

            case RESUME -> {
                validateConfiguration(match.getExercise());
                teamValidation.validate(match.getExercise().getId());
                reservations.requireReserved(match);

                if (clock.isExpired(match, now)) {
                    throw new BusinessException(
                            "Match duration already elapsed"
                    );
                }

                runningSince = now;
            }

            case FINISH -> {
                runningSince = null;
                finishedAt = now;
                finishReason = MatchFinishReason.MANUAL;
            }

            case TIME_EXPIRED -> {
                if (!clock.isExpired(match, now)) {
                    throw new BusinessException(
                            "Match duration has not elapsed"
                    );
                }

                elapsed = Objects.requireNonNull(
                        match.getDurationMillis()
                );

                runningSince = null;
                finishedAt = now;
                finishReason = MatchFinishReason.TIME_EXPIRED;
            }

            case CANCEL -> {
                // A match cancelled before START normally
                // has no competition score or rule snapshots.
                runningSince = null;
                finishedAt = now;
                finishReason = MatchFinishReason.CANCELLED;
            }

            case RELEASE_ARENA -> {
                reservations.requireReserved(match);
                reserved = false;
            }

            case REVIEW -> {
                reservations.requireReleased(match);
                reviewedAt = now;
            }

            case CREATE -> throw new BusinessException(
                    "Use match creation service"
            );
        }

        arenaIntegration.beforeTransition(match, action);

        match.updateLifecycle(
                next,
                elapsed,
                runningSince,
                startedAt,
                finishedAt,
                reviewedAt,
                finishReason,
                reserved,
                now
        );

        projection.synchronize(match, now);

        try {
            matches.saveAndFlush(match);

            if (match.getStatus() == MatchStatus.RUNNING) {
                checkpoints.initialize(match, now);
            } else {
                checkpoints.clear(match);
            }
        } catch (DataIntegrityViolationException exception) {
            if (isArenaReservationConflict(exception)) {
                throw new BusinessException(
                        "Another match reserves the arena"
                );
            }

            throw exception;
        }

        if (action == MatchAction.FINISH
                || action == MatchAction.TIME_EXPIRED
                || action == MatchAction.CANCEL) {

            if (competitionInitialization.isInitialized(match.getId())) {
                competitionFinalization.finalizeResult(match.getId());
            }
        }

        history.record(
                match,
                previous,
                action,
                actor,
                reason,
                now
        );

        return match;
    }

    private MatchStatus nextStatus(
            MatchStatus current,
            MatchAction action
    ) {
        return switch (action) {

            case PREPARE ->
                    requireState(
                            current,
                            MatchStatus.CREATED,
                            MatchStatus.PREPARING
                    );

            case MARK_READY ->
                    requireState(
                            current,
                            MatchStatus.PREPARING,
                            MatchStatus.READY
                    );

            case START ->
                    requireState(
                            current,
                            MatchStatus.READY,
                            MatchStatus.RUNNING
                    );

            case PAUSE ->
                    requireState(
                            current,
                            MatchStatus.RUNNING,
                            MatchStatus.PAUSED
                    );

            case RESUME ->
                    requireState(
                            current,
                            MatchStatus.PAUSED,
                            MatchStatus.RUNNING
                    );

            case FINISH -> {
                if (current != MatchStatus.RUNNING
                        && current != MatchStatus.PAUSED) {
                    throw invalidTransition(current, action);
                }

                yield MatchStatus.FINISHED;
            }

            case TIME_EXPIRED ->
                    requireState(
                            current,
                            MatchStatus.RUNNING,
                            MatchStatus.FINISHED
                    );

            case CANCEL -> {
                if (current != MatchStatus.CREATED
                        && current != MatchStatus.PREPARING
                        && current != MatchStatus.READY) {
                    throw invalidTransition(current, action);
                }

                yield MatchStatus.CANCELLED;
            }

            case RELEASE_ARENA -> {
                if (current != MatchStatus.FINISHED
                        && current != MatchStatus.CANCELLED) {
                    throw invalidTransition(current, action);
                }

                yield current;
            }

            case REVIEW ->
                    requireState(
                            current,
                            MatchStatus.FINISHED,
                            MatchStatus.REVIEWED
                    );

            case CREATE ->
                    throw invalidTransition(current, action);
        };
    }

    private MatchStatus requireState(
            MatchStatus current,
            MatchStatus expected,
            MatchStatus target
    ) {
        if (current != expected) {
            throw new BusinessException(
                    "Expected " + expected
                            + " but match is " + current
            );
        }

        return target;
    }

    private BusinessException invalidTransition(
            MatchStatus status,
            MatchAction action
    ) {
        return new BusinessException(
                "Action " + action
                        + " is invalid for match status " + status
        );
    }

    private Exercise lockExercise(Long exerciseId) {
        return exercises.findByIdForUpdate(exerciseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Exercise not found"
                        )
                );
    }

    private Match lockMatch(Long matchId) {

        // Resolve the parent ID without loading a managed Match.
        Long exerciseId = matches.findExerciseIdByMatchId(matchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match not found"
                        )
                );

        // Consistent lock order: Exercise, then Match.
        lockExercise(exerciseId);

        return matches.findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match not found"
                        )
                );
    }

    private void requireRevision(
            Match match,
            long expectedRevision
    ) {
        if (match.getRevision() != expectedRevision) {
            throw new BusinessException(
                    "Match revision changed. Refresh and retry."
            );
        }
    }

    private void validateConfiguration(Exercise exercise) {

        if (!"PUBLISHED".equals(
                exercise.getScenario().getStatus()
        )) {
            throw new BusinessException(
                    "Match requires a published scenario"
            );
        }

        if (!"ACTIVE".equals(
                exercise.getCyberRange().getStatus()
        )) {
            throw new BusinessException(
                    "Match requires an active cyber range"
            );
        }
    }

    private boolean isArenaReservationConflict(
            Throwable exception
    ) {
        Throwable current = exception;

        while (current != null) {
            if (current instanceof
                    org.hibernate.exception.ConstraintViolationException violation) {

                return "uq_matches_arena_reserved"
                        .equals(violation.getConstraintName());
            }

            current = current.getCause();
        }

        return false;
    }

    private User requireManagerActor(User suppliedActor) {

        User authenticatedActor =
                authorization.requireManager();

        if (suppliedActor == null
                || !authenticatedActor.getId().equals(
                        suppliedActor.getId()
                )) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Match actor does not match authenticated user"
            );
        }

        return authenticatedActor;
    }


    @Transactional
    public void recoverAfterRestart(Long matchId) {

        if (schedulerGate.isReady()) {
            throw new IllegalStateException(
                    "Startup recovery is already complete"
            );
        }

        Match match = lockMatch(matchId);

        if (match.getStatus() != MatchStatus.RUNNING) {
            return;
        }

        if (match.isArchived()) {
            throw new IllegalStateException(
                    "Archived match cannot be running"
            );
        }

        reservations.requireReserved(match);

        Instant now = clock.nowFor(match);

        // Recover only persisted competition time.
        // Never calculate elapsed time using the
        // current wall clock during startup recovery.

        long elapsed = checkpoints.recoverElapsed(match);

        Long durationMillis = match.getDurationMillis();

        boolean expired =
                durationMillis != null
                        && elapsed >= durationMillis;

        if (expired) {
            elapsed = durationMillis;
        }

        MatchStatus previous = match.getStatus();

        MatchStatus recoveredStatus = expired
                ? MatchStatus.FINISHED
                : MatchStatus.PAUSED;

        MatchAction recoveryAction = expired
                ? MatchAction.TIME_EXPIRED
                : MatchAction.PAUSE;

        MatchFinishReason finishReason = expired
                ? MatchFinishReason.TIME_EXPIRED
                : null;

        String reason = expired
                ? "Recovered checkpoint reached configured duration"
                : "Recovered from persistent clock checkpoint";

        match.updateLifecycle(
                recoveredStatus,
                elapsed,
                null,
                match.getStartedAt(),
                expired ? now : null,
                null,
                finishReason,
                match.isArenaReserved(),
                now
        );

        // Match, Exercise, checkpoint cleanup and
        // lifecycle history share one transaction.

        projection.synchronize(match, now);

        matches.saveAndFlush(match);

        checkpoints.clear(match);

        if (expired
                && competitionInitialization.isInitialized(
                        match.getId()
                )) {
            competitionFinalization.finalizeResult(
                    match.getId()
            );
        }

        history.record(
                match,
                previous,
                recoveryAction,
                null,
                reason,
                now
        );
    }

    @Transactional
    public void persistClockCheckpoint(Long matchId) {

        schedulerGate.requireReady();

        Match match = lockMatch(matchId);

        if (match.getStatus() != MatchStatus.RUNNING
                || match.isArchived()) {
            return;
        }

        Instant now = clock.nowFor(match);

        if (clock.isExpired(match, now)) {

            apply(
                    match,
                    MatchAction.TIME_EXPIRED,
                    null,
                    "Configured duration elapsed",
                    now
            );

            return;
        }

        checkpoints.persist(match, now);
    }

}
