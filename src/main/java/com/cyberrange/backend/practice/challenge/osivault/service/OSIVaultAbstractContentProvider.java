package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public abstract class OSIVaultAbstractContentProvider
        implements OSIVaultLayerContentProvider {

    protected final OSIVaultArtifactCodec artifactCodec;

    protected OSIVaultAbstractContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        this.artifactCodec =
                Objects.requireNonNull(artifactCodec);
    }

    @Override
    public final OSIVaultMissionContent createContent(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(mission);

        if (mission.layer() != layer()) {
            throw new IllegalArgumentException(
                    "Mission layer mismatch."
            );
        }

        if (parentArtifact == null
                || !mission.inputArtifactType()
                .equals(parentArtifact.type())) {

            throw new IllegalStateException(
                    "Required parent artifact is unavailable."
            );
        }

        Map<String, Object> parentContent =
                artifactCodec.decode(
                        parentArtifact.content()
                );

        artifactCodec.validateEnvelope(
                parentArtifact,
                parentContent
        );

        Map<String, Object> parentPayload =
                artifactCodec.requireObject(
                        parentContent,
                        "payload"
                );

        Random random =
                OSIVaultContentSupport.deterministicRandom(
                        dataset,
                        mission.id() + ":"
                                + parentArtifact.checksum()
                );

        return buildChainedContent(
                dataset,
                mission,
                parentArtifact,
                parentContent,
                parentPayload,
                random
        );
    }

    protected OSIVaultMissionContent buildChainedContent(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Map<String, Object> parentPayload,
            Random random
    ) {

        return buildContent(
                mission,
                parentArtifact,
                parentContent,
                random
        );
    }

    protected OSIVaultMissionContent buildContent(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Random random
    ) {

        throw new UnsupportedOperationException(
                "Mission content provider is not implemented."
        );
    }

    protected OSIVaultMissionContent content(
            OSIVaultMission mission,
            String instruction,
            OSIVaultInteractionType interactionType,
            List<Map<String, Object>> records,
            Map<String, Object> metadata
    ) {

        return new OSIVaultMissionContent(
                mission.id(),
                instruction,
                mission.toolId(),
                interactionType.name(),
                records,
                metadata
        );
    }
}
