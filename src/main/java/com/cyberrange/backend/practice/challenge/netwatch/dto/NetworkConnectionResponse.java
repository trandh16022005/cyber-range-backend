package com.cyberrange.backend.practice.challenge.netwatch.dto;

import java.time.Instant;
import java.util.List;

public record NetworkConnectionResponse(

        String id,

        String sourceIp,

        String destinationIp,

        Integer sourcePort,

        Integer destinationPort,

        String protocol,

        String transportProtocol,

        Instant startedAt,

        Instant endedAt,

        Long durationMillis,

        Integer packetCount,

        Long bytesTransferred,

        String state,

        List<String> packetIds

) {
}