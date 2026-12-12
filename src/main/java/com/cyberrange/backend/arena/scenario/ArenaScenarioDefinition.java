package com.cyberrange.backend.arena.scenario;

import java.util.List;
import java.util.Objects;

public record ArenaScenarioDefinition(
        String code,
        String name,
        ArenaScenarioCategory category,
        String description,
        List<String> defensiveObjectives,
        boolean simulated
) {
    public ArenaScenarioDefinition {
        Objects.requireNonNull(code);
        Objects.requireNonNull(name);
        Objects.requireNonNull(category);
        Objects.requireNonNull(description);

        defensiveObjectives =
                List.copyOf(defensiveObjectives);

        if (code.isBlank()
                || name.isBlank()
                || defensiveObjectives.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid scenario definition");
        }
    }
}
