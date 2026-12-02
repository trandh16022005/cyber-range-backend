package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.time.Instant;
import java.util.Objects;

public record EduVaultRemediationState(

        String actionCode,

        int missionNumber,

        EduVaultRemediationType remediationType,

        EduVaultRemediationStatus status,

        Instant appliedAt,

        Instant validatedAt

) {

    public EduVaultRemediationState {

        Objects.requireNonNull(actionCode);
        Objects.requireNonNull(remediationType);
        Objects.requireNonNull(status);

        if (actionCode.isBlank()) {

            throw new IllegalArgumentException(
                    "Action code is required."
            );
        }

        if (missionNumber < 1 || missionNumber > 3) {

            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }

        if (status.isApplied() && appliedAt == null) {

            throw new IllegalArgumentException(
                    "Applied timestamp is required."
            );
        }

        if (status == EduVaultRemediationStatus.NOT_APPLIED
                && appliedAt != null) {

            throw new IllegalArgumentException(
                    "Unexpected applied timestamp."
            );
        }

        boolean validationPerformed =
                status == EduVaultRemediationStatus.VALIDATED
                        || status == EduVaultRemediationStatus
                        .VALIDATION_FAILED;

        if (validationPerformed != (validatedAt != null)) {

            throw new IllegalArgumentException(
                    "Invalid validation timestamp."
            );
        }

        if (validatedAt != null
                && validatedAt.isBefore(appliedAt)) {

            throw new IllegalArgumentException(
                    "Validation cannot precede remediation."
            );
        }
    }

    public boolean isApplied() {
        return status.isApplied();
    }

    public boolean isValidated() {
        return status.isValidated();
    }
}
