package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.dto.ArenaStatusResponse;
import com.cyberrange.backend.arena.enums.ArenaStatus;
import com.cyberrange.backend.arena.health.ArenaHealthSnapshot;
import com.cyberrange.backend.arena.health.ArenaComponentHealth;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.match.service.MatchAuthorizationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Service
public class ArenaApplicationService {

    private final MatchRepository matches;
    private final MatchAuthorizationService authorization;
    private final ArenaLifecycleService lifecycle;
    private final JsonMapper json;

    @org.springframework.beans.factory.annotation.Autowired
    private ArenaMatchIntegrationService integration;

    public ArenaApplicationService(
            MatchRepository matches,
            MatchAuthorizationService authorization,
            ArenaLifecycleService lifecycle,
            JsonMapper json
    ) {
        this.matches = matches;
        this.authorization = authorization;
        this.lifecycle = lifecycle;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public ArenaStatusResponse getStatus(Long matchId) {

        authorization.requireCurrentUser();

        if (matchId == null || matchId <= 0) {
            throw new BusinessException(
                    "Invalid match ID");
        }

        var match = matches.findById(matchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match not found"));

        Long exerciseId = match.getExercise().getId();

        var access = authorization.requireMatchAccess(
                exerciseId
        );

        if (!integration.supports(match)) {
            return new ArenaStatusResponse(
                    matchId,
                    exerciseId,
                    null,
                    ArenaStatus.NOT_PREPARED,
                    match.isArenaReserved(),
                    false,
                    null,
                    List.of(),
                    "Arena is not enabled for this match"
            );
        }

        var optional = lifecycle.find(matchId);

        if (optional.isEmpty()) {
            return new ArenaStatusResponse(
                    matchId,
                    exerciseId,
                    null,
                    ArenaStatus.NOT_PREPARED,
                    match.isArenaReserved(),
                    false,
                    null,
                    List.of(),
                    "Arena has not been prepared"
            );
        }

        var session = optional.get();

        boolean ready = match.isArenaReserved()
                && lifecycle.isReady(matchId);

        ArenaStatus status = session.status();

        if (status == ArenaStatus.READY && !ready) {
            status = ArenaStatus.DEGRADED;
        }

        List<ArenaComponentHealth> components =
                List.of();

        if (session.health() != null) {
            var snapshot = json.treeToValue(
                    session.health(),
                    ArenaHealthSnapshot.class
            );

            if (snapshot.matchId() != matchId) {
                throw new BusinessException(
                        "Invalid stored Arena health");
            }

            components = snapshot.components()
                    .stream()
                    .map(component ->
                            new ArenaComponentHealth(
                                    component.component(),
                                    component.status(),
                                    component.required(),
                                    component.checkedAt(),
                                    null
                            ))
                    .toList();
        }

        // Detailed component telemetry is restricted
        // to management and observation roles.
        if (!access.canObserve()) {
            components = List.of();
        }

        return new ArenaStatusResponse(
                matchId,
                exerciseId,
                session.arenaType(),
                status,
                match.isArenaReserved(),
                ready,
                session.heartbeatAt(),
                components,
                message(status)
        );
    }

    private String message(ArenaStatus status) {
        return switch (status) {
            case NOT_PREPARED ->
                    "Arena has not been prepared";
            case PREPARING ->
                    "Arena preparation is in progress";
            case READY ->
                    "Arena is ready";
            case DEGRADED ->
                    "Arena health requires attention";
            case RELEASING ->
                    "Arena release is in progress";
            case RELEASED ->
                    "Arena has been released";
            case ERROR ->
                    "Arena requires operator attention";
        };
    }
}
