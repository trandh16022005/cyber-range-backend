package com.cyberrange.backend.practice.challenge.netwatch.dto;

import java.time.Instant;
import java.util.List;

public record SecurityAlertResponse(

        String id,

        String title,

        String severity,

        Instant timestamp,

        String description,

        List<String> relatedAssetIds,

        List<String> relatedConnectionIds,

        List<String> relatedPacketIds,

        List<String> relatedPolicyIds

) {
}