package com.cyberrange.backend.practice.challenge.rootquest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record FlagSubmissionRequest(

        @NotNull
        @Positive
        Long attemptId,

        @NotNull
        @PositiveOrZero
        Long revision,

        @NotBlank
        @Size(max = 200)
        String flag
) {
}