package com.cyberrange.backend.match.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ArenaConfirmationRequest(

        @NotNull
        @PositiveOrZero
        Long expectedRevision,

        @AssertTrue
        boolean confirmed,

        @NotBlank
        @Size(max = 700)
        String reason

) {
}