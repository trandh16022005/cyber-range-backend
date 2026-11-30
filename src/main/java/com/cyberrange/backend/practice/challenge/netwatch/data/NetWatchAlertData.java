package com.cyberrange.backend.practice.challenge.netwatch.data;

import com.cyberrange.backend.practice.challenge.netwatch.dto.SecurityAlertResponse;

import java.time.Instant;
import java.util.List;

public final class NetWatchAlertData {

    private NetWatchAlertData() {
    }

    public static final List<SecurityAlertResponse> ALERTS =
            List.of(

                    // ==========================================
                    // ALT-001 - DNS Resolution Failure
                    // ==========================================

                    new SecurityAlertResponse(

                            "ALT-001",

                            "DNS Resolution Failure",

                            "LOW",

                            Instant.parse(
                                    "2026-11-25T09:02:35.024Z"
                            ),

                            """
                            A workstation received an NXDOMAIN response
                            while resolving an internal domain name.

                            Review the DNS query and response records
                            to determine whether the resolution failure
                            is related to the reported incident.
                            """.strip(),

                            List.of(
                                    "AST-004",
                                    "AST-005"
                            ),

                            List.of(
                                    "CON-004"
                            ),

                            List.of(
                                    "PKT-007",
                                    "PKT-008"
                            ),

                            List.of(
                                    "POL-001"
                            )
                    ),

                    // ==========================================
                    // ALT-002 - Unusual Network Latency
                    // ==========================================

                    new SecurityAlertResponse(

                            "ALT-002",

                            "Unusual Network Latency",

                            "MEDIUM",

                            Instant.parse(
                                    "2026-11-25T09:21:40.850Z"
                            ),

                            """
                            An ICMP diagnostic exchange between a
                            workstation and an internal server recorded
                            a response time of 850 milliseconds.

                            Review the associated request and reply
                            records to investigate the observed delay.
                            """.strip(),

                            List.of(
                                    "AST-004",
                                    "AST-007"
                            ),

                            List.of(
                                    "CON-021"
                            ),

                            List.of(
                                    "PKT-107",
                                    "PKT-108"
                            ),

                            List.of()
                    ),

                    // ==========================================
                    // ALT-003 - External Connection Detected
                    // ==========================================

                    new SecurityAlertResponse(

                            "ALT-003",

                            "External Connection Detected",

                            "MEDIUM",

                            Instant.parse(
                                    "2026-11-25T09:11:10.550Z"
                            ),

                            """
                            An employee workstation established an
                            encrypted connection to an external
                            network destination.

                            Compare the destination address and service
                            with the corporate external access policy
                            before determining whether the activity
                            is authorized.
                            """.strip(),

                            List.of(
                                    "AST-002"
                            ),

                            List.of(
                                    "CON-012"
                            ),

                            List.of(
                                    "PKT-068",
                                    "PKT-069"
                            ),

                            List.of(
                                    "POL-005"
                            )
                    ),

                    // ==========================================
                    // ALT-004 - Network Policy Violation
                    // ==========================================

                    new SecurityAlertResponse(

                            "ALT-004",

                            "Network Policy Violation",

                            "HIGH",

                            Instant.parse(
                                    "2026-11-25T09:18:10.850Z"
                            ),

                            """
                            Network monitoring identified an outbound
                            connection requiring investigation under
                            the corporate external access policy.

                            Correlate the originating workstation,
                            destination address, observed connection
                            state and packet records with the approved
                            external services.

                            The encrypted application content is not
                            available in the simulated capture.
                            """.strip(),

                            List.of(
                                    "AST-003"
                            ),

                            List.of(
                                    "CON-018"
                            ),

                            List.of(
                                    "PKT-099",
                                    "PKT-100",
                                    "PKT-102"
                            ),

                            List.of(
                                    "POL-005"
                            )
                    ),

                    // ==========================================
                    // ALT-005 - Internal Service Unavailable
                    // ==========================================

                    new SecurityAlertResponse(

                            "ALT-005",

                            "Internal Service Unavailable",

                            "HIGH",

                            Instant.parse(
                                    "2026-11-25T09:19:20.020Z"
                            ),

                            """
                            A connection attempt to an internal
                            corporate mail service was refused.

                            Review the connection records and related
                            packet evidence to investigate the service
                            availability issue.

                            A refused connection alone does not establish
                            that a security compromise has occurred.
                            """.strip(),

                            List.of(
                                    "AST-004",
                                    "AST-008"
                            ),

                            List.of(
                                    "CON-019"
                            ),

                            List.of(
                                    "PKT-103",
                                    "PKT-104"
                            ),

                            List.of(
                                    "POL-004"
                            )
                    )
            );
}