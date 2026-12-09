package com.cyberrange.backend.practice.challenge.osivault.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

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

    public static final int MISSIONS_PER_LAYER = 3;

    public static final int TOTAL_MISSIONS = 21;

    public static final int TOTAL_FINAL_PHASES = 3;

    public static final int MAX_LAYER_SCORE = 100;

    public static final int MAX_MISSION_SCORE = 700;

    public static final int MAX_FINAL_SCORE = 300;

    public static final int MAX_SCORE = 1000;

    // ==================================================
    // CONSTRUCTOR AND SESSION VALIDATION
    // ==================================================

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

        Objects.requireNonNull(
                missions,
                "Mission progress is required."
        );

        Objects.requireNonNull(
                artifacts,
                "Mission artifacts are required."
        );

        Objects.requireNonNull(
                layerKeys,
                "Layer keys are required."
        );

        Objects.requireNonNull(
                finalProgress,
                "Final progress is required."
        );

        missions = Map.copyOf(missions);

        artifacts = Map.copyOf(artifacts);

        layerKeys = Map.copyOf(layerKeys);

        int completedCount =
                validateMissionProgress(
                        missions,
                        layerKeys
                );

        validateLayerKeys(layerKeys);

        validateMissionArtifacts(
                missions,
                artifacts,
                completedCount
        );

        validateFinalProgress(
                completedCount,
                layerKeys,
                artifacts,
                finalProgress
        );

        validateTotalScore(
                missions,
                finalProgress
        );
    }

    // ==================================================
    // INITIAL SESSION
    // ==================================================

    public static OSIVaultSession initial() {

        Map<String, OSIVaultMissionProgress> missions =
                new LinkedHashMap<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            for (int sequence = 1;
                 sequence <= MISSIONS_PER_LAYER;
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

    // ==================================================
    // MISSION PROGRESS VALIDATION
    // ==================================================

    private static int validateMissionProgress(
            Map<String, OSIVaultMissionProgress> missions,
            Map<Integer, String> layerKeys
    ) {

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
                 sequence <= MISSIONS_PER_LAYER;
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

                validateMissionScore(
                        progress,
                        sequence
                );

                if (!previousCompleted
                        && progress.status()
                        != OSIVaultMissionStatus.LOCKED) {

                    throw new IllegalArgumentException(
                            "Mission sequence is invalid: "
                                    + missionId
                    );
                }

                if (previousCompleted
                        && progress.status()
                        == OSIVaultMissionStatus.LOCKED) {

                    throw new IllegalArgumentException(
                            "Next mission must be unlocked: "
                                    + missionId
                    );
                }

                if (progress.completed()) {

                    completedCount++;

                    completedInLayer++;
                }

                previousCompleted =
                        progress.completed();
            }

            boolean layerCompleted =
                    completedInLayer
                            == MISSIONS_PER_LAYER;

            boolean keyRecovered =
                    layerKeys.containsKey(layer);

            if (keyRecovered && !layerCompleted) {

                throw new IllegalArgumentException(
                        "Layer key requires completed missions: "
                                + layer
                );
            }

            if (layerCompleted && !keyRecovered) {

                throw new IllegalArgumentException(
                        "Completed layer requires a layer key: "
                                + layer
                );
            }
        }

        return completedCount;
    }

    // ==================================================
    // MISSION SCORE VALIDATION
    // ==================================================

    private static void validateMissionScore(
            OSIVaultMissionProgress progress,
            int sequence
    ) {

        int maxScore =
                missionMaximumScore(sequence);

        if (progress.awardedScore() < 0
                || progress.awardedScore() > maxScore
                || progress.hintPenalty() < 0
                || progress.hintPenalty() > maxScore
                || progress.hintsUsed() < 0
                || progress.hintsUsed() > 3) {

            throw new IllegalArgumentException(
                    "Invalid mission score: "
                            + progress.missionId()
            );
        }

        int expectedPenalty = switch (
                progress.hintsUsed()
                ) {

            case 0 -> 0;

            case 1 -> maxScore * 10 / 100;

            case 2 -> maxScore * 30 / 100;

            case 3 -> maxScore * 60 / 100;

            default -> throw new IllegalArgumentException(
                    "Invalid mission hint count."
            );
        };

        if (progress.hintPenalty() != expectedPenalty) {

            throw new IllegalArgumentException(
                    "Mission hint penalty mismatch: "
                            + progress.missionId()
            );
        }

        if (progress.completed()) {

            int expectedScore =
                    maxScore - expectedPenalty;

            if (progress.awardedScore()
                    != expectedScore) {

                throw new IllegalArgumentException(
                        "Completed mission score mismatch: "
                                + progress.missionId()
                );
            }

        } else if (progress.awardedScore() != 0) {

            throw new IllegalArgumentException(
                    "Incomplete mission cannot have awarded score."
            );
        }

        if (progress.status()
                == OSIVaultMissionStatus.LOCKED
                && (progress.attempts() > 0
                || progress.hintsUsed() > 0)) {

            throw new IllegalArgumentException(
                    "Locked mission cannot contain activity."
            );
        }
    }

    // ==================================================
    // LAYER KEY VALIDATION
    // ==================================================

    private static void validateLayerKeys(
            Map<Integer, String> layerKeys
    ) {

        if (layerKeys.size() > TOTAL_LAYERS) {

            throw new IllegalArgumentException(
                    "Invalid layer key count."
            );
        }

        Set<String> uniqueKeys =
                new HashSet<>();

        for (Map.Entry<Integer, String> entry :
                layerKeys.entrySet()) {

            int layer =
                    entry.getKey();

            String key =
                    entry.getValue();

            validateLayerNumber(layer);

            if (key.isBlank()) {

                throw new IllegalArgumentException(
                        "Layer key cannot be blank."
                );
            }

            if (!uniqueKeys.add(key)) {

                throw new IllegalArgumentException(
                        "Duplicate layer key."
                );
            }
        }
    }

    // ==================================================
    // MISSION ARTIFACT VALIDATION
    // ==================================================

    private static void validateMissionArtifacts(
            Map<String, OSIVaultMissionProgress> missions,
            Map<String, OSIVaultArtifact> artifacts,
            int completedCount
    ) {

        if (artifacts.size() != completedCount) {

            throw new IllegalArgumentException(
                    "Artifact count must match completed missions."
            );
        }

        Map<String, OSIVaultArtifact> artifactsByMission =
                new LinkedHashMap<>();

        for (Map.Entry<String, OSIVaultArtifact> entry :
                artifacts.entrySet()) {

            OSIVaultArtifact artifact =
                    entry.getValue();

            if (!entry.getKey().equals(
                    artifact.id()
            )) {

                throw new IllegalArgumentException(
                        "Artifact identifier mismatch."
                );
            }

            OSIVaultMissionProgress progress =
                    missions.get(
                            artifact.missionId()
                    );

            if (progress == null
                    || !progress.completed()) {

                throw new IllegalArgumentException(
                        "Artifact belongs to incomplete mission."
                );
            }

            OSIVaultArtifact previous =
                    artifactsByMission.putIfAbsent(
                            artifact.missionId(),
                            artifact
                    );

            if (previous != null) {

                throw new IllegalArgumentException(
                        "Mission cannot contain multiple artifacts: "
                                + artifact.missionId()
                );
            }
        }

        // Validate the complete sequential dependency chain.

        String previousArtifactId = null;

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            for (int sequence = 1;
                 sequence <= MISSIONS_PER_LAYER;
                 sequence++) {

                String missionId =
                        missionId(layer, sequence);

                OSIVaultMissionProgress progress =
                        missions.get(missionId);

                if (!progress.completed()) {
                    continue;
                }

                OSIVaultArtifact artifact =
                        artifactsByMission.get(missionId);

                if (artifact == null) {

                    throw new IllegalArgumentException(
                            "Completed mission requires an artifact: "
                                    + missionId
                    );
                }

                if (artifact.layerNumber() != layer) {

                    throw new IllegalArgumentException(
                            "Artifact layer mismatch: "
                                    + missionId
                    );
                }

                if (!Objects.equals(
                        previousArtifactId,
                        artifact.parentArtifactId()
                )) {

                    throw new IllegalArgumentException(
                            "Invalid mission artifact dependency: "
                                    + missionId
                    );
                }

                previousArtifactId =
                        artifact.id();
            }
        }
    }

    // ==================================================
    // FINAL VAULT PROGRESS VALIDATION
    // ==================================================

    private static void validateFinalProgress(
            int completedCount,
            Map<Integer, String> layerKeys,
            Map<String, OSIVaultArtifact> missionArtifacts,
            OSIVaultFinalProgress finalProgress
    ) {

        boolean finalUnlocked =
                completedCount == TOTAL_MISSIONS
                        && layerKeys.size() == TOTAL_LAYERS;

        boolean hasFinalActivity =
                finalProgress.attempts() > 0

                        || finalProgress.hintsUsed() > 0

                        || finalProgress.completedPhases() > 0

                        || !finalProgress.finalArtifacts()
                        .isEmpty()

                        || finalProgress.flagIssued()

                        || finalProgress.flagVerified()

                        || finalProgress.awardedScore()
                        .signum() != 0;

        if (!finalUnlocked && hasFinalActivity) {

            throw new IllegalArgumentException(
                    "Final challenge is locked."
            );
        }

        if (finalProgress.completedPhases()
                > TOTAL_FINAL_PHASES) {

            throw new IllegalArgumentException(
                    "Invalid completed final phase count."
            );
        }

        if (finalProgress.finalArtifacts().size()
                != finalProgress.completedPhases()) {

            throw new IllegalArgumentException(
                    "Final artifact count mismatch."
            );
        }

        for (OSIVaultFinalArtifact artifact :
                finalProgress.finalArtifacts().values()) {

            if (missionArtifacts.containsKey(
                    artifact.id()
            )) {

                throw new IllegalArgumentException(
                        "Final artifact ID conflicts with mission artifact."
                );
            }
        }

        if (finalProgress.flagIssued()
                && !finalProgress.vaultAuthorized()) {

            throw new IllegalArgumentException(
                    "Final flag requires vault authorization."
            );
        }

        if (finalProgress.flagVerified()
                && !finalProgress.flagIssued()) {

            throw new IllegalArgumentException(
                    "Final flag must be issued before verification."
            );
        }

        if (finalProgress.completed()
                && !finalUnlocked) {

            throw new IllegalArgumentException(
                    "Incomplete OSI chain cannot complete Final Vault."
            );
        }
    }

    // ==================================================
    // TOTAL SCORE VALIDATION
    // ==================================================

    private static void validateTotalScore(
            Map<String, OSIVaultMissionProgress> missions,
            OSIVaultFinalProgress finalProgress
    ) {

        int missionScore =
                missions.values()
                        .stream()
                        .mapToInt(
                                OSIVaultMissionProgress::awardedScore
                        )
                        .sum();

        BigDecimal finalScore =
                finalProgress.awardedScore();

        if (missionScore < 0
                || missionScore > MAX_MISSION_SCORE) {

            throw new IllegalArgumentException(
                    "Invalid total mission score."
            );
        }

        if (finalScore.signum() < 0
                || finalScore.compareTo(
                BigDecimal.valueOf(
                        MAX_FINAL_SCORE
                )
        ) > 0) {

            throw new IllegalArgumentException(
                    "Invalid final vault score."
            );
        }

        BigDecimal total =
                BigDecimal.valueOf(missionScore)
                        .add(finalScore);

        if (total.compareTo(
                BigDecimal.valueOf(MAX_SCORE)
        ) > 0) {

            throw new IllegalArgumentException(
                    "Session score exceeds maximum score."
            );
        }
    }

    // ==================================================
    // MISSION STATISTICS
    // ==================================================

    public int completedMissions() {

        return (int) missions.values()
                .stream()
                .filter(
                        OSIVaultMissionProgress::completed
                )
                .count();
    }

    public int completedLayers() {

        return layerKeys.size();
    }

    public int recoveredLayerKeys() {

        return layerKeys.size();
    }

    public int missionArtifactCount() {

        return artifacts.size();
    }

    public int finalArtifactCount() {

        return finalProgress.finalArtifacts()
                .size();
    }

    public int totalArtifactCount() {

        return Math.addExact(
                missionArtifactCount(),
                finalArtifactCount()
        );
    }

    // ==================================================
    // MISSION SCORE
    // ==================================================

    public int missionScore() {

        return missions.values()
                .stream()
                .mapToInt(
                        OSIVaultMissionProgress::awardedScore
                )
                .sum();
    }

    public BigDecimal finalScore() {

        return finalProgress.awardedScore();
    }

    public BigDecimal totalScore() {

        return BigDecimal.valueOf(
                        missionScore()
                )
                .add(finalScore())
                .setScale(
                        2,
                        RoundingMode.UNNECESSARY
                );
    }

    public BigDecimal maximumScore() {

        return BigDecimal.valueOf(
                MAX_SCORE
        ).setScale(2);
    }

    // ==================================================
    // ATTEMPT AND HINT STATISTICS
    // ==================================================

    public int missionAttempts() {

        return missions.values()
                .stream()
                .mapToInt(
                        OSIVaultMissionProgress::attempts
                )
                .reduce(
                        0,
                        Math::addExact
                );
    }

    public int finalAttempts() {

        return finalProgress.attempts();
    }

    public int totalAttempts() {

        return Math.addExact(
                missionAttempts(),
                finalAttempts()
        );
    }

    public int missionHintsUsed() {

        return missions.values()
                .stream()
                .mapToInt(
                        OSIVaultMissionProgress::hintsUsed
                )
                .sum();
    }

    public int finalHintsUsed() {

        return finalProgress.hintsUsed();
    }

    public int totalHintsUsed() {

        return Math.addExact(
                missionHintsUsed(),
                finalHintsUsed()
        );
    }

    public int missionHintPenalty() {

        return missions.values()
                .stream()
                .mapToInt(
                        OSIVaultMissionProgress::hintPenalty
                )
                .sum();
    }

    public BigDecimal finalHintPenalty() {

        return finalProgress.totalHintPenalty();
    }

    public BigDecimal totalHintPenalty() {

        return BigDecimal.valueOf(
                        missionHintPenalty()
                )
                .add(finalHintPenalty())
                .setScale(
                        2,
                        RoundingMode.UNNECESSARY
                );
    }

    // ==================================================
    // FINAL VAULT ACCESS
    // ==================================================

    public boolean finalChallengeUnlocked() {

        return completedMissions() == TOTAL_MISSIONS

                && recoveredLayerKeys() == TOTAL_LAYERS

                && missionArtifactCount() == TOTAL_MISSIONS;
    }

    public boolean finalChallengeStarted() {

        return finalChallengeUnlocked()

                && (finalProgress.attempts() > 0

                || finalProgress.hintsUsed() > 0

                || finalProgress.completedPhases() > 0);
    }

    public void requireFinalChallengeUnlocked() {

        if (!finalChallengeUnlocked()) {

            throw new IllegalStateException(
                    "Final Vault requires all seven completed layers."
            );
        }
    }

    public OSIVaultFinalPhase currentFinalPhase() {

        if (!finalChallengeUnlocked()) {
            return null;
        }

        return finalProgress.currentPhase();
    }

    public int completedFinalPhases() {

        return finalProgress.completedPhases();
    }

    public boolean isFinalPhaseAccessible(
            OSIVaultFinalPhase phase
    ) {

        return finalChallengeUnlocked()

                && finalProgress.isAccessible(phase);
    }

    // ==================================================
    // FINAL FLAG STATE
    // ==================================================

    public boolean finalFlagIssued() {

        return finalProgress.flagIssued();
    }

    public boolean finalFlagVerified() {

        return finalProgress.flagVerified();
    }

    // ==================================================
    // SESSION COMPLETION
    // ==================================================

    public boolean completed() {

        return finalChallengeUnlocked()

                && finalProgress.completed();
    }

    // ==================================================
    // MISSION ACCESS
    // ==================================================

    public OSIVaultMissionProgress requireMission(
            String missionId
    ) {

        Objects.requireNonNull(missionId);

        OSIVaultMissionProgress progress =
                missions.get(missionId);

        if (progress == null) {

            throw new IllegalArgumentException(
                    "Unknown mission: " + missionId
            );
        }

        return progress;
    }

    // ==================================================
    // MISSION ARTIFACT ACCESS
    // ==================================================

    public OSIVaultArtifact requireArtifact(
            String artifactId
    ) {

        Objects.requireNonNull(artifactId);

        OSIVaultArtifact artifact =
                artifacts.get(artifactId);

        if (artifact == null) {

            throw new IllegalArgumentException(
                    "Unknown mission artifact."
            );
        }

        return artifact;
    }

    public OSIVaultArtifact requireMissionArtifact(
            String missionId
    ) {

        OSIVaultMissionProgress progress =
                requireMission(missionId);

        if (!progress.completed()) {

            throw new IllegalStateException(
                    "Mission has not been completed: "
                            + missionId
            );
        }

        return artifacts.values()
                .stream()
                .filter(
                        artifact ->
                                missionId.equals(
                                        artifact.missionId()
                                )
                )
                .findFirst()
                .orElseThrow(
                        () -> new IllegalStateException(
                                "Mission artifact is unavailable: "
                                        + missionId
                        )
                );
    }

    // ==================================================
    // LAYER ARTIFACT ACCESS
    // ==================================================

    public OSIVaultArtifact requireLayerArtifact(
            int layerNumber
    ) {

        validateLayerNumber(layerNumber);

        String finalMissionId =
                missionId(
                        layerNumber,
                        MISSIONS_PER_LAYER
                );

        return requireMissionArtifact(
                finalMissionId
        );
    }

    public List<OSIVaultArtifact> orderedLayerArtifacts() {

        requireFinalChallengeUnlocked();

        List<OSIVaultArtifact> result =
                new ArrayList<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            result.add(
                    requireLayerArtifact(layer)
            );
        }

        return List.copyOf(result);
    }

    public List<OSIVaultArtifact> orderedMissionArtifacts() {

        List<OSIVaultArtifact> result =
                new ArrayList<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            for (int sequence = 1;
                 sequence <= MISSIONS_PER_LAYER;
                 sequence++) {

                String missionId =
                        missionId(layer, sequence);

                if (requireMission(
                        missionId
                ).completed()) {

                    result.add(
                            requireMissionArtifact(
                                    missionId
                            )
                    );
                }
            }
        }

        return List.copyOf(result);
    }

    // ==================================================
    // LAYER KEY ACCESS
    // ==================================================

    public String requireLayerKey(
            int layerNumber
    ) {

        validateLayerNumber(layerNumber);

        String key =
                layerKeys.get(layerNumber);

        if (key == null || key.isBlank()) {

            throw new IllegalStateException(
                    "Layer key is unavailable: "
                            + layerNumber
            );
        }

        return key;
    }

    // ==================================================
    // FINAL ARTIFACT ACCESS
    // ==================================================

    public OSIVaultFinalArtifact requireFinalArtifact(
            OSIVaultFinalPhase phase
    ) {

        requireFinalChallengeUnlocked();

        return finalProgress.requireArtifact(
                phase
        );
    }

    public List<OSIVaultFinalArtifact> orderedFinalArtifacts() {

        List<OSIVaultFinalArtifact> result =
                new ArrayList<>();

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            if (finalProgress.hasArtifact(phase)) {

                result.add(
                        finalProgress.requireArtifact(
                                phase
                        )
                );
            }
        }

        return List.copyOf(result);
    }

    // ==================================================
    // GENERAL IMMUTABLE SESSION UPDATE
    // ==================================================

    public OSIVaultSession withState(
            Map<String, OSIVaultMissionProgress> updatedMissions,
            Map<String, OSIVaultArtifact> updatedArtifacts,
            Map<Integer, String> updatedLayerKeys,
            OSIVaultFinalProgress updatedFinalProgress
    ) {

        if (completed()) {

            throw new IllegalStateException(
                    "Completed session cannot be modified."
            );
        }

        Objects.requireNonNull(updatedMissions);
        Objects.requireNonNull(updatedArtifacts);
        Objects.requireNonNull(updatedLayerKeys);
        Objects.requireNonNull(updatedFinalProgress);

        // Completed mission data must remain immutable.

        for (OSIVaultMissionProgress progress :
                missions.values()) {

            if (progress.completed()
                    && !progress.equals(
                    updatedMissions.get(
                            progress.missionId()
                    )
            )) {

                throw new IllegalStateException(
                        "Completed mission cannot be modified."
                );
            }
        }

        for (var entry : artifacts.entrySet()) {

            if (!entry.getValue().equals(
                    updatedArtifacts.get(
                            entry.getKey()
                    )
            )) {

                throw new IllegalStateException(
                        "Verified mission artifact cannot be modified."
                );
            }
        }

        for (var entry : layerKeys.entrySet()) {

            if (!entry.getValue().equals(
                    updatedLayerKeys.get(
                            entry.getKey()
                    )
            )) {

                throw new IllegalStateException(
                        "Recovered layer key cannot be modified."
                );
            }
        }

        validateFinalTransition(
                finalProgress,
                updatedFinalProgress
        );

        // No-op updates must not increment the revision.

        if (missions.equals(updatedMissions)

                && artifacts.equals(updatedArtifacts)

                && layerKeys.equals(updatedLayerKeys)

                && finalProgress.equals(
                updatedFinalProgress
        )) {

            return this;
        }

        return new OSIVaultSession(
                schemaVersion,
                Math.incrementExact(revision),
                updatedMissions,
                updatedArtifacts,
                updatedLayerKeys,
                updatedFinalProgress
        );
    }

    // ==================================================
    // FINAL VAULT STATE UPDATE
    // ==================================================

    public OSIVaultSession withFinalProgress(
            OSIVaultFinalProgress updatedFinalProgress
    ) {

        requireFinalChallengeUnlocked();

        Objects.requireNonNull(
                updatedFinalProgress
        );

        if (finalProgress.equals(
                updatedFinalProgress
        )) {

            return this;
        }

        return withState(
                missions,
                artifacts,
                layerKeys,
                updatedFinalProgress
        );
    }

    // ==================================================
    // FINAL STATE TRANSITION VALIDATION
    // ==================================================

    private static void validateFinalTransition(
            OSIVaultFinalProgress previous,
            OSIVaultFinalProgress updated
    ) {

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            OSIVaultFinalPhaseProgress oldProgress =
                    previous.requirePhase(phase);

            OSIVaultFinalPhaseProgress newProgress =
                    updated.requirePhase(phase);

            if (oldProgress.completed()
                    && !oldProgress.equals(newProgress)) {

                throw new IllegalStateException(
                        "Completed final phase cannot be modified."
                );
            }

            if (newProgress.attempts()
                    < oldProgress.attempts()) {

                throw new IllegalStateException(
                        "Final submission count cannot decrease."
                );
            }

            if (newProgress.hintsUsed()
                    < oldProgress.hintsUsed()) {

                throw new IllegalStateException(
                        "Final hint count cannot decrease."
                );
            }

            if (previous.hasArtifact(phase)) {

                if (!updated.hasArtifact(phase)

                        || !previous.requireArtifact(phase)
                        .equals(
                                updated.requireArtifact(
                                        phase
                                )
                        )) {

                    throw new IllegalStateException(
                            "Verified final artifact cannot be modified."
                    );
                }
            }
        }

        if (previous.flagIssued()) {

            if (!updated.flagIssued()

                    || !previous.requireFinalFlag()
                    .equals(
                            updated.requireFinalFlag()
                    )) {

                throw new IllegalStateException(
                        "Issued final flag cannot be modified."
                );
            }
        }

        if (previous.flagVerified()
                && !updated.flagVerified()) {

            throw new IllegalStateException(
                    "Final flag verification cannot be reversed."
            );
        }
    }

    // ==================================================
    // LAYER PROGRESS
    // ==================================================

    public List<OSIVaultLayerProgress> layerProgress() {

        List<OSIVaultLayerProgress> result =
                new ArrayList<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            int completed = 0;

            int awardedScore = 0;

            for (int sequence = 1;
                 sequence <= MISSIONS_PER_LAYER;
                 sequence++) {

                OSIVaultMissionProgress progress =
                        requireMission(
                                missionId(
                                        layer,
                                        sequence
                                )
                        );

                if (progress.completed()) {

                    completed++;
                }

                awardedScore +=
                        progress.awardedScore();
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

    // ==================================================
    // LAYER NUMBER VALIDATION
    // ==================================================

    private static void validateLayerNumber(
            int layerNumber
    ) {

        if (layerNumber < 1
                || layerNumber > TOTAL_LAYERS) {

            throw new IllegalArgumentException(
                    "Invalid OSI layer number: "
                            + layerNumber
            );
        }
    }

    // ==================================================
    // MISSION MAXIMUM SCORE
    // ==================================================

    private static int missionMaximumScore(
            int sequence
    ) {

        return switch (sequence) {

            case 1 -> 20;

            case 2 -> 30;

            case 3 -> 50;

            default -> throw new IllegalArgumentException(
                    "Invalid mission sequence."
            );
        };
    }

    // ==================================================
    // MISSION IDENTIFIER
    // ==================================================

    private static String missionId(
            int layer,
            int sequence
    ) {

        return "L" + layer + "-M" + sequence;
    }
}
