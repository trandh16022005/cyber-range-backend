package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@Component
public class OSIVaultTransportContentProvider
        extends OSIVaultAbstractContentProvider {

    private static final int SEGMENT_COUNT = 5;

    public OSIVaultTransportContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.TRANSPORT;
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

        validateTransportContext(
                dataset,
                parentPayload
        );

        return switch (mission.sequence()) {

            case 1 -> segmentInvestigation(
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 2 -> sequenceReconstruction(
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 3 -> streamRecovery(
                    mission,
                    parentArtifact,
                    parentPayload
            );

            default -> throw new IllegalArgumentException(
                    "Unknown transport mission."
            );
        };
    }

    // ==================================================
    // L4-M1: SEGMENT INVESTIGATION
    // ==================================================

    private OSIVaultMissionContent segmentInvestigation(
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

        String channelId =
                artifactCodec.requireString(
                        payload,
                        "channelId"
                );

        String recoveredText =
                artifactCodec.requireString(
                        payload,
                        "recoveredText"
                );

        String expectedManifest =
                buildExpectedManifest(payload);

        if (!expectedManifest.equals(recoveredText)) {

            throw new IllegalStateException(
                    "Invalid recovered network manifest."
            );
        }

        String conversationId =
                "CONV-" + transmissionId;

        String[] fragments =
                recoveredText.split("\n", -1);

        if (fragments.length != SEGMENT_COUNT) {

            throw new IllegalStateException(
                    "Invalid network manifest fragment count."
            );
        }

        int initialSequence =
                1000 + random.nextInt(9000);

        int currentSequence =
                initialSequence;

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        // Generate segments from the verified manifest.

        for (int index = 0;
             index < fragments.length;
             index++) {

            String fragment =
                    fragments[index];

            // Preserve the original newline characters.

            String segmentContent =
                    index < fragments.length - 1
                            ? fragment + "\n"
                            : fragment;

            int payloadLength =
                    byteLength(segmentContent);

            candidates.add(
                    segment(
                            archiveId,
                            transmissionId,
                            conversationId,
                            channelId,
                            currentSequence,
                            segmentContent
                    )
            );

            currentSequence += payloadLength;
        }

        // Generate unrelated fictional conversation records.

        candidates.add(
                segment(
                        archiveId + "-OTHER",
                        "TX-OTHER",
                        "CONV-OTHER",
                        channelId,
                        initialSequence,
                        "ARCHIVE=UNRELATED\n"
                )
        );

        candidates.add(
                segment(
                        archiveId,
                        "TX-OTHER",
                        "CONV-TX-OTHER",
                        channelId,
                        initialSequence + 15,
                        "ORIGIN=STATION-OTHER\n"
                )
        );

        candidates.add(
                segment(
                        archiveId,
                        transmissionId,
                        conversationId + "-OTHER",
                        channelId,
                        initialSequence + 30,
                        "CHANNEL=UNRELATED\n"
                )
        );

        candidates.add(
                segment(
                        archiveId,
                        transmissionId,
                        conversationId,
                        "CH-OTHER",
                        initialSequence + 45,
                        "DESTINATION=UNRELATED\n"
                )
        );

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "SEG",
                        random
                );

        return content(
                mission,
                """
                Examine the fictional transport archive.

                Select all segments matching the recovered
                archive, transmission, conversation,
                and channel references.

                Exclude unrelated conversation records.

                Preserve the verified segments for
                sequence reconstruction.
                """,
                OSIVaultInteractionType.MULTIPLE_SELECTION,
                records,
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "archiveId", archiveId,
                        "transmissionId", transmissionId,
                        "referenceConversation", conversationId,
                        "channelId", channelId,
                        "expectedSegmentCount", SEGMENT_COUNT,
                        "candidateSegmentCount", records.size(),
                        "initialSequence", initialSequence,
                        "simulation", true
                )
        );
    }

    // ==================================================
    // L4-M2: SEQUENCE RECONSTRUCTION
    // ==================================================

    private OSIVaultMissionContent sequenceReconstruction(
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

        String conversationId =
                artifactCodec.requireString(
                        payload,
                        "conversationId"
                );

        String channelId =
                artifactCodec.requireString(
                        payload,
                        "channelId"
                );

        int initialSequence =
                artifactCodec.requireInteger(
                        payload,
                        "initialSequence"
                );

        int segmentCount =
                artifactCodec.requireInteger(
                        payload,
                        "segmentCount"
                );

        List<Map<String, Object>> segments =
                requireRecords(
                        payload,
                        "segments"
                );

        if (segmentCount != SEGMENT_COUNT
                || segments.size() != segmentCount) {

            throw new IllegalStateException(
                    "Invalid verified segment count."
            );
        }

        List<Map<String, Object>> orderedSegments =
                validateSegmentContinuity(
                        segments,
                        archiveId,
                        transmissionId,
                        conversationId,
                        channelId,
                        initialSequence
                );

        String reconstructed =
                reconstructStream(orderedSegments);

        if (!buildExpectedManifest(payload)
                .equals(reconstructed)) {

            throw new IllegalStateException(
                    "Verified segment manifest mismatch."
            );
        }

        List<Map<String, Object>> records =
                OSIVaultContentSupport.shuffled(
                        new ArrayList<>(segments),
                        random
                );

        return content(
                mission,
                """
                Examine the verified fictional segments.

                Arrange every segment in ascending
                sequence order.

                Each sequence represents the byte
                position of the segment in the
                simulated archive stream.

                The next sequence must equal the
                current sequence plus its payload length.

                Preserve every segment without
                gaps, overlap, or duplication.
                """,
                OSIVaultInteractionType.ORDERING,
                records,
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "archiveId", archiveId,
                        "transmissionId", transmissionId,
                        "referenceConversation", conversationId,
                        "channelId", channelId,
                        "initialSequence", initialSequence,
                        "segmentCount", segmentCount,
                        "sequenceUnit", "BYTE",
                        "characterSet", "UTF-8",
                        "simulation", true
                )
        );
    }

    // ==================================================
    // L4-M3: STREAM RECOVERY
    // ==================================================

    private OSIVaultMissionContent streamRecovery(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload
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

        String conversationId =
                artifactCodec.requireString(
                        payload,
                        "conversationId"
                );

        String channelId =
                artifactCodec.requireString(
                        payload,
                        "channelId"
                );

        int initialSequence =
                artifactCodec.requireInteger(
                        payload,
                        "initialSequence"
                );

        int segmentCount =
                artifactCodec.requireInteger(
                        payload,
                        "segmentCount"
                );

        List<Map<String, Object>> orderedSegments =
                requireRecords(
                        payload,
                        "orderedSegments"
                );

        if (segmentCount != SEGMENT_COUNT
                || orderedSegments.size() != segmentCount) {

            throw new IllegalStateException(
                    "Invalid ordered segment count."
            );
        }

        List<Map<String, Object>> verifiedOrder =
                validateSegmentContinuity(
                        orderedSegments,
                        archiveId,
                        transmissionId,
                        conversationId,
                        channelId,
                        initialSequence
                );

        if (!orderedSegments.equals(verifiedOrder)) {

            throw new IllegalStateException(
                    "Stored segment order is invalid."
            );
        }

        String reconstructed =
                reconstructStream(verifiedOrder);

        if (!buildExpectedManifest(payload)
                .equals(reconstructed)) {

            throw new IllegalStateException(
                    "Transport stream consistency mismatch."
            );
        }

        int expectedByteCount =
                byteLength(reconstructed);

        return content(
                mission,
                """
                Examine the verified ordered segments.

                Extract the content of each segment
                in its verified sequence order.

                Concatenate all segment contents
                without adding extra separators.

                Preserve the original line breaks,
                capitalization, and field values.

                Submit the complete recovered
                archive manifest as text.

                Do not include segment identifiers,
                sequence numbers, or metadata.
                """,
                OSIVaultInteractionType.TEXT_RECONSTRUCTION,
                verifiedOrder,
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "archiveId", archiveId,
                        "transmissionId", transmissionId,
                        "referenceConversation", conversationId,
                        "segmentCount", segmentCount,
                        "initialSequence", initialSequence,
                        "expectedByteCount", expectedByteCount,
                        "separator", "",
                        "characterSet", "UTF-8",
                        "simulation", true
                )
        );
    }

    // ==================================================
    // SYNTHETIC SEGMENT RECORD
    // ==================================================

    private Map<String, Object> segment(
            String archiveId,
            String transmissionId,
            String conversationId,
            String channelId,
            int sequence,
            String content
    ) {

        int payloadLength =
                byteLength(content);

        return OSIVaultContentSupport.record(
                "archiveId", archiveId,
                "transmissionId", transmissionId,
                "conversation", conversationId,
                "channelId", channelId,
                "sequence", sequence,
                "payloadLength", payloadLength,
                "nextSequence", sequence + payloadLength,
                "content", content,
                "recordType", "SIMULATED_SEGMENT"
        );
    }

    // ==================================================
    // SHARED TRANSPORT CONTEXT VALIDATION
    // ==================================================

    private void validateTransportContext(
            OSIVaultDataset dataset,
            Map<String, Object> payload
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

        if (!archiveId.equals(
                dataset.requireResource("archive-id")
        )
                || !transmissionId.equals(
                dataset.requireResource("transmission-id")
        )
                || !origin.equals(
                dataset.requireResource("origin-station")
        )
                || !destination.equals(
                dataset.requireResource("destination-station")
        )
                || !channelId.equals(
                dataset.requireResource("channel-id")
        )) {

            throw new IllegalStateException(
                    "Transport artifact dataset mismatch."
            );
        }

        if (payload.containsKey("conversationId")) {

            String conversationId =
                    artifactCodec.requireString(
                            payload,
                            "conversationId"
                    );

            if (!conversationId.equals(
                    "CONV-" + transmissionId
            )) {

                throw new IllegalStateException(
                        "Transport conversation mismatch."
                );
            }
        }
    }

    // ==================================================
    // SEGMENT CONTINUITY VALIDATION
    // ==================================================

    private List<Map<String, Object>> validateSegmentContinuity(
            List<Map<String, Object>> segments,
            String archiveId,
            String transmissionId,
            String conversationId,
            String channelId,
            int initialSequence
    ) {

        if (segments.isEmpty()
                || initialSequence < 0) {

            throw new IllegalStateException(
                    "Invalid transport sequence context."
            );
        }

        List<Map<String, Object>> ordered =
                segments.stream()
                        .sorted(
                                Comparator.comparingInt(
                                        record ->
                                                artifactCodec.requireInteger(
                                                        record,
                                                        "sequence"
                                                )
                                )
                        )
                        .toList();

        Set<String> identifiers =
                new HashSet<>();

        int expectedSequence =
                initialSequence;

        for (Map<String, Object> record : ordered) {

            String id =
                    artifactCodec.requireString(
                            record,
                            "id"
                    );

            if (!identifiers.add(id)) {

                throw new IllegalStateException(
                        "Duplicate transport segment identifier."
                );
            }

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
                    "conversation",
                    conversationId
            );

            requireField(
                    record,
                    "channelId",
                    channelId
            );

            requireField(
                    record,
                    "recordType",
                    "SIMULATED_SEGMENT"
            );

            int sequence =
                    artifactCodec.requireInteger(
                            record,
                            "sequence"
                    );

            int payloadLength =
                    artifactCodec.requireInteger(
                            record,
                            "payloadLength"
                    );

            int nextSequence =
                    artifactCodec.requireInteger(
                            record,
                            "nextSequence"
                    );

            String content =
                    artifactCodec.requireString(
                            record,
                            "content"
                    );

            if (sequence != expectedSequence
                    || payloadLength <= 0
                    || payloadLength != byteLength(content)
                    || (long) sequence + payloadLength
                    != nextSequence) {

                throw new IllegalStateException(
                        "Invalid transport segment continuity."
                );
            }

            expectedSequence =
                    nextSequence;
        }

        return ordered;
    }

    // ==================================================
    // EXPECTED ARCHIVE MANIFEST
    // ==================================================

    private String buildExpectedManifest(
            Map<String, Object> payload
    ) {

        return String.join(
                "\n",
                "ARCHIVE=" + artifactCodec.requireString(
                        payload,
                        "archiveId"
                ),
                "ORIGIN=" + artifactCodec.requireString(
                        payload,
                        "originStation"
                ),
                "DESTINATION=" + artifactCodec.requireString(
                        payload,
                        "destinationStation"
                ),
                "CHANNEL=" + artifactCodec.requireString(
                        payload,
                        "channelId"
                ),
                "TRANSMISSION=" + artifactCodec.requireString(
                        payload,
                        "transmissionId"
                )
        );
    }

    // ==================================================
    // STREAM RECONSTRUCTION
    // ==================================================

    private String reconstructStream(
            List<Map<String, Object>> segments
    ) {

        StringBuilder stream =
                new StringBuilder();

        for (Map<String, Object> segment : segments) {

            stream.append(
                    artifactCodec.requireString(
                            segment,
                            "content"
                    )
            );
        }

        return stream.toString();
    }

    // ==================================================
    // UTF-8 PAYLOAD LENGTH
    // ==================================================

    private int byteLength(String value) {

        return value.getBytes(
                StandardCharsets.UTF_8
        ).length;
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
                    "Transport record field mismatch: " + field
            );
        }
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
                    new LinkedHashMap<>(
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

    // ==================================================
    // ARTIFACT RECORD EXTRACTION
    // ==================================================

    private List<Map<String, Object>> requireRecords(
            Map<String, Object> payload,
            String field
    ) {

        Object value =
                payload.get(field);

        if (!(value instanceof List<?> source)
                || source.isEmpty()) {

            throw new IllegalStateException(
                    "Missing transport artifact records: "
                            + field
            );
        }

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (Object item : source) {

            if (!(item instanceof Map<?, ?> rawRecord)) {

                throw new IllegalStateException(
                        "Invalid transport artifact record."
                );
            }

            Map<String, Object> record =
                    new LinkedHashMap<>();

            for (var entry : rawRecord.entrySet()) {

                if (!(entry.getKey() instanceof String key)
                        || key.isBlank()
                        || entry.getValue() == null) {

                    throw new IllegalStateException(
                            "Invalid transport record field."
                    );
                }

                record.put(
                        key,
                        entry.getValue()
                );
            }

            records.add(Map.copyOf(record));
        }

        return List.copyOf(records);
    }
}
