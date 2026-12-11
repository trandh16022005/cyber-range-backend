package com.cyberrange.backend.competition.service;

import com.cyberrange.backend.competition.entity.CompetitionScoringRule;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class CompetitionRuleResolutionService {

    private final EntityManager entityManager;

    public CompetitionRuleResolutionService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = true)
    public List<CompetitionScoringRule> resolve(Long scenarioId) {

        if (scenarioId == null || scenarioId <= 0) {
            throw new IllegalArgumentException("Invalid scenario ID");
        }

        List<CompetitionScoringRule> candidates =
                entityManager.createQuery("""
                    select r
                    from CompetitionScoringRule r
                    where r.scenarioId is null
                       or r.scenarioId = :scenarioId
                    """, CompetitionScoringRule.class)
                .setParameter("scenarioId", scenarioId)
                .getResultList();

        Map<String, CompetitionScoringRule> effective = new TreeMap<>();

        for (CompetitionScoringRule rule : candidates) {
            if (rule.getScenarioId() == null) {
                effective.put(rule.getRuleCode(), rule);
            }
        }

        for (CompetitionScoringRule rule : candidates) {
            if (scenarioId.equals(rule.getScenarioId())) {
                effective.put(rule.getRuleCode(), rule);
            }
        }

        return effective.values()
                .stream()
                .filter(rule -> Boolean.TRUE.equals(rule.getEnabled()))
                .toList();
    }
}