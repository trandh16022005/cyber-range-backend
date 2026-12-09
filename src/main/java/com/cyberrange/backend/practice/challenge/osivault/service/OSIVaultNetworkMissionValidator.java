package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class OSIVaultNetworkMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultNetworkMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.NETWORK;
    }

    // ==================================================
    // MISSION VALIDATION DISPATCHER
    // ==================================================

    @Override
    protected OSIVaultValidationResult validateMission(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        return switch (mission.sequence()) {

            case 1 -> validatePacketClassification(
                    dataset,
                    mission,
                    content,
                    parent,
                    answer
            );

            case 2 -> validateObservationOrder(
                    dataset,
                    mission,
                    content,
                    parent,
                    answer
            );

            case 3 -> validateFragmentOrder(
                    dataset,
                    mission,
                    content,
                    parent,
                    answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown network mission."
            );
        };
    }

    // ==================================================
    // L3-M1: PACKET CLASSIFICATION
    // ==================================================

    private OSIVaultValidationResult validatePacketClassification(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(parent);

        validateSourceReference(content, parent);

        String archiveId =
                artifactCodec.requireString(
                        parentPayload,
                        "archiveId"
                );

        String recoveredText =
                artifactCodec.requireString(
                        parentPayload,
                        "recoveredText"
                );

        if (!archiveId.matches("NX07-[0-9]{6}")
                || !archiveId.equals(
                dataset.requireResource("archive-id")
        )
                || !recoveredText.equals(
                "NX:" + archiveId.substring(5)
        )) {

            throw new IllegalStateException(
                    "Invalid recovered Data Link reference."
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

        int expectedPacketCount =
                artifactCodec.requireInteger(
                        content.metadata(),
                        "expectedPacketCount"
                );

        if (expectedPacketCount != 4) {

            throw new IllegalStateException(
                    "Invalid expected packet count."
            );
        }

        requireField(
                content.metadata(),
                "archiveId",
                archiveId
        );

        requireField(
                content.metadata(),
                "originStation",
                origin
        );

        requireField(
                content.metadata(),
                "destinationStation",
                destination
        );

        requireField(
                content.metadata(),
                "channelId",
                channelId
        );

        validateUniqueIdentifiers(content.records());

        // Select matching synthetic archive records.

        List<Map<String, Object>> validPackets =
                matchingRecords(
                        content,
                        record ->
                                archiveId.equals(
                                        record.get("archiveId")
                                )
                                        && origin.equals(
                                        record.get("source")
                                )
                                        && destination.equals(
                                        record.get("destination")
                                )
                                        && transmissionId.equals(
                                        record.get("transmissionId")
                                )
                                        && channelId.equals(
                                        record.get("channelId")
                                )
                                        && "SIMULATED_PACKET".equals(
                                        record.get("recordType")
                                )
                );

        if (validPackets.size() != expectedPacketCount) {

            throw new IllegalStateException(
                    "Invalid matching packet count."
            );
        }

        List<Map<String, Object>> orderedPackets =
                sortByNumber(
                        validPackets,
                        "position"
                );

        validateSequentialPositions(
                orderedPackets,
                expectedPacketCount
        );

        // Validate the student's packet selection.

        if (!matcher.matchesMultiple(
                answer,
                recordIds(validPackets)
        )) {
            return incorrect();
        }

        // Preserve verified transmission context.

        return success(
                mission,
                parent,
                Map.of(
                        "archiveId", archiveId,
                        "originStation", origin,
                        "destinationStation", destination,
                        "transmissionId", transmissionId,
                        "channelId", channelId,
                        "packets", orderedPackets,
                        "packetCount", orderedPackets.size()
                )
        );
    }

    // ==================================================
    // L3-M2: ROUTE RECONSTRUCTION
    // ==================================================

    private OSIVaultValidationResult validateObservationOrder(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(parent);

        validateSourceReference(content, parent);

        Map<String, Object> context =
                requireNetworkContext(
                        dataset,
                        parentPayload
                );

        String archiveId =
                artifactCodec.requireString(
                        context,
                        "archiveId"
                );

        String transmissionId =
                artifactCodec.requireString(
                        context,
                        "transmissionId"
                );

        String origin =
                artifactCodec.requireString(
                        context,
                        "originStation"
                );

        String destination =
                artifactCodec.requireString(
                        context,
                        "destinationStation"
                );

        String channelId =
                artifactCodec.requireString(
                        context,
                        "channelId"
                );

        int packetCount =
                artifactCodec.requireInteger(
                        parentPayload,
                        "packetCount"
                );

        int expectedObservationCount =
                artifactCodec.requireInteger(
                        content.metadata(),
                        "observationCount"
                );

        if (packetCount != 4
                || expectedObservationCount != 4
                || content.records().size()
                != expectedObservationCount) {

            throw new IllegalStateException(
                    "Invalid observation record count."
            );
        }

        validateUniqueIdentifiers(content.records());

        List<Map<String, Object>> orderedRecords =
                sortByNumber(
                        content.records(),
                        "elapsedSeconds"
                );

        Set<String> uniqueStations =
                new HashSet<>();

        int previousElapsedSeconds = -1;

        for (Map<String, Object> record : orderedRecords) {

            requireField(
                    record,
                    "archiveId",
                    archiveId
            );

            requireField(
                    record,
                    "transmissionId",
                    transmissionId
            );

            requireField(
                    record,
                    "channelId",
                    channelId
            );

            requireField(
                    record,
                    "recordType",
                    "FICTIONAL_OBSERVATION"
            );

            int elapsedSeconds =
                    artifactCodec.requireInteger(
                            record,
                            "elapsedSeconds"
                    );

            if (elapsedSeconds < 0
                    || elapsedSeconds <= previousElapsedSeconds) {

                throw new IllegalStateException(
                        "Invalid observation chronology."
                );
            }

            previousElapsedSeconds =
                    elapsedSeconds;

            String station =
                    artifactCodec.requireString(
                            record,
                            "station"
                    );

            if (!uniqueStations.add(station)) {

                throw new IllegalStateException(
                        "Duplicate observation station."
                );
            }
        }

        List<String> stations =
                orderedRecords.stream()
                        .map(record ->
                                artifactCodec.requireString(
                                        record,
                                        "station"
                                )
                        )
                        .toList();

        // Verify the fictional journey endpoints.

        if (!origin.equals(stations.getFirst())
                || !destination.equals(stations.getLast())) {

            throw new IllegalStateException(
                    "Observation route endpoint mismatch."
            );
        }

        // Validate the student's chronological ordering.

        if (!matcher.matchesOrder(
                answer,
                recordIds(orderedRecords)
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "observations",
                orderedRecords
        );

        result.put(
                "stations",
                stations
        );

        result.put(
                "observationCount",
                orderedRecords.size()
        );

        result.put(
                "routeLength",
                stations.size()
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L3-M3: PACKET REASSEMBLY
    // ==================================================

    private OSIVaultValidationResult validateFragmentOrder(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(parent);

        validateSourceReference(content, parent);

        Map<String, Object> context =
                requireNetworkContext(
                        dataset,
                        parentPayload
                );

        String archiveId =
                artifactCodec.requireString(
                        context,
                        "archiveId"
                );

        String origin =
                artifactCodec.requireString(
                        context,
                        "originStation"
                );

        String destination =
                artifactCodec.requireString(
                        context,
                        "destinationStation"
                );

        String transmissionId =
                artifactCodec.requireString(
                        context,
                        "transmissionId"
                );

        String channelId =
                artifactCodec.requireString(
                        context,
                        "channelId"
                );

        List<String> stations =
                requireStations(
                        parentPayload,
                        origin,
                        destination
                );

        int expectedFragmentCount =
                artifactCodec.requireInteger(
                        content.metadata(),
                        "fragmentCount"
                );

        if (expectedFragmentCount != 5
                || content.records().size()
                != expectedFragmentCount) {

            throw new IllegalStateException(
                    "Invalid archive fragment count."
            );
        }

        validateUniqueIdentifiers(content.records());

        List<Map<String, Object>> orderedFragments =
                sortByNumber(
                        content.records(),
                        "position"
                );

        validateSequentialPositions(
                orderedFragments,
                expectedFragmentCount
        );

        // Reconstruct the expected educational manifest
        // from the verified parent artifact context.

        List<String> expectedFragments = List.of(
                "ARCHIVE=" + archiveId,
                "ORIGIN=" + origin,
                "DESTINATION=" + destination,
                "CHANNEL=" + channelId,
                "TRANSMISSION=" + transmissionId
        );

        for (int index = 0;
             index < orderedFragments.size();
             index++) {

            Map<String, Object> fragment =
                    orderedFragments.get(index);

            requireField(
                    fragment,
                    "archiveId",
                    archiveId
            );

            requireField(
                    fragment,
                    "transmissionId",
                    transmissionId
            );

            requireField(
                    fragment,
                    "recordType",
                    "SIMULATED_FRAGMENT"
            );

            requireField(
                    fragment,
                    "text",
                    expectedFragments.get(index)
            );
        }

        String separator =
                stringValue(
                        content.metadata(),
                        "separator"
                );

        if (!"\n".equals(separator)) {

            throw new IllegalStateException(
                    "Invalid archive manifest separator."
            );
        }

        // Reassemble the verified fictional manifest.

        String recoveredText =
                orderedFragments.stream()
                        .map(record ->
                                artifactCodec.requireString(
                                        record,
                                        "text"
                                )
                        )
                        .collect(
                                Collectors.joining("\n")
                        );

        String expectedText =
                String.join(
                        "\n",
                        expectedFragments
                );

        if (!expectedText.equals(recoveredText)) {

            throw new IllegalStateException(
                    "Recovered manifest content mismatch."
            );
        }

        // Validate the student's fragment ordering.

        if (!matcher.matchesOrder(
                answer,
                recordIds(orderedFragments)
        )) {
            return incorrect();
        }

        // Create the final Network Layer artifact.

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "stations",
                stations
        );

        result.put(
                "fragments",
                orderedFragments
        );

        result.put(
                "fragmentCount",
                orderedFragments.size()
        );

        result.put(
                "recoveredText",
                recoveredText
        );

        result.put(
                "contentFormat",
                "OSIVAULT_ARCHIVE_MANIFEST"
        );

        result.put(
                "characterSet",
                "UTF-8"
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // SHARED NETWORK CONTEXT VALIDATION
    // ==================================================

    private Map<String, Object> requireNetworkContext(
            OSIVaultDataset dataset,
            Map<String, Object> payload
    ) {

        String archiveId =
                artifactCodec.requireString(
                        payload,
                        "archiveId"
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

        String transmissionId =
                artifactCodec.requireString(
                        payload,
                        "transmissionId"
                );

        String channelId =
                artifactCodec.requireString(
                        payload,
                        "channelId"
                );

        if (!archiveId.equals(
                dataset.requireResource("archive-id")
        )
                || !origin.equals(
                dataset.requireResource("origin-station")
        )
                || !destination.equals(
                dataset.requireResource("destination-station")
        )
                || !transmissionId.equals(
                dataset.requireResource("transmission-id")
        )
                || !channelId.equals(
                dataset.requireResource("channel-id")
        )) {

            throw new IllegalStateException(
                    "Network artifact dataset mismatch."
            );
        }

        return Map.of(
                "archiveId", archiveId,
                "originStation", origin,
                "destinationStation", destination,
                "transmissionId", transmissionId,
                "channelId", channelId
        );
    }

    // ==================================================
    // SOURCE ARTIFACT REFERENCE VALIDATION
    // ==================================================

    private void validateSourceReference(
            OSIVaultMissionContent content,
            OSIVaultArtifact parent
    ) {

        String sourceArtifactId =
                artifactCodec.requireString(
                        content.metadata(),
                        "sourceArtifactId"
                );

        if (!parent.id().equals(sourceArtifactId)) {

            throw new IllegalStateException(
                    "Network source artifact mismatch."
            );
        }
    }

    // ==================================================
    // REQUIRED FIELD VALIDATION
    // ==================================================

    private void requireField(
            Map<String, Object> record,
            String field,
            String expected
    ) {

        String actual =
                artifactCodec.requireString(
                        record,
                        field
                );

        if (!expected.equals(actual)) {

            throw new IllegalStateException(
                    "Network record field mismatch: " + field
            );
        }
    }

    // ==================================================
    // UNIQUE RECORD IDENTIFIER VALIDATION
    // ==================================================

    private void validateUniqueIdentifiers(
            List<Map<String, Object>> records
    ) {

        Set<String> identifiers =
                new HashSet<>();

        for (Map<String, Object> record : records) {

            String identifier =
                    artifactCodec.requireString(
                            record,
                            "id"
                    );

            if (!identifiers.add(identifier)) {

                throw new IllegalStateException(
                        "Duplicate network record identifier."
                );
            }
        }
    }

    // ==================================================
    // SEQUENTIAL POSITION VALIDATION
    // ==================================================

    private void validateSequentialPositions(
            List<Map<String, Object>> records,
            int expectedCount
    ) {

        if (records.size() != expectedCount) {

            throw new IllegalStateException(
                    "Network record count mismatch."
            );
        }

        validateUniqueIdentifiers(records);

        for (int index = 0;
             index < records.size();
             index++) {

            int position =
                    artifactCodec.requireInteger(
                            records.get(index),
                            "position"
                    );

            if (position != index + 1) {

                throw new IllegalStateException(
                        "Invalid network record position."
                );
            }
        }
    }

    // ==================================================
    // VERIFIED STATION EXTRACTION
    // ==================================================

    private List<String> requireStations(
            Map<String, Object> payload,
            String origin,
            String destination
    ) {

        Object rawStations =
                payload.get("stations");

        if (!(rawStations instanceof List<?> source)
                || source.size() != 4) {

            throw new IllegalStateException(
                    "Verified station route is unavailable."
            );
        }

        List<String> stations =
                source.stream()
                        .map(value -> {

                            if (!(value instanceof String station)
                                    || station.isBlank()) {

                                throw new IllegalStateException(
                                        "Invalid verified station."
                                );
                            }

                            return station;
                        })
                        .toList();

        if (!origin.equals(stations.getFirst())
                || !destination.equals(stations.getLast())
                || new HashSet<>(stations).size()
                != stations.size()) {

            throw new IllegalStateException(
                    "Invalid verified station route."
            );
        }

        return stations;
    }
}
