package com.cyberrange.backend.competition.repository;

import com.cyberrange.backend.competition.entity.MatchScoringRule;

import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface MatchScoringRuleRepository
        extends Repository<MatchScoringRule, Long> {

    <S extends MatchScoringRule> S save(S entity);

    <S extends MatchScoringRule> List<S> saveAll(
        Iterable<S> entities
    );

    Optional<MatchScoringRule> findById(Long id);

    List<MatchScoringRule>
        findByMatchIdOrderByRuleCodeAsc(Long matchId);

    List<MatchScoringRule>
        findByMatchIdAndEventTypeOrderByRuleCodeAsc(
            Long matchId,
            String eventType
        );

    Optional<MatchScoringRule>
        findByMatchIdAndRuleCode(
            Long matchId,
            String ruleCode
        );

    boolean existsByMatchId(Long matchId);

    long countByMatchId(Long matchId);
}
