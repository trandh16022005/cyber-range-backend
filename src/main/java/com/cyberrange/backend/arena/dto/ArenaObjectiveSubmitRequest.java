package com.cyberrange.backend.arena.dto;

import jakarta.validation.constraints.*;

public record ArenaObjectiveSubmitRequest(
        @NotNull @Positive Long ruleId,
        @NotNull @Positive Long evidenceId,
        @NotBlank @Size(max = 4000) String report
) {
}
