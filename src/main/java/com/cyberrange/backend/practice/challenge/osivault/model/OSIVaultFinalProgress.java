package com.cyberrange.backend.practice.challenge.osivault.model;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public record OSIVaultFinalProgress(
        Map<OSIVaultFinalPhase, OSIVaultFinalPhaseProgress> phases,
        boolean flagVerified
) {

    public OSIVaultFinalProgress {

        Objects.requireNonNull(phases);

        phases = Map.copyOf(phases);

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

            previousCompleted = progress.completed();
        }

        if (flagVerified && !previousCompleted) {
            throw new IllegalArgumentException(
                    "Flag cannot be verified before vault authorization."
            );
        }
    }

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
                false
        );
    }

    public OSIVaultFinalPhaseProgress requirePhase(
            OSIVaultFinalPhase phase
    ) {

        OSIVaultFinalPhaseProgress progress =
                phases.get(phase);

        if (progress == null) {
            throw new IllegalArgumentException(
                    "Unknown final phase."
            );
        }

        return progress;
    }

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

        return !flagVerified
                && currentPhase() == phase;
    }

    public OSIVaultFinalProgress recordAttempt(
            OSIVaultFinalPhase phase
    ) {

        requireAccessible(phase);

        return updatePhase(
                requirePhase(phase).recordAttempt()
        );
    }

    public OSIVaultFinalProgress revealNextHint(
            OSIVaultFinalPhase phase
    ) {

        requireAccessible(phase);

        return updatePhase(
                requirePhase(phase).revealNextHint()
        );
    }

    public OSIVaultFinalProgress completePhase(
            OSIVaultFinalPhase phase
    ) {

        requireAccessible(phase);

        return updatePhase(
                requirePhase(phase).complete()
        );
    }

    public OSIVaultFinalProgress verifyFlag() {

        if (!vaultAuthorized()) {
            throw new IllegalStateException(
                    "Vault authorization is required."
            );
        }

        if (flagVerified) {
            return this;
        }

        return new OSIVaultFinalProgress(
                phases,
                true
        );
    }

    public BigDecimal awardedScore() {

        return phases.values()
                .stream()
                .map(OSIVaultFinalPhaseProgress::awardedScore)
                .reduce(
                        new BigDecimal("0.00"),
                        BigDecimal::add
                );
    }

    public int attempts() {

        return phases.values()
                .stream()
                .mapToInt(
                        OSIVaultFinalPhaseProgress::attempts
                )
                .sum();
    }

    public int hintsUsed() {

        return phases.values()
                .stream()
                .mapToInt(
                        OSIVaultFinalPhaseProgress::hintsUsed
                )
                .sum();
    }

    public boolean completed() {

        return vaultAuthorized() && flagVerified;
    }

    private OSIVaultFinalProgress updatePhase(
            OSIVaultFinalPhaseProgress progress
    ) {

        Map<OSIVaultFinalPhase, OSIVaultFinalPhaseProgress>
                updated =
                new EnumMap<>(OSIVaultFinalPhase.class);

        updated.putAll(phases);
        updated.put(progress.phase(), progress);

        return new OSIVaultFinalProgress(
                updated,
                flagVerified
        );
    }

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
