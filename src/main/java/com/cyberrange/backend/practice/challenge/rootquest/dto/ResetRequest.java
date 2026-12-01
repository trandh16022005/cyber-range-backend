package com.cyberrange.backend.practice.challenge.rootquest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ResetRequest(

        @NotNull
        @Positive
        Long attemptId,

        @NotNull
        @PositiveOrZero
        Long revision
) {
}