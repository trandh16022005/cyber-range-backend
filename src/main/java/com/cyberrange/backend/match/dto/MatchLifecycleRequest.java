package com.cyberrange.backend.match.dto;

import com.cyberrange.backend.match.enums.MatchAction;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MatchLifecycleRequest(

        @NotNull
        MatchAction action,

        @NotNull
        @PositiveOrZero
        Long expectedRevision,

        @Size(max = 1000)
        String reason

) {
}
