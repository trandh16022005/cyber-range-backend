package com.cyberrange.backend.practice.challenge.osivault.data;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultLayer;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMission;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionType;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class OSIVaultMissionData {

    private OSIVaultMissionData() {
    }

    private static final List<OSIVaultMission> MISSIONS =
            List.of(

                    // L1 - PHYSICAL

                    mission(OSIVaultLayer.PHYSICAL, 1,
                            "Signal Investigation",
                            "Identify the relevant region in a synthetic signal archive.",
                            "signal-analyzer",
                            "RAW_SIGNAL",
                            "SIGNAL_SELECTION"),

                    mission(OSIVaultLayer.PHYSICAL, 2,
                            "Noise Filtering",
                            "Distinguish meaningful samples from simulated noise.",
                            "signal-filter",
                            "SIGNAL_SELECTION",
                            "CLEAN_SIGNAL"),

                    mission(OSIVaultLayer.PHYSICAL, 3,
                            "Binary Reconstruction",
                            "Reconstruct the binary representation of the selected signal.",
                            "binary-workspace",
                            "CLEAN_SIGNAL",
                            "RECOVERED_BITSTREAM"),

                    // L2 - DATA LINK

                    mission(OSIVaultLayer.DATA_LINK, 1,
                            "Frame Identification",
                            "Identify boundaries in the fictional frame archive.",
                            "frame-inspector",
                            "RECOVERED_BITSTREAM",
                            "FRAME_BOUNDARIES"),

                    mission(OSIVaultLayer.DATA_LINK, 2,
                            "Frame Integrity Analysis",
                            "Compare educational frame integrity records.",
                            "integrity-checker",
                            "FRAME_BOUNDARIES",
                            "VALID_FRAMES"),

                    mission(OSIVaultLayer.DATA_LINK, 3,
                            "Payload Extraction",
                            "Recover the payloads of verified simulated frames.",
                            "payload-workspace",
                            "VALID_FRAMES",
                            "FRAME_PAYLOADS"),

                    // L3 - NETWORK

                    mission(OSIVaultLayer.NETWORK, 1,
                            "Packet Classification",
                            "Classify fictional packet records by their metadata.",
                            "packet-explorer",
                            "FRAME_PAYLOADS",
                            "PACKET_COLLECTION"),

                    mission(OSIVaultLayer.NETWORK, 2,
                            "Route Reconstruction",
                            "Interpret the supplied fictional topology and observation logs.",
                            "topology-viewer",
                            "PACKET_COLLECTION",
                            "ROUTE_MAP"),

                    mission(OSIVaultLayer.NETWORK, 3,
                            "Packet Reassembly",
                            "Reconstruct the educational packet collection.",
                            "fragment-workspace",
                            "ROUTE_MAP",
                            "IP_PAYLOADS"),

                    // L4 - TRANSPORT

                    mission(OSIVaultLayer.TRANSPORT, 1,
                            "Segment Investigation",
                            "Identify records belonging to the archived conversation.",
                            "segment-inspector",
                            "IP_PAYLOADS",
                            "SEGMENT_COLLECTION"),

                    mission(OSIVaultLayer.TRANSPORT, 2,
                            "Sequence Reconstruction",
                            "Arrange fictional segments using their sequence labels.",
                            "sequence-workspace",
                            "SEGMENT_COLLECTION",
                            "ORDERED_SEGMENTS"),

                    mission(OSIVaultLayer.TRANSPORT, 3,
                            "Stream Recovery",
                            "Recover the original educational data stream.",
                            "stream-viewer",
                            "ORDERED_SEGMENTS",
                            "REASSEMBLED_STREAM"),

                    // L5 - SESSION

                    mission(OSIVaultLayer.SESSION, 1,
                            "Session Identification",
                            "Identify the relevant fictional AETHER session.",
                            "session-analyzer",
                            "REASSEMBLED_STREAM",
                            "SESSION_RECORDS"),

                    mission(OSIVaultLayer.SESSION, 2,
                            "Session Timeline Analysis",
                            "Arrange the recorded session events chronologically.",
                            "timeline-explorer",
                            "SESSION_RECORDS",
                            "SESSION_TIMELINE"),

                    mission(OSIVaultLayer.SESSION, 3,
                            "Session Recovery",
                            "Recover the verified educational session payload.",
                            "session-state-viewer",
                            "SESSION_TIMELINE",
                            "SESSION_PAYLOAD"),

                    // L6 - PRESENTATION

                    mission(OSIVaultLayer.PRESENTATION, 1,
                            "Data Format Identification",
                            "Identify the representation of the recovered data.",
                            "format-inspector",
                            "SESSION_PAYLOAD",
                            "FORMAT_METADATA"),

                    mission(OSIVaultLayer.PRESENTATION, 2,
                            "Encoding Reconstruction",
                            "Interpret the supplied educational encoding blocks.",
                            "encoding-converter",
                            "FORMAT_METADATA",
                            "DECODED_BLOCKS"),

                    mission(OSIVaultLayer.PRESENTATION, 3,
                            "Data Integrity Recovery",
                            "Verify the reconstructed data against its integrity record.",
                            "integrity-checker",
                            "DECODED_BLOCKS",
                            "DECODED_DATA"),

                    // L7 - APPLICATION

                    mission(OSIVaultLayer.APPLICATION, 1,
                            "Protocol Investigation",
                            "Interpret the fictional AETHER application format.",
                            "protocol-inspector",
                            "DECODED_DATA",
                            "MESSAGE_STRUCTURE"),

                    mission(OSIVaultLayer.APPLICATION, 2,
                            "Message Reconstruction",
                            "Reconstruct the archived application message.",
                            "message-builder",
                            "MESSAGE_STRUCTURE",
                            "RECOVERED_MESSAGE"),

                    mission(OSIVaultLayer.APPLICATION, 3,
                            "Message Verification",
                            "Verify the recovered message using its supplied metadata.",
                            "message-verifier",
                            "RECOVERED_MESSAGE",
                            "ORIGINAL_MESSAGE")
            );

    private static final Map<String, OSIVaultMission> INDEX =
            MISSIONS.stream().collect(
                    Collectors.toUnmodifiableMap(
                            OSIVaultMission::id,
                            Function.identity()
                    )
            );

    private static OSIVaultMission mission(
            OSIVaultLayer layer,
            int sequence,
            String title,
            String description,
            String toolId,
            String inputType,
            String outputType
    ) {

        OSIVaultMissionType type = switch (sequence) {
            case 1 -> OSIVaultMissionType.INVESTIGATION;
            case 2 -> OSIVaultMissionType.ANALYSIS;
            case 3 -> OSIVaultMissionType.RECONSTRUCTION;
            default -> throw new IllegalArgumentException(
                    "Invalid mission sequence."
            );
        };

        return new OSIVaultMission(
                "L" + layer.getNumber() + "-M" + sequence,
                layer,
                sequence,
                type,
                title,
                description,
                toolId,
                inputType,
                outputType
        );
    }

    public static List<OSIVaultMission> all() {
        return MISSIONS;
    }

    public static OSIVaultMission require(String missionId) {

        OSIVaultMission mission = INDEX.get(missionId);

        if (mission == null) {
            throw new IllegalArgumentException(
                    "Unknown OSIVault mission."
            );
        }

        return mission;
    }

    public static List<OSIVaultMission> byLayer(
            OSIVaultLayer layer
    ) {

        return MISSIONS.stream()
                .filter(mission -> mission.layer() == layer)
                .toList();
    }

    public static OSIVaultMission next(String missionId) {

        int sequence = require(missionId).globalSequence();

        return sequence >= MISSIONS.size()
                ? null
                : MISSIONS.get(sequence);
    }

    public static OSIVaultMission previous(String missionId) {

        int sequence = require(missionId).globalSequence();

        return sequence <= 1
                ? null
                : MISSIONS.get(sequence - 2);
    }
}
