package com.cyberrange.backend.practice.challenge.netwatch.data;

import com.cyberrange.backend.practice.challenge.netwatch.dto.NetWatchResponse.NetworkZone;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkAssetResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkPacketResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkConnectionResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.SecurityAlertResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkPolicyResponse;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class NetWatchDatasetValidator {

    private NetWatchDatasetValidator() {
    }

    // ==================================================
    // PUBLIC VALIDATION API
    // ==================================================

    public static void validate() {

        validate(
                NetWatchAssetData.NETWORK_ZONES,
                NetWatchAssetData.ASSETS,
                NetWatchPacketData.PACKETS,
                NetWatchConnectionData.CONNECTIONS,
                NetWatchAlertData.ALERTS,
                NetWatchPolicyData.POLICIES
        );
    }

    public static void validate(
            List<NetworkZone> zones,
            List<NetworkAssetResponse> assets,
            List<NetworkPacketResponse> packets,
            List<NetworkConnectionResponse> connections,
            List<SecurityAlertResponse> alerts,
            List<NetworkPolicyResponse> policies
    ) {

        validateCounts(
                zones,
                assets,
                packets,
                connections,
                alerts,
                policies
        );

        Map<String, NetworkZone> zoneMap =
                indexById(zones, NetworkZone::id);

        Map<String, NetworkAssetResponse> assetMap =
                indexById(assets, NetworkAssetResponse::id);

        Map<String, NetworkPacketResponse> packetMap =
                indexById(packets, NetworkPacketResponse::id);

        Map<String, NetworkConnectionResponse> connectionMap =
                indexById(connections, NetworkConnectionResponse::id);

        Map<String, SecurityAlertResponse> alertMap =
                indexById(alerts, SecurityAlertResponse::id);

        Map<String, NetworkPolicyResponse> policyMap =
                indexById(policies, NetworkPolicyResponse::id);

        validateAssets(assets, zoneMap);

        Map<String, NetworkAssetResponse> assetsByIp =
                assets.stream().collect(Collectors.toMap(
                        NetworkAssetResponse::ipAddress,
                        Function.identity()
                ));

        validatePackets(
                packets,
                assetsByIp,
                connectionMap
        );

        validateConnections(
                connections,
                packets,
                packetMap
        );

        validateAlerts(
                alerts,
                assetMap,
                packetMap,
                connectionMap,
                policyMap
        );

        validatePolicies(policies);

        validateIncident(
                assetMap,
                packetMap,
                connectionMap,
                alertMap,
                policyMap
        );
    }

    // ==================================================
    // VAL-001: DATASET COUNTS
    // ==================================================

    private static void validateCounts(
            List<NetworkZone> zones,
            List<NetworkAssetResponse> assets,
            List<NetworkPacketResponse> packets,
            List<NetworkConnectionResponse> connections,
            List<SecurityAlertResponse> alerts,
            List<NetworkPolicyResponse> policies
    ) {

        requireCount(zones, 4, "Network zones");
        requireCount(assets, 12, "Network assets");
        requireCount(packets, 120, "Network packets");
        requireCount(connections, 24, "Network connections");
        requireCount(alerts, 5, "Security alerts");
        requireCount(policies, 6, "Network policies");
    }

    private static void requireCount(
            List<?> records,
            int expected,
            String name
    ) {

        require(
                records != null,
                "VAL-001",
                name + " must not be null"
        );

        require(
                records.size() == expected,
                "VAL-001",
                name + ": expected " + expected
                        + ", found " + records.size()
        );
    }

    // ==================================================
    // VAL-002: UNIQUE IDENTIFIERS
    // ==================================================

    private static <T> Map<String, T> indexById(
            List<T> records,
            Function<T, String> idExtractor
    ) {

        Map<String, T> result = new HashMap<>();

        for (T record : records) {

            require(
                    record != null,
                    "VAL-002",
                    "Dataset contains a null record"
            );

            String id = idExtractor.apply(record);

            require(
                    hasText(id),
                    "VAL-002",
                    "Record identifier is missing"
            );

            require(
                    result.putIfAbsent(id, record) == null,
                    "VAL-002",
                    "Duplicate identifier: " + id
            );
        }

        return result;
    }

    // ==================================================
    // VAL-003 TO VAL-005: ASSET VALIDATION
    // ==================================================

    private static void validateAssets(
            List<NetworkAssetResponse> assets,
            Map<String, NetworkZone> zoneMap
    ) {

        Set<String> ipAddresses = new HashSet<>();
        Set<String> macAddresses = new HashSet<>();
        Set<String> hostnames = new HashSet<>();

        Map<String, String> expectedZones = Map.of(
                "ZONE-001", "192.168.10.0/24",
                "ZONE-002", "192.168.20.0/24",
                "ZONE-003", "192.168.30.0/24",
                "ZONE-004", "203.0.113.0/24"
        );

        for (Map.Entry<String, String> entry
                : expectedZones.entrySet()) {

            NetworkZone zone = zoneMap.get(entry.getKey());

            require(
                    zone != null
                            && entry.getValue().equals(zone.subnet()),
                    "VAL-003",
                    "Invalid network zone: " + entry.getKey()
            );
        }

        for (NetworkAssetResponse asset : assets) {

            NetworkZone zone = zoneMap.get(asset.networkZone());

            require(
                    zone != null,
                    "VAL-003",
                    asset.id() + ": unknown network zone"
            );

            require(
                    isValidIpv4(asset.ipAddress()),
                    "VAL-004",
                    asset.id() + ": invalid IPv4 address"
            );

            require(
                    belongsToSubnet(asset.ipAddress(), zone.subnet()),
                    "VAL-003",
                    asset.id() + ": IP does not belong to its zone"
            );

            require(
                    isValidMac(asset.macAddress()),
                    "VAL-004",
                    asset.id() + ": invalid MAC address"
            );

            require(
                    hasText(asset.hostname()),
                    "VAL-004",
                    asset.id() + ": hostname is missing"
            );

            require(
                    ipAddresses.add(asset.ipAddress()),
                    "VAL-005",
                    "Duplicate asset IP: " + asset.ipAddress()
            );

            require(
                    macAddresses.add(
                            asset.macAddress().toUpperCase(Locale.ROOT)
                    ),
                    "VAL-005",
                    "Duplicate asset MAC: " + asset.macAddress()
            );

            require(
                    hostnames.add(
                            asset.hostname().toUpperCase(Locale.ROOT)
                    ),
                    "VAL-005",
                    "Duplicate hostname: " + asset.hostname()
            );

            require(
                    asset.services() != null
                            && !asset.services().isEmpty(),
                    "VAL-004",
                    asset.id() + ": services are missing"
            );
        }
    }

    // ==================================================
    // VAL-006 TO VAL-013: PACKET VALIDATION
    // ==================================================

    private static void validatePackets(
            List<NetworkPacketResponse> packets,
            Map<String, NetworkAssetResponse> assetsByIp,
            Map<String, NetworkConnectionResponse> connectionMap
    ) {

        Set<Integer> frameNumbers = new HashSet<>();

        Instant previousTimestamp = null;

        for (NetworkPacketResponse packet : packets) {

            String id = packet.id();

            require(
                    packet.frameNumber() != null
                            && packet.frameNumber() >= 1
                            && packet.frameNumber() <= packets.size(),
                    "VAL-006",
                    id + ": invalid frame number"
            );

            require(
                    frameNumbers.add(packet.frameNumber()),
                    "VAL-006",
                    id + ": duplicate frame number"
            );

            require(
                    id.equals(String.format(
                            Locale.ROOT,
                            "PKT-%03d",
                            packet.frameNumber()
                    )),
                    "VAL-006",
                    id + ": packet ID does not match frame number"
            );

            validateTimestamp(packet.timestamp(), id);

            require(
                    previousTimestamp == null
                            || !packet.timestamp().isBefore(
                            previousTimestamp
                    ),
                    "VAL-007",
                    id + ": packet timestamps are out of order"
            );

            previousTimestamp = packet.timestamp();

            require(
                    packet.length() != null
                            && packet.length() >= 64
                            && packet.length() <= 1518,
                    "VAL-008",
                    id + ": invalid simulated Ethernet frame length"
            );

            validateEndpoint(
                    packet.sourceIp(),
                    assetsByIp,
                    id
            );

            validateEndpoint(
                    packet.destinationIp(),
                    assetsByIp,
                    id
            );

            NetworkConnectionResponse connection =
                    connectionMap.get(packet.connectionId());

            require(
                    connection != null,
                    "VAL-013",
                    id + ": unknown connection "
                            + packet.connectionId()
            );

            validateEthernetMac(
                    packet,
                    connection,
                    assetsByIp
            );

            validateProtocol(packet);

            validateProtocolLayers(packet);
        }
    }

    private static void validateTimestamp(
            Instant timestamp,
            String recordId
    ) {

        require(
                timestamp != null,
                "VAL-007",
                recordId + ": timestamp is missing"
        );

        require(
                !timestamp.isBefore(NetWatchPacketData.CAPTURE_START)
                        && !timestamp.isAfter(
                        NetWatchPacketData.CAPTURE_END
                ),
                "VAL-007",
                recordId + ": timestamp outside capture window"
        );
    }

    private static void validateEndpoint(
            String ip,
            Map<String, NetworkAssetResponse> assetsByIp,
            String recordId
    ) {

        require(
                isValidIpv4(ip),
                "VAL-009",
                recordId + ": invalid endpoint IP"
        );

        require(
                assetsByIp.containsKey(ip)
                        || belongsToSubnet(ip, "203.0.113.0/24"),
                "VAL-009",
                recordId + ": unknown endpoint " + ip
        );
    }

    // ==================================================
    // VAL-010: ETHERNET MAC
    // ==================================================

    private static void validateEthernetMac(
            NetworkPacketResponse packet,
            NetworkConnectionResponse connection,
            Map<String, NetworkAssetResponse> assetsByIp
    ) {

        String observedSubnet =
                subnetPrefix(connection.sourceIp());

        String expectedSourceMac = expectedMac(
                packet.sourceIp(),
                observedSubnet,
                assetsByIp
        );

        String expectedDestinationMac = expectedMac(
                packet.destinationIp(),
                observedSubnet,
                assetsByIp
        );

        require(
                expectedSourceMac.equalsIgnoreCase(packet.sourceMac()),
                "VAL-010",
                packet.id() + ": incorrect source MAC"
        );

        require(
                expectedDestinationMac.equalsIgnoreCase(
                        packet.destinationMac()
                ),
                "VAL-010",
                packet.id() + ": incorrect destination MAC"
        );
    }

    private static String expectedMac(
            String ip,
            String observedSubnet,
            Map<String, NetworkAssetResponse> assetsByIp
    ) {

        if (subnetPrefix(ip).equals(observedSubnet)) {

            NetworkAssetResponse asset = assetsByIp.get(ip);

            require(
                    asset != null,
                    "VAL-010",
                    "Unknown local Ethernet endpoint: " + ip
            );

            return asset.macAddress();
        }

        return switch (observedSubnet) {

            case "192.168.10" -> "02:00:00:10:00:01";

            case "192.168.20" -> "02:00:00:20:00:01";

            case "192.168.30" -> "02:00:00:30:00:FE";

            default -> throw new IllegalStateException(
                    "[VAL-010] Unsupported observation subnet: "
                            + observedSubnet
            );
        };
    }

    // ==================================================
    // VAL-011: PROTOCOL VALIDATION
    // ==================================================

    private static void validateProtocol(
            NetworkPacketResponse packet
    ) {

        String protocol = packet.protocol();

        String transport = packet.transportProtocol();

        require(
                hasText(protocol) && hasText(transport),
                "VAL-011",
                packet.id() + ": protocol is missing"
        );

        if ("ICMP".equals(transport)) {

            require(
                    "ICMP".equals(protocol)
                            && packet.sourcePort() == null
                            && packet.destinationPort() == null,
                    "VAL-011",
                    packet.id() + ": invalid ICMP fields"
            );

            return;
        }

        require(
                "TCP".equals(transport) || "UDP".equals(transport),
                "VAL-011",
                packet.id() + ": unsupported transport protocol"
        );

        require(
                isValidPort(packet.sourcePort())
                        && isValidPort(packet.destinationPort()),
                "VAL-011",
                packet.id() + ": invalid transport ports"
        );

        if ("TCP".equals(protocol)) {

            require(
                    "TCP".equals(transport),
                    "VAL-011",
                    packet.id() + ": TCP transport mismatch"
            );

            return;
        }

        int servicePort = switch (protocol) {

            case "DNS" -> 53;
            case "HTTP" -> 80;
            case "TLS" -> 443;
            case "SMB" -> 445;
            case "SMTP" -> 25;
            case "IMAPS" -> 993;
            case "SSH" -> 22;

            default -> throw new IllegalStateException(
                    "[VAL-011] Unsupported protocol: " + protocol
            );
        };

        String expectedTransport =
                "DNS".equals(protocol) ? "UDP" : "TCP";

        require(
                expectedTransport.equals(transport),
                "VAL-011",
                packet.id() + ": application transport mismatch"
        );

        require(
                packet.sourcePort() == servicePort
                        || packet.destinationPort() == servicePort,
                "VAL-011",
                packet.id() + ": application service port mismatch"
        );
    }

    // ==================================================
    // VAL-012: PROTOCOL LAYERS
    // ==================================================

    private static void validateProtocolLayers(
            NetworkPacketResponse packet
    ) {

        require(
                packet.protocolLayers() != null,
                "VAL-012",
                packet.id() + ": protocol layers are missing"
        );

        Map<String, NetworkPacketResponse.ProtocolLayer> layers =
                new HashMap<>();

        for (var layer : packet.protocolLayers()) {

            require(
                    layer != null && hasText(layer.name()),
                    "VAL-012",
                    packet.id() + ": invalid protocol layer"
            );

            require(
                    layers.putIfAbsent(layer.name(), layer) == null,
                    "VAL-012",
                    packet.id() + ": duplicate layer " + layer.name()
            );
        }

        requireField(
                layers, packet.id(),
                "Frame", "Frame Number",
                packet.frameNumber().toString()
        );

        requireField(
                layers, packet.id(),
                "Frame", "Timestamp",
                packet.timestamp().toString()
        );

        requireField(
                layers, packet.id(),
                "Frame", "Observed Length",
                packet.length() + " bytes"
        );

        requireField(
                layers, packet.id(),
                "Ethernet II", "Source",
                packet.sourceMac()
        );

        requireField(
                layers, packet.id(),
                "Ethernet II", "Destination",
                packet.destinationMac()
        );

        requireField(
                layers, packet.id(),
                "Internet Protocol Version 4", "Source Address",
                packet.sourceIp()
        );

        requireField(
                layers, packet.id(),
                "Internet Protocol Version 4", "Destination Address",
                packet.destinationIp()
        );

        requireField(
                layers, packet.id(),
                "Internet Protocol Version 4", "Protocol",
                packet.transportProtocol()
        );

        if ("ICMP".equals(packet.transportProtocol())) {

            requireField(
                    layers, packet.id(),
                    "ICMP", "Message",
                    packet.info()
            );

        } else {

            requireField(
                    layers, packet.id(),
                    packet.transportProtocol(), "Source Port",
                    packet.sourcePort().toString()
            );

            requireField(
                    layers, packet.id(),
                    packet.transportProtocol(), "Destination Port",
                    packet.destinationPort().toString()
            );
        }

        if (!packet.protocol().equals(packet.transportProtocol())) {

            requireField(
                    layers, packet.id(),
                    packet.protocol(), "Summary",
                    packet.info()
            );
        }
    }

    private static void requireField(
            Map<String, NetworkPacketResponse.ProtocolLayer> layers,
            String packetId,
            String layerName,
            String fieldName,
            String expectedValue
    ) {

        var layer = layers.get(layerName);

        require(
                layer != null && layer.fields() != null,
                "VAL-012",
                packetId + ": missing layer " + layerName
        );

        var matchingFields = layer.fields().stream()
                .filter(Objects::nonNull)
                .filter(field -> fieldName.equals(field.name()))
                .toList();

        require(
                matchingFields.size() == 1
                        && Objects.equals(
                        matchingFields.getFirst().value(),
                        expectedValue
                ),
                "VAL-012",
                packetId + ": invalid field "
                        + layerName + "/" + fieldName
        );
    }

    // ==================================================
    // VAL-013 TO VAL-018: CONNECTION VALIDATION
    // ==================================================

    private static void validateConnections(
            List<NetworkConnectionResponse> connections,
            List<NetworkPacketResponse> packets,
            Map<String, NetworkPacketResponse> packetMap
    ) {

        Map<String, List<NetworkPacketResponse>> groupedPackets =
                packets.stream().collect(Collectors.groupingBy(
                        NetworkPacketResponse::connectionId
                ));

        for (NetworkConnectionResponse connection : connections) {

            String id = connection.id();

            List<NetworkPacketResponse> relatedPackets =
                    groupedPackets.getOrDefault(id, List.of())
                            .stream()
                            .sorted(
                                    Comparator.comparing(
                                            NetworkPacketResponse::timestamp
                                    ).thenComparing(
                                            NetworkPacketResponse::frameNumber
                                    )
                            )
                            .toList();

            require(
                    !relatedPackets.isEmpty(),
                    "VAL-013",
                    id + ": connection has no packets"
            );

            requireReferences(
                    connection.packetIds(),
                    packetMap,
                    "VAL-013",
                    id
            );

            List<String> actualPacketIds = relatedPackets.stream()
                    .map(NetworkPacketResponse::id)
                    .toList();

            require(
                    actualPacketIds.equals(connection.packetIds()),
                    "VAL-013",
                    id + ": packet reference list mismatch"
            );

            NetworkPacketResponse first = relatedPackets.getFirst();

            NetworkPacketResponse last = relatedPackets.getLast();

            require(
                    Objects.equals(first.sourceIp(), connection.sourceIp())
                            && Objects.equals(
                            first.destinationIp(),
                            connection.destinationIp()
                    )
                            && Objects.equals(
                            first.sourcePort(),
                            connection.sourcePort()
                    )
                            && Objects.equals(
                            first.destinationPort(),
                            connection.destinationPort()
                    ),
                    "VAL-014",
                    id + ": initiating endpoint mismatch"
            );

            for (NetworkPacketResponse packet : relatedPackets) {

                validateConnectionDirection(connection, packet);

                require(
                        Objects.equals(
                                packet.transportProtocol(),
                                connection.transportProtocol()
                        ),
                        "VAL-014",
                        id + ": inconsistent transport protocol"
                );
            }

            require(
                    Objects.equals(
                            connection.packetCount(),
                            relatedPackets.size()
                    ),
                    "VAL-015",
                    id + ": packet count mismatch"
            );

            long actualBytes = relatedPackets.stream()
                    .mapToLong(NetworkPacketResponse::length)
                    .sum();

            require(
                    Objects.equals(
                            connection.bytesTransferred(),
                            actualBytes
                    ),
                    "VAL-016",
                    id + ": observed bytes mismatch"
            );

            long actualDuration = Duration.between(
                    first.timestamp(),
                    last.timestamp()
            ).toMillis();

            require(
                    Objects.equals(
                            connection.startedAt(),
                            first.timestamp()
                    )
                            && Objects.equals(
                            connection.endedAt(),
                            last.timestamp()
                    )
                            && Objects.equals(
                            connection.durationMillis(),
                            actualDuration
                    ),
                    "VAL-017",
                    id + ": connection timestamp or duration mismatch"
            );

            validateConnectionState(
                    connection,
                    relatedPackets
            );
        }
    }

    private static void validateConnectionDirection(
            NetworkConnectionResponse connection,
            NetworkPacketResponse packet
    ) {

        boolean forward =
                Objects.equals(packet.sourceIp(), connection.sourceIp())
                        && Objects.equals(
                        packet.destinationIp(),
                        connection.destinationIp()
                )
                        && Objects.equals(
                        packet.sourcePort(),
                        connection.sourcePort()
                )
                        && Objects.equals(
                        packet.destinationPort(),
                        connection.destinationPort()
                );

        boolean reverse =
                Objects.equals(
                        packet.sourceIp(),
                        connection.destinationIp()
                )
                        && Objects.equals(
                        packet.destinationIp(),
                        connection.sourceIp()
                )
                        && Objects.equals(
                        packet.sourcePort(),
                        connection.destinationPort()
                )
                        && Objects.equals(
                        packet.destinationPort(),
                        connection.sourcePort()
                );

        require(
                forward || reverse,
                "VAL-014",
                packet.id() + ": endpoint does not match "
                        + connection.id()
        );
    }

    private static void validateConnectionState(
            NetworkConnectionResponse connection,
            List<NetworkPacketResponse> packets
    ) {

        String expectedProtocol = packets.stream()
                .filter(packet ->
                        !packet.protocol().equals(
                                packet.transportProtocol()
                        )
                )
                .map(NetworkPacketResponse::protocol)
                .findFirst()
                .orElse(packets.getFirst().protocol());

        require(
                expectedProtocol.equals(connection.protocol()),
                "VAL-018",
                connection.id() + ": connection protocol mismatch"
        );

        String expectedState;

        if (packets.stream().anyMatch(packet ->
                "Connection refused".equals(packet.info()))) {

            expectedState = "REFUSED";

        } else if (packets.stream().anyMatch(packet ->
                "Standard query response NXDOMAIN".equals(packet.info()))) {

            expectedState = "DNS_FAILED";

        } else if (packets.stream().anyMatch(packet ->
                "Connection established".equals(packet.info()))) {

            expectedState = "ESTABLISHED";

        } else if (packets.stream().anyMatch(packet ->
                packet.info() != null
                        && (packet.info().startsWith(
                        "Standard query response"
                )
                        || "Echo reply".equals(packet.info())))) {

            expectedState = "COMPLETED";

        } else {

            expectedState = "OBSERVED";
        }

        require(
                expectedState.equals(connection.state()),
                "VAL-018",
                connection.id() + ": connection state mismatch"
        );
    }

    // ==================================================
    // VAL-019 TO VAL-022: SECURITY ALERT VALIDATION
    // ==================================================

    private static void validateAlerts(
            List<SecurityAlertResponse> alerts,
            Map<String, NetworkAssetResponse> assetMap,
            Map<String, NetworkPacketResponse> packetMap,
            Map<String, NetworkConnectionResponse> connectionMap,
            Map<String, NetworkPolicyResponse> policyMap
    ) {

        for (SecurityAlertResponse alert : alerts) {

            String id = alert.id();

            require(
                    alert.severity() != null
                            && Set.of("LOW", "MEDIUM", "HIGH")
                            .contains(alert.severity()),
                    "VAL-019",
                    id + ": invalid alert severity"
            );

            require(
                    hasText(alert.title())
                            && hasText(alert.description()),
                    "VAL-019",
                    id + ": alert content is missing"
            );

            requireReferences(
                    alert.relatedAssetIds(),
                    assetMap,
                    "VAL-019",
                    id
            );

            requireReferences(
                    alert.relatedConnectionIds(),
                    connectionMap,
                    "VAL-019",
                    id
            );

            requireReferences(
                    alert.relatedPacketIds(),
                    packetMap,
                    "VAL-019",
                    id
            );

            require(
                    !alert.relatedAssetIds().isEmpty()
                            && !alert.relatedConnectionIds().isEmpty()
                            && !alert.relatedPacketIds().isEmpty(),
                    "VAL-020",
                    id + ": alert evidence is incomplete"
            );

            requireReferences(
                    alert.relatedPolicyIds(),
                    policyMap,
                    "VAL-022",
                    id
            );

            validateTimestamp(alert.timestamp(), id);

            Set<String> relatedEndpointIps = new HashSet<>();

            for (String connectionId : alert.relatedConnectionIds()) {

                NetworkConnectionResponse connection =
                        connectionMap.get(connectionId);

                relatedEndpointIps.add(connection.sourceIp());
                relatedEndpointIps.add(connection.destinationIp());
            }

            for (String assetId : alert.relatedAssetIds()) {

                NetworkAssetResponse asset = assetMap.get(assetId);

                require(
                        relatedEndpointIps.contains(asset.ipAddress()),
                        "VAL-020",
                        id + ": unrelated asset " + assetId
                );
            }

            for (String packetId : alert.relatedPacketIds()) {

                NetworkPacketResponse packet = packetMap.get(packetId);

                require(
                        alert.relatedConnectionIds()
                                .contains(packet.connectionId()),
                        "VAL-020",
                        id + ": unrelated packet " + packetId
                );

                require(
                        !packet.timestamp().isAfter(alert.timestamp()),
                        "VAL-021",
                        id + ": alert precedes its packet evidence"
                );
            }
        }
    }

    // ==================================================
    // VAL-022: NETWORK POLICY VALIDATION
    // ==================================================

    private static void validatePolicies(
            List<NetworkPolicyResponse> policies
    ) {

        for (NetworkPolicyResponse policy : policies) {

            require(
                    hasText(policy.name())
                            && hasText(policy.description())
                            && hasText(policy.scope()),
                    "VAL-022",
                    policy.id() + ": policy content is incomplete"
            );

            require(
                    "ACTIVE".equals(policy.status()),
                    "VAL-022",
                    policy.id() + ": policy must be active"
            );

            require(
                    policy.rules() != null
                            && !policy.rules().isEmpty()
                            && policy.rules().stream()
                            .allMatch(
                                    NetWatchDatasetValidator::hasText
                            ),
                    "VAL-022",
                    policy.id() + ": policy rules are missing"
            );

            require(
                    policy.approvedServices() != null
                            && policy.approvedServices().stream()
                            .allMatch(
                                    NetWatchDatasetValidator::hasText
                            ),
                    "VAL-022",
                    policy.id() + ": invalid approved services"
            );
        }
    }

    // ==================================================
    // VAL-023: INCIDENT DATA INTEGRITY
    // ==================================================

    private static void validateIncident(
            Map<String, NetworkAssetResponse> assetMap,
            Map<String, NetworkPacketResponse> packetMap,
            Map<String, NetworkConnectionResponse> connectionMap,
            Map<String, SecurityAlertResponse> alertMap,
            Map<String, NetworkPolicyResponse> policyMap
    ) {

        // Validate the internal consistency of the
        // simulated policy-violation investigation.

        NetworkPolicyResponse externalPolicy =
                policyMap.get("POL-005");

        require(
                externalPolicy != null,
                "VAL-023",
                "External network access policy is missing"
        );

        List<SecurityAlertResponse> policyAlerts =
                alertMap.values().stream()
                        .filter(alert ->
                                "Network Policy Violation"
                                        .equals(alert.title())
                        )
                        .toList();

        require(
                policyAlerts.size() == 1,
                "VAL-023",
                "Expected exactly one network policy violation"
        );

        SecurityAlertResponse alert = policyAlerts.getFirst();

        require(
                alert.relatedPolicyIds().contains(externalPolicy.id()),
                "VAL-023",
                "Incident alert does not reference external policy"
        );

        require(
                alert.relatedConnectionIds().size() == 1,
                "VAL-023",
                "Incident must reference one primary connection"
        );

        NetworkConnectionResponse connection = connectionMap.get(
                alert.relatedConnectionIds().getFirst()
        );

        require(
                belongsToSubnet(
                        connection.destinationIp(),
                        "203.0.113.0/24"
                ),
                "VAL-023",
                "Incident destination is not external"
        );

        require(
                "ESTABLISHED".equals(connection.state()),
                "VAL-023",
                "Incident connection was not established"
        );

        String servicePrefix =
                connection.destinationIp()
                        + " - "
                        + connection.transportProtocol()
                        + "/"
                        + connection.destinationPort()
                        + " - ";

        require(
                externalPolicy.approvedServices().stream()
                        .noneMatch(service ->
                                service.startsWith(servicePrefix)
                        ),
                "VAL-023",
                "Incident destination is an approved service"
        );

        boolean affectedWorkstationExists =
                alert.relatedAssetIds().stream()
                        .map(assetMap::get)
                        .anyMatch(asset ->
                                connection.sourceIp()
                                        .equals(asset.ipAddress())
                                        && "WORKSTATION"
                                        .equals(asset.deviceType())
                        );

        require(
                affectedWorkstationExists,
                "VAL-023",
                "Incident does not reference its source workstation"
        );

        boolean meaningfulEvidenceExists =
                alert.relatedPacketIds().stream()
                        .map(packetMap::get)
                        .anyMatch(packet ->
                                connection.id()
                                        .equals(packet.connectionId())
                                        && connection.sourceIp()
                                        .equals(packet.sourceIp())
                                        && connection.destinationIp()
                                        .equals(packet.destinationIp())
                                        && (
                                        "TLS".equals(packet.protocol())
                                                || "Connection established"
                                                .equals(packet.info())
                                )
                        );

        require(
                meaningfulEvidenceExists,
                "VAL-023",
                "Incident has no meaningful outbound packet evidence"
        );
    }

    // ==================================================
    // COMMON REFERENCE VALIDATION
    // ==================================================

    private static void requireReferences(
            List<String> references,
            Map<String, ?> index,
            String rule,
            String recordId
    ) {

        require(
                references != null,
                rule,
                recordId + ": reference list is missing"
        );

        Set<String> uniqueReferences = new HashSet<>();

        for (String reference : references) {

            require(
                    hasText(reference) && index.containsKey(reference),
                    rule,
                    recordId + ": unknown reference " + reference
            );

            require(
                    uniqueReferences.add(reference),
                    rule,
                    recordId + ": duplicate reference " + reference
            );
        }
    }

    // ==================================================
    // ADDRESS VALIDATION HELPERS
    // ==================================================

    private static boolean isValidIpv4(String ip) {

        if (ip == null) {
            return false;
        }

        String[] parts = ip.split("\\.", -1);

        if (parts.length != 4) {
            return false;
        }

        for (String part : parts) {

            if (!part.matches("[0-9]{1,3}")) {
                return false;
            }

            if (Integer.parseInt(part) > 255) {
                return false;
            }

            if (part.length() > 1 && part.startsWith("0")) {
                return false;
            }
        }

        return true;
    }

    private static boolean isValidMac(String mac) {

        return mac != null
                && mac.matches(
                "(?i)([0-9a-f]{2}:){5}[0-9a-f]{2}"
        );
    }

    private static boolean isValidPort(Integer port) {

        return port != null
                && port >= 1
                && port <= 65535;
    }

    private static boolean belongsToSubnet(
            String ip,
            String subnet
    ) {

        if (!isValidIpv4(ip)
                || subnet == null
                || !subnet.endsWith("/24")) {

            return false;
        }

        String networkAddress =
                subnet.substring(0, subnet.length() - 3);

        if (!isValidIpv4(networkAddress)) {
            return false;
        }

        return subnetPrefix(ip).equals(
                subnetPrefix(networkAddress)
        );
    }

    private static String subnetPrefix(String ip) {

        require(
                isValidIpv4(ip),
                "VAL-009",
                "Invalid IPv4 address: " + ip
        );

        return ip.substring(0, ip.lastIndexOf('.'));
    }

    // ==================================================
    // GENERAL VALIDATION HELPERS
    // ==================================================

    private static boolean hasText(String value) {

        return value != null && !value.isBlank();
    }

    private static void require(
            boolean condition,
            String rule,
            String message
    ) {

        if (!condition) {

            throw new IllegalStateException(
                    "[" + rule + "] " + message
            );
        }
    }
}