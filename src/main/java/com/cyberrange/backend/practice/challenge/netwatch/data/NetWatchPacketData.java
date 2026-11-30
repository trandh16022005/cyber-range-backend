package com.cyberrange.backend.practice.challenge.netwatch.data;

import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkPacketResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkPacketResponse.ProtocolLayer;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkPacketResponse.ProtocolField;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class NetWatchPacketData {

    private NetWatchPacketData() {
    }

    // ==================================================
    // CAPTURE CONFIGURATION
    // ==================================================

    public static final Instant CAPTURE_START =
            Instant.parse("2026-11-25T09:00:00Z");

    public static final Instant CAPTURE_END =
            Instant.parse("2026-11-25T09:30:00Z");

    // ==================================================
    // SIMULATED ROUTING INTERFACES
    // ==================================================

    private static final String CLIENT_GATEWAY_MAC =
            "02:00:00:10:00:01";

    private static final String SERVER_GATEWAY_MAC =
            "02:00:00:20:00:01";

    private static final String MANAGEMENT_GATEWAY_MAC =
            "02:00:00:30:00:FE";

    // ==================================================
    // PACKET DATASET
    // ==================================================

    public static final List<NetworkPacketResponse> PACKETS =
            buildPackets();

    private static List<NetworkPacketResponse> buildPackets() {

        List<NetworkPacketResponse> packets = new ArrayList<>();

        // DNS connections - 12 packets
        addDns(packets, 1, 11, 30, "intranet.novatech.example", false);
        addDns(packets, 2, 12, 65, "mail.novatech.example", false);
        addDns(packets, 3, 13, 110, "files.novatech.example", false);
        addDns(packets, 4, 14, 155, "portal.novatech.example", true);
        addDns(packets, 5, 11, 210, "mail.novatech.example", false);
        addDns(packets, 6, 13, 260, "intranet.novatech.example", false);

        // Internal web connections - 53 packets
        addSession(packets, 7, client(11), server(20),
                51007, 80, "HTTP", 320, 12, false);

        addSession(packets, 8, client(12), server(20),
                51008, 443, "TLS", 390, 12, false);

        addSession(packets, 9, client(13), server(20),
                51009, 80, "HTTP", 460, 12, false);

        addSession(packets, 10, client(14), server(20),
                51010, 443, "TLS", 530, 9, false);

        addSession(packets, 11, client(11), server(20),
                51011, 80, "HTTP", 600, 8, false);

        // Approved external service - 6 packets
        addSession(packets, 12, client(12), "203.0.113.20",
                51012, 443, "TLS", 670, 6, false);

        // Corporate file sharing - 15 packets
        addSession(packets, 13, client(11), server(30),
                51013, 445, "SMB", 740, 5, false);

        addSession(packets, 14, client(13), server(30),
                51014, 445, "SMB", 810, 5, false);

        addSession(packets, 15, client(14), server(30),
                51015, 445, "SMB", 880, 5, false);

        // Corporate email - 10 packets
        addSession(packets, 16, client(12), server(40),
                51016, 25, "SMTP", 950, 5, false);

        addSession(packets, 17, client(11), server(40),
                51017, 993, "IMAPS", 1020, 5, false);

        // External connection under investigation - 6 packets
        addSession(packets, 18, client(13), "203.0.113.85",
                51018, 443, "TLS", 1090, 6, false);

        // Internal service unavailable - 2 packets
        addSession(packets, 19, client(14), server(40),
                51019, 25, "SMTP", 1160, 2, true);

        // Network diagnostics - 6 packets
        addIcmp(packets, 20, client(11), server(20), 1230, 12);
        addIcmp(packets, 21, client(14), server(30), 1300, 850);
        addIcmp(packets, 22, client(12), server(10), 1370, 15);

        // Authorized administration - 10 packets
        addSession(packets, 23, "192.168.30.10", "192.168.30.1",
                51023, 22, "SSH", 1440, 5, false);

        addSession(packets, 24, "192.168.30.10", "192.168.30.2",
                51024, 22, "SSH", 1510, 5, false);

        // Validate packet count
        if (packets.size() != 120) {
            throw new IllegalStateException(
                    "Expected 120 packets, found " + packets.size()
            );
        }

        return List.copyOf(packets);
    }

    // ==================================================
    // DNS RECORDS
    // ==================================================

    private static void addDns(
            List<NetworkPacketResponse> packets,
            int connection,
            int workstation,
            long seconds,
            String domain,
            boolean failed
    ) {

        String source = client(workstation);
        String destination = server(10);
        int port = 53000 + connection;

        Instant time = CAPTURE_START.plusSeconds(seconds);

        addPacket(
                packets, connection, time,
                source, destination, port, 53,
                "DNS", "UDP", 86,
                "Standard query A " + domain,
                "Query name: " + domain
        );

        String result = failed
                ? "NXDOMAIN"
                : switch (domain) {
            case "mail.novatech.example" -> server(40);
            case "files.novatech.example" -> server(30);
            default -> server(20);
        };

        addPacket(
                packets, connection, time.plusMillis(24),
                destination, source, 53, port,
                "DNS", "UDP", failed ? 86 : 102,
                "Standard query response " + result,
                "Query name: " + domain + "\nResult: " + result
        );
    }

    // ==================================================
    // SIMULATED SESSION RECORDS
    // ==================================================

    private static void addSession(
            List<NetworkPacketResponse> packets,
            int connection,
            String source,
            String destination,
            int sourcePort,
            int destinationPort,
            String protocol,
            long seconds,
            int count,
            boolean unavailable
    ) {

        Instant time = CAPTURE_START.plusSeconds(seconds);

        addPacket(
                packets,
                connection,
                time,
                source,
                destination,
                sourcePort,
                destinationPort,
                "TCP",
                "TCP",
                74,
                "Connection initiation observed",
                null
        );

        addPacket(
                packets,
                connection,
                time.plusMillis(20),
                destination,
                source,
                destinationPort,
                sourcePort,
                "TCP",
                "TCP",
                74,
                unavailable
                        ? "Connection refused"
                        : "Connection acknowledgement observed",
                null
        );

        if (unavailable) {
            return;
        }

        addPacket(
                packets,
                connection,
                time.plusMillis(40),
                source,
                destination,
                sourcePort,
                destinationPort,
                "TCP",
                "TCP",
                66,
                "Connection established",
                null
        );

        for (int i = 3; i < count; i++) {

            boolean outbound = i % 2 != 0;

            addPacket(
                    packets,
                    connection,
                    time.plusMillis(100L + i * 150L),
                    outbound ? source : destination,
                    outbound ? destination : source,
                    outbound ? sourcePort : destinationPort,
                    outbound ? destinationPort : sourcePort,
                    protocol,
                    "TCP",
                    180 + i * 24,
                    applicationSummary(protocol, outbound),
                    applicationData(protocol, outbound)
            );
        }
    }

    // ==================================================
    // APPLICATION PROTOCOL SUMMARY
    // ==================================================

    private static String applicationSummary(
            String protocol,
            boolean outbound
    ) {

        return switch (protocol) {

            case "HTTP" -> outbound
                    ? "Corporate web request"
                    : "HTTP 200 OK";

            case "TLS" ->
                    "Encrypted TLS record observed";

            case "SMB" -> outbound
                    ? "Corporate file service request"
                    : "File service response";

            case "SMTP" ->
                    "Corporate mail session record";

            case "IMAPS" ->
                    "Encrypted mail session record";

            case "SSH" ->
                    "Encrypted administrative session record";

            default ->
                    "Application traffic observed";
        };
    }

    // ==================================================
    // SIMULATED APPLICATION DATA
    // ==================================================

    private static String applicationData(
            String protocol,
            boolean outbound
    ) {

        return switch (protocol) {

            case "HTTP" -> outbound
                    ? "GET /dashboard HTTP/1.1\n"
                    + "Host: intranet.novatech.example"
                    : "HTTP/1.1 200 OK\n"
                    + "Content-Type: text/html";

            case "TLS", "IMAPS", "SSH" ->
                    "Encrypted content unavailable in this simulated capture.";

            default ->
                    "Simulated application record. No raw payload included.";
        };
    }

    // ==================================================
    // ICMP DIAGNOSTICS
    // ==================================================

    private static void addIcmp(
            List<NetworkPacketResponse> packets,
            int connection,
            String source,
            String destination,
            long seconds,
            long latencyMillis
    ) {

        Instant time = CAPTURE_START.plusSeconds(seconds);

        addPacket(
                packets,
                connection,
                time,
                source,
                destination,
                null,
                null,
                "ICMP",
                "ICMP",
                98,
                "Echo request",
                "Diagnostic request"
        );

        addPacket(
                packets,
                connection,
                time.plusMillis(latencyMillis),
                destination,
                source,
                null,
                null,
                "ICMP",
                "ICMP",
                98,
                "Echo reply",
                "Observed latency: " + latencyMillis + " ms"
        );
    }

    // ==================================================
    // PACKET BUILDER
    // ==================================================

    private static void addPacket(
            List<NetworkPacketResponse> packets,
            int connection,
            Instant timestamp,
            String sourceIp,
            String destinationIp,
            Integer sourcePort,
            Integer destinationPort,
            String protocol,
            String transportProtocol,
            int length,
            String info,
            String applicationData
    ) {

        int frame = packets.size() + 1;

        String packetId = String.format(
                Locale.ROOT,
                "PKT-%03d",
                frame
        );

        String connectionId = String.format(
                Locale.ROOT,
                "CON-%03d",
                connection
        );

        // Observe all packets of a connection from
        // the VLAN of its initiating endpoint.
        String observedSubnet = packets.stream()
                .filter(packet ->
                        packet.connectionId().equals(connectionId)
                )
                .findFirst()
                .map(packet ->
                        resolveSubnet(packet.sourceIp())
                )
                .orElseGet(() ->
                        resolveSubnet(sourceIp)
                );

        String sourceMac =
                resolveMac(sourceIp, observedSubnet);

        String destinationMac =
                resolveMac(destinationIp, observedSubnet);

        List<ProtocolLayer> layers = new ArrayList<>();

        // Frame layer
        layers.add(new ProtocolLayer(
                "Frame",
                List.of(
                        new ProtocolField(
                                "Frame Number",
                                String.valueOf(frame)
                        ),
                        new ProtocolField(
                                "Timestamp",
                                timestamp.toString()
                        ),
                        new ProtocolField(
                                "Observed Length",
                                length + " bytes"
                        )
                )
        ));

        // Ethernet layer
        layers.add(new ProtocolLayer(
                "Ethernet II",
                List.of(
                        new ProtocolField(
                                "Source",
                                sourceMac
                        ),
                        new ProtocolField(
                                "Destination",
                                destinationMac
                        )
                )
        ));

        // IPv4 layer
        layers.add(new ProtocolLayer(
                "Internet Protocol Version 4",
                List.of(
                        new ProtocolField(
                                "Source Address",
                                sourceIp
                        ),
                        new ProtocolField(
                                "Destination Address",
                                destinationIp
                        ),
                        new ProtocolField(
                                "Protocol",
                                transportProtocol
                        )
                )
        ));

        // Transport or ICMP layer
        if (sourcePort != null && destinationPort != null) {

            layers.add(new ProtocolLayer(
                    transportProtocol,
                    List.of(
                            new ProtocolField(
                                    "Source Port",
                                    sourcePort.toString()
                            ),
                            new ProtocolField(
                                    "Destination Port",
                                    destinationPort.toString()
                            )
                    )
            ));

        } else {

            layers.add(new ProtocolLayer(
                    "ICMP",
                    List.of(
                            new ProtocolField(
                                    "Message",
                                    info
                            )
                    )
            ));
        }

        // Application protocol layer
        if (!protocol.equals(transportProtocol)) {

            layers.add(new ProtocolLayer(
                    protocol,
                    List.of(
                            new ProtocolField(
                                    "Summary",
                                    info
                            )
                    )
            ));
        }

        packets.add(new NetworkPacketResponse(

                packetId,

                frame,

                timestamp,

                connectionId,

                sourceIp,

                destinationIp,

                sourceMac,

                destinationMac,

                sourcePort,

                destinationPort,

                protocol,

                transportProtocol,

                length,

                info,

                List.copyOf(layers),

                applicationData
        ));
    }

    // ==================================================
    // ADDRESS HELPERS
    // ==================================================

    private static String client(int host) {

        return "192.168.10." + host;
    }

    private static String server(int host) {

        return "192.168.20." + host;
    }

    // ==================================================
    // NETWORK SUBNET RESOLUTION
    // ==================================================

    private static String resolveSubnet(String ip) {

        if (ip.startsWith("192.168.10.")) {
            return "CLIENT";
        }

        if (ip.startsWith("192.168.20.")) {
            return "SERVER";
        }

        if (ip.startsWith("192.168.30.")) {
            return "MANAGEMENT";
        }

        if (ip.startsWith("203.0.113.")) {
            return "EXTERNAL";
        }

        throw new IllegalStateException(
                "Unknown simulated network: " + ip
        );
    }

    // ==================================================
    // ROUTING INTERFACE MAC RESOLUTION
    // ==================================================

    private static String resolveGatewayMac(
            String observedSubnet
    ) {

        return switch (observedSubnet) {

            case "CLIENT" ->
                    CLIENT_GATEWAY_MAC;

            case "SERVER" ->
                    SERVER_GATEWAY_MAC;

            case "MANAGEMENT" ->
                    MANAGEMENT_GATEWAY_MAC;

            default ->
                    throw new IllegalStateException(
                            "Unsupported observation subnet: "
                                    + observedSubnet
                    );
        };
    }

    // ==================================================
    // ETHERNET MAC RESOLUTION
    // ==================================================

    private static String resolveMac(
            String ip,
            String observedSubnet
    ) {

        String endpointSubnet = resolveSubnet(ip);

        // Remote endpoints are represented by the
        // routing interface at the observation VLAN.
        if (!endpointSubnet.equals(observedSubnet)) {

            return resolveGatewayMac(observedSubnet);
        }

        // Local endpoints retain their inventory MAC.
        return NetWatchAssetData.ASSETS.stream()

                .filter(asset ->
                        asset.ipAddress().equals(ip)
                )

                .map(asset ->
                        asset.macAddress()
                )

                .findFirst()

                .orElseThrow(() ->
                        new IllegalStateException(
                                "Unknown simulated asset IP: " + ip
                        )
                );
    }
}