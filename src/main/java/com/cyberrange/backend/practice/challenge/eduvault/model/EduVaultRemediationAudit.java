package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.time.Instant;
import java.util.Objects;

public record EduVaultRemediationAudit(
        String auditId,
        int missionNumber,
        String actionCode,
        String operation,
        EduVaultRemediationStatus previousStatus,
        EduVaultRemediationStatus newStatus,
        Instant occurredAt
) {

    public EduVaultRemediationAudit {

        Objects.requireNonNull(auditId);
        Objects.requireNonNull(actionCode);
        Objects.requireNonNull(operation);
        Objects.requireNonNull(previousStatus);
        Objects.requireNonNull(newStatus);
        Objects.requireNonNull(occurredAt);

        if (auditId.isBlank() || actionCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Audit identifiers are required."
            );
        }

        if (missionNumber < 1 || missionNumber > 3) {
            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }

        if (!java.util.Set.of(
                "APPLY", "REVERT", "VALIDATE", "RESET"
        ).contains(operation)) {
            throw new IllegalArgumentException(
                    "Invalid audit operation."
            );
        }
    }
}