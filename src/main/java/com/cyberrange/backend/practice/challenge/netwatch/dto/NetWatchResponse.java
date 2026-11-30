package com.cyberrange.backend.practice.challenge.netwatch.dto;

import java.time.Instant;
import java.util.List;

public record NetWatchResponse(

        String challengeName,

        String objective,

        String missionBriefing,

        CaptureInfo capture,

        List<NetworkZone> networkZones,

        List<NetworkAssetResponse> assets,

        List<NetworkPacketResponse> packets,

        List<NetworkConnectionResponse> connections,

        List<SecurityAlertResponse> securityAlerts,

        List<NetworkPolicyResponse> networkPolicies

) {

    public record CaptureInfo(

            String id,

            String name,

            Instant startedAt,

            Instant endedAt,

            String monitoringAssetId,

            String description,

            boolean simulated

    ) {
    }

    public record NetworkZone(

            String id,

            String name,

            String subnet,

            String description

    ) {
    }
}