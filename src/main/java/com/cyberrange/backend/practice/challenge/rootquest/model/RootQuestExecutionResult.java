package com.cyberrange.backend.practice.challenge.rootquest.model;

public record RootQuestExecutionResult(
        boolean successful,
        String message,
        RootQuestSession session
) {
}