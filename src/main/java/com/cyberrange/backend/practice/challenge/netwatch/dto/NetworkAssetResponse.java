package com.cyberrange.backend.practice.challenge.netwatch.dto;

import java.util.List;

public record NetworkAssetResponse(

        String id,

        String hostname,

        String ipAddress,

        String macAddress,

        String deviceType,

        String operatingSystem,

        String networkZone,

        String department,

        String description,

        String status,

        List<String> services

) {
}