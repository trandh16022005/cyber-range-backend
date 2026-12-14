package com.cyberrange.backend.exercise.sshinteractive;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SshRedSaveDraftRequest(

        @NotBlank
        @Size(max = 4000)
        String findings,

        @NotBlank
        @Size(max = 4000)
        String recommendation,

        @NotNull
        @PositiveOrZero
        Long expectedRevision

) {
}
