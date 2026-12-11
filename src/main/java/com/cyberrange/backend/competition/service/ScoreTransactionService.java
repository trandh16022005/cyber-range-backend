package com.cyberrange.backend.competition.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.competition.dto.ScoreTransactionResponse;
import com.cyberrange.backend.competition.entity.MatchScore;
import com.cyberrange.backend.competition.entity.MatchScoreLedger;
import com.cyberrange.backend.competition.entity.MatchScoringRule;
import com.cyberrange.backend.competition.repository.MatchScoreRepository;
import com.cyberrange.backend.competition.repository.MatchScoreLedgerRepository;
import com.cyberrange.backend.competition.repository.MatchScoringRuleRepository;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import com.cyberrange.backend.match.service.MatchClockService;
import java.util.Optional;

@Service
public class ScoreTransactionService {

    private final MatchRepository matchRepository;
    private final MatchScoreRepository scoreRepository;
    private final MatchScoringRuleRepository ruleRepository;
    private final MatchScoreLedgerRepository ledgerRepository;
    private final EntityManager entityManager;
    private final MatchClockService clock;

    public ScoreTransactionService(
            MatchRepository matchRepository,
            MatchScoreRepository scoreRepository,
            MatchScoringRuleRepository ruleRepository,
            MatchScoreLedgerRepository ledgerRepository,
            EntityManager entityManager,
            MatchClockService clock
    ) {
        this.matchRepository = matchRepository;
        this.scoreRepository = scoreRepository;
        this.ruleRepository = ruleRepository;
        this.ledgerRepository = ledgerRepository;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    @Transactional
    public ScoreTransactionResponse apply(
            Long matchId,
            Long matchRuleId,
            String sourceEventId,
            String idempotencyKey,
            String reason
    ) {
        validateInput(
                matchId,
                matchRuleId,
                sourceEventId,
                idempotencyKey,
                reason
        );

        // Consistent lock order: Match -> MatchScore.
        Match match = matchRepository.findByIdForUpdate(matchId)
                .orElseThrow(() -> new BusinessException("Match not found"));

        MatchScore score = scoreRepository.findByMatchIdForUpdate(matchId)
                .orElseThrow(() -> new BusinessException(
                        "Match score has not been initialized"
                ));

        Optional<MatchScoreLedger> byKey =
                ledgerRepository.findByMatchIdAndIdempotencyKey(
                        matchId,
                        idempotencyKey
                );

        if (byKey.isPresent()) {
            MatchScoreLedger previous = byKey.get();

            if (!matchRuleId.equals(previous.getMatchRuleId())
                    || !sourceEventId.equals(previous.getSourceEventId())) {
                throw new BusinessException("Idempotency key conflict");
            }

            return ScoreTransactionResponse.from(previous, true);
        }

        Optional<MatchScoreLedger> byEvent =
                ledgerRepository.findByMatchIdAndMatchRuleIdAndSourceEventId(
                        matchId,
                        matchRuleId,
                        sourceEventId
                );

        if (byEvent.isPresent()) {
            return ScoreTransactionResponse.from(byEvent.get(), true);
        }

        if (match.isArchived()
                || match.getStatus() != MatchStatus.RUNNING
                || score.isFrozen()) {
            throw new BusinessException(
                    "Match does not accept score transactions"
            );
        }

        MatchScoringRule rule = ruleRepository.findById(matchRuleId)
                .orElseThrow(() -> new BusinessException(
                        "Match scoring rule not found"
                ));

        if (!matchId.equals(rule.getMatchId())) {
            throw new BusinessException("Scoring rule belongs to another match");
        }

        Integer maxAwards = rule.getMaxAwards();

        if (maxAwards != null
                && ledgerRepository.countByMatchIdAndMatchRuleId(
                        matchId,
                        matchRuleId
                ) >= maxAwards) {
            throw new BusinessException("Scoring rule award limit reached");
        }

        Instant now = clock.nowFor(match);

        if (clock.isExpired(match, now)) {
            throw new BusinessException("Match duration has expired");
        }

        long elapsed = clock.elapsedMillis(match, now);

        Instant scoreTime = now.isBefore(score.getUpdatedAt())
                ? score.getUpdatedAt()
                : now;

        long sequence = ledgerRepository
                .findFirstByMatchIdOrderBySequenceNumberDesc(matchId)
                .map(entry -> Math.addExact(entry.getSequenceNumber(), 1L))
                .orElse(1L);

        int redBefore = score.getRedScore();
        int blueBefore = score.getBlueScore();

        int transferred = score.transfer(
                rule.getBeneficiarySide(),
                rule.getPoints(),
                scoreTime
        );

        MatchScoreLedger ledger = new MatchScoreLedger(
                rule,
                sequence,
                idempotencyKey,
                sourceEventId,
                transferred,
                redBefore,
                blueBefore,
                score.getRedScore(),
                score.getBlueScore(),
                elapsed,
                reason,
                scoreTime
        );

        entityManager.persist(ledger);
        entityManager.flush();

        return ScoreTransactionResponse.from(ledger, false);
    }

    private void validateInput(
            Long matchId,
            Long ruleId,
            String sourceEventId,
            String key,
            String reason
    ) {
        if (matchId == null || matchId <= 0
                || ruleId == null || ruleId <= 0
                || sourceEventId == null
                || sourceEventId.isBlank()
                || sourceEventId.length() > 200
                || key == null
                || key.isBlank()
                || key.length() > 200
                || reason == null
                || reason.isBlank()
                || reason.length() > 2000) {
            throw new BusinessException("Invalid score transaction");
        }
    }
}