package com.cyberrange.backend.arena.dto;

import jakarta.validation.constraints.*;

public record ArenaObjectiveReviewRequest(
        @NotNull Boolean approved,
        @NotBlank @Size(max = 1000) String comment
) {
}
