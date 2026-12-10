package com.cyberrange.backend.match.dto;

import com.cyberrange.backend.match.enums.MatchDurationMode;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateMatchRequest(

        @NotNull
        @Positive
        Long exerciseId,

        @NotNull
        MatchDurationMode durationMode,

        @Positive
        Long durationSeconds

) {
}
