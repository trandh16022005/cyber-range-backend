package com.cyberrange.backend.competition.mission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MissionAnswerRequest(

        @NotBlank
        @Size(max = 100)
        String recordId,

        @NotBlank
        @Size(max = 100)
        String category,

        @NotBlank
        @Size(min = 30, max = 4000)
        String justification

) {}