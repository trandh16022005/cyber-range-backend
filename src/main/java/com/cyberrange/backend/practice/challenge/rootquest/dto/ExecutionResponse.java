package com.cyberrange.backend.practice.challenge.rootquest.dto;

public record ExecutionResponse(
        boolean successful,
        String message,
        RootQuestSessionResponse session
) {
}