package com.cyberrange.backend.exercise.sshinteractive;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record SshResultFinalizeRequest(

        @NotNull
        @PositiveOrZero
        Long expectedRevision

) {
}
