package com.cyberrange.backend.practice.challenge.tlsvault.model;

import java.util.Objects;

import com.cyberrange.backend.practice.challenge.tlsvault.dataset.TLSVaultDataset;

public record TLSVaultSession(
        TLSVaultDataset dataset,
        TLSVaultAttemptState state
) {
    public TLSVaultSession {
        Objects.requireNonNull(dataset);
        Objects.requireNonNull(state);

        if (!dataset.datasetId().equals(state.datasetId())) {
            throw new IllegalArgumentException(
                    "TLSVault dataset and state do not match."
            );
        }
    }

    public static TLSVaultSession initial(
            TLSVaultDataset dataset
    ) {
        return new TLSVaultSession(
                dataset,
                TLSVaultAttemptState.initial(
                        dataset.datasetId()
                )
        );
    }

    public TLSVaultSession withState(
            TLSVaultAttemptState nextState
    ) {
        Objects.requireNonNull(nextState);

        if (state.equals(nextState)) {
            return this;
        }

        if (nextState.revision()
                != Math.incrementExact(state.revision())) {
            throw new IllegalArgumentException(
                    "Invalid TLSVault revision transition."
            );
        }

        return new TLSVaultSession(dataset, nextState);
    }
}
