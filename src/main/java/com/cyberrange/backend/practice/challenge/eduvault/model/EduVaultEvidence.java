package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.time.Instant;
import java.util.Objects;

public record EduVaultEvidence(

        String evidenceId,

        int missionNumber,

        String tableName,

        long recordId,

        String observation,

        Instant collectedAt

) {

    public EduVaultEvidence {

        Objects.requireNonNull(evidenceId);
        Objects.requireNonNull(tableName);
        Objects.requireNonNull(observation);
        Objects.requireNonNull(collectedAt);

        if (evidenceId.isBlank()) {
            throw new IllegalArgumentException(
                    "Evidence ID is required."
            );
        }

        if (missionNumber < 1 || missionNumber > 3) {
            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }

        if (recordId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid record ID."
            );
        }

        if (observation.isBlank()
                || observation.length() > 2000) {

            throw new IllegalArgumentException(
                    "Observation must contain 1-2000 characters."
            );
        }
    }
}
