package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultArtifact;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMission;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultSession;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class OSIVaultDependencyValidator {

    private final OSIVaultArtifactEngine artifactEngine;

    public OSIVaultDependencyValidator(
            OSIVaultArtifactEngine artifactEngine
    ) {
        this.artifactEngine = artifactEngine;
    }

    public OSIVaultArtifact requireParent(
            OSIVaultSession session,
            OSIVaultMission mission
    ) {

        Objects.requireNonNull(session);
        Objects.requireNonNull(mission);

        OSIVaultMission previous =
                OSIVaultMissionData.previous(mission.id());

        if (previous == null) {
            return null;
        }

        if (!session.requireMission(previous.id()).completed()) {

            throw new IllegalStateException(
                    "Previous mission has not been completed."
            );
        }

        var matchingArtifacts = session.artifacts()
                .values()
                .stream()
                .filter(artifact ->
                        previous.id().equals(artifact.missionId())
                )
                .toList();

        if (matchingArtifacts.size() != 1) {

            throw new IllegalStateException(
                    "Invalid parent artifact count."
            );
        }

        OSIVaultArtifact parent = matchingArtifacts.get(0);

        if (!mission.inputArtifactType().equals(parent.type())) {

            throw new IllegalStateException(
                    "Parent artifact type mismatch."
            );
        }

        if (parent.layerNumber()
                != previous.layer().getNumber()) {

            throw new IllegalStateException(
                    "Parent artifact layer mismatch."
            );
        }

        if (!artifactEngine.verifyIntegrity(parent)) {

            throw new IllegalStateException(
                    "Parent artifact integrity verification failed."
            );
        }

        return parent;
    }

    public void validateCompletedChain(
            OSIVaultSession session
    ) {

        OSIVaultArtifact previousArtifact = null;

        for (OSIVaultMission mission :
                OSIVaultMissionData.all()) {

            if (!session.requireMission(mission.id()).completed()) {

                throw new IllegalStateException(
                        "Mission chain is incomplete."
                );
            }

            var matchingArtifacts = session.artifacts()
                    .values()
                    .stream()
                    .filter(artifact ->
                            mission.id().equals(artifact.missionId())
                    )
                    .toList();

            if (matchingArtifacts.size() != 1) {

                throw new IllegalStateException(
                        "Invalid mission artifact count."
                );
            }

            OSIVaultArtifact current =
                    matchingArtifacts.get(0);

            if (!mission.outputArtifactType()
                    .equals(current.type())) {

                throw new IllegalStateException(
                        "Artifact type mismatch."
                );
            }

            if (current.layerNumber()
                    != mission.layer().getNumber()) {

                throw new IllegalStateException(
                        "Artifact layer mismatch."
                );
            }

            if (!artifactEngine.verifyIntegrity(current)) {

                throw new IllegalStateException(
                        "Artifact integrity verification failed."
                );
            }

            String expectedParentId =
                    previousArtifact == null
                            ? null
                            : previousArtifact.id();

            if (!Objects.equals(
                    expectedParentId,
                    current.parentArtifactId()
            )) {

                throw new IllegalStateException(
                        "Broken artifact dependency chain."
                );
            }

            previousArtifact = current;
        }

        if (session.artifacts().size()
                != OSIVaultMissionData.all().size()) {

            throw new IllegalStateException(
                    "Unexpected artifacts in mission chain."
            );
        }
    }
}
