package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultNetworkContentProvider
        extends OSIVaultAbstractContentProvider {

    public OSIVaultNetworkContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.NETWORK;
    }

    // ==================================================
    // CHAINED CONTENT DISPATCHER
    // ==================================================

    @Override
    protected OSIVaultMissionContent buildChainedContent(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Map<String, Object> parentPayload,
            Random random
    ) {

        String archiveId =
                artifactCodec.requireString(
                        parentPayload,
                        "archiveId"
                );

        if (!archiveId.matches("NX07-[0-9]{6}")
                || !archiveId.equals(
                dataset.requireResource("archive-id")
        )) {

            throw new IllegalStateException(
                    "Network archive reference mismatch."
            );
        }

        return switch (mission.sequence()) {

            case 1 -> packetClassification(
                    dataset,
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 2 -> routeReconstruction(
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 3 -> packetReassembly(
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            default -> throw new IllegalArgumentException(
                    "Unknown network layer mission."
            );
        };
    }

    // ==================================================
    // L3-M1: PACKET CLASSIFICATION
    // ==================================================

    private OSIVaultMissionContent packetClassification(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload,
            Random random
    ) {

        String archiveId =
                artifactCodec.requireString(
                        payload,
                        "archiveId"
                );

        String recoveredText =
                artifactCodec.requireString(
                        payload,
                        "recoveredText"
                );

        if (!recoveredText.equals(
                "NX:" + archiveId.substring(5)
        )) {

            throw new IllegalStateException(
                    "Invalid Data Link recovery reference."
            );
        }

        String origin =
                dataset.requireResource("origin-station");

        String destination =
                dataset.requireResource("destination-station");

        String transmissionId =
                dataset.requireResource("transmission-id");

        String channelId =
                dataset.requireResource("channel-id");

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        // Generate matching synthetic packet records.

        for (int position = 1; position <= 4; position++) {

            candidates.add(
                    packet(
                            archiveId,
                            origin,
                            destination,
                            transmissionId,
                            channelId,
                            position
                    )
            );
        }

        // Generate unrelated educational records.

        candidates.add(
                packet(
                        archiveId + "-OTHER",
                        origin,
                        destination,
                        "TX-OTHER",
                        channelId,
                        1
                )
        );

        candidates.add(
                packet(
                        archiveId,
                        "STATION-OTHER",
                        destination,
                        transmissionId,
                        channelId,
                        2
                )
        );

        candidates.add(
                packet(
                        archiveId,
                        origin,
                        "ARCHIVE-OTHER",
                        transmissionId,
                        channelId,
                        3
                )
        );

        candidates.add(
                packet(
                        archiveId,
                        origin,
                        destination,
                        "TX-OTHER",
                        "CH-OTHER",
                        4
                )
        );

        // Assign identifiers after shuffling to avoid
        // predictable correct record identifiers.

        List<Map<String, Object>> records =
                new ArrayList<>();

        List<Map<String, Object>> shuffled =
                OSIVaultContentSupport.shuffled(
                        candidates,
                        random
                );

        for (int index = 0;
             index < shuffled.size();
             index++) {

            Map<String, Object> record =
                    new java.util.LinkedHashMap<>(
                            shuffled.get(index)
                    );

            record.put(
                    "id",
                    "PKT-" + (index + 1)
            );

            records.add(Map.copyOf(record));
        }

        return content(
                mission,
                """
                Examine the fictional packet archive.

                Use the archive reference recovered
                from the Data Link Layer.

                Select all records matching the
                recovered archive, origin station,
                destination station, and channel.

                Exclude unrelated archive records.

                Preserve the verified transmission
                for the next recovery mission.
                """,
                OSIVaultInteractionType.MULTIPLE_SELECTION,
                records,
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "archiveId", archiveId,
                        "originStation", origin,
                        "destinationStation", destination,
                        "channelId", channelId,
                        "expectedPacketCount", 4,
                        "simulation", true
                )
        );
    }

    // ==================================================
    // L3-M2: ROUTE RECONSTRUCTION
    // ==================================================

    private OSIVaultMissionContent routeReconstruction(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload,
            Random random
    ) {

        String archiveId =
                artifactCodec.requireString(
                        payload,
                        "archiveId"
                );

        String transmissionId =
                artifactCodec.requireString(
                        payload,
                        "transmissionId"
                );

        String origin =
                artifactCodec.requireString(
                        payload,
                        "originStation"
                );

        String destination =
                artifactCodec.requireString(
                        payload,
                        "destinationStation"
                );

        String channelId =
                artifactCodec.requireString(
                        payload,
                        "channelId"
                );

        String relayOne =
                "RELAY-" + (10 + random.nextInt(40));

        String relayTwo =
                "RELAY-" + (50 + random.nextInt(40));

        List<String> stations = List.of(
                origin,
                relayOne,
                relayTwo,
                destination
        );

        List<Map<String, Object>> observations =
                new ArrayList<>();

        int elapsedSeconds =
                1 + random.nextInt(5);

        for (String station : stations) {

            observations.add(
                    OSIVaultContentSupport.record(
                            "archiveId", archiveId,
                            "transmissionId", transmissionId,
                            "channelId", channelId,
                            "station", station,
                            "elapsedSeconds", elapsedSeconds,
                            "time", String.format(
                                    Locale.ROOT,
                                    "08:00:%02d",
                                    elapsedSeconds
                            ),
                            "recordType",
                            "FICTIONAL_OBSERVATION"
                    )
            );

            elapsedSeconds +=
                    2 + random.nextInt(5);
        }

        List<Map<String, Object>> records =
                assignIdentifiers(
                        observations,
                        "OBS",
                        random
                );

        return content(
                mission,
                """
                Examine the supplied fictional
                station observation logs.

                Reconstruct the recorded archive
                journey in chronological order.

                Begin at the origin station and
                finish at the destination station.

                Preserve the verified transmission
                and channel references.

                Use only the supplied observation logs.
                """,
                OSIVaultInteractionType.ORDERING,
                records,
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "archiveId", archiveId,
                        "transmissionId", transmissionId,
                        "originStation", origin,
                        "destinationStation", destination,
                        "channelId", channelId,
                        "observationCount", stations.size(),
                        "simulation", true
                )
        );
    }

    // ==================================================
    // L3-M3: PACKET REASSEMBLY
    // ==================================================

    private OSIVaultMissionContent packetReassembly(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload,
            Random random
    ) {

        String archiveId =
                artifactCodec.requireString(
                        payload,
                        "archiveId"
                );

        String transmissionId =
                artifactCodec.requireString(
                        payload,
                        "transmissionId"
                );

        String origin =
                artifactCodec.requireString(
                        payload,
                        "originStation"
                );

        String destination =
                artifactCodec.requireString(
                        payload,
                        "destinationStation"
                );

        String channelId =
                artifactCodec.requireString(
                        payload,
                        "channelId"
                );

        Object rawStations =
                payload.get("stations");

        if (!(rawStations instanceof List<?> stations)
                || stations.size() != 4
                || !origin.equals(stations.getFirst())
                || !destination.equals(stations.getLast())) {

            throw new IllegalStateException(
                    "Invalid verified observation route."
            );
        }

        List<String> fragments = List.of(
                "ARCHIVE=" + archiveId,
                "ORIGIN=" + origin,
                "DESTINATION=" + destination,
                "CHANNEL=" + channelId,
                "TRANSMISSION=" + transmissionId
        );

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        for (int index = 0;
             index < fragments.size();
             index++) {

            candidates.add(
                    OSIVaultContentSupport.record(
                            "archiveId", archiveId,
                            "transmissionId", transmissionId,
                            "position", index + 1,
                            "text", fragments.get(index),
                            "recordType",
                            "SIMULATED_FRAGMENT"
                    )
            );
        }

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "FRAGMENT",
                        random
                );

        return content(
                mission,
                """
                Examine the recovered fictional
                archive fragments.

                Arrange all fragments according
                to their recorded positions.

                Preserve each fragment exactly.

                Reconstruct the complete archive
                transmission manifest.

                The verified manifest will become
                the input for the Transport Layer.
                """,
                OSIVaultInteractionType.ORDERING,
                records,
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "archiveId", archiveId,
                        "transmissionId", transmissionId,
                        "fragmentCount", fragments.size(),
                        "separator", "\n",
                        "simulation", true
                )
        );
    }

    // ==================================================
    // SYNTHETIC PACKET RECORD
    // ==================================================

    private Map<String, Object> packet(
            String archiveId,
            String origin,
            String destination,
            String transmissionId,
            String channelId,
            int position
    ) {

        return OSIVaultContentSupport.record(
                "archiveId", archiveId,
                "source", origin,
                "destination", destination,
                "transmissionId", transmissionId,
                "channelId", channelId,
                "position", position,
                "recordType", "SIMULATED_PACKET"
        );
    }

    // ==================================================
    // DETERMINISTIC RECORD IDENTIFIERS
    // ==================================================

    private List<Map<String, Object>> assignIdentifiers(
            List<Map<String, Object>> candidates,
            String prefix,
            Random random
    ) {

        List<Map<String, Object>> shuffled =
                OSIVaultContentSupport.shuffled(
                        candidates,
                        random
                );

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (int index = 0;
             index < shuffled.size();
             index++) {

            Map<String, Object> record =
                    new java.util.LinkedHashMap<>(
                            shuffled.get(index)
                    );

            record.put(
                    "id",
                    prefix + "-" + (index + 1)
            );

            records.add(Map.copyOf(record));
        }

        return List.copyOf(records);
    }
}
