package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Objects;

@Component
public class OSIVaultLayerKeyEngine {

    private final OSIVaultArtifactEngine artifactEngine;

    public OSIVaultLayerKeyEngine(
            OSIVaultArtifactEngine artifactEngine
    ) {

        this.artifactEngine = artifactEngine;
    }

    public String generateKey(
            OSIVaultDataset dataset,
            OSIVaultLayer layer,
            OSIVaultArtifact artifact
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(layer);
        Objects.requireNonNull(artifact);

        requireValidLayerArtifact(
                layer,
                artifact
        );

        String material =
                "OSIVAULT-LAYER-KEY-V1"
                        + "|" + dataset.datasetId()
                        + "|" + layer.getNumber()
                        + "|" + artifact.id()
                        + "|" + artifact.checksum();

        String digest =
                artifactEngine.checksum(material)
                        .toUpperCase(Locale.ROOT);

        String keyBody =
                digest.substring(0, 4)
                        + "-"
                        + digest.substring(4, 8)
                        + "-"
                        + digest.substring(8, 12);

        return "OSV-L"
                + layer.getNumber()
                + "-"
                + keyBody;
    }

    public boolean verifyKey(
            OSIVaultDataset dataset,
            OSIVaultLayer layer,
            OSIVaultArtifact artifact,
            String submittedKey
    ) {

        if (submittedKey == null
                || submittedKey.isBlank()) {

            return false;
        }

        String expectedKey =
                generateKey(
                        dataset,
                        layer,
                        artifact
                );

        return expectedKey.equals(submittedKey);
    }

    private void requireValidLayerArtifact(
            OSIVaultLayer layer,
            OSIVaultArtifact artifact
    ) {

        if (artifact.layerNumber()
                != layer.getNumber()) {

            throw new IllegalArgumentException(
                    "Layer artifact mismatch."
            );
        }

        String expectedMissionId =
                "L" + layer.getNumber() + "-M3";

        if (!expectedMissionId.equals(
                artifact.missionId()
        )) {

            throw new IllegalArgumentException(
                    "Layer key requires the final mission artifact."
            );
        }

        if (!layer.getArtifactType().equals(
                artifact.type()
        )) {

            throw new IllegalArgumentException(
                    "Invalid layer artifact type."
            );
        }

        if (!artifactEngine.verifyIntegrity(artifact)) {

            throw new IllegalStateException(
                    "Layer artifact integrity verification failed."
            );
        }
    }
}
