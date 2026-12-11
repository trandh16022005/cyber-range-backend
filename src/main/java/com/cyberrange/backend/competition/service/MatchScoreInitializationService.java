package com.cyberrange.backend.competition.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.competition.entity.CompetitionScoringRule;
import com.cyberrange.backend.competition.entity.MatchScore;
import com.cyberrange.backend.competition.repository.MatchScoreRepository;
import com.cyberrange.backend.competition.repository.MatchScoringRuleRepository;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class MatchScoreInitializationService {

    private final MatchRepository matchRepository;
    private final MatchScoreRepository scoreRepository;
    private final MatchScoringRuleRepository snapshotRepository;

    private final CompetitionRuleResolutionService resolutionService;
    private final MatchRuleSnapshotService snapshotService;

    private final EntityManager entityManager;

    public MatchScoreInitializationService(
            MatchRepository matchRepository,
            MatchScoreRepository scoreRepository,
            MatchScoringRuleRepository snapshotRepository,
            CompetitionRuleResolutionService resolutionService,
            MatchRuleSnapshotService snapshotService,
            EntityManager entityManager
    ) {
        this.matchRepository = matchRepository;
        this.scoreRepository = scoreRepository;
        this.snapshotRepository = snapshotRepository;
        this.resolutionService = resolutionService;
        this.snapshotService = snapshotService;
        this.entityManager = entityManager;
    }

    @Transactional
    public MatchScore initialize(Long matchId) {
        return initializeInternal(matchId, false);
    }

    @Transactional
    public Optional<MatchScore> initializeIfConfigured(
            Long matchId
    ) {
        return Optional.ofNullable(
                initializeInternal(matchId, true)
        );
    }

    private MatchScore initializeInternal(
            Long matchId,
            boolean allowUnconfigured
    ) {

        if (matchId == null || matchId <= 0) {
            throw new IllegalArgumentException("Invalid match ID");
        }

        // Lock the parent row, including when no score row exists.
        Match match = matchRepository.findByIdForUpdate(matchId)
                .orElseThrow(() -> new BusinessException(
                        "Match not found: " + matchId
                ));

        Optional<MatchScore> existingScore =
                scoreRepository.findByMatchIdForUpdate(matchId);

        long snapshotCount =
                snapshotRepository.countByMatchId(matchId);

        // Idempotent retry: never reset an existing balance.
        if (existingScore.isPresent()) {

            if (snapshotCount == 0) {
                throw new BusinessException(
                        "Inconsistent competition initialization: missing snapshots"
                );
            }

            return existingScore.get();
        }

        // Reject partially initialized state.
        if (snapshotCount > 0) {
            throw new BusinessException(
                    "Inconsistent competition initialization: missing score"
            );
        }

        validateInitializable(match);

        Long scenarioId = match.getExercise()
                .getScenario()
                .getId();

        List<CompetitionScoringRule> effectiveRules =
                resolutionService.resolve(scenarioId);

        if (effectiveRules.isEmpty()) {
            if (allowUnconfigured) {
                return null;
            }

            throw new BusinessException(
                    "No effective scoring rules for scenario: "
                            + scenarioId
            );
        }

        Instant now = Instant.now();

        MatchScore score = new MatchScore(matchId, now);

        // Explicit persist for a new entity with an assigned primary key.
        entityManager.persist(score);
        entityManager.flush();

        snapshotService.createSnapshots(
                matchId,
                effectiveRules,
                now
        );

        // Validate pending inserts before returning.
        entityManager.flush();

        return score;
    }

    @Transactional(readOnly = true)
    public boolean isInitialized(Long matchId) {

        boolean scoreExists = scoreRepository.existsById(matchId);

        boolean snapshotsExist =
                snapshotRepository.existsByMatchId(matchId);

        if (scoreExists != snapshotsExist) {
            throw new BusinessException(
                    "Inconsistent competition initialization"
            );
        }

        return scoreExists;
    }

    private void validateInitializable(Match match) {

        if (match.isArchived()) {
            throw new BusinessException(
                    "Cannot initialize an archived match"
            );
        }

        MatchStatus status = match.getStatus();

        if (status != MatchStatus.CREATED
                && status != MatchStatus.PREPARING
                && status != MatchStatus.READY) {
            throw new BusinessException(
                    "Match status does not allow score initialization: "
                            + status
            );
        }

        if (match.getStartedAt() != null
                || match.getFinishedAt() != null) {
            throw new BusinessException(
                    "Cannot initialize a previously started match"
            );
        }
    }
}