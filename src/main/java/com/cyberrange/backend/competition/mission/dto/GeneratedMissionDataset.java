package com.cyberrange.backend.competition.mission.dto;

import java.util.Map;

public record GeneratedMissionDataset(
        MissionDataset dataset,
        Map<String, Object> validationData
) {
    public GeneratedMissionDataset {
        validationData = Map.copyOf(validationData);
    }
}