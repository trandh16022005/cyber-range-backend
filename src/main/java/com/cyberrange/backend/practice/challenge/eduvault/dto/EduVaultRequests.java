package com.cyberrange.backend.practice.challenge.eduvault.dto;

import jakarta.validation.constraints.*;

public final class EduVaultRequests {

    private EduVaultRequests() {
    }

    public record AttemptRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision
    ) {
    }

    public record EvidenceRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotNull
            @Min(1)
            @Max(3)
            Integer missionNumber,

            @NotBlank
            @Size(max = 100)
            @Pattern(regexp = "^[a-z][a-z0-9_]*$")
            String tableName,

            @NotNull
            @Positive
            Long recordId,

            @NotBlank
            @Size(max = 2000)
            String observation
    ) {
    }

    public record RemediationRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotBlank
            @Pattern(regexp = "^EV-R(0[1-9]|1[0-2])$")
            String actionCode
    ) {
    }

    public record FlagRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotBlank
            @Size(max = 200)
            String flag
    ) {
    }
}