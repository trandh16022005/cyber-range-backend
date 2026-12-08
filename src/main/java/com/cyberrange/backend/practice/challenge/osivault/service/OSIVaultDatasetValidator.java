package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;
import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultFinalPhase;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultLayer;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMission;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class OSIVaultDatasetValidator {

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

        for (OSIVaultLayer layer : OSIVaultLayer.values()) {

            List<OSIVaultMission> layerMissions =
                    OSIVaultMissionData.byLayer(layer);

            require(
                    layerMissions.size() == 3,
                    "Invalid layer mission count."
            );

            int layerScore = layerMissions.stream()
                    .mapToInt(OSIVaultMission::maxScore)
                    .sum();

            require(
                    layerScore == 100,
                    "Invalid layer maximum score."
            );

            require(
                    layer.getArtifactType().equals(
                            layerMissions.getLast()
                                    .outputArtifactType()
                    ),
                    "Invalid final layer artifact."
            );
        }

        int missionScore = missions.stream()
                .mapToInt(OSIVaultMission::maxScore)
                .sum();

        int finalScore = Arrays.stream(
                        OSIVaultFinalPhase.values()
                )
                .mapToInt(OSIVaultFinalPhase::getMaxScore)
                .sum();

        require(
                missionScore + finalScore
                        == OSIVaultData.MAX_SCORE.intValueExact(),
                "Invalid challenge maximum score."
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
