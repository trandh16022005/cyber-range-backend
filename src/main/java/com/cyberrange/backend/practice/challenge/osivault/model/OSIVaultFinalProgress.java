package com.cyberrange.backend.practice.challenge.osivault.model;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public record OSIVaultFinalProgress(
        Map<OSIVaultFinalPhase, OSIVaultFinalPhaseProgress> phases,
        Map<OSIVaultFinalPhase, OSIVaultFinalArtifact> finalArtifacts,
        String finalFlag,
        boolean flagVerified
) {

    private static final String FLAG_PATTERN =
            "OSIVAULT\\{[A-Za-z0-9_-]{16,128}\\}";

    // ==================================================
    // CONSTRUCTOR AND STATE VALIDATION
    // ==================================================

    public OSIVaultFinalProgress {

        Objects.requireNonNull(
                phases,
                "Final phase progress is required."
        );

        phases = Map.copyOf(phases);

        // Support older uncompleted session data.

        finalArtifacts = finalArtifacts == null
                ? Map.of()
                : Map.copyOf(finalArtifacts);

        validatePhaseProgress(phases);

        validateFinalArtifacts(
                phases,
                finalArtifacts
        );

        validateFlagState(
                phases,
                finalFlag,
                flagVerified
        );
    }

    // ==================================================
    // LEGACY CONSTRUCTOR
    // ==================================================

    public OSIVaultFinalProgress(
            Map<OSIVaultFinalPhase, OSIVaultFinalPhaseProgress> phases,
            boolean flagVerified
    ) {

        this(
                phases,
                Map.of(),
                null,
                flagVerified
        );
    }

    // ==================================================
    // INITIAL FINAL VAULT STATE
    // ==================================================

    public static OSIVaultFinalProgress initial() {

        Map<OSIVaultFinalPhase, OSIVaultFinalPhaseProgress>
                initialPhases =
                new EnumMap<>(OSIVaultFinalPhase.class);

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            initialPhases.put(
                    phase,
                    OSIVaultFinalPhaseProgress.initial(phase)
            );
        }

        return new OSIVaultFinalProgress(
                initialPhases,
                Map.of(),
                null,
                false
        );
    }

    // ==================================================
    // PHASE PROGRESS VALIDATION
    // ==================================================

    private static void validatePhaseProgress(
            Map<OSIVaultFinalPhase,
                    OSIVaultFinalPhaseProgress> phases
    ) {

        if (phases.size()
                != OSIVaultFinalPhase.values().length) {

            throw new IllegalArgumentException(
                    "Invalid final phase count."
            );
        }

        boolean previousCompleted = true;

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            OSIVaultFinalPhaseProgress progress =
                    phases.get(phase);

            if (progress == null
                    || progress.phase() != phase) {

                throw new IllegalArgumentException(
                        "Invalid final phase progress."
                );
            }

            if (!previousCompleted
                    && (progress.completed()
                    || progress.attempts() > 0
                    || progress.hintsUsed() > 0)) {

                throw new IllegalArgumentException(
                        "Final phases must follow sequential order."
                );
            }

            previousCompleted =
                    progress.completed();
        }
    }

    // ==================================================
    // FINAL ARTIFACT CHAIN VALIDATION
    // ==================================================

    private static void validateFinalArtifacts(
            Map<OSIVaultFinalPhase,
                    OSIVaultFinalPhaseProgress> phases,

            Map<OSIVaultFinalPhase,
                    OSIVaultFinalArtifact> artifacts
    ) {

        int completedCount = 0;

        OSIVaultFinalArtifact previousArtifact =
                null;

        Set<String> identifiers =
                new HashSet<>();

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            OSIVaultFinalPhaseProgress progress =
                    phases.get(phase);

            OSIVaultFinalArtifact artifact =
                    artifacts.get(phase);

            // Incomplete phases cannot contain artifacts.

            if (!progress.completed()) {

                if (artifact != null) {

                    throw new IllegalArgumentException(
                            "Incomplete phase cannot have a final artifact."
                    );
                }

                continue;
            }

            completedCount++;

            // Every completed phase requires one artifact.

            if (artifact == null) {

                throw new IllegalArgumentException(
                        "Completed phase requires a final artifact: "
                                + phase.name()
                );
            }

            if (artifact.phase() != phase) {

                throw new IllegalArgumentException(
                        "Final artifact phase mismatch."
                );
            }

            if (!OSIVaultFinalArtifact.expectedType(phase)
                    .equals(artifact.type())) {

                throw new IllegalArgumentException(
                        "Final artifact type mismatch."
                );
            }

            if (!identifiers.add(artifact.id())) {

                throw new IllegalArgumentException(
                        "Duplicate final artifact identifier."
                );
            }

            String expectedParentId =
                    previousArtifact == null
                            ? null
                            : previousArtifact.id();

            if (!Objects.equals(
                    expectedParentId,
                    artifact.parentArtifactId()
            )) {

                throw new IllegalArgumentException(
                        "Invalid final artifact dependency."
                );
            }

            previousArtifact = artifact;
        }

        if (artifacts.size() != completedCount) {

            throw new IllegalArgumentException(
                    "Final artifact count must match completed phases."
            );
        }
    }

    // ==================================================
    // FINAL FLAG STATE VALIDATION
    // ==================================================

    private static void validateFlagState(
            Map<OSIVaultFinalPhase,
                    OSIVaultFinalPhaseProgress> phases,

            String finalFlag,

            boolean flagVerified
    ) {

        boolean authorized =
                phases.get(
                        OSIVaultFinalPhase.VAULT_AUTHORIZATION
                ).completed();

        if (!authorized
                && (finalFlag != null || flagVerified)) {

            throw new IllegalArgumentException(
                    "Final flag requires vault authorization."
            );
        }

        if (finalFlag != null) {

            validateFlagFormat(finalFlag);
        }

        if (flagVerified && finalFlag == null) {

            throw new IllegalArgumentException(
                    "Verified flag must have been issued."
            );
        }
    }

    // ==================================================
    // FINAL PHASE ACCESS
    // ==================================================

    public OSIVaultFinalPhaseProgress requirePhase(
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        OSIVaultFinalPhaseProgress progress =
                phases.get(phase);

        if (progress == null) {

            throw new IllegalArgumentException(
                    "Unknown final phase."
            );
        }

        return progress;
    }

    // ==================================================
    // FINAL ARTIFACT ACCESS
    // ==================================================

    public OSIVaultFinalArtifact requireArtifact(
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        OSIVaultFinalArtifact artifact =
                finalArtifacts.get(phase);

        if (artifact == null) {

            throw new IllegalStateException(
                    "Final artifact is unavailable: "
                            + phase.name()
            );
        }

        return artifact;
    }

    public boolean hasArtifact(
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        return finalArtifacts.containsKey(phase);
    }

    public int completedPhases() {

        return (int) phases.values()
                .stream()
                .filter(
                        OSIVaultFinalPhaseProgress::completed
                )
                .count();
    }

    // ==================================================
    // PHASE COMPLETION STATUS
    // ==================================================

    public boolean integrityVerified() {

        return requirePhase(
                OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY
        ).completed();
    }

    public boolean messageReconstructed() {

        return requirePhase(
                OSIVaultFinalPhase.FINAL_MESSAGE_RECONSTRUCTION
        ).completed();
    }

    public boolean vaultAuthorized() {

        return requirePhase(
                OSIVaultFinalPhase.VAULT_AUTHORIZATION
        ).completed();
    }

    // ==================================================
    // CURRENT FINAL PHASE
    // ==================================================

    public OSIVaultFinalPhase currentPhase() {

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            if (!requirePhase(phase).completed()) {

                return phase;
            }
        }

        return null;
    }

    public boolean isAccessible(
            OSIVaultFinalPhase phase
    ) {

        return phase != null
                && !flagVerified
                && currentPhase() == phase;
    }

    // ==================================================
    // PARENT FINAL ARTIFACT
    // ==================================================

    public OSIVaultFinalArtifact requireParentArtifact(
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        return switch (phase) {

            case CROSS_LAYER_INTEGRITY ->
                    null;

            case FINAL_MESSAGE_RECONSTRUCTION ->
                    requireArtifact(
                            OSIVaultFinalPhase
                                    .CROSS_LAYER_INTEGRITY
                    );

            case VAULT_AUTHORIZATION ->
                    requireArtifact(
                            OSIVaultFinalPhase
                                    .FINAL_MESSAGE_RECONSTRUCTION
                    );
        };
    }

    // ==================================================
    // RECORD FINAL PHASE SUBMISSION
    // ==================================================

    public OSIVaultFinalProgress recordAttempt(
            OSIVaultFinalPhase phase
    ) {

        requireAccessible(phase);

        return updatePhase(
                requirePhase(phase).recordAttempt()
        );
    }

    // ==================================================
    // REVEAL FINAL PHASE HINT
    // ==================================================

    public OSIVaultFinalProgress revealNextHint(
            OSIVaultFinalPhase phase
    ) {

        requireAccessible(phase);

        return updatePhase(
                requirePhase(phase).revealNextHint()
        );
    }

    // ==================================================
    // COMPLETE FINAL PHASE WITH VERIFIED ARTIFACT
    // ==================================================

    public OSIVaultFinalProgress completePhase(
            OSIVaultFinalPhase phase,
            OSIVaultFinalArtifact artifact
    ) {

        requireAccessible(phase);

        Objects.requireNonNull(
                artifact,
                "Verified final artifact is required."
        );

        if (artifact.phase() != phase) {

            throw new IllegalArgumentException(
                    "Final artifact belongs to another phase."
            );
        }

        if (finalArtifacts.containsKey(phase)) {

            throw new IllegalStateException(
                    "Final artifact already exists."
            );
        }

        OSIVaultFinalArtifact parent =
                requireParentArtifact(phase);

        String expectedParentId =
                parent == null
                        ? null
                        : parent.id();

        if (!Objects.equals(
                expectedParentId,
                artifact.parentArtifactId()
        )) {

            throw new IllegalArgumentException(
                    "Final artifact parent mismatch."
            );
        }

        OSIVaultFinalPhaseProgress completedProgress =
                requirePhase(phase).complete();

        Map<OSIVaultFinalPhase,
                OSIVaultFinalPhaseProgress> updatedPhases =
                new EnumMap<>(OSIVaultFinalPhase.class);

        updatedPhases.putAll(phases);

        updatedPhases.put(
                phase,
                completedProgress
        );

        Map<OSIVaultFinalPhase,
                OSIVaultFinalArtifact> updatedArtifacts =
                new EnumMap<>(OSIVaultFinalPhase.class);

        updatedArtifacts.putAll(finalArtifacts);

        updatedArtifacts.put(
                phase,
                artifact
        );

        return new OSIVaultFinalProgress(
                updatedPhases,
                updatedArtifacts,
                finalFlag,
                flagVerified
        );
    }

    // ==================================================
    // LEGACY COMPLETION METHOD
    // ==================================================

    @Deprecated
    public OSIVaultFinalProgress completePhase(
            OSIVaultFinalPhase phase
    ) {

        requireAccessible(phase);

        throw new IllegalStateException(
                "Final phase completion requires a verified artifact."
        );
    }

    // ==================================================
    // FINAL FLAG ISSUANCE
    // ==================================================

    public OSIVaultFinalProgress issueFlag(
            String issuedFlag
    ) {

        if (!vaultAuthorized()) {

            throw new IllegalStateException(
                    "Vault authorization is required."
            );
        }

        requireArtifact(
                OSIVaultFinalPhase.VAULT_AUTHORIZATION
        );

        validateFlagFormat(issuedFlag);

        // Repeated issuance must preserve the same flag.

        if (finalFlag != null) {

            if (!finalFlag.equals(issuedFlag)) {

                throw new IllegalStateException(
                        "Final flag cannot be replaced."
                );
            }

            return this;
        }

        return new OSIVaultFinalProgress(
                phases,
                finalArtifacts,
                issuedFlag,
                false
        );
    }

    public boolean flagIssued() {

        return finalFlag != null;
    }

    public String requireFinalFlag() {

        if (!flagIssued()) {

            throw new IllegalStateException(
                    "Final flag has not been issued."
            );
        }

        return finalFlag;
    }

    // ==================================================
    // FINAL FLAG VERIFICATION STATE
    // ==================================================

    public OSIVaultFinalProgress verifyFlag() {

        if (!vaultAuthorized()) {

            throw new IllegalStateException(
                    "Vault authorization is required."
            );
        }

        requireFinalFlag();

        if (flagVerified) {

            return this;
        }

        return new OSIVaultFinalProgress(
                phases,
                finalArtifacts,
                finalFlag,
                true
        );
    }

    // ==================================================
    // FLAG FORMAT VALIDATION
    // ==================================================

    private static void validateFlagFormat(
            String flag
    ) {

        if (flag == null
                || !flag.matches(FLAG_PATTERN)) {

            throw new IllegalArgumentException(
                    "Invalid final flag format."
            );
        }
    }

    // ==================================================
    // FINAL VAULT SCORE
    // ==================================================

    public BigDecimal awardedScore() {

        return phases.values()
                .stream()
                .map(
                        OSIVaultFinalPhaseProgress::awardedScore
                )
                .reduce(
                        new BigDecimal("0.00"),
                        BigDecimal::add
                );
    }

    public BigDecimal maximumScore() {

        return BigDecimal.valueOf(
                300
        ).setScale(2);
    }

    public BigDecimal totalHintPenalty() {

        return phases.values()
                .stream()
                .map(
                        OSIVaultFinalPhaseProgress::hintPenalty
                )
                .reduce(
                        new BigDecimal("0.00"),
                        BigDecimal::add
                );
    }

    // ==================================================
    // FINAL VAULT STATISTICS
    // ==================================================

    public int attempts() {

        return phases.values()
                .stream()
                .mapToInt(
                        OSIVaultFinalPhaseProgress::attempts
                )
                .reduce(
                        0,
                        Math::addExact
                );
    }

    public int hintsUsed() {

        return phases.values()
                .stream()
                .mapToInt(
                        OSIVaultFinalPhaseProgress::hintsUsed
                )
                .sum();
    }

    // ==================================================
    // FINAL VAULT COMPLETION
    // ==================================================

    public boolean completed() {

        return vaultAuthorized()
                && flagIssued()
                && flagVerified
                && completedPhases()
                == OSIVaultFinalPhase.values().length
                && finalArtifacts.size()
                == OSIVaultFinalPhase.values().length;
    }

    // ==================================================
    // IMMUTABLE PHASE UPDATE
    // ==================================================

    private OSIVaultFinalProgress updatePhase(
            OSIVaultFinalPhaseProgress progress
    ) {

        Map<OSIVaultFinalPhase,
                OSIVaultFinalPhaseProgress> updated =
                new EnumMap<>(OSIVaultFinalPhase.class);

        updated.putAll(phases);

        updated.put(
                progress.phase(),
                progress
        );

        return new OSIVaultFinalProgress(
                updated,
                finalArtifacts,
                finalFlag,
                flagVerified
        );
    }

    // ==================================================
    // PHASE ACCESS VALIDATION
    // ==================================================

    private void requireAccessible(
            OSIVaultFinalPhase phase
    ) {

        if (!isAccessible(phase)) {

            throw new IllegalStateException(
                    "Final phase is not accessible."
            );
        }
    }
}
