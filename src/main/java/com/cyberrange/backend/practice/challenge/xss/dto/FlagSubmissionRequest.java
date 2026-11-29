package com.cyberrange.backend.practice.challenge.xss.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FlagSubmissionRequest(

        @NotBlank(message = "Flag is required")
        @Size(
                max = 200,
                message = "Flag must not exceed 200 characters"
        )
        String flag

) {
}