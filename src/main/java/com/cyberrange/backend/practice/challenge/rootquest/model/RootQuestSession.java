package com.cyberrange.backend.practice.challenge.rootquest.model;

import java.util.List;
import java.util.Objects;

public record RootQuestSession(
        int schemaVersion,
        RootQuestStage stage,
        int currentStep,
        String currentDirectory,
        List<TerminalHistoryEntry> history,
        List<Integer> revealedHints,
        long revision
) {

    public static final int SCHEMA_VERSION = 1;

    public RootQuestSession {

        Objects.requireNonNull(stage, "Stage is required");
        Objects.requireNonNull(
                currentDirectory,
                "Current directory is required"
        );

        if (schemaVersion != SCHEMA_VERSION) {
            throw new IllegalArgumentException(
                    "Unsupported session version"
            );
        }

        if (currentStep < 0 || revision < 0) {
            throw new IllegalArgumentException(
                    "Invalid session state"
            );
        }

        history = List.copyOf(history);
        revealedHints = List.copyOf(revealedHints);
    }

    public static RootQuestSession initial() {

        return new RootQuestSession(
                SCHEMA_VERSION,
                RootQuestStage.NOT_STARTED,
                0,
                "/home/student",
                List.of(),
                List.of(),
                0
        );
    }
}