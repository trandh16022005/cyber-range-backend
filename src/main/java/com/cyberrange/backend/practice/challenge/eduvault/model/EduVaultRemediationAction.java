package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.util.List;
import java.util.Objects;

public record EduVaultRemediationAction(

        String actionCode,

        int missionNumber,

        EduVaultRemediationType remediationType,

        String title,

        String description,

        List<String> affectedTables

) {

    public EduVaultRemediationAction {

        Objects.requireNonNull(actionCode);
        Objects.requireNonNull(remediationType);
        Objects.requireNonNull(title);
        Objects.requireNonNull(description);

        if (missionNumber < 1 || missionNumber > 3) {

            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }

        if (actionCode.isBlank()
                || title.isBlank()
                || description.isBlank()) {

            throw new IllegalArgumentException(
                    "Remediation information is required."
            );
        }

        affectedTables = List.copyOf(affectedTables);

        if (affectedTables.isEmpty()) {

            throw new IllegalArgumentException(
                    "Affected tables are required."
            );
        }
    }
}
