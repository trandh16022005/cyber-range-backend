package com.cyberrange.backend.match.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MatchManagementRequest(

        @NotNull
        @PositiveOrZero
        Long expectedRevision,

        @NotBlank
        @Size(max = 1000)
        String reason

) {
}
