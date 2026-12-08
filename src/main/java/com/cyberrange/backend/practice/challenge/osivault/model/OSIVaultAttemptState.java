package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.Objects;

public record OSIVaultAttemptState(
        int schemaVersion,
        OSIVaultDataset dataset,
        OSIVaultSession session
) {

    public static final int SCHEMA_VERSION = 1;

    public OSIVaultAttemptState {

        if (schemaVersion != SCHEMA_VERSION) {

            throw new IllegalArgumentException(
                    "Unsupported attempt state schema version."
            );
        }

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);
    }

    public static OSIVaultAttemptState initial(
            OSIVaultDataset dataset
    ) {

        return new OSIVaultAttemptState(
                SCHEMA_VERSION,
                dataset,
                OSIVaultSession.initial()
        );
    }

    public OSIVaultAttemptState withSession(
            OSIVaultSession updatedSession
    ) {

        Objects.requireNonNull(updatedSession);

        if (updatedSession.revision()
                != Math.incrementExact(session.revision())) {

            throw new IllegalArgumentException(
                    "Invalid session revision transition."
            );
        }

        return new OSIVaultAttemptState(
                schemaVersion,
                dataset,
                updatedSession
        );
    }
}
