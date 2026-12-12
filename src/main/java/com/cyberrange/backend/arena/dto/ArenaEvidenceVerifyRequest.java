package com.cyberrange.backend.arena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ArenaEvidenceVerifyRequest(

        @NotBlank
        @Pattern(regexp = "VERIFIED|REJECTED")
        String verificationStatus,

        @NotBlank
        @Size(max = 1000)
        String verificationComment

) {
}
