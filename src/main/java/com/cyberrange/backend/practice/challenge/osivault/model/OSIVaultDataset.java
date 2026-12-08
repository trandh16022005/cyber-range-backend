package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record OSIVaultDataset(
        int schemaVersion,
        String datasetId,
        String scenarioId,
        Map<String, String> resources
) {

    public static final int SCHEMA_VERSION = 1;

    public OSIVaultDataset {

        if (schemaVersion != SCHEMA_VERSION) {
            throw new IllegalArgumentException(
                    "Unsupported dataset version."
            );
        }

        Objects.requireNonNull(datasetId);
        Objects.requireNonNull(scenarioId);
        Objects.requireNonNull(resources);

        UUID.fromString(datasetId);

        if (scenarioId.isBlank()) {
            throw new IllegalArgumentException(
                    "Scenario identifier is required."
            );
        }

        resources = Map.copyOf(resources);

        for (var entry : resources.entrySet()) {

            if (entry.getKey().isBlank()
                    || entry.getValue().isBlank()) {

                throw new IllegalArgumentException(
                        "Invalid dataset resource."
                );
            }
        }
    }

    public String requireResource(String resourceId) {

        String content = resources.get(resourceId);

        if (content == null) {
            throw new IllegalArgumentException(
                    "Dataset resource not found."
            );
        }

        return content;
    }
}
