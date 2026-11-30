package com.cyberrange.backend.practice.challenge.netwatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FlagSubmissionRequest(

        @NotBlank(message = "Flag is required")
        @Size(max = 200)
        String flag

) {
}