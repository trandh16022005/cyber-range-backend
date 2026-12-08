package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.Objects;

public record OSIVaultMission(
        String id,
        OSIVaultLayer layer,
        int sequence,
        OSIVaultMissionType type,
        String title,
        String description,
        String toolId,
        String inputArtifactType,
        String outputArtifactType
) {

    public OSIVaultMission {

        Objects.requireNonNull(layer);
        Objects.requireNonNull(type);

        if (sequence < 1 || sequence > 3) {
            throw new IllegalArgumentException(
                    "Mission sequence must be between 1 and 3."
            );
        }

        String expectedId =
                "L" + layer.getNumber() + "-M" + sequence;

        if (!expectedId.equals(id)) {
            throw new IllegalArgumentException(
                    "Invalid mission identifier."
            );
        }

        if (type.ordinal() + 1 != sequence) {
            throw new IllegalArgumentException(
                    "Mission type does not match sequence."
            );
        }

        requireText(title);
        requireText(description);
        requireText(toolId);
        requireText(inputArtifactType);
        requireText(outputArtifactType);
    }

    public int maxScore() {
        return type.getMaxScore();
    }

    public int globalSequence() {
        return (layer.getNumber() - 1) * 3 + sequence;
    }

    private static void requireText(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Mission metadata cannot be empty."
            );
        }
    }
}
