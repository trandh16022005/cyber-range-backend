package com.cyberrange.backend.competition.repository;

import com.cyberrange.backend.competition.entity.CompetitionScoringRule;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompetitionScoringRuleRepository
        extends JpaRepository<CompetitionScoringRule, Long> {

    List<CompetitionScoringRule>
        findByScenarioIdIsNullOrderByRuleCodeAsc();

    List<CompetitionScoringRule>
        findByScenarioIdOrderByRuleCodeAsc(Long scenarioId);

    Optional<CompetitionScoringRule>
        findByScenarioIdIsNullAndRuleCode(String ruleCode);

    Optional<CompetitionScoringRule>
        findByScenarioIdAndRuleCode(
            Long scenarioId,
            String ruleCode
        );
}
