package com.cyberrange.backend.match.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.match.dto.CreateMatchRequest;
import com.cyberrange.backend.match.dto.MatchClockResponse;
import com.cyberrange.backend.match.dto.MatchHistoryResponse;
import com.cyberrange.backend.match.dto.MatchLifecycleRequest;
import com.cyberrange.backend.match.dto.MatchResponse;
import com.cyberrange.backend.match.dto.MatchManagementRequest;

import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.entity.MatchStateHistory;

import com.cyberrange.backend.match.enums.MatchAccessRole;
import com.cyberrange.backend.match.enums.MatchDurationMode;
import com.cyberrange.backend.match.enums.MatchStatus;

import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.match.repository.MatchStateHistoryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchApplicationService {

    private final MatchRepository matches;
    private final MatchStateHistoryRepository histories;

    private final MatchLifecycleService lifecycle;
    private final MatchAuthorizationService authorization;
    private final MatchClockService clock;
    private final MatchManagementService management;
    private final MatchSchedulerGate schedulerGate;

    private final com.cyberrange.backend.arena.service.ArenaMatchIntegrationService arenaIntegration;

    private final com.cyberrange.backend.arena.service.ArenaReadinessGuard arenaReadiness;

    public MatchApplicationService(
            MatchRepository matches,
            MatchStateHistoryRepository histories,
            MatchLifecycleService lifecycle,
            MatchAuthorizationService authorization,
            MatchClockService clock,
            MatchManagementService management,
            MatchSchedulerGate schedulerGate,
            com.cyberrange.backend.arena.service.ArenaMatchIntegrationService arenaIntegration,
            com.cyberrange.backend.arena.service.ArenaReadinessGuard arenaReadiness
    ) {
        this.matches = matches;
        this.histories = histories;
        this.lifecycle = lifecycle;
        this.authorization = authorization;
        this.clock = clock;
        this.management = management;
        this.schedulerGate = schedulerGate;
        this.arenaIntegration = arenaIntegration;
        this.arenaReadiness = arenaReadiness;
    }

    // ====================================
    // CREATE MATCH
    // ====================================

    @Transactional
    public MatchResponse create(
            CreateMatchRequest request
    ) {
        schedulerGate.requireReady();
        var actor = authorization.requireManager();

        validateDuration(request);

        Match match = lifecycle.create(
                request.exerciseId(),
                request.durationMode(),
                request.durationSeconds(),
                actor
        );

        MatchAccessRole role =
                authorization.requireMatchAccess(
                        match.getExercise().getId()
                );

        return toResponse(match, role);
    }

    // ====================================
    // LIST MATCHES
    // ====================================

    @Transactional(readOnly = true)
    public Page<MatchResponse> list(
            MatchStatus status,
            int page,
            int size
    ) {
        schedulerGate.requireReady();
        return list(status, false, page, size);
    }

    @Transactional(readOnly = true)
    public Page<MatchResponse> list(
            MatchStatus status,
            boolean archived,
            int page,
            int size
    ) {
        schedulerGate.requireReady();
        var actor = authorization.requireManager();

        MatchAccessRole role =
                "ADMIN".equals(actor.getRole().getName())
                        ? MatchAccessRole.ADMIN
                        : MatchAccessRole.INSTRUCTOR;

        PageRequest pageable = pageRequest(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"
                )
        );

        Page<Match> result;

        if (archived) {
            result = status == null
                    ? matches.findByArchivedAtIsNotNull(pageable)
                    : matches.findByStatusAndArchivedAtIsNotNull(
                            status, pageable
                    );
        } else {
            result = status == null
                    ? matches.findByArchivedAtIsNull(pageable)
                    : matches.findByStatusAndArchivedAtIsNull(
                            status, pageable
                    );
        }

        return result.map(match -> toResponse(match, role));
    }

    // ====================================
    // GET MATCH DETAILS
    // ====================================

    @Transactional(readOnly = true)
    public MatchResponse get(Long matchId) {
        schedulerGate.requireReady();

        Match match = requireMatch(matchId);

        MatchAccessRole role =
                authorization.requireMatchAccess(
                        match.getExercise().getId()
                );

        return toResponse(match, role);
    }

    // ====================================
    // GET MATCH CLOCK
    // ====================================

    @Transactional(readOnly = true)
    public MatchClockResponse getClock(Long matchId) {
        schedulerGate.requireReady();

        Match match = requireMatch(matchId);

        authorization.requireMatchAccess(
                match.getExercise().getId()
        );

        var snapshot = clock.snapshot(match);

        return new MatchClockResponse(
                match.getId(),
                match.getStatus(),
                match.getRevision(),
                snapshot.elapsedMillis(),
                snapshot.remainingMillis(),
                snapshot.running(),
                snapshot.serverTime()
        );
    }

    // ====================================
    // GET MATCH STATE HISTORY
    // ====================================

    @Transactional(readOnly = true)
    public Page<MatchHistoryResponse> getHistory(
            Long matchId,
            int page,
            int size
    ) {
        schedulerGate.requireReady();
        Match match = requireMatch(matchId);

        MatchAccessRole role =
                authorization.requireMatchAccess(
                        match.getExercise().getId()
                );

        if (!role.canObserve()) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Match history access denied"
            );
        }

        PageRequest pageable = pageRequest(
                page,
                size,
                Sort.unsorted()
        );

        return histories
                .findByMatch_IdOrderByMatchRevisionAsc(
                        matchId,
                        pageable
                )
                .map(history -> toHistoryResponse(
                        history,
                        role.canManage()
                ));
    }

    // ====================================
    // CHANGE MATCH LIFECYCLE
    // ====================================

    @Transactional
    public MatchResponse changeLifecycle(
            Long matchId,
            MatchLifecycleRequest request
    ) {
        schedulerGate.requireReady();
        var actor = authorization.requireManager();

        switch (request.action()) {
            case PREPARE, START, PAUSE,
                 RESUME, FINISH, REVIEW, CANCEL -> {
                // Public management actions.
            }

            default -> throw new BusinessException(
                    "This action is not available through the public API"
            );
        }

        Match match = lifecycle.change(
                matchId,
                request.action(),
                request.expectedRevision(),
                actor,
                request.reason()
        );

        MatchAccessRole role =
                authorization.requireMatchAccess(
                        match.getExercise().getId()
                );

        return toResponse(match, role);
    }

    // ====================================
    // VALIDATION
    // ====================================

    @Transactional
    public MatchResponse confirmArena(
            Long matchId,
            com.cyberrange.backend.match.dto.ArenaConfirmationRequest request,
            boolean ready,
            com.cyberrange.backend.runtime.RuntimeStatusService runtime
    ) {
        schedulerGate.requireReady();

        var actor = authorization.requireManager();

        if (!request.confirmed()) {
            throw new BusinessException(
                    "Explicit arena confirmation is required"
            );
        }

        String reason = request.reason().trim();

        if (ready && arenaIntegration.supports(
                requireMatch(matchId))) {

            arenaReadiness.requireReady(matchId);

            reason = "Dedicated simulated Arena health verified; manually confirmed: "
                    + reason;

        } else if (ready) {

            var snapshot = runtime.refresh();

            if (!snapshot.managed()
                    || !snapshot.manualRefreshAvailable()
                    || snapshot.trainingEnvironmentStatus()
                        != com.cyberrange.backend.runtime.TrainingEnvironmentStatus.AVAILABLE
                    || snapshot.trainingEnvironmentCheckedAt() == null
                    || snapshot.trainingEnvironmentCheckedAt()
                        .isBefore(java.time.Instant.now().minusSeconds(30))) {

                throw new BusinessException(
                        "Training environment preflight is unavailable or failed"
                );
            }

            reason = "General preflight passed; arena manually confirmed: "
                    + reason;
        } else {
            reason = "Arena cleanup manually confirmed: " + reason;
        }

        Match match = lifecycle.confirmArena(
                matchId,
                request.expectedRevision(),
                ready,
                actor,
                reason
        );

        MatchAccessRole role =
                authorization.requireMatchAccess(
                        match.getExercise().getId()
                );

        return toResponse(match, role);
    }

    private Match requireMatch(Long matchId) {

        if (matchId == null || matchId <= 0) {
            throw new BusinessException(
                    "Invalid match ID"
            );
        }

        return matches.findById(matchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match not found"
                        )
                );
    }

    private void validateDuration(
            CreateMatchRequest request
    ) {
        Long seconds = request.durationSeconds();

        if (request.durationMode() == MatchDurationMode.FIXED) {

            if (seconds == null
                    || seconds <= 0
                    || seconds > Long.MAX_VALUE / 1000L) {

                throw new BusinessException(
                        "FIXED duration requires valid positive seconds"
                );
            }

        } else if (request.durationMode()
                == MatchDurationMode.UNLIMITED) {

            if (seconds != null) {
                throw new BusinessException(
                        "UNLIMITED duration cannot specify seconds"
                );
            }

        } else {
            throw new BusinessException(
                    "Invalid match duration mode"
            );
        }
    }

    private PageRequest pageRequest(
            int page,
            int size,
            Sort sort
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(
                    "Invalid pagination parameters"
            );
        }

        return PageRequest.of(page, size, sort);
    }

    // ====================================
    // DTO MAPPING
    // ====================================

    private MatchResponse toResponse(
            Match match,
            MatchAccessRole role
    ) {
        var snapshot = clock.snapshot(match);

        return new MatchResponse(
                match.getId(),
                match.getExercise().getId(),
                match.getExercise().getName(),

                match.getStatus(),
                role,

                match.getDurationMode(),
                match.getDurationSeconds(),

                snapshot.elapsedMillis(),
                snapshot.remainingMillis(),

                snapshot.running(),
                match.isArenaReserved(),

                match.getStartedAt(),
                match.getFinishedAt(),
                match.getReviewedAt(),

                match.getFinishReason(),

                match.getRevision(),

                match.getCreatedAt(),
                match.getUpdatedAt(),
                snapshot.serverTime(),

                match.isArchived(),
                match.getArchivedAt(),
                role.canManage()
                        ? match.getArchivedBy()
                        : null,
                role.canManage()
                        ? match.getArchiveReason()
                        : null
        );
    }

    private MatchHistoryResponse toHistoryResponse(
            MatchStateHistory history,
            boolean includeManagementDetails
    ) {
        Long actorId =
                includeManagementDetails
                        && history.getPerformedBy() != null
                        ? history.getPerformedBy().getId()
                        : null;

        return new MatchHistoryResponse(
                history.getId(),
                history.getMatch().getId(),

                history.getPreviousStatus(),
                history.getNewStatus(),

                history.getAction(),

                actorId,
                includeManagementDetails
                        ? history.getReason()
                        : null,

                history.getMatchRevision(),

                history.getCreatedAt()
        );
    }

    // ====================================
    // MY MATCHES - STUDENT
    // ====================================

    @Transactional(readOnly = true)
    public Page<MatchResponse> listMyMatches(
            int page,
            int size
    ) {
        schedulerGate.requireReady();
        var user = authorization.requireCurrentUser();

        if (!"STUDENT".equals(
                user.getRole().getName()
        )) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "My Matches is available to students only"
            );
        }

        PageRequest pageable = pageRequest(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"
                )
        );

        return matches.findMyMatches(
                user.getId(),
                pageable
        ).map(match -> {

            MatchAccessRole role =
                    authorization.requireMatchAccess(
                            match.getExercise().getId()
                    );

            return toResponse(match, role);
        });
    }


    // ====================================
    // ADMIN MATCH MANAGEMENT
    // ====================================

    @Transactional
    public MatchResponse archive(
            Long matchId,
            MatchManagementRequest request
    ) {
        schedulerGate.requireReady();
        authorization.requireAdmin();

        Match match = management.archive(
                matchId,
                request
        );

        return toResponse(
                match,
                MatchAccessRole.ADMIN
        );
    }

    @Transactional
    public MatchResponse restore(
            Long matchId,
            MatchManagementRequest request
    ) {
        schedulerGate.requireReady();
        authorization.requireAdmin();

        Match match = management.restore(
                matchId,
                request
        );

        return toResponse(
                match,
                MatchAccessRole.ADMIN
        );
    }

    @Transactional
    public void delete(
            Long matchId,
            MatchManagementRequest request
    ) {
        schedulerGate.requireReady();
        authorization.requireAdmin();

        management.delete(
                matchId,
                request
        );
    }

}
