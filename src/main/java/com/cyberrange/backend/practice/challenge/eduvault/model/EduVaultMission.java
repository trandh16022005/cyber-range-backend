package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.util.List;
import java.util.Objects;

public record EduVaultMission(

        int missionNumber,

        EduVaultMissionType missionType,

        String missionCode,

        String title,

        String description,

        String objective,

        String severity,

        List<String> relatedTables,

        List<String> investigationObjectives,

        List<String> validationObjectives

) {

    public EduVaultMission {

        if (missionNumber < 1) {
            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }

        Objects.requireNonNull(
                missionType,
                "missionType"
        );

        requireText(missionCode, "missionCode");
        requireText(title, "title");
        requireText(description, "description");
        requireText(objective, "objective");
        requireText(severity, "severity");

        relatedTables = List.copyOf(relatedTables);

        investigationObjectives =
                List.copyOf(investigationObjectives);

        validationObjectives =
                List.copyOf(validationObjectives);

        if (relatedTables.isEmpty()) {

            throw new IllegalArgumentException(
                    "Mission must contain related tables."
            );
        }

        if (investigationObjectives.isEmpty()) {

            throw new IllegalArgumentException(
                    "Investigation objectives are required."
            );
        }

        if (validationObjectives.isEmpty()) {

            throw new IllegalArgumentException(
                    "Validation objectives are required."
            );
        }
    }

    private static void requireText(
            String value,
            String field
    ) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    field + " must not be blank."
            );
        }
    }
}
