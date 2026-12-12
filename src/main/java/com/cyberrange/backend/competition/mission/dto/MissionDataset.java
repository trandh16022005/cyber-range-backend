package com.cyberrange.backend.competition.mission.dto;

import java.util.List;
import java.util.Map;

public record MissionDataset(
        String missionCode,
        String datasetType,
        String instructions,
        List<Map<String, Object>> records,
        List<String> requiredFields
) {
    public MissionDataset {
        records = List.copyOf(records);
        requiredFields = List.copyOf(requiredFields);
    }
}