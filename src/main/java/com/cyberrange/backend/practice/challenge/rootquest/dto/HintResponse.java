package com.cyberrange.backend.practice.challenge.rootquest.dto;

public record HintResponse(
        int number,
        String content,
        RootQuestSessionResponse session
) {
}