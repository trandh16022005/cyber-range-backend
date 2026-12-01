package com.cyberrange.backend.practice.challenge.rootquest.dto;

public record TerminalResponse(
        boolean successful,
        String output,
        RootQuestSessionResponse session
) {
}