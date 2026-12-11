package com.cyberrange.backend.competition.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.competition.dto.MatchResultResponse;
import com.cyberrange.backend.competition.entity.MatchResult;
import com.cyberrange.backend.competition.entity.MatchScore;
import com.cyberrange.backend.competition.repository.MatchResultRepository;
import com.cyberrange.backend.competition.repository.MatchScoreLedgerRepository;
import com.cyberrange.backend.competition.repository.MatchScoreRepository;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchFinishReason;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class MatchResultFinalizationService {

    private final MatchRepository matchRepository;
    private final MatchScoreRepository scoreRepository;
    private final MatchScoreLedgerRepository ledgerRepository;
    private final MatchResultRepository resultRepository;
    private final EntityManager entityManager;

    public MatchResultFinalizationService(
            MatchRepository matchRepository,
            MatchScoreRepository scoreRepository,
            MatchScoreLedgerRepository ledgerRepository,
            MatchResultRepository resultRepository,
            EntityManager entityManager
    ) {
        this.matchRepository = matchRepository;
        this.scoreRepository = scoreRepository;
        this.ledgerRepository = ledgerRepository;
        this.resultRepository = resultRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public MatchResultResponse finalizeResult(Long matchId) {

        Match match = matchRepository.findByIdForUpdate(matchId)
                .orElseThrow(() -> new BusinessException("Match not found"));

        MatchScore score = scoreRepository.findByMatchIdForUpdate(matchId)
                .orElseThrow(() -> new BusinessException(
                        "Match score has not been initialized"
                ));

        Optional<MatchResult> existing =
                resultRepository.findById(matchId);

        if (existing.isPresent()) {
            if (!score.isFrozen()) {
                throw new BusinessException(
                        "Inconsistent finalized score"
                );
            }

            return MatchResultResponse.from(existing.get());
        }

        MatchStatus status = match.getStatus();

        if (match.isArchived()
                || (status != MatchStatus.FINISHED
                    && status != MatchStatus.REVIEWED
                    && status != MatchStatus.CANCELLED)) {
            throw new BusinessException(
                    "Match is not eligible for finalization"
            );
        }

        if (score.isFrozen()) {
            throw new BusinessException(
                    "Frozen score has no final result"
            );
        }

        MatchFinishReason reason = match.getFinishReason();

        if (reason == null || match.getFinishedAt() == null) {
            throw new BusinessException("Missing match finish metadata");
        }

        long transactions = ledgerRepository.countByMatchId(matchId);
        long elapsed = match.getStoredElapsedMillis();

        if (reason == MatchFinishReason.CANCELLED
                && (transactions != 0
                    || elapsed != 0
                    || score.getRedScore() != 500
                    || score.getBlueScore() != 500)) {
            throw new BusinessException(
                    "Cancelled match violates result constraints"
            );
        }

        Instant now = Instant.now();

        if (now.isBefore(match.getFinishedAt())) {
            now = match.getFinishedAt();
        }

        if (now.isBefore(score.getUpdatedAt())) {
            now = score.getUpdatedAt();
        }

        score.freeze(now);

        MatchResult result = new MatchResult(
                score,
                reason,
                transactions,
                elapsed,
                now
        );

        entityManager.persist(result);
        entityManager.flush();

        return MatchResultResponse.from(result);
    }
}