package com.cyberrange.backend.arena.workstation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ArenaStudentActionRequest(

        @NotBlank
        @Size(max = 50)
        String action,

        @NotBlank
        @Size(max = 100)
        String value,

        @NotNull
        @PositiveOrZero
        Long expectedRevision

) {}