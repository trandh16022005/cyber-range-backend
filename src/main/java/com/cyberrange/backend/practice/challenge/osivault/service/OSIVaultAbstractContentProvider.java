package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import java.util.List;
import java.util.Map;
import java.util.Random;

public abstract class OSIVaultAbstractContentProvider
        implements OSIVaultLayerContentProvider {

    protected final OSIVaultArtifactCodec artifactCodec;

    protected OSIVaultAbstractContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        this.artifactCodec = artifactCodec;
    }

    @Override
    public final OSIVaultMissionContent createContent(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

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

        Random random =
                OSIVaultContentSupport.deterministicRandom(
                        dataset,
                        mission.id() + ":"
                                + parentArtifact.checksum()
                );

        return buildContent(
                mission,
                parentArtifact,
                parentContent,
                random
        );
    }

    protected abstract OSIVaultMissionContent buildContent(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Random random
    );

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
