package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

@Component
public class OSIVaultPhysicalContentProvider
        implements OSIVaultLayerContentProvider {

    private final OSIVaultArtifactCodec artifactCodec;

    public OSIVaultPhysicalContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        this.artifactCodec =
                Objects.requireNonNull(artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.PHYSICAL;
    }

    // ==================================================
    // MISSION CONTENT DISPATCHER
    // ==================================================

    @Override
    public OSIVaultMissionContent createContent(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(mission);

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

    // ==================================================
    // L1-M1: SIGNAL INVESTIGATION
    // ==================================================

    private OSIVaultMissionContent signalInvestigation(
            OSIVaultDataset dataset,
            OSIVaultMission mission
    ) {

        Random random =
                OSIVaultContentSupport.deterministicRandom(
                        dataset,
                        mission.id()
                );

        int baseFrequency =
                100 + random.nextInt(20) * 10;

        int targetIndex =
                random.nextInt(8);

        int referenceFrequency =
                baseFrequency + targetIndex * 10;

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (int index = 0; index < 8; index++) {

            records.add(
                    OSIVaultContentSupport.record(
                            "id", "SIG-" + (index + 1),
                            "frequency",
                            baseFrequency + index * 10,
                            "sampleCount", 72,
                            "quality",
                            50 + random.nextInt(50)
                    )
            );
        }

        return new OSIVaultMissionContent(
                mission.id(),
                """
                Examine the archived synthetic signal records.
                Identify the record matching the reference
                frequency provided in the recovery metadata.
                """,
                mission.toolId(),
                OSIVaultInteractionType.SINGLE_SELECTION.name(),
                OSIVaultContentSupport.shuffled(
                        records,
                        random
                ),
                Map.of(
                        "referenceFrequency",
                        referenceFrequency,
                        "frequencyUnit", "Hz",
                        "simulation", true
                )
        );
    }

    // ==================================================
    // L1-M2: NOISE FILTERING
    // ==================================================

    private OSIVaultMissionContent noiseFiltering(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

        requireParent(
                parentArtifact,
                "SIGNAL_SELECTION"
        );

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(
                        parentArtifact
                );

        Map<String, Object> signal =
                artifactCodec.requireObject(
                        parentPayload,
                        "signal"
                );

        String signalId =
                artifactCodec.requireString(
                        signal,
                        "id"
                );

        Random random =
                OSIVaultContentSupport.deterministicRandom(
                        dataset,
                        mission.id() + ":" + signalId
                );

        // Recover the fictional archive identifier.

        String archiveId =
                dataset.requireResource("archive-id");

        if (!archiveId.matches("NX07-[0-9]{6}")) {

            throw new IllegalStateException(
                    "Invalid synthetic archive identifier."
            );
        }

        // Compact educational payload: 9 ASCII bytes.

        String signalText =
                "NX:" + archiveId.substring(5);

        byte[] bytes =
                signalText.getBytes(
                        StandardCharsets.US_ASCII
                );

        List<Map<String, Object>> records =
                new ArrayList<>();

        int position = 1;

        for (byte value : bytes) {

            for (int bit = 7; bit >= 0; bit--) {

                // Insert synthetic noise samples.

                if (random.nextInt(4) == 0) {

                    records.add(
                            sample(
                                    position++,
                                    21 + random.nextInt(59)
                            )
                    );
                }

                // Generate a valid low or high sample.

                boolean high =
                        ((value >>> bit) & 1) == 1;

                int amplitude = high
                        ? 80 + random.nextInt(21)
                        : random.nextInt(21);

                records.add(
                        sample(
                                position++,
                                amplitude
                        )
                );
            }
        }

        return new OSIVaultMissionContent(
                mission.id(),
                """
                Analyze the selected fictional signal.

                Retain only samples within the documented
                low and high amplitude ranges.

                Exclude intermediate noise samples.

                Preserve the original sample positions
                for the next recovery mission.
                """,
                mission.toolId(),
                OSIVaultInteractionType.MULTIPLE_SELECTION.name(),
                records,
                Map.of(
                        "lowRangeMin", 0,
                        "lowRangeMax", 20,
                        "highRangeMin", 80,
                        "highRangeMax", 100,
                        "expectedBitCount", bytes.length * 8,
                        "sourceArtifactId", parentArtifact.id(),
                        "signalId", signalId,
                        "simulation", true
                )
        );
    }

    // ==================================================
    // L1-M3: BINARY RECONSTRUCTION
    // ==================================================

    private OSIVaultMissionContent binaryReconstruction(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

        requireParent(
                parentArtifact,
                "CLEAN_SIGNAL"
        );

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(
                        parentArtifact
                );

        return new OSIVaultMissionContent(
                mission.id(),
                """
                Examine the verified signal samples.

                Interpret low amplitude values as zero
                and high amplitude values as one.

                Preserve the original sample order.

                Reconstruct the complete binary stream
                while maintaining eight-bit byte boundaries.
                """,
                mission.toolId(),
                OSIVaultInteractionType.BINARY_RECONSTRUCTION.name(),
                List.of(
                        Map.of(
                                "id", "VERIFIED-SIGNAL",
                                "content", parentPayload
                        )
                ),
                Map.of(
                        "lowSymbol", "0",
                        "highSymbol", "1",
                        "bitsPerByte", 8,
                        "sourceArtifactId", parentArtifact.id(),
                        "simulation", true
                )
        );
    }

    // ==================================================
    // SYNTHETIC SAMPLE GENERATOR
    // ==================================================

    private Map<String, Object> sample(
            int position,
            int amplitude
    ) {

        return OSIVaultContentSupport.record(
                "id", "SAMPLE-" + position,
                "position", position,
                "amplitude", amplitude
        );
    }

    // ==================================================
    // ARTIFACT DEPENDENCY VALIDATION
    // ==================================================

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
