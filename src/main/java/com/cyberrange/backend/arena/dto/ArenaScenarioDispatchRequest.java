package com.cyberrange.backend.arena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ArenaScenarioDispatchRequest(

        @NotBlank
        @Size(max = 30)
        String scenarioCode,

        @NotNull
        @PositiveOrZero
        Long sequence

) {
}
