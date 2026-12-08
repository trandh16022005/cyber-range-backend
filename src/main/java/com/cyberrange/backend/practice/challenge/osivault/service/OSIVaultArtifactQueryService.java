package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;
import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultArtifactResponses.*;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class OSIVaultArtifactQueryService {

    private final OSIVaultAttemptService attemptService;

    private final OSIVaultAttemptStateService stateService;

    private final OSIVaultArtifactEngine artifactEngine;

    private final OSIVaultLayerKeyEngine layerKeyEngine;

    public OSIVaultArtifactQueryService(
            OSIVaultAttemptService attemptService,
            OSIVaultAttemptStateService stateService,
            OSIVaultArtifactEngine artifactEngine,
            OSIVaultLayerKeyEngine layerKeyEngine
    ) {

        this.attemptService = attemptService;
        this.stateService = stateService;
        this.artifactEngine = artifactEngine;
        this.layerKeyEngine = layerKeyEngine;
    }

    // ==================================================
    // ARTIFACT COLLECTION
    // ==================================================

    public ArtifactCollectionResponse getArtifacts(
            Long userId,
            Long attemptId
    ) {

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        attemptId
                );

        OSIVaultAttemptState state =
                stateService.readState(attempt);

        OSIVaultSession session =
                state.session();

        List<ArtifactView> artifacts =
                new ArrayList<>();

        // Preserve the canonical mission order.
        for (OSIVaultMission mission :
                OSIVaultMissionData.all()) {

            OSIVaultMissionProgress progress =
                    session.requireMission(
                            mission.id()
                    );

            if (!progress.completed()) {
                continue;
            }

            OSIVaultArtifact artifact =
                    requireMissionArtifact(
                            session,
                            mission
                    );

            artifacts.add(
                    new ArtifactView(

                            artifact.id(),

                            artifact.missionId(),

                            artifact.layerNumber(),

                            artifact.type(),

                            artifact.name(),

                            artifact.contentType(),

                            artifact.checksum(),

                            artifact.parentArtifactId(),

                            true
                    )
            );
        }

        if (artifacts.size()
                != session.artifacts().size()) {

            throw new IllegalStateException(
                    "Unexpected OSIVault artifacts."
            );
        }

        return new ArtifactCollectionResponse(

                attempt.getId(),

                session.revision(),

                artifacts.size(),

                OSIVaultData.TOTAL_MISSIONS,

                List.copyOf(artifacts)
        );
    }

    // ==================================================
    // LAYER KEY COLLECTION
    // ==================================================

    public LayerKeyCollectionResponse getLayerKeys(
            Long userId,
            Long attemptId
    ) {

        PracticeLabAttempt attempt =
                requireCurrentAttempt(
                        userId,
                        attemptId
                );

        OSIVaultAttemptState state =
                stateService.readState(attempt);

        OSIVaultSession session =
                state.session();

        List<LayerKeyView> keys =
                new ArrayList<>();

        for (OSIVaultLayer layer :
                OSIVaultLayer.values()) {

            int layerNumber =
                    layer.getNumber();

            String key =
                    session.layerKeys()
                            .get(layerNumber);

            if (key == null) {

                keys.add(
                        new LayerKeyView(

                                layerNumber,

                                layer.getDisplayName(),

                                layer.getChapterName(),

                                "LOCKED",

                                null,

                                null,

                                null
                        )
                );

                continue;
            }

            String finalMissionId =
                    "L" + layerNumber + "-M3";

            OSIVaultMission finalMission =
                    OSIVaultMissionData.require(
                            finalMissionId
                    );

            for (OSIVaultMission mission :
                    OSIVaultMissionData.byLayer(layer)) {

                if (!session.requireMission(
                        mission.id()
                ).completed()) {

                    throw new IllegalStateException(
                            "Layer key exists before layer completion."
                    );
                }
            }

            OSIVaultArtifact sourceArtifact =
                    requireMissionArtifact(
                            session,
                            finalMission
                    );

            if (!layerKeyEngine.verifyKey(
                    state.dataset(),
                    layer,
                    sourceArtifact,
                    key
            )) {

                throw new IllegalStateException(
                        "Layer key integrity verification failed."
                );
            }

            keys.add(
                    new LayerKeyView(

                            layerNumber,

                            layer.getDisplayName(),

                            layer.getChapterName(),

                            "RECOVERED",

                            key,

                            sourceArtifact.id(),

                            sourceArtifact.type()
                    )
            );
        }

        return new LayerKeyCollectionResponse(

                attempt.getId(),

                session.revision(),

                session.layerKeys().size(),

                OSIVaultData.TOTAL_LAYERS,

                List.copyOf(keys)
        );
    }

    // ==================================================
    // ARTIFACT VALIDATION
    // ==================================================

    private OSIVaultArtifact requireMissionArtifact(
            OSIVaultSession session,
            OSIVaultMission mission
    ) {

        List<OSIVaultArtifact> matching =
                session.artifacts()
                        .values()
                        .stream()
                        .filter(artifact ->
                                mission.id().equals(
                                        artifact.missionId()
                                )
                        )
                        .toList();

        if (matching.size() != 1) {

            throw new IllegalStateException(
                    "Invalid mission artifact count."
            );
        }

        OSIVaultArtifact artifact =
                matching.get(0);

        if (!mission.outputArtifactType().equals(
                artifact.type()
        )) {

            throw new IllegalStateException(
                    "Mission artifact type mismatch."
            );
        }

        if (artifact.layerNumber()
                != mission.layer().getNumber()) {

            throw new IllegalStateException(
                    "Mission artifact layer mismatch."
            );
        }

        if (!artifactEngine.verifyIntegrity(
                artifact
        )) {

            throw new IllegalStateException(
                    "Artifact integrity verification failed."
            );
        }

        OSIVaultMission previous =
                OSIVaultMissionData.previous(
                        mission.id()
                );

        if (previous == null) {

            if (artifact.parentArtifactId() != null) {

                throw new IllegalStateException(
                        "Unexpected parent artifact."
                );
            }

        } else {

            String parentId =
                    artifact.parentArtifactId();

            OSIVaultArtifact parent =
                    parentId == null
                            ? null
                            : session.artifacts().get(parentId);

            if (parent == null
                    || !previous.id().equals(
                    parent.missionId()
            )
                    || !mission.inputArtifactType().equals(
                    parent.type()
            )
                    || !session.requireMission(
                    previous.id()
            ).completed()
                    || !artifactEngine.verifyIntegrity(parent)) {

                throw new IllegalStateException(
                        "Invalid artifact dependency."
                );
            }
        }

        return artifact;
    }

    // ==================================================
    // ATTEMPT OWNERSHIP
    // ==================================================

    private PracticeLabAttempt requireCurrentAttempt(
            Long userId,
            Long attemptId
    ) {

        if (attemptId == null || attemptId <= 0) {

            throw new BusinessException(
                    "Invalid OSIVault attempt identifier."
            );
        }

        PracticeLabAttempt attempt =
                attemptService
                        .getCurrentAttempt(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "OSIVault attempt not found."
                                )
                        );

        if (!Objects.equals(
                attempt.getId(),
                attemptId
        )) {

            throw new BusinessException(
                    "Attempt is no longer current."
            );
        }

        return attempt;
    }
}
