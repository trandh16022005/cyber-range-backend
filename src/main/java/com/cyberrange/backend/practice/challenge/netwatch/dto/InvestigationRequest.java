package com.cyberrange.backend.practice.challenge.netwatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InvestigationRequest(

        @NotBlank(message = "Asset ID is required")
        @Size(max = 50)
        String assetId,

        @NotBlank(message = "Connection ID is required")
        @Size(max = 50)
        String connectionId,

        @NotBlank(message = "Packet ID is required")
        @Size(max = 50)
        String packetId,

        @NotBlank(message = "Alert ID is required")
        @Size(max = 50)
        String alertId,

        @NotBlank(message = "Incident classification is required")
        @Size(max = 100)
        String incidentClassification

) {
}