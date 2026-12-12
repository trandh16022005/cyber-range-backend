package com.cyberrange.backend.competition.mission.dto;

public record MissionValidationResult(
        boolean accepted,
        String message
) {}