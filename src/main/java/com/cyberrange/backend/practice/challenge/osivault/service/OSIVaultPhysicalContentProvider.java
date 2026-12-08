package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultPhysicalContentProvider
        implements OSIVaultLayerContentProvider {

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.PHYSICAL;
    }

    @Override
    public OSIVaultMissionContent createContent(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

        if (mission.layer() != layer()) {
            throw new IllegalArgumentException(
                    "Invalid physical layer mission."
            );
        }

        return switch (mission.sequence()) {

            case 1 -> signalInvestigation(
                    dataset, mission
            );

            case 2 -> noiseFiltering(
                    dataset, mission, parentArtifact
            );

            case 3 -> binaryReconstruction(
                    mission, parentArtifact
            );

            default -> throw new IllegalArgumentException(
                    "Unknown physical layer mission."
            );
        };
    }

    private OSIVaultMissionContent signalInvestigation(
            OSIVaultDataset dataset,
            OSIVaultMission mission
    ) {

        Random random =
                OSIVaultContentSupport.deterministicRandom(
                        dataset,
                        mission.id()
                );

        int referenceFrequency =
                100 + random.nextInt(20) * 10;

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (int index = 0; index < 8; index++) {

            records.add(
                    OSIVaultContentSupport.record(
                            "id", "SIG-" + (index + 1),
                            "frequency",
                            referenceFrequency + index * 10,
                            "sampleCount",
                            32 + random.nextInt(33),
                            "quality",
                            50 + random.nextInt(50)
                    )
            );
        }

        return new OSIVaultMissionContent(
                mission.id(),
                """
                Examine the archived signal records.
                Identify the record matching the reference
                frequency in the recovery manifest.
                """,
                mission.toolId(),
                OSIVaultInteractionType.SINGLE_SELECTION.name(),
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "referenceFrequency", referenceFrequency,
                        "frequencyUnit", "Hz",
                        "simulation", true
                )
        );
    }

    private OSIVaultMissionContent noiseFiltering(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

        requireParent(parentArtifact, "SIGNAL_SELECTION");

        Random random =
                OSIVaultContentSupport.deterministicRandom(
                        dataset,
                        mission.id() + ":" + parentArtifact.content()
                );

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (int index = 0; index < 24; index++) {

            records.add(
                    OSIVaultContentSupport.record(
                            "id", "SAMPLE-" + (index + 1),
                            "position", index + 1,
                            "amplitude", random.nextInt(101)
                    )
            );
        }

        return new OSIVaultMissionContent(
                mission.id(),
                """
                Analyze the selected fictional signal.
                Retain samples within the documented
                educational amplitude ranges.
                """,
                mission.toolId(),
                OSIVaultInteractionType.MULTIPLE_SELECTION.name(),
                records,
                Map.of(
                        "lowRangeMin", 0,
                        "lowRangeMax", 20,
                        "highRangeMin", 80,
                        "highRangeMax", 100,
                        "sourceArtifactId", parentArtifact.id()
                )
        );
    }

    private OSIVaultMissionContent binaryReconstruction(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

        requireParent(parentArtifact, "CLEAN_SIGNAL");

        return new OSIVaultMissionContent(
                mission.id(),
                """
                Examine the verified signal samples.
                Interpret low values as zero and high
                values as one, preserving sample order.
                """,
                mission.toolId(),
                OSIVaultInteractionType.BINARY_RECONSTRUCTION.name(),
                List.of(
                        Map.of(
                                "id", "VERIFIED-SIGNAL",
                                "content", parentArtifact.content()
                        )
                ),
                Map.of(
                        "lowSymbol", "0",
                        "highSymbol", "1",
                        "sourceArtifactId", parentArtifact.id()
                )
        );
    }

    private void requireParent(
            OSIVaultArtifact artifact,
            String expectedType
    ) {

        if (artifact == null
                || !expectedType.equals(artifact.type())) {

            throw new IllegalStateException(
                    "Required physical artifact is unavailable."
            );
        }
    }
}
