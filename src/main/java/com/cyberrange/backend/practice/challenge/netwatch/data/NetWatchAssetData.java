package com.cyberrange.backend.practice.challenge.netwatch.data;

import com.cyberrange.backend.practice.challenge.netwatch.dto.NetWatchResponse.NetworkZone;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetworkAssetResponse;

import java.util.List;

public final class NetWatchAssetData {

    private NetWatchAssetData() {
    }

    // ==================================================
    // NETWORK ZONES
    // ==================================================

    public static final List<NetworkZone> NETWORK_ZONES = List.of(

            new NetworkZone(
                    "ZONE-001",
                    "Client Zone",
                    "192.168.10.0/24",
                    "Employee workstations used for daily business operations."
            ),

            new NetworkZone(
                    "ZONE-002",
                    "Server Zone",
                    "192.168.20.0/24",
                    "Internal enterprise servers providing corporate services."
            ),

            new NetworkZone(
                    "ZONE-003",
                    "Management Zone",
                    "192.168.30.0/24",
                    "Administrative systems and network monitoring infrastructure."
            ),

            new NetworkZone(
                    "ZONE-004",
                    "External Network",
                    "203.0.113.0/24",
                    "Simulated external network using documentation addresses."
            )
    );

    // ==================================================
    // NETWORK ASSETS
    // ==================================================

    public static final List<NetworkAssetResponse> ASSETS = List.of(

            // CLIENT ZONE

            new NetworkAssetResponse(
                    "AST-001",
                    "PC-01",
                    "192.168.10.11",
                    "02:00:00:10:00:11",
                    "WORKSTATION",
                    "Windows 11",
                    "ZONE-001",
                    "Finance",
                    "Employee workstation used for financial operations.",
                    "ONLINE",
                    List.of("DNS Client", "Web Client", "SMB Client", "Email Client")
            ),

            new NetworkAssetResponse(
                    "AST-002",
                    "PC-02",
                    "192.168.10.12",
                    "02:00:00:10:00:12",
                    "WORKSTATION",
                    "Windows 11",
                    "ZONE-001",
                    "Human Resources",
                    "Employee workstation used for human resources operations.",
                    "ONLINE",
                    List.of("DNS Client", "Web Client", "SMB Client", "Email Client")
            ),

            new NetworkAssetResponse(
                    "AST-003",
                    "PC-03",
                    "192.168.10.13",
                    "02:00:00:10:00:13",
                    "WORKSTATION",
                    "Windows 11",
                    "ZONE-001",
                    "Operations",
                    "Employee workstation used for daily business operations.",
                    "ONLINE",
                    List.of("DNS Client", "Web Client", "SMB Client", "Email Client")
            ),

            new NetworkAssetResponse(
                    "AST-004",
                    "PC-04",
                    "192.168.10.14",
                    "02:00:00:10:00:14",
                    "WORKSTATION",
                    "Windows 11",
                    "ZONE-001",
                    "Customer Support",
                    "Employee workstation used for customer support operations.",
                    "ONLINE",
                    List.of("DNS Client", "Web Client", "SMB Client", "Email Client")
            ),

            // SERVER ZONE

            new NetworkAssetResponse(
                    "AST-005",
                    "DNS-01",
                    "192.168.20.10",
                    "02:00:00:20:00:10",
                    "SERVER",
                    "Ubuntu Server 24.04",
                    "ZONE-002",
                    "IT Infrastructure",
                    "Internal DNS server responsible for corporate name resolution.",
                    "ONLINE",
                    List.of("DNS - UDP/53", "DNS - TCP/53")
            ),

            new NetworkAssetResponse(
                    "AST-006",
                    "WEB-01",
                    "192.168.20.20",
                    "02:00:00:20:00:20",
                    "SERVER",
                    "Ubuntu Server 24.04",
                    "ZONE-002",
                    "IT Infrastructure",
                    "Internal web server hosting the corporate intranet.",
                    "ONLINE",
                    List.of("HTTP - TCP/80", "HTTPS - TCP/443")
            ),

            new NetworkAssetResponse(
                    "AST-007",
                    "FILE-01",
                    "192.168.20.30",
                    "02:00:00:20:00:30",
                    "SERVER",
                    "Windows Server 2022",
                    "ZONE-002",
                    "IT Infrastructure",
                    "Corporate file server providing shared business resources.",
                    "ONLINE",
                    List.of("SMB - TCP/445")
            ),

            new NetworkAssetResponse(
                    "AST-008",
                    "MAIL-01",
                    "192.168.20.40",
                    "02:00:00:20:00:40",
                    "SERVER",
                    "Ubuntu Server 24.04",
                    "ZONE-002",
                    "IT Infrastructure",
                    "Internal mail server providing corporate email services.",
                    "ONLINE",
                    List.of("SMTP - TCP/25", "IMAPS - TCP/993")
            ),

            // MANAGEMENT ZONE

            new NetworkAssetResponse(
                    "AST-009",
                    "ADMIN-01",
                    "192.168.30.10",
                    "02:00:00:30:00:10",
                    "ADMIN_WORKSTATION",
                    "Ubuntu Desktop 24.04",
                    "ZONE-003",
                    "IT Administration",
                    "Authorized workstation used for network and system administration.",
                    "ONLINE",
                    List.of("SSH Client", "HTTPS Client", "Network Diagnostics")
            ),

            new NetworkAssetResponse(
                    "AST-010",
                    "NETWATCH-01",
                    "192.168.30.20",
                    "02:00:00:30:00:20",
                    "MONITORING_SERVER",
                    "Ubuntu Server 24.04",
                    "ZONE-003",
                    "Security Operations",
                    "Network monitoring system responsible for traffic observation and security alerts.",
                    "ONLINE",
                    List.of("Network Monitoring", "Traffic Analysis", "Security Alerting")
            ),

            new NetworkAssetResponse(
                    "AST-011",
                    "FW-01",
                    "192.168.30.1",
                    "02:00:00:30:00:01",
                    "FIREWALL",
                    "Network Appliance",
                    "ZONE-003",
                    "IT Infrastructure",
                    "Enterprise firewall enforcing network access policies. The listed IP is its management address.",
                    "ONLINE",
                    List.of("Network Filtering", "Access Control", "Traffic Logging", "SSH - TCP/22")
            ),

            new NetworkAssetResponse(
                    "AST-012",
                    "SW-CORE",
                    "192.168.30.2",
                    "02:00:00:30:00:02",
                    "CORE_SWITCH",
                    "Network Appliance",
                    "ZONE-003",
                    "IT Infrastructure",
                    "Layer 3 core switch providing internal network connectivity and inter-zone routing.",
                    "ONLINE",
                    List.of("VLAN Switching", "Inter-zone Routing", "Traffic Mirroring", "SSH - TCP/22")
            )
    );
}