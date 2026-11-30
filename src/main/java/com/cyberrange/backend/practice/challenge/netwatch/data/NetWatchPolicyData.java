package com.cyberrange.backend.practice.challenge.netwatch.data;

import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkPolicyResponse;

import java.util.List;

public final class NetWatchPolicyData {

    private NetWatchPolicyData() {
    }

    // ==================================================
    // CORPORATE NETWORK POLICIES
    // ==================================================

    public static final List<NetworkPolicyResponse> POLICIES = List.of(

            new NetworkPolicyResponse(
                    "POL-001",
                    "Internal DNS Policy",
                    "Corporate systems must use the designated internal DNS server for name resolution.",
                    "All internal network assets",
                    List.of(
                            "Use DNS-01 for corporate name resolution.",
                            "External DNS services require explicit authorization.",
                            "DNS resolution failures should be investigated."
                    ),
                    List.of(
                            "192.168.20.10 - UDP/53",
                            "192.168.20.10 - TCP/53"
                    ),
                    "ACTIVE"
            ),

            new NetworkPolicyResponse(
                    "POL-002",
                    "Internal Web Access Policy",
                    "Employee workstations may access authorized corporate web applications.",
                    "Client Zone and Management Zone",
                    List.of(
                            "Corporate intranet access is permitted.",
                            "HTTPS should be preferred when available.",
                            "External web access is governed by POL-005."
                    ),
                    List.of(
                            "192.168.20.20 - TCP/80",
                            "192.168.20.20 - TCP/443"
                    ),
                    "ACTIVE"
            ),

            new NetworkPolicyResponse(
                    "POL-003",
                    "Corporate File Sharing Policy",
                    "File sharing must use the designated corporate file server.",
                    "Authorized internal workstations",
                    List.of(
                            "Access corporate shared resources through FILE-01.",
                            "File access must comply with assigned permissions.",
                            "External file sharing requires explicit authorization."
                    ),
                    List.of(
                            "192.168.20.30 - TCP/445"
                    ),
                    "ACTIVE"
            ),

            new NetworkPolicyResponse(
                    "POL-004",
                    "Corporate Email Policy",
                    "Corporate email traffic must use approved internal mail services.",
                    "Client Zone and Management Zone",
                    List.of(
                            "Use MAIL-01 for corporate email services.",
                            "Use approved mail protocols.",
                            "Unexpected mail service failures should be investigated."
                    ),
                    List.of(
                            "192.168.20.40 - TCP/25",
                            "192.168.20.40 - TCP/993"
                    ),
                    "ACTIVE"
            ),

            new NetworkPolicyResponse(
                    "POL-005",
                    "External Network Access Policy",
                    "Outbound connections to external networks are restricted to explicitly approved services.",
                    "All internal network assets",
                    List.of(
                            "Only listed external destinations and services are authorized.",
                            "A standard protocol or port does not establish authorization.",
                            "Connections to unapproved external destinations must be investigated.",
                            "Authorization must be determined using both destination address and service."
                    ),
                    List.of(
                            "203.0.113.20 - TCP/443 - Software Update Service",
                            "203.0.113.30 - TCP/443 - Corporate Cloud Service"
                    ),
                    "ACTIVE"
            ),

            new NetworkPolicyResponse(
                    "POL-006",
                    "Administrative Access Policy",
                    "Administrative network access is restricted to authorized management systems.",
                    "Management Zone",
                    List.of(
                            "Administrative sessions must originate from authorized management assets.",
                            "ADMIN-01 is the designated administrative workstation.",
                            "Administrative access from employee workstations requires explicit authorization.",
                            "Administrative activity must be monitored and recorded."
                    ),
                    List.of(
                            "ADMIN-01 - Authorized SSH administration",
                            "ADMIN-01 - Authorized HTTPS administration"
                    ),
                    "ACTIVE"
            )
    );
}