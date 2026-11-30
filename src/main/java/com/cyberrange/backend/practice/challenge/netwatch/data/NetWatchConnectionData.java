package com.cyberrange.backend.practice.challenge.netwatch.data;

import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkConnectionResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkPacketResponse;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class NetWatchConnectionData {

    private NetWatchConnectionData() {
    }

    public static final List<NetworkConnectionResponse> CONNECTIONS =
            buildConnections();

    // ==================================================
    // CONNECTION DATASET
    // ==================================================

    private static List<NetworkConnectionResponse> buildConnections() {

        Map<String, List<NetworkPacketResponse>> groupedPackets =
                NetWatchPacketData.PACKETS.stream()
                        .collect(Collectors.groupingBy(
                                NetworkPacketResponse::connectionId,
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));

        List<NetworkConnectionResponse> connections =
                new ArrayList<>();

        for (Map.Entry<String, List<NetworkPacketResponse>> entry
                : groupedPackets.entrySet()) {

            connections.add(
                    buildConnection(
                            entry.getKey(),
                            entry.getValue()
                    )
            );
        }

        connections.sort(
                Comparator.comparing(
                        NetworkConnectionResponse::id
                )
        );

        if (connections.size() != 24) {
            throw new IllegalStateException(
                    "Expected 24 connections, found "
                            + connections.size()
            );
        }

        return List.copyOf(connections);
    }

    // ==================================================
    // CONNECTION BUILDER
    // ==================================================

    private static NetworkConnectionResponse buildConnection(
            String connectionId,
            List<NetworkPacketResponse> packets
    ) {

        if (packets.isEmpty()) {
            throw new IllegalStateException(
                    "Connection has no packets: " + connectionId
            );
        }

        List<NetworkPacketResponse> sortedPackets =
                packets.stream()
                        .sorted(
                                Comparator.comparing(
                                        NetworkPacketResponse::timestamp
                                ).thenComparing(
                                        NetworkPacketResponse::frameNumber
                                )
                        )
                        .toList();

        NetworkPacketResponse firstPacket =
                sortedPackets.getFirst();

        NetworkPacketResponse lastPacket =
                sortedPackets.getLast();

        Instant startedAt = firstPacket.timestamp();

        Instant endedAt = lastPacket.timestamp();

        long durationMillis =
                Duration.between(startedAt, endedAt)
                        .toMillis();

        long bytesTransferred =
                sortedPackets.stream()
                        .mapToLong(NetworkPacketResponse::length)
                        .sum();

        List<String> packetIds =
                sortedPackets.stream()
                        .map(NetworkPacketResponse::id)
                        .toList();

        String protocol =
                resolveProtocol(sortedPackets);

        String state =
                resolveState(sortedPackets);

        return new NetworkConnectionResponse(

                connectionId,

                firstPacket.sourceIp(),

                firstPacket.destinationIp(),

                firstPacket.sourcePort(),

                firstPacket.destinationPort(),

                protocol,

                firstPacket.transportProtocol(),

                startedAt,

                endedAt,

                durationMillis,

                sortedPackets.size(),

                bytesTransferred,

                state,

                packetIds
        );
    }

    // ==================================================
    // PROTOCOL RESOLUTION
    // ==================================================

    private static String resolveProtocol(
            List<NetworkPacketResponse> packets
    ) {

        return packets.stream()

                .filter(packet ->
                        !packet.protocol().equals(
                                packet.transportProtocol()
                        )
                )

                .map(NetworkPacketResponse::protocol)

                .findFirst()

                .orElse(
                        packets.getFirst().protocol()
                );
    }

    // ==================================================
    // CONNECTION STATE RESOLUTION
    // ==================================================

    private static String resolveState(
            List<NetworkPacketResponse> packets
    ) {

        boolean refused =
                packets.stream()
                        .anyMatch(packet ->
                                "Connection refused"
                                        .equals(packet.info())
                        );

        if (refused) {
            return "REFUSED";
        }

        boolean dnsFailure =
                packets.stream()
                        .anyMatch(packet ->
                                "DNS".equals(packet.protocol())
                                        && packet.info()
                                        .contains("NXDOMAIN")
                        );

        if (dnsFailure) {
            return "DNS_FAILED";
        }

        boolean established =
                packets.stream()
                        .anyMatch(packet ->
                                "Connection established"
                                        .equals(packet.info())
                        );

        if (established) {
            return "ESTABLISHED";
        }

        boolean dnsResponse =
                packets.stream()
                        .anyMatch(packet ->
                                "DNS".equals(packet.protocol())
                                        && packet.info()
                                        .startsWith(
                                                "Standard query response"
                                        )
                        );

        if (dnsResponse) {
            return "COMPLETED";
        }

        boolean echoReply =
                packets.stream()
                        .anyMatch(packet ->
                                "ICMP".equals(packet.protocol())
                                        && "Echo reply"
                                        .equals(packet.info())
                        );

        if (echoReply) {
            return "COMPLETED";
        }

        return "OBSERVED";
    }
}