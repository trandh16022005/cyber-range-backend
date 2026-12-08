package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.Objects;

public record OSIVaultArtifact(
        String id,
        String missionId,
        int layerNumber,
        String type,
        String name,
        String contentType,
        String content,
        String checksum,
        String parentArtifactId
) {

    public OSIVaultArtifact {

        Objects.requireNonNull(id);
        Objects.requireNonNull(missionId);
        Objects.requireNonNull(type);
        Objects.requireNonNull(name);
        Objects.requireNonNull(contentType);
        Objects.requireNonNull(content);
        Objects.requireNonNull(checksum);

        if (layerNumber < 1 || layerNumber > 7) {
            throw new IllegalArgumentException(
                    "Invalid artifact layer."
            );
        }

        if (id.isBlank()
                || missionId.isBlank()
                || type.isBlank()
                || name.isBlank()
                || contentType.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid artifact metadata."
            );
        }

        if (!checksum.matches("[a-f0-9]{64}")) {
            throw new IllegalArgumentException(
                    "Invalid SHA-256 checksum."
            );
        }

        if (id.equals(parentArtifactId)) {
            throw new IllegalArgumentException(
                    "Artifact cannot reference itself."
            );
        }
    }
}
