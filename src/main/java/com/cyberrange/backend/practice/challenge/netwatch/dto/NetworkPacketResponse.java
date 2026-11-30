package com.cyberrange.backend.practice.challenge.netwatch.dto;

import java.time.Instant;
import java.util.List;

public record NetworkPacketResponse(

        String id,

        Integer frameNumber,

        Instant timestamp,

        String connectionId,

        String sourceIp,

        String destinationIp,

        String sourceMac,

        String destinationMac,

        Integer sourcePort,

        Integer destinationPort,

        String protocol,

        String transportProtocol,

        Integer length,

        String info,

        List<ProtocolLayer> protocolLayers,

        String applicationData

) {

    public record ProtocolLayer(

            String name,

            List<ProtocolField> fields

    ) {
    }

    public record ProtocolField(

            String name,

            String value

    ) {
    }
}