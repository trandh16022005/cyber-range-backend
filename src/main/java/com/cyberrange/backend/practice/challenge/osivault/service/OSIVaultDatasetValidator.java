package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;
import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultDataset;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultFinalPhase;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultLayer;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMission;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class OSIVaultDatasetValidator {

    private static final String DATASET_PROFILE =
            "CHAINED_V1";

    private static final String SCENARIO_ID =
            "NEXUS-07-LAST-SIGNAL";

    private static final Set<String> REQUIRED_RESOURCES =
            Set.of(
                    "briefing",
                    "archive-manifest",
                    "recovery-policy",
                    "dataset-profile",
                    "archive-id",
                    "channel-id",
                    "origin-station",
                    "destination-station",
                    "transmission-id",
                    "session-reference",
                    "message-id",
                    "recovery-reference",
                    "session-protocol",
                    "application-protocol",
                    "content-format",
                    "character-set",
                    "content-encoding",
                    "original-message"
            );

    // ==================================================
    // STATIC MISSION DEFINITIONS
    // ==================================================

    @PostConstruct
    public void validateDefinitions() {

        List<OSIVaultMission> missions =
                OSIVaultMissionData.all();

        require(
                missions.size() == OSIVaultData.TOTAL_MISSIONS,
                "Invalid mission count."
        );

        Set<String> ids = new HashSet<>();
        Set<String> outputTypes = new HashSet<>();

        for (int index = 0; index < missions.size(); index++) {

            OSIVaultMission current = missions.get(index);

            require(
                    current.globalSequence() == index + 1,
                    "Invalid mission order: " + current.id()
            );

            require(
                    ids.add(current.id()),
                    "Duplicate mission identifier."
            );

            require(
                    outputTypes.add(current.outputArtifactType()),
                    "Duplicate output artifact type."
            );

            require(
                    !current.toolId().isBlank(),
                    "Missing mission tool."
            );

            if (index == 0) {

                require(
                        "RAW_SIGNAL".equals(
                                current.inputArtifactType()
                        ),
                        "Invalid initial artifact."
                );

            } else {

                OSIVaultMission previous =
                        missions.get(index - 1);

                require(
                        previous.outputArtifactType().equals(
                                current.inputArtifactType()
                        ),
                        "Broken artifact chain: " + current.id()
                );
            }
        }

        validateLayerDefinitions();

        validateScoreDefinitions(missions);
    }

    // ==================================================
    // LAYER DEFINITIONS
    // ==================================================

    private void validateLayerDefinitions() {

        require(
                OSIVaultLayer.values().length
                        == OSIVaultData.TOTAL_LAYERS,
                "Invalid layer count."
        );

        for (OSIVaultLayer layer : OSIVaultLayer.values()) {

            List<OSIVaultMission> missions =
                    OSIVaultMissionData.byLayer(layer);

            require(
                    missions.size() == 3,
                    "Invalid layer mission count."
            );

            for (int index = 0;
                 index < missions.size();
                 index++) {

                require(
                        missions.get(index).sequence()
                                == index + 1,
                        "Invalid layer mission sequence."
                );
            }

            int layerScore = missions.stream()
                    .mapToInt(OSIVaultMission::maxScore)
                    .sum();

            require(
                    layerScore == 100,
                    "Invalid layer maximum score."
            );

            require(
                    layer.getArtifactType().equals(
                            missions.getLast()
                                    .outputArtifactType()
                    ),
                    "Invalid final layer artifact."
            );
        }
    }

    // ==================================================
    // SCORE DEFINITIONS
    // ==================================================

    private void validateScoreDefinitions(
            List<OSIVaultMission> missions
    ) {

        require(
                OSIVaultFinalPhase.values().length
                        == OSIVaultData.TOTAL_FINAL_PHASES,
                "Invalid final phase count."
        );

        int missionScore = missions.stream()
                .mapToInt(OSIVaultMission::maxScore)
                .sum();

        int finalScore = Arrays.stream(
                        OSIVaultFinalPhase.values()
                )
                .mapToInt(OSIVaultFinalPhase::getMaxScore)
                .sum();

        require(
                missionScore == 700,
                "Invalid mission maximum score."
        );

        require(
                finalScore == 300,
                "Invalid final vault maximum score."
        );

        require(
                missionScore + finalScore
                        == OSIVaultData.MAX_SCORE.intValueExact(),
                "Invalid challenge maximum score."
        );
    }

    // ==================================================
    // GENERATED DATASET VALIDATION
    // ==================================================

    public void validateDataset(OSIVaultDataset dataset) {

        require(
                dataset != null,
                "Dataset is required."
        );

        require(
                dataset.schemaVersion()
                        == OSIVaultDataset.SCHEMA_VERSION,
                "Unsupported dataset schema."
        );

        require(
                SCENARIO_ID.equals(dataset.scenarioId()),
                "Invalid scenario identifier."
        );

        Map<String, String> resources =
                dataset.resources();

        for (String resourceId : REQUIRED_RESOURCES) {

            String value = resources.get(resourceId);

            require(
                    value != null && !value.isBlank(),
                    "Missing dataset resource: " + resourceId
            );
        }

        requireResourceValue(
                dataset,
                "dataset-profile",
                DATASET_PROFILE
        );

        validateIdentifiers(dataset);

        validateScenarioResources(dataset);

        validateMessage(dataset);
    }

    // ==================================================
    // IDENTIFIER VALIDATION
    // ==================================================

    private void validateIdentifiers(
            OSIVaultDataset dataset
    ) {

        requirePattern(
                dataset,
                "archive-id",
                "NX07-[0-9]{6}"
        );

        requirePattern(
                dataset,
                "channel-id",
                "CH-[1-9][0-9]"
        );

        requirePattern(
                dataset,
                "transmission-id",
                "TX-[0-9]{6}"
        );

        requirePattern(
                dataset,
                "session-reference",
                "SESSION-[0-9]{6}"
        );

        requirePattern(
                dataset,
                "message-id",
                "MSG-[0-9]{6}"
        );

        requirePattern(
                dataset,
                "recovery-reference",
                "REC-[0-9]{6}"
        );
    }

    // ==================================================
    // SCENARIO CONSISTENCY
    // ==================================================

    private void validateScenarioResources(
            OSIVaultDataset dataset
    ) {

        requireResourceValue(
                dataset,
                "origin-station",
                "NEXUS-07"
        );

        requireResourceValue(
                dataset,
                "destination-station",
                "ARCHIVE"
        );

        requireResourceValue(
                dataset,
                "session-protocol",
                "AETHER-SESSION/1.0"
        );

        requireResourceValue(
                dataset,
                "application-protocol",
                "AETHER/1.0"
        );

        requireResourceValue(
                dataset,
                "content-format",
                "text/plain"
        );

        requireResourceValue(
                dataset,
                "character-set",
                "UTF-8"
        );

        requireResourceValue(
                dataset,
                "content-encoding",
                "BASE64"
        );

        String manifest =
                dataset.requireResource("archive-manifest");

        require(
                manifest.lines().anyMatch(
                        line -> line.equals(
                                "ARCHIVE: "
                                        + dataset.requireResource(
                                        "archive-id"
                                )
                        )
                ),
                "Archive manifest identifier mismatch."
        );

        require(
                manifest.lines().anyMatch(
                        line -> line.equals(
                                "CHANNEL: "
                                        + dataset.requireResource(
                                        "channel-id"
                                )
                        )
                ),
                "Archive manifest channel mismatch."
        );
    }

    // ==================================================
    // ORIGINAL MESSAGE VALIDATION
    // ==================================================

    private void validateMessage(
            OSIVaultDataset dataset
    ) {

        String message =
                dataset.requireResource("original-message");

        int byteLength = message.getBytes(
                StandardCharsets.UTF_8
        ).length;

        require(
                byteLength >= 32 && byteLength <= 4096,
                "Invalid original message length."
        );

        require(
                message.lines().anyMatch(
                        line -> line.equals(
                                "Archive reference: "
                                        + dataset.requireResource(
                                        "archive-id"
                                )
                                        + "."
                        )
                ),
                "Message archive reference mismatch."
        );

        require(
                message.lines().anyMatch(
                        line -> line.equals(
                                "Recovery reference: "
                                        + dataset.requireResource(
                                        "recovery-reference"
                                )
                                        + "."
                        )
                ),
                "Message recovery reference mismatch."
        );

        require(
                message.startsWith(
                        dataset.requireResource("origin-station")
                                + " "
                ),
                "Message origin mismatch."
        );
    }

    // ==================================================
    // VALIDATION HELPERS
    // ==================================================

    private void requirePattern(
            OSIVaultDataset dataset,
            String resourceId,
            String pattern
    ) {

        require(
                dataset.requireResource(resourceId)
                        .matches(pattern),
                "Invalid resource format: " + resourceId
        );
    }

    private void requireResourceValue(
            OSIVaultDataset dataset,
            String resourceId,
            String expected
    ) {

        require(
                expected.equals(
                        dataset.requireResource(resourceId)
                ),
                "Invalid resource value: " + resourceId
        );
    }

    private void require(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new IllegalStateException(
                    "OSIVault configuration error: " + message
            );
        }
    }
}
