package com.cyberrange.backend.practice.challenge.rootquest.dto;

import java.math.BigDecimal;

public record RootQuestResponse(
        String challengeName,
        String objective,
        String missionBriefing,
        String hostname,
        String operatingSystem,
        String vulnerabilityType,
        int totalSteps,
        int totalHints,
        BigDecimal maxScore,
        boolean simulated
) {
}