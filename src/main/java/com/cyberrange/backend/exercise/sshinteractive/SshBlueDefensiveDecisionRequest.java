package com.cyberrange.backend.exercise.sshinteractive;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SshBlueDefensiveDecisionRequest(

        @NotNull
        SshBlueAnalysisDimension targetType,

        @NotBlank
        @Size(max = 100)
        String targetLabel,

        @NotNull
        SshBlueDefensiveDecisionType decision,

        @NotNull
        UUID evidenceKey,

        @NotBlank
        @Size(max = 4000)
        String reasoning

) {
}
