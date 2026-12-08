package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultMissionProgressEngine {

    private final OSIVaultArtifactEngine artifactEngine;

    private final OSIVaultDependencyValidator dependencyValidator;

    private final OSIVaultScoringEngine scoringEngine;

    private final OSIVaultLayerKeyEngine layerKeyEngine;

    private final OSIVaultHintEngine hintEngine;

    public OSIVaultMissionProgressEngine(
            OSIVaultArtifactEngine artifactEngine,
            OSIVaultDependencyValidator dependencyValidator,
            OSIVaultScoringEngine scoringEngine,
            OSIVaultLayerKeyEngine layerKeyEngine,
            OSIVaultHintEngine hintEngine
    ) {

        this.artifactEngine = artifactEngine;
        this.dependencyValidator = dependencyValidator;
        this.scoringEngine = scoringEngine;
        this.layerKeyEngine = layerKeyEngine;
        this.hintEngine = hintEngine;
    }

    public OSIVaultSession applyValidationResult(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            String missionId,
            OSIVaultValidationResult validationResult
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);
        Objects.requireNonNull(validationResult);

        OSIVaultMission mission =
                OSIVaultMissionData.require(missionId);

        OSIVaultMissionProgress currentProgress =
                session.requireMission(missionId);

        requireActiveMission(
                session,
                currentProgress
        );

        OSIVaultArtifact parent =
                dependencyValidator.requireParent(
                        session,
                        mission
                );

        Map<String, OSIVaultMissionProgress> missions =
                new LinkedHashMap<>(session.missions());

        Map<String, OSIVaultArtifact> artifacts =
                new LinkedHashMap<>(session.artifacts());

        Map<Integer, String> layerKeys =
                new LinkedHashMap<>(session.layerKeys());

        OSIVaultMissionProgress attempted =
                currentProgress.recordAttempt();

        // Incorrect submission:
        // preserve score and record the attempt.
        if (!validationResult.correct()) {

            missions.put(
                    missionId,
                    attempted
            );

            return session.withState(
                    missions,
                    artifacts,
                    layerKeys,
                    session.finalProgress()
            );
        }

        boolean artifactAlreadyExists =
                artifacts.values()
                        .stream()
                        .anyMatch(
                                artifact -> missionId.equals(
                                        artifact.missionId()
                                )
                        );

        if (artifactAlreadyExists) {

            throw new IllegalStateException(
                    "Mission artifact already exists."
            );
        }

        // Correct submission:
        // create a verified artifact.
        OSIVaultArtifact artifact =
                artifactEngine.createVerifiedArtifact(
                        mission,
                        validationResult.artifactContent(),
                        validationResult.artifactContentType(),
                        parent
                );

        if (artifacts.putIfAbsent(
                artifact.id(),
                artifact
        ) != null) {

            throw new IllegalStateException(
                    "Duplicate artifact identifier."
            );
        }

        // Calculate and verify awarded score.
        int expectedScore =
                scoringEngine.calculateAwardedScore(
                        mission.maxScore(),
                        attempted.hintsUsed()
                ).intValueExact();

        OSIVaultMissionProgress completed =
                attempted.complete(
                        mission.maxScore()
                );

        if (completed.awardedScore() != expectedScore) {

            throw new IllegalStateException(
                    "Mission awarded score mismatch."
            );
        }

        missions.put(
                missionId,
                completed
        );

        // The third mission completes a layer.
        if (mission.sequence() == 3) {

            int layerNumber =
                    mission.layer().getNumber();

            if (layerKeys.containsKey(layerNumber)) {

                throw new IllegalStateException(
                        "Layer key already exists."
                );
            }

            String layerKey =
                    layerKeyEngine.generateKey(
                            dataset,
                            mission.layer(),
                            artifact
                    );

            layerKeys.put(
                    layerNumber,
                    layerKey
            );
        }

        // Unlock the next mission.
        OSIVaultMission nextMission =
                OSIVaultMissionData.next(missionId);

        if (nextMission != null) {

            OSIVaultMissionProgress nextProgress =
                    missions.get(nextMission.id());

            if (nextProgress == null
                    || nextProgress.status()
                    != OSIVaultMissionStatus.LOCKED) {

                throw new IllegalStateException(
                        "Invalid next mission state."
                );
            }

            missions.put(
                    nextMission.id(),
                    nextProgress.unlock()
            );
        }

        OSIVaultSession updatedSession =
                session.withState(
                        missions,
                        artifacts,
                        layerKeys,
                        session.finalProgress()
                );

        // Verify the complete artifact chain
        // before allowing access to Final Vault.
        if (updatedSession.finalChallengeUnlocked()) {

            dependencyValidator.validateCompletedChain(
                    updatedSession
            );
        }

        return updatedSession;
    }

    public OSIVaultSession revealMissionHint(
            OSIVaultSession session,
            String missionId,
            int requestedLevel
    ) {

        Objects.requireNonNull(session);

        OSIVaultMission mission =
                OSIVaultMissionData.require(missionId);

        OSIVaultMissionProgress currentProgress =
                session.requireMission(missionId);

        OSIVaultMissionProgress updatedProgress =
                hintEngine.revealMissionHint(
                        mission,
                        currentProgress,
                        requestedLevel
                );

        // Viewing an already revealed hint
        // does not change the session revision.
        if (updatedProgress.equals(currentProgress)) {
            return session;
        }

        requireActiveMission(
                session,
                currentProgress
        );

        Map<String, OSIVaultMissionProgress> missions =
                new LinkedHashMap<>(session.missions());

        missions.put(
                missionId,
                updatedProgress
        );

        return session.withState(
                missions,
                session.artifacts(),
                session.layerKeys(),
                session.finalProgress()
        );
    }

    private void requireActiveMission(
            OSIVaultSession session,
            OSIVaultMissionProgress progress
    ) {

        if (session.completed()) {

            throw new IllegalStateException(
                    "OSIVault session is already completed."
            );
        }

        if (progress.status()
                == OSIVaultMissionStatus.LOCKED) {

            throw new IllegalStateException(
                    "Mission is locked."
            );
        }

        if (progress.completed()) {

            throw new IllegalStateException(
                    "Mission is already completed."
            );
        }
    }
}
