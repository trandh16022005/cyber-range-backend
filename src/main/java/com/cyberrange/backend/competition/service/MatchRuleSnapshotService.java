package com.cyberrange.backend.competition.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.competition.entity.CompetitionScoringRule;
import com.cyberrange.backend.competition.entity.MatchScoringRule;
import com.cyberrange.backend.competition.repository.MatchScoringRuleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class MatchRuleSnapshotService {

    private final MatchScoringRuleRepository snapshotRepository;

    public MatchRuleSnapshotService(
            MatchScoringRuleRepository snapshotRepository
    ) {
        this.snapshotRepository = snapshotRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public List<MatchScoringRule> createSnapshots(
            Long matchId,
            List<CompetitionScoringRule> effectiveRules,
            Instant now
    ) {
        if (snapshotRepository.existsByMatchId(matchId)) {
            throw new BusinessException(
                    "Match rule snapshots already exist"
            );
        }

        if (effectiveRules == null || effectiveRules.isEmpty()) {
            throw new BusinessException(
                    "No effective competition scoring rules"
            );
        }

        List<MatchScoringRule> snapshots = effectiveRules
                .stream()
                .map(rule -> new MatchScoringRule(matchId, rule, now))
                .toList();

        return List.copyOf(
                snapshotRepository.saveAll(snapshots)
        );
    }

    @Transactional(readOnly = true)
    public List<MatchScoringRule> getSnapshots(Long matchId) {
        return List.copyOf(
                snapshotRepository.findByMatchIdOrderByRuleCodeAsc(
                        matchId
                )
        );
    }
}