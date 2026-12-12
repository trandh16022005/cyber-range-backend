package com.cyberrange.backend.competition.dto;

public record TeamObjectiveResponse(
        Long id,
        String ruleCode,
        String name,
        int points,
        Integer maxAwards,
        long approvedAwards
) {
}