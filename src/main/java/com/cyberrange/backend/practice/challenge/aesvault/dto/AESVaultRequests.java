package com.cyberrange.backend.practice.challenge.aesvault.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public final class AESVaultRequests {

    private AESVaultRequests() {
    }

    // ==================================================
    // ATTEMPT REQUEST
    // ==================================================

    public record AttemptRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision

    ) {
    }

    // ==================================================
    // DECRYPTION REQUEST
    // ==================================================

    public record DecryptRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotBlank
            @Size(max = 4096)
            String ciphertext,

            @NotBlank
            @Size(max = 64)
            String key,

            @NotBlank
            @Size(max = 64)
            String iv

    ) {
    }

    // ==================================================
    // FLAG SUBMISSION REQUEST
    // ==================================================

    public record FlagRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotBlank
            @Size(max = 256)
            String flag

    ) {
    }
}