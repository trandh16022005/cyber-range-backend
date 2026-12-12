package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.dto.*;
import com.cyberrange.backend.arena.enums.ArenaObjectiveStatus;
import com.cyberrange.backend.arena.repository.*;
import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.competition.entity.MatchScoringRule;
import com.cyberrange.backend.competition.repository.MatchScoringRuleRepository;
import com.cyberrange.backend.competition.service.ScoreTransactionService;
import com.cyberrange.backend.evidence.entity.Evidence;
import com.cyberrange.backend.evidence.repository.EvidenceRepository;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.match.service.MatchAuthorizationService;
import com.cyberrange.backend.match.service.MatchClockService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ArenaObjectiveService {

    @org.springframework.beans.factory.annotation.Autowired
    private ArenaObjectivePolicy objectivePolicy;

    private final MatchRepository matches;
    private final ArenaSessionRepository sessions;
    private final ArenaObjectiveRepository objectives;
    private final MatchScoringRuleRepository rules;
    private final EvidenceRepository evidence;
    private final MatchAuthorizationService authorization;
    private final ArenaMatchIntegrationService integration;
    private final ScoreTransactionService transactions;
    private final MatchClockService clock;

    public ArenaObjectiveService(
            MatchRepository matches,
            ArenaSessionRepository sessions,
            ArenaObjectiveRepository objectives,
            MatchScoringRuleRepository rules,
            EvidenceRepository evidence,
            MatchAuthorizationService authorization,
            ArenaMatchIntegrationService integration,
            ScoreTransactionService transactions,
            MatchClockService clock
    ) {
        this.matches = matches;
        this.sessions = sessions;
        this.objectives = objectives;
        this.rules = rules;
        this.evidence = evidence;
        this.authorization = authorization;
        this.integration = integration;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ArenaObjectiveResponse> list(Long matchId) {
        authorization.requireCurrentUser();

        var match = matches.findById(matchId)
                .orElseThrow(() ->
                        new BusinessException("Match not found"));

        requireSupported(match);

        var role = authorization.requireMatchAccess(
                match.getExercise().getId());

        String side = role.name();

        if ("RED".equals(side) || "BLUE".equals(side)) {
            return objectives.list(matchId, side);
        }

        authorization.requireManager();

        return objectives.list(matchId, "ALL");
    }

    @Transactional
    public ArenaObjectiveResponse submit(
            Long matchId,
            ArenaObjectiveSubmitRequest request
    ) {
        var actor = authorization.requireCurrentUser();
        var match = lockMatch(matchId);

        String side = authorization.requireMatchAccess(
                match.getExercise().getId()).name();

        if (!"RED".equals(side) && !"BLUE".equals(side)) {
            throw new AccessDeniedException(
                    "Team participant access required");
        }

        var rule = requireRule(matchId, request.ruleId());

        if (!side.equals(rule.getBeneficiarySide().name())) {
            throw new AccessDeniedException(
                    "Objective belongs to another team");
        }

        var session = sessions.findByMatchIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException("Arena session not found"));

        var previous = objectives.findExisting(
                matchId, request.ruleId(), request.evidenceId());

        if (previous.isPresent()) {
            var item = previous.get();

            if (!actor.getId().equals(item.submittedBy())
                    || !request.report().trim().equals(item.report())) {
                throw new BusinessException(
                        "Evidence already submitted for this rule");
            }

            return item;
        }

        requireRunning(match);

        if (!session.desiredRunning() || session.released()) {
            throw new BusinessException("Arena is not active");
        }

        var submittedEvidence = requireEvidence(
                match, session.id(), request.evidenceId(), false);

        objectivePolicy.validate(
                rule.getRuleCode(),
                submittedEvidence.getEvent().getEventType()
        );

        UUID id = UUID.randomUUID();

        objectives.insert(
                id,
                matchId,
                session.id(),
                rule.getId(),
                request.evidenceId(),
                actor.getId(),
                side,
                request.report().trim()
        );

        return requireObjective(matchId, id);
    }

    @Transactional
    public ArenaObjectiveResponse review(
            Long matchId,
            UUID id,
            ArenaObjectiveReviewRequest request
    ) {
        var actor = authorization.requireManager();
        var match = lockMatch(matchId);
        var item = requireObjective(matchId, id);

        var target = Boolean.TRUE.equals(request.approved())
                ? ArenaObjectiveStatus.APPROVED
                : ArenaObjectiveStatus.REJECTED;

        if (item.status() != ArenaObjectiveStatus.PENDING) {
            if (item.status() == target
                    && actor.getId().equals(item.reviewedBy())
                    && request.comment().trim().equals(item.reviewComment())) {
                return item;
            }

            throw new BusinessException(
                    "Objective already reviewed");
        }

        if (actor.getId().equals(item.submittedBy())) {
            throw new BusinessException(
                    "Self-review is not permitted");
        }

        Long ledgerId = null;

        if (target == ArenaObjectiveStatus.APPROVED) {
            requireRunning(match);

            var session = sessions.findByMatchIdForUpdate(matchId)
                    .orElseThrow(() ->
                            new BusinessException("Arena session not found"));

            if (!session.id().equals(item.sessionId())
                    || !session.desiredRunning()
                    || session.released()) {
                throw new BusinessException("Arena session mismatch");
            }

            var rule = requireRule(matchId, item.ruleId());

            if (!item.side().equals(rule.getBeneficiarySide().name())) {
                throw new BusinessException("Objective side mismatch");
            }

            var approvedEvidence = requireEvidence(
                    match, session.id(), item.evidenceId(), true);

            objectivePolicy.validate(
                    rule.getRuleCode(),
                    approvedEvidence.getEvent().getEventType()
            );

            var transaction = transactions.apply(
                    matchId,
                    item.ruleId(),
                    "OBJECTIVE:" + item.id(),
                    "ARENA_OBJECTIVE:" + item.id(),
                    "Staff-approved simulated objective; reviewer="
                            + actor.getId()
                            + "; evidence=" + item.evidenceId()
                            + "; " + request.comment().trim()
            );

            ledgerId = transaction.id();
        }

        int updated = objectives.review(
                matchId, id, target,
                actor.getId(),
                request.comment().trim(),
                ledgerId
        );

        if (updated != 1) {
            throw new BusinessException("Concurrent objective review");
        }

        return requireObjective(matchId, id);
    }

    private Match lockMatch(Long matchId) {
        var match = matches.findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException("Match not found"));

        requireSupported(match);

        return match;
    }

    private void requireSupported(Match match) {
        if (!integration.supports(match)) {
            throw new BusinessException(
                    "Arena is not enabled for this match");
        }
    }

    private void requireRunning(Match match) {
        if (match.isArchived()
                || match.getStatus() != MatchStatus.RUNNING
                || !match.isArenaReserved()
                || clock.isExpired(match, clock.nowFor(match))) {
            throw new BusinessException(
                    "Match does not accept objectives");
        }
    }

    private MatchScoringRule requireRule(
            Long matchId, Long ruleId
    ) {
        var rule = rules.findById(ruleId)
                .orElseThrow(() ->
                        new BusinessException("Scoring rule not found"));

        if (!matchId.equals(rule.getMatchId())) {
            throw new BusinessException("Scoring rule match mismatch");
        }

        return rule;
    }

    private Evidence requireEvidence(
            Match match, UUID sessionId,
            Long evidenceId, boolean verified
    ) {
        var item = evidence.findById(evidenceId)
                .orElseThrow(() ->
                        new BusinessException("Evidence not found"));

        if (!match.getExercise().getId().equals(
                    item.getExercise().getId())
                || item.getEvent() == null
                || !objectives.correlated(
                    sessionId, evidenceId, item.getEvent().getId())
                || !"ARENA_TELEMETRY".equals(item.getEvidenceType())) {
            throw new BusinessException("Evidence correlation failed");
        }

        var timestamp = item.getEvent().getEventTimestamp();

        if (timestamp == null
                || match.getStartedAt() == null
                || timestamp.isBefore(match.getStartedAt())
                || timestamp.isAfter(java.time.Instant.now())) {
            throw new BusinessException(
                    "Evidence timestamp is outside match interval");
        }

        if ("REJECTED".equals(item.getVerificationStatus())
                || (verified && !"VERIFIED".equals(
                        item.getVerificationStatus()))) {
            throw new BusinessException(
                    "Evidence verification requirement not met");
        }

        return item;
    }

    private ArenaObjectiveResponse requireObjective(
            Long matchId, UUID id
    ) {
        return objectives.find(matchId, id)
                .orElseThrow(() ->
                        new BusinessException("Objective not found"));
    }
}
