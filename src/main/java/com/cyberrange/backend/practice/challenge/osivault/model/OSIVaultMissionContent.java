package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record OSIVaultMissionContent(
        String missionId,
        String instruction,
        String toolId,
        String interactionType,
        List<Map<String, Object>> records,
        Map<String, Object> metadata
) {

    public OSIVaultMissionContent {

        Objects.requireNonNull(missionId);
        Objects.requireNonNull(instruction);
        Objects.requireNonNull(toolId);
        Objects.requireNonNull(interactionType);
        Objects.requireNonNull(records);
        Objects.requireNonNull(metadata);

        if (missionId.isBlank()
                || instruction.isBlank()
                || toolId.isBlank()
                || interactionType.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid mission content."
            );
        }

        records = records.stream()
                .map(Map::copyOf)
                .toList();

        metadata = Map.copyOf(metadata);
    }
}
