package com.cyberrange.backend.practice.challenge.rootquest.model;

import java.util.List;
import java.util.Objects;

public record RootQuestStep(
        int number,
        String title,
        String description,
        List<RootQuestAction> actions,
        String expectedActionId,
        String successOutput
) {

    public RootQuestStep {

        if (number < 1) {
            throw new IllegalArgumentException(
                    "Invalid step number"
            );
        }

        Objects.requireNonNull(title);
        Objects.requireNonNull(description);
        Objects.requireNonNull(expectedActionId);
        Objects.requireNonNull(successOutput);

        actions = List.copyOf(actions);

        if (actions.size() < 3 || actions.size() > 4) {
            throw new IllegalArgumentException(
                    "A step must contain 3 or 4 actions"
            );
        }

        long uniqueActions = actions.stream()
                .map(RootQuestAction::id)
                .distinct()
                .count();

        if (uniqueActions != actions.size()) {
            throw new IllegalArgumentException(
                    "Duplicate action IDs"
            );
        }

        boolean expectedActionExists = actions.stream()
                .anyMatch(action ->
                        action.id().equals(expectedActionId)
                );

        if (!expectedActionExists) {
            throw new IllegalArgumentException(
                    "Expected action does not exist"
            );
        }
    }
}