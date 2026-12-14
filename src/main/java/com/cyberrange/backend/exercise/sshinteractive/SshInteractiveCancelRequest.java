package com.cyberrange.backend.exercise.sshinteractive;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record SshInteractiveCancelRequest(

        @NotNull
        @PositiveOrZero
        Long expectedRevision

) {
}
