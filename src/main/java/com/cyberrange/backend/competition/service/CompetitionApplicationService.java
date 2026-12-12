package com.cyberrange.backend.competition.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.response.PageResponse;
import com.cyberrange.backend.competition.dto.*;
import com.cyberrange.backend.competition.entity.MatchScoringRule;
import com.cyberrange.backend.competition.repository.*;
import com.cyberrange.backend.event.repository.EventRepository;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.match.service.MatchAuthorizationService;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CompetitionApplicationService {

    private final MatchRepository matches;
    private final MatchScoreRepository scores;
    private final MatchScoringRuleRepository rules;
    private final MatchScoreLedgerRepository ledger;
    private final MatchResultRepository results;
    private final MatchAuthorizationService authorization;
    private final EventRepository events;
    private final ScoreTransactionService transactions;

    @org.springframework.beans.factory.annotation.Autowired
    private com.cyberrange.backend.arena.service.ArenaMatchIntegrationService arenaIntegration;

    public CompetitionApplicationService(
            MatchRepository matches,
            MatchScoreRepository scores,
            MatchScoringRuleRepository rules,
            MatchScoreLedgerRepository ledger,
            MatchResultRepository results,
            MatchAuthorizationService authorization,
            EventRepository events,
            ScoreTransactionService transactions
    ) {
        this.matches = matches;
        this.scores = scores;
        this.rules = rules;
        this.ledger = ledger;
        this.results = results;
        this.authorization = authorization;
        this.events = events;
        this.transactions = transactions;
    }

    public MatchScoreResponse getScore(Long matchId) {
        requireAccess(matchId);

        return scores.findById(matchId)
                .map(MatchScoreResponse::from)
                .orElseThrow(() -> new BusinessException(
                        "Match score has not been initialized"
                ));
    }

    public List<MatchScoringRule> getRules(Long matchId) {
        requireObserver(matchId);

        return List.copyOf(
                rules.findByMatchIdOrderByRuleCodeAsc(matchId)
        );
    }

    public PageResponse<ScoreTransactionResponse> getLedger(
            Long matchId,
            int page,
            int size
    ) {
        requireObserver(matchId);

        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException("Invalid pagination");
        }

        return PageResponse.from(
                ledger.findByMatchIdOrderBySequenceNumberAsc(
                        matchId,
                        PageRequest.of(page, size)
                ).map(entry ->
                        ScoreTransactionResponse.from(entry, false)
                )
        );
    }

    public MatchResultResponse getResult(Long matchId) {
        requireAccess(matchId);

        return results.findById(matchId)
                .map(MatchResultResponse::from)
                .orElseThrow(() -> new BusinessException(
                        "Match result has not been finalized"
                ));
    }

    @Transactional
    public ScoreTransactionResponse applyEvent(
            Long matchId,
            Long ruleId,
            Long eventId
    ) {
        var actor = authorization.requireManager();

        Match match = matches.findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException("Match not found")
                );

        if (arenaIntegration.supports(match)) {
            throw new BusinessException(
                    "Arena objectives require staff adjudication"
            );
        }

        var event = events.findById(eventId)
                .orElseThrow(() ->
                        new BusinessException("Event not found")
                );

        // ARENA_TELEMETRY_SCORING_GUARD
        // Observations are not proof of completed objectives.
        if (event.getEventType().startsWith("ARENA_")
                || (event.getData() != null
                    && event.getData().has("arenaSessionId"))) {
            throw new BusinessException(
                    "Arena telemetry cannot be scored directly"
            );
        }

        var rule = rules.findById(ruleId)
                .orElseThrow(() ->
                        new BusinessException("Scoring rule not found")
                );

        if (!matchId.equals(rule.getMatchId())) {
            throw new BusinessException(
                    "Rule belongs to another match"
            );
        }

        if (!match.getExercise().getId()
                .equals(event.getExercise().getId())) {
            throw new BusinessException(
                    "Event belongs to another exercise"
            );
        }

        if (!rule.getEventType().equals(event.getEventType())) {
            throw new BusinessException(
                    "Event type does not match scoring rule"
            );
        }

        if (match.getStartedAt() == null
                || event.getEventTimestamp() == null
                || event.getEventTimestamp()
                        .isBefore(match.getStartedAt())
                || event.getEventTimestamp()
                        .isAfter(java.time.Instant.now())
                || (match.getFinishedAt() != null
                    && event.getEventTimestamp()
                        .isAfter(match.getFinishedAt()))) {
            throw new BusinessException(
                    "Event timestamp is outside match interval"
            );
        }

        String sourceId = eventId.toString();
        String key = "EVENT:" + eventId + ":RULE:" + ruleId;

        boolean alreadyScored =
                ledger.findByMatchIdAndMatchRuleIdAndSourceEventId(
                        matchId,
                        ruleId,
                        sourceId
                ).isPresent();

        if (!alreadyScored) {
            if (match.getStatus() !=
                    com.cyberrange.backend.match.enums.MatchStatus.RUNNING
                    || match.getRunningSince() == null
                    || event.getEventTimestamp().isBefore(
                            match.getRunningSince()
                    )) {
                throw new BusinessException(
                        "Event is outside the current running interval"
                );
            }
        }

        return transactions.apply(
                matchId,
                ruleId,
                sourceId,
                key,
                "Accepted event " + eventId
                        + " for rule " + rule.getRuleCode()
                        + "; approvedByUserId=" + actor.getId()
        );
    }

    public List<TeamObjectiveResponse> getMyObjectives(Long matchId) {
        Match match = requireAccess(matchId);

        var role = authorization.requireMatchAccess(
                match.getExercise().getId()
        );

        if (role != com.cyberrange.backend.match.enums.MatchAccessRole.RED
                && role != com.cyberrange.backend.match.enums.MatchAccessRole.BLUE) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Team participant access required"
            );
        }

        var objectives = rules.findByMatchIdOrderByRuleCodeAsc(matchId)
                .stream()
                .filter(rule -> role.name().equals(
                        rule.getBeneficiarySide().name()
                ))
                .toList();

        java.util.Map<Long, Long> counts = new java.util.HashMap<>();

        int page = 0;

        while (true) {
            var entries = ledger.findByMatchIdOrderBySequenceNumberAsc(
                    matchId,
                    PageRequest.of(page, 100)
            );

            for (var entry : entries.getContent()) {
                var response = ScoreTransactionResponse.from(entry, false);
                counts.merge(response.matchRuleId(), 1L, Long::sum);
            }

            if (!entries.hasNext()) {
                break;
            }

            page++;
        }

        return objectives.stream()
                .map(rule -> new TeamObjectiveResponse(
                        rule.getId(),
                        rule.getRuleCode(),
                        rule.getName(),
                        rule.getPoints(),
                        rule.getMaxAwards(),
                        counts.getOrDefault(rule.getId(), 0L)
                ))
                .toList();
    }

    private Match requireAccess(Long matchId) {
        Match match = matches.findById(matchId)
                .orElseThrow(() ->
                        new BusinessException("Match not found")
                );

        authorization.requireMatchAccess(
                match.getExercise().getId()
        );

        return match;
    }

    private void requireObserver(Long matchId) {
        Match match = requireAccess(matchId);

        authorization.requireObserverAccess(
                match.getExercise().getId()
        );
    }
}
