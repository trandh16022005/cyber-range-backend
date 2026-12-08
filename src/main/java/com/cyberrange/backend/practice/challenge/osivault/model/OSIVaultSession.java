package com.cyberrange.backend.practice.challenge.osivault.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record OSIVaultSession(
        int schemaVersion,
        long revision,
        Map<String, OSIVaultMissionProgress> missions,
        Map<String, OSIVaultArtifact> artifacts,
        Map<Integer, String> layerKeys,
        OSIVaultFinalProgress finalProgress
) {

    public static final int SCHEMA_VERSION = 1;
    public static final int TOTAL_LAYERS = 7;
    public static final int TOTAL_MISSIONS = 21;
    public static final int MAX_SCORE = 1000;

    public OSIVaultSession {

        if (schemaVersion != SCHEMA_VERSION) {
            throw new IllegalArgumentException(
                    "Unsupported session schema version."
            );
        }

        if (revision < 0) {
            throw new IllegalArgumentException(
                    "Invalid session revision."
            );
        }

        Objects.requireNonNull(missions);
        Objects.requireNonNull(artifacts);
        Objects.requireNonNull(layerKeys);
        Objects.requireNonNull(finalProgress);

        missions = Map.copyOf(missions);
        artifacts = Map.copyOf(artifacts);
        layerKeys = Map.copyOf(layerKeys);

        if (missions.size() != TOTAL_MISSIONS) {
            throw new IllegalArgumentException(
                    "Invalid mission count."
            );
        }

        boolean previousCompleted = true;

        int completedCount = 0;

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            int completedInLayer = 0;

            for (int sequence = 1;
                 sequence <= 3;
                 sequence++) {

                String missionId =
                        missionId(layer, sequence);

                OSIVaultMissionProgress progress =
                        missions.get(missionId);

                if (progress == null
                        || !missionId.equals(
                        progress.missionId()
                )) {

                    throw new IllegalArgumentException(
                            "Missing mission: " + missionId
                    );
                }

                int maxScore = switch (sequence) {
                    case 1 -> 20;
                    case 2 -> 30;
                    case 3 -> 50;
                    default -> throw new IllegalStateException();
                };

                if (progress.awardedScore() > maxScore
                        || progress.hintPenalty() > maxScore
                        || progress.hintsUsed() > 3) {

                    throw new IllegalArgumentException(
                            "Invalid mission score."
                    );
                }

                if (!previousCompleted
                        && progress.status()
                        != OSIVaultMissionStatus.LOCKED) {

                    throw new IllegalArgumentException(
                            "Mission sequence is invalid."
                    );
                }

                if (previousCompleted
                        && progress.status()
                        == OSIVaultMissionStatus.LOCKED) {

                    throw new IllegalArgumentException(
                            "Next mission must be unlocked."
                    );
                }

                if (progress.completed()) {

                    completedCount++;
                    completedInLayer++;
                }

                previousCompleted = progress.completed();
            }

            if (layerKeys.containsKey(layer)
                    && completedInLayer != 3) {

                throw new IllegalArgumentException(
                        "Layer key requires completed missions."
                );
            }

            if (completedInLayer == 3
                    && !layerKeys.containsKey(layer)) {

                throw new IllegalArgumentException(
                        "Completed layer requires a layer key."
                );
            }
        }

        for (Map.Entry<Integer, String> entry :
                layerKeys.entrySet()) {

            if (entry.getKey() < 1
                    || entry.getKey() > TOTAL_LAYERS
                    || entry.getValue().isBlank()) {

                throw new IllegalArgumentException(
                        "Invalid layer key."
                );
            }
        }

        if (artifacts.size() != completedCount) {
            throw new IllegalArgumentException(
                    "Artifact count must match completed missions."
            );
        }

        for (Map.Entry<String, OSIVaultArtifact> entry :
                artifacts.entrySet()) {

            OSIVaultArtifact artifact = entry.getValue();

            if (!entry.getKey().equals(artifact.id())) {
                throw new IllegalArgumentException(
                        "Artifact identifier mismatch."
                );
            }

            OSIVaultMissionProgress progress =
                    missions.get(artifact.missionId());

            if (progress == null || !progress.completed()) {
                throw new IllegalArgumentException(
                        "Artifact belongs to incomplete mission."
                );
            }
        }

        boolean finalUnlocked =
                completedCount == TOTAL_MISSIONS
                        && layerKeys.size() == TOTAL_LAYERS;

        if (!finalUnlocked
                && (finalProgress.attempts() > 0
                || finalProgress.hintsUsed() > 0
                || finalProgress.flagVerified())) {

            throw new IllegalArgumentException(
                    "Final challenge is locked."
            );
        }
    }

    public static OSIVaultSession initial() {

        Map<String, OSIVaultMissionProgress> missions =
                new LinkedHashMap<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            for (int sequence = 1;
                 sequence <= 3;
                 sequence++) {

                String missionId =
                        missionId(layer, sequence);

                missions.put(
                        missionId,
                        OSIVaultMissionProgress.initial(
                                missionId,
                                layer == 1 && sequence == 1
                        )
                );
            }
        }

        return new OSIVaultSession(
                SCHEMA_VERSION,
                0,
                missions,
                Map.of(),
                Map.of(),
                OSIVaultFinalProgress.initial()
        );
    }

    public int completedMissions() {

        return (int) missions.values()
                .stream()
                .filter(OSIVaultMissionProgress::completed)
                .count();
    }

    public int missionScore() {

        return missions.values()
                .stream()
                .mapToInt(
                        OSIVaultMissionProgress::awardedScore
                )
                .sum();
    }

    public BigDecimal totalScore() {

        return BigDecimal.valueOf(missionScore())
                .add(finalProgress.awardedScore())
                .setScale(2);
    }

    public boolean finalChallengeUnlocked() {

        return completedMissions() == TOTAL_MISSIONS
                && layerKeys.size() == TOTAL_LAYERS;
    }

    public boolean completed() {

        return finalChallengeUnlocked()
                && finalProgress.completed();
    }

    public OSIVaultMissionProgress requireMission(
            String missionId
    ) {

        OSIVaultMissionProgress progress =
                missions.get(missionId);

        if (progress == null) {
            throw new IllegalArgumentException(
                    "Unknown mission: " + missionId
            );
        }

        return progress;
    }

    public OSIVaultSession withState(
            Map<String, OSIVaultMissionProgress> updatedMissions,
            Map<String, OSIVaultArtifact> updatedArtifacts,
            Map<Integer, String> updatedLayerKeys,
            OSIVaultFinalProgress updatedFinalProgress
    ) {

        return new OSIVaultSession(
                schemaVersion,
                Math.incrementExact(revision),
                updatedMissions,
                updatedArtifacts,
                updatedLayerKeys,
                updatedFinalProgress
        );
    }

    public List<OSIVaultLayerProgress> layerProgress() {

        List<OSIVaultLayerProgress> result =
                new ArrayList<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            int completed = 0;
            int awardedScore = 0;

            for (int sequence = 1;
                 sequence <= 3;
                 sequence++) {

                OSIVaultMissionProgress progress =
                        requireMission(
                                missionId(layer, sequence)
                        );

                if (progress.completed()) {
                    completed++;
                }

                awardedScore += progress.awardedScore();
            }

            result.add(
                    new OSIVaultLayerProgress(
                            layer,
                            completed,
                            awardedScore,
                            layerKeys.containsKey(layer)
                    )
            );
        }

        return List.copyOf(result);
    }

    private static String missionId(
            int layer,
            int sequence
    ) {

        return "L" + layer + "-M" + sequence;
    }
}
