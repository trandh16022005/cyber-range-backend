package com.cyberrange.backend.exercise.sshinteractive;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record SshBlueInvestigationRequest(

        @NotNull
        SshBlueClassification classification,

        @NotNull
        @Size(min = 1, max = 50)
        List<@NotNull UUID> evidenceKeys,

        @NotBlank
        @Size(max = 4000)
        String reasoning

) {
}
