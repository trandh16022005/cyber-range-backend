package com.cyberrange.backend.practice.challenge.netwatch.data;

import com.cyberrange.backend.practice.challenge.netwatch.dto.NetWatchResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetWatchResponse.CaptureInfo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public final class NetWatchData {

    private NetWatchData() {
    }

    // ==================================================
    // CHALLENGE INFORMATION
    // ==================================================

    public static final String LAB_SLUG =
            "network-traffic-netwatch";

    public static final String CHALLENGE_NAME =
            "NetWatch - Network Traffic Analysis";

    public static final BigDecimal MAX_SCORE =
            new BigDecimal("100.00");

    public static final String CASE_REFERENCE =
            "NW-2026-001";

    public static final String ORGANIZATION =
            "NovaTech Solutions";

    public static final String PLAYER_ROLE =
            "Network Security Analyst";

    public static final String OBJECTIVE =
            "Identify and verify the suspicious network activity "
                    + "using collected evidence.";

    // ==================================================
    // MISSION BRIEFING
    // ==================================================

    public static final String MISSION_BRIEFING = """
            OPERATION NETWATCH

            Case Reference: NW-2026-001
            Organization: NovaTech Solutions
            Assigned Role: Network Security Analyst

            Unusual outbound network activity has been reported
            within the NovaTech enterprise network.

            The Security Operations team has provided a historical
            network capture, asset inventory, connection records,
            security alerts and corporate network policies.

            Your mission is to analyze the captured traffic,
            identify the affected workstation, examine the relevant
            connection and packet evidence, and determine whether
            the activity violates corporate network policy.

            Not every security alert represents the reported
            incident. Some records describe normal activity,
            service failures or network performance issues.

            Your conclusion must be supported by the available
            evidence.

            Investigation objectives:

            1. Identify the affected network asset.
            2. Identify the suspicious network connection.
            3. Select relevant packet evidence.
            4. Correlate the associated security alert.
            5. Determine the correct incident classification.

            Submit your investigation to unlock the hidden flag.

            This challenge uses a simulated historical dataset.
            No live network access or active testing is required.
            """;

    // ==================================================
    // CAPTURE INFORMATION
    // ==================================================

    private static final CaptureInfo CAPTURE =
            new CaptureInfo(
                    "CAP-001",
                    "NovaTech Enterprise Traffic",
                    NetWatchPacketData.CAPTURE_START,
                    NetWatchPacketData.CAPTURE_END,
                    "AST-010",
                    """
                    Historical simulated network traffic collected
                    by the NovaTech network monitoring system.

                    The dataset contains representative traffic
                    from the Client, Server and Management zones,
                    including connections to external services.

                    Ethernet addresses represent the observation
                    VLAN of each initiating endpoint.

                    Packet lengths and application summaries are
                    simulated records rather than raw PCAP data.

                    Encrypted application content is unavailable.
                    """,
                    true
            );

    // ==================================================
    // CHALLENGE HINTS
    // ==================================================

    private static final List<String> HINTS = List.of(

            """
            Begin by reviewing the network topology and asset
            inventory. Identify the employee workstations and
            distinguish internal network addresses from external
            destinations.
            """,

            """
            Review outbound connections and compare their
            destinations with the approved external services
            listed in the corporate network policy.

            A common protocol does not necessarily indicate
            authorized activity.
            """,

            """
            After identifying an unapproved destination,
            examine the associated packet records, source
            workstation and security alerts.

            Make sure all selected evidence refers to the
            same incident.
            """
    );

    // ==================================================
    // SERVER-SIDE ANSWER KEY
    //
    // Never include these values in NetWatchResponse.
    // ==================================================

    public static final String EXPECTED_ASSET_ID =
            "AST-003";

    public static final String EXPECTED_CONNECTION_ID =
            "CON-018";

    public static final Set<String> EXPECTED_PACKET_IDS =
            Set.of(
                    "PKT-100",
                    "PKT-102"
            );

    public static final String EXPECTED_ALERT_ID =
            "ALT-004";

    public static final String EXPECTED_CLASSIFICATION =
            "UNAUTHORIZED_OUTBOUND_CONNECTION";

    // ==================================================
    // CHALLENGE FLAG
    // ==================================================

    public static final String FLAG =
            "FLAG{netwatch_8c4e71b2}";

    // ==================================================
    // POST-COMPLETION WRITE-UP
    // ==================================================

    public static final String WRITEUP = """
            NETWATCH - NETWORK TRAFFIC ANALYSIS

            Case Reference: NW-2026-001

            1. INCIDENT OVERVIEW

            The investigation concerns an unauthorized outbound
            network connection within the NovaTech enterprise
            network.

            The available evidence includes network assets,
            simulated packet records, connection summaries,
            security alerts and corporate network policies.

            The objective is to correlate these records rather
            than classify every unusual event as a security incident.


            2. AFFECTED ASSET IDENTIFICATION

            Asset ID: AST-003
            Hostname: PC-03
            IP Address: 192.168.10.13
            Device Type: WORKSTATION
            Network Zone: Client Zone
            Department: Operations

            The asset inventory identifies PC-03 as an employee
            workstation within the Client Zone.

            Its IP address matches the initiating endpoint of
            the connection associated with the reported incident.


            3. CONNECTION ANALYSIS

            Connection ID: CON-018
            Source IP: 192.168.10.13
            Destination IP: 203.0.113.85
            Transport Protocol: TCP
            Application Protocol: TLS
            Destination Port: 443
            Observed State: ESTABLISHED

            The connection records indicate that communication
            was established between the internal workstation
            and an external destination.

            TCP port 443 and TLS are commonly associated with
            encrypted application traffic.

            However, the use of encryption or a common service
            port does not establish that a connection is authorized.

            Compare this connection with CON-012, which represents
            communication with an approved external service.


            4. PACKET EVIDENCE ANALYSIS

            Accepted packet evidence:

            - PKT-100
            - PKT-102

            Both records represent outbound TLS traffic associated
            with CON-018.

            The source and destination addresses match the
            workstation and external endpoint identified during
            connection analysis.

            The Ethernet destination represents the routing
            interface at the observation VLAN, while the IPv4
            destination identifies the remote endpoint.

            This demonstrates the distinction between local
            Ethernet delivery and end-to-end IP communication.

            The encrypted application content is unavailable.

            Therefore, these records do not establish what
            information was transmitted.


            5. SECURITY ALERT CORRELATION

            Alert ID: ALT-004
            Alert Title: Network Policy Violation
            Severity: HIGH

            The security alert references the affected workstation,
            associated connection, relevant packet records and
            external network access policy.

            The alert supports the investigation because its
            evidence refers to the same network activity.

            Alert severity alone is not sufficient to establish
            the correct incident classification.

            Other alerts describe DNS resolution failures,
            network latency, approved external activity or
            internal service availability issues.


            6. NETWORK POLICY ANALYSIS

            Policy ID: POL-005
            Policy Name: External Network Access Policy

            Approved external services include:

            - 203.0.113.20 - TCP/443 - Software Update Service
            - 203.0.113.30 - TCP/443 - Corporate Cloud Service

            The destination associated with CON-018 is not
            included in the approved external services.

            The policy requires both the destination and
            service to be authorized.

            Consequently, the observed connection violates
            the simulated corporate network policy.


            7. INCIDENT CLASSIFICATION

            UNAUTHORIZED_OUTBOUND_CONNECTION

            This classification is supported by the correlation
            of the affected asset, established connection,
            outbound packet evidence, security alert and
            corporate network policy.

            The available records establish a policy violation
            within the simulated environment.

            They do not establish malware infection, command
            and control activity, data exfiltration or endpoint
            compromise.

            Additional evidence would be required to support
            any of those conclusions.


            8. RECOMMENDED DEFENSIVE ACTIONS

            - Preserve the relevant network records and alerts.

            - Confirm the destination authorization with the
              responsible IT or Security Operations team.

            - Review available endpoint security records to
              understand the origin of the connection.

            - Review the applicable external access policy.

            - Monitor for additional related network activity.

            - Document the investigation and escalate the
              finding through the approved incident response
              process.


            LEARNING OUTCOME

            You successfully correlated network traffic,
            asset information, security alerts and corporate
            policies to identify an unauthorized outbound
            connection.

            This challenge demonstrates evidence-based network
            security analysis using simulated historical records.
            """;

    // ==================================================
    // VALIDATED CHALLENGE DATA
    // ==================================================

    private static final NetWatchResponse CHALLENGE =
            buildChallenge();

    private static NetWatchResponse buildChallenge() {

        // Validate all datasets before exposing challenge data.
        NetWatchDatasetValidator.validate();

        // Validate capture metadata and the server-side answer key.
        validateChallengeConfiguration();

        return new NetWatchResponse(

                CHALLENGE_NAME,

                OBJECTIVE,

                MISSION_BRIEFING,

                CAPTURE,

                NetWatchAssetData.NETWORK_ZONES,

                NetWatchAssetData.ASSETS,

                NetWatchPacketData.PACKETS,

                NetWatchConnectionData.CONNECTIONS,

                NetWatchAlertData.ALERTS,

                NetWatchPolicyData.POLICIES
        );
    }

    // ==================================================
    // CHALLENGE CONFIGURATION VALIDATION
    // ==================================================

    private static void validateChallengeConfiguration() {

        boolean monitoringAssetExists =
                NetWatchAssetData.ASSETS.stream()
                        .anyMatch(asset ->
                                CAPTURE.monitoringAssetId()
                                        .equals(asset.id())
                                        && "MONITORING_SERVER"
                                        .equals(asset.deviceType())
                        );

        requireConfiguration(
                monitoringAssetExists,
                "Capture monitoring asset is invalid"
        );

        requireConfiguration(
                CAPTURE.startedAt().isBefore(CAPTURE.endedAt()),
                "Capture time range is invalid"
        );

        requireConfiguration(
                CAPTURE.simulated(),
                "NetWatch V1 requires simulated capture data"
        );

        var affectedAsset =
                NetWatchAssetData.ASSETS.stream()
                        .filter(asset ->
                                EXPECTED_ASSET_ID.equals(asset.id())
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Expected asset does not exist"
                                )
                        );

        var expectedConnection =
                NetWatchConnectionData.CONNECTIONS.stream()
                        .filter(connection ->
                                EXPECTED_CONNECTION_ID.equals(
                                        connection.id()
                                )
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Expected connection does not exist"
                                )
                        );

        var expectedAlert =
                NetWatchAlertData.ALERTS.stream()
                        .filter(alert ->
                                EXPECTED_ALERT_ID.equals(alert.id())
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Expected alert does not exist"
                                )
                        );

        requireConfiguration(
                affectedAsset.ipAddress().equals(
                        expectedConnection.sourceIp()
                ),
                "Expected asset and connection do not match"
        );

        requireConfiguration(
                "WORKSTATION".equals(affectedAsset.deviceType()),
                "Expected asset must be a workstation"
        );

        requireConfiguration(
                "ESTABLISHED".equals(expectedConnection.state()),
                "Expected connection must be established"
        );

        requireConfiguration(
                expectedAlert.relatedAssetIds()
                        .contains(EXPECTED_ASSET_ID),
                "Expected alert does not reference the affected asset"
        );

        requireConfiguration(
                expectedAlert.relatedConnectionIds()
                        .contains(EXPECTED_CONNECTION_ID),
                "Expected alert does not reference the connection"
        );

        requireConfiguration(
                "Network Policy Violation".equals(
                        expectedAlert.title()
                ),
                "Expected alert classification is invalid"
        );

        requireConfiguration(
                expectedAlert.relatedPolicyIds().contains("POL-005"),
                "Expected alert does not reference external access policy"
        );

        requireConfiguration(
                !EXPECTED_PACKET_IDS.isEmpty(),
                "Expected packet evidence is missing"
        );

        for (String packetId : EXPECTED_PACKET_IDS) {

            var packet =
                    NetWatchPacketData.PACKETS.stream()
                            .filter(record ->
                                    packetId.equals(record.id())
                            )
                            .findFirst()
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Expected packet does not exist: "
                                                    + packetId
                                    )
                            );

            requireConfiguration(
                    EXPECTED_CONNECTION_ID.equals(
                            packet.connectionId()
                    ),
                    "Expected packet belongs to another connection: "
                            + packetId
            );

            requireConfiguration(
                    expectedConnection.sourceIp().equals(
                            packet.sourceIp()
                    )
                            && expectedConnection.destinationIp().equals(
                            packet.destinationIp()
                    ),
                    "Expected packet direction is invalid: "
                            + packetId
            );

            requireConfiguration(
                    "TLS".equals(packet.protocol())
                            && "TCP".equals(packet.transportProtocol()),
                    "Expected packet protocol is invalid: "
                            + packetId
            );

            requireConfiguration(
                    expectedAlert.relatedPacketIds().contains(packetId),
                    "Expected packet is not referenced by the alert: "
                            + packetId
            );
        }

        requireConfiguration(
                HINTS.size() == 3
                        && HINTS.stream().noneMatch(String::isBlank),
                "Challenge must contain three valid hints"
        );

        requireConfiguration(
                FLAG.matches("FLAG\\{netwatch_[a-z0-9]+\\}"),
                "Challenge flag format is invalid"
        );

        requireConfiguration(
                MAX_SCORE.compareTo(new BigDecimal("100.00")) == 0,
                "Challenge maximum score is invalid"
        );
    }

    private static void requireConfiguration(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new IllegalStateException(
                    "[NETWATCH-CONFIG] " + message
            );
        }
    }

    // ==================================================
    // PUBLIC CHALLENGE DATA
    // ==================================================

    public static NetWatchResponse getChallenge() {

        return CHALLENGE;
    }

    public static List<String> getHints() {

        return HINTS;
    }
}