package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.dto.ArenaScenarioDispatchRequest;
import com.cyberrange.backend.arena.dto.ArenaTelemetryReceipt;
import com.cyberrange.backend.arena.scenario.ArenaScenarioDefinition;
import com.cyberrange.backend.arena.scenario.ArenaScenarioService;
import com.cyberrange.backend.arena.enums.ArenaType;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.match.service.MatchAuthorizationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArenaScenarioDispatchService {

    private final MatchAuthorizationService authorization;
    private final MatchRepository matches;
    private final ArenaMatchIntegrationService integration;
    private final ArenaScenarioService scenarios;
    private final ArenaTelemetryPersistenceService persistence;

    public ArenaScenarioDispatchService(
            MatchAuthorizationService authorization,
            MatchRepository matches,
            ArenaMatchIntegrationService integration,
            ArenaScenarioService scenarios,
            ArenaTelemetryPersistenceService persistence
    ) {
        this.authorization = authorization;
        this.matches = matches;
        this.integration = integration;
        this.scenarios = scenarios;
        this.persistence = persistence;
    }

    @Transactional(readOnly = true)
    public List<ArenaScenarioDefinition> list(
            Long matchId
    ) {
        authorization.requireManager();

        var match = matches.findById(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Match not found"));

        if (!integration.supports(match)) {
            throw new BusinessException(
                    "Arena is not enabled for this match");
        }

        return scenarios.list(ArenaType.SSH);
    }

    @Transactional
    public List<ArenaTelemetryReceipt> dispatch(
            Long matchId,
            ArenaScenarioDispatchRequest request
    ) {
        authorization.requireManager();

        if (request == null
                || request.scenarioCode() == null
                || request.scenarioCode().isBlank()
                || request.sequence() == null
                || request.sequence() < 0) {
            throw new BusinessException(
                    "Invalid scenario dispatch request");
        }

        return persistence.generateAndPersist(
                matchId,
                request.scenarioCode(),
                request.sequence()
        );
    }
}
