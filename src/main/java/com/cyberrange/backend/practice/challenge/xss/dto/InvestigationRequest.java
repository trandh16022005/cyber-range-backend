package com.cyberrange.backend.practice.challenge.xss.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InvestigationRequest(

        @NotBlank(message = "Incident report ID is required")
        @Size(max = 50)
        String incidentReportId,

        @NotBlank(message = "HTTP record ID is required")
        @Size(max = 50)
        String httpRecordId,

        @NotBlank(message = "Source file ID is required")
        @Size(max = 50)
        String sourceFileId,

        @NotBlank(message = "Root cause is required")
        @Size(max = 500)
        String rootCause

) {
}