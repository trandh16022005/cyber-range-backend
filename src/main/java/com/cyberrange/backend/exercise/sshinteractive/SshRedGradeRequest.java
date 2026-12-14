package com.cyberrange.backend.exercise.sshinteractive;

import jakarta.validation.constraints.*;

public record SshRedGradeRequest(

        @NotNull
        @Min(0)
        @Max(30)
        Integer findingsPoints,

        @NotNull
        @Min(0)
        @Max(25)
        Integer riskPoints,

        @NotNull
        @Min(0)
        @Max(25)
        Integer recommendationPoints,

        @NotBlank
        @Size(max = 4000)
        String comment

) {
}
