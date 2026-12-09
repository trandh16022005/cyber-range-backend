package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class OSIVaultTransportMissionValidator
        extends OSIVaultAbstractMissionValidator {

    private static final int SEGMENT_COUNT = 5;
    private static final int CANDIDATE_COUNT = 9;

    public OSIVaultTransportMissionValidator(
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
        return OSIVaultLayer.TRANSPORT;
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

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(parent);

        validateSourceReference(content, parent);

        Map<String, Object> context =
                requireTransportContext(
                        dataset,
                        parentPayload
                );

        return switch (mission.sequence()) {

            case 1 -> validateSegments(
                    mission,
                    content,
                    parent,
                    parentPayload,
                    context,
                    answer
            );

            case 2 -> validateSequence(
                    mission,
                    content,
                    parent,
                    parentPayload,
                    context,
                    answer
            );

            case 3 -> validateStream(
                    mission,
                    content,
                    parent,
                    parentPayload,
                    context,
                    answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown transport mission."
            );
        };
    }

    // ==================================================
    // L4-M1: SEGMENT INVESTIGATION
    // ==================================================

    private OSIVaultValidationResult validateSegments(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> parentPayload,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        String recoveredText =
                artifactCodec.requireString(
                        parentPayload,
                        "recoveredText"
                );

        String expectedManifest =
                buildExpectedManifest(context);

        if (!expectedManifest.equals(recoveredText)) {

            throw new IllegalStateException(
                    "Invalid recovered network manifest."
            );
        }

        validateContentContext(content, context);

        int expectedSegmentCount =
                artifactCodec.requireInteger(
                        content.metadata(),
                        "expectedSegmentCount"
                );

        int candidateCount =
                artifactCodec.requireInteger(
                        content.metadata(),
                        "candidateSegmentCount"
                );

        int initialSequence =
                artifactCodec.requireInteger(
                        content.metadata(),
                        "initialSequence"
                );

        if (expectedSegmentCount != SEGMENT_COUNT
                || candidateCount != CANDIDATE_COUNT
                || content.records().size() != candidateCount) {

            throw new IllegalStateException(
                    "Invalid transport candidate count."
            );
        }

        validateUniqueIdentifiers(content.records());

        // Identify matching synthetic conversation records.

        List<Map<String, Object>> selected =
                matchingRecords(
                        content,
                        record -> matchesContext(
                                record,
                                context
                        )
                );

        if (selected.size() != expectedSegmentCount) {

            throw new IllegalStateException(
                    "Invalid matching segment count."
            );
        }

        List<Map<String, Object>> ordered =
                validateSegmentContinuity(
                        selected,
                        context,
                        initialSequence
                );

        String reconstructed =
                reconstructStream(ordered);

        if (!recoveredText.equals(reconstructed)) {

            throw new IllegalStateException(
                    "Selected segment manifest mismatch."
            );
        }

        // Validate the student's segment selection.

        if (!matcher.matchesMultiple(
                answer,
                recordIds(selected)
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "initialSequence",
                initialSequence
        );

        result.put(
                "segmentCount",
                ordered.size()
        );

        result.put(
                "segments",
                ordered
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L4-M2: SEQUENCE RECONSTRUCTION
    // ==================================================

    private OSIVaultValidationResult validateSequence(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> parentPayload,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        validateContentContext(content, context);

        int initialSequence =
                artifactCodec.requireInteger(
                        parentPayload,
                        "initialSequence"
                );

        int segmentCount =
                artifactCodec.requireInteger(
                        parentPayload,
                        "segmentCount"
                );

        requireIntegerField(
                content.metadata(),
                "initialSequence",
                initialSequence
        );

        requireIntegerField(
                content.metadata(),
                "segmentCount",
                segmentCount
        );

        requireField(
                content.metadata(),
                "sequenceUnit",
                "BYTE"
        );

        requireField(
                content.metadata(),
                "characterSet",
                "UTF-8"
        );

        List<Map<String, Object>> parentSegments =
                requireRecords(
                        parentPayload,
                        "segments"
                );

        if (segmentCount != SEGMENT_COUNT
                || parentSegments.size() != segmentCount
                || content.records().size() != segmentCount) {

            throw new IllegalStateException(
                    "Invalid verified segment count."
            );
        }

        // Ensure the mission contains exactly the records
        // preserved by the previous verified artifact.

        validateSameRecords(
                parentSegments,
                content.records()
        );

        List<Map<String, Object>> ordered =
                validateSegmentContinuity(
                        content.records(),
                        context,
                        initialSequence
                );

        String reconstructed =
                reconstructStream(ordered);

        if (!buildExpectedManifest(context)
                .equals(reconstructed)) {

            throw new IllegalStateException(
                    "Ordered segment manifest mismatch."
            );
        }

        // Validate the student's sequence ordering.

        if (!matcher.matchesOrder(
                answer,
                recordIds(ordered)
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "initialSequence",
                initialSequence
        );

        result.put(
                "segmentCount",
                ordered.size()
        );

        result.put(
                "orderedSegments",
                ordered
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L4-M3: STREAM RECOVERY
    // ==================================================

    private OSIVaultValidationResult validateStream(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> parentPayload,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        requireField(
                content.metadata(),
                "archiveId",
                artifactCodec.requireString(
                        context,
                        "archiveId"
                )
        );

        requireField(
                content.metadata(),
                "transmissionId",
                artifactCodec.requireString(
                        context,
                        "transmissionId"
                )
        );

        requireField(
                content.metadata(),
                "referenceConversation",
                artifactCodec.requireString(
                        context,
                        "conversationId"
                )
        );

        requireField(
                content.metadata(),
                "characterSet",
                "UTF-8"
        );

        // The separator must be empty because each
        // segment already contains its original line break.

        if (!"".equals(
                content.metadata().get("separator")
        )) {

            throw new IllegalStateException(
                    "Invalid transport stream separator."
            );
        }

        int initialSequence =
                artifactCodec.requireInteger(
                        parentPayload,
                        "initialSequence"
                );

        int segmentCount =
                artifactCodec.requireInteger(
                        parentPayload,
                        "segmentCount"
                );

        requireIntegerField(
                content.metadata(),
                "initialSequence",
                initialSequence
        );

        requireIntegerField(
                content.metadata(),
                "segmentCount",
                segmentCount
        );

        List<Map<String, Object>> storedSegments =
                requireRecords(
                        parentPayload,
                        "orderedSegments"
                );

        if (segmentCount != SEGMENT_COUNT
                || storedSegments.size() != segmentCount
                || content.records().size() != segmentCount) {

            throw new IllegalStateException(
                    "Invalid ordered segment count."
            );
        }

        validateSameRecords(
                storedSegments,
                content.records()
        );

        List<Map<String, Object>> verifiedOrder =
                validateSegmentContinuity(
                        storedSegments,
                        context,
                        initialSequence
                );

        if (!storedSegments.equals(verifiedOrder)
                || !content.records().equals(verifiedOrder)) {

            throw new IllegalStateException(
                    "Stored transport segment order mismatch."
            );
        }

        // Reconstruct the original synthetic manifest.

        String expectedText =
                reconstructStream(verifiedOrder);

        String expectedManifest =
                buildExpectedManifest(context);

        if (!expectedManifest.equals(expectedText)) {

            throw new IllegalStateException(
                    "Recovered transport stream mismatch."
            );
        }

        int expectedByteCount =
                byteLength(expectedText);

        requireIntegerField(
                content.metadata(),
                "expectedByteCount",
                expectedByteCount
        );

        int nextSequence =
                artifactCodec.requireInteger(
                        verifiedOrder.getLast(),
                        "nextSequence"
                );

        if ((long) nextSequence - initialSequence
                != expectedByteCount) {

            throw new IllegalStateException(
                    "Transport stream byte count mismatch."
            );
        }

        // Validate exact text reconstruction.
        // Normalize CRLF to LF for cross-platform input.

        String submittedText =
                answer.text().replace("\r\n", "\n");

        if (!expectedText.equals(submittedText)) {
            return incorrect();
        }

        // Create the final Transport Layer artifact.

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "initialSequence",
                initialSequence
        );

        result.put(
                "nextSequence",
                nextSequence
        );

        result.put(
                "segmentCount",
                verifiedOrder.size()
        );

        result.put(
                "reassembledStream",
                expectedText
        );

        result.put(
                "byteCount",
                expectedByteCount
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
    // SHARED TRANSPORT CONTEXT
    // ==================================================

    private Map<String, Object> requireTransportContext(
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

        String conversationId =
                "CONV-" + transmissionId;

        if (payload.containsKey("conversationId")) {

            requireField(
                    payload,
                    "conversationId",
                    conversationId
            );
        }

        return Map.of(
                "archiveId", archiveId,
                "transmissionId", transmissionId,
                "originStation", origin,
                "destinationStation", destination,
                "channelId", channelId,
                "conversationId", conversationId
        );
    }

    // ==================================================
    // CONTENT CONTEXT VALIDATION
    // ==================================================

    private void validateContentContext(
            OSIVaultMissionContent content,
            Map<String, Object> context
    ) {

        requireField(
                content.metadata(),
                "archiveId",
                artifactCodec.requireString(
                        context,
                        "archiveId"
                )
        );

        requireField(
                content.metadata(),
                "transmissionId",
                artifactCodec.requireString(
                        context,
                        "transmissionId"
                )
        );

        requireField(
                content.metadata(),
                "referenceConversation",
                artifactCodec.requireString(
                        context,
                        "conversationId"
                )
        );

        requireField(
                content.metadata(),
                "channelId",
                artifactCodec.requireString(
                        context,
                        "channelId"
                )
        );
    }

    // ==================================================
    // SEGMENT CONTEXT MATCHING
    // ==================================================

    private boolean matchesContext(
            Map<String, Object> record,
            Map<String, Object> context
    ) {

        return context.get("archiveId")
                .equals(record.get("archiveId"))

                && context.get("transmissionId")
                .equals(record.get("transmissionId"))

                && context.get("conversationId")
                .equals(record.get("conversation"))

                && context.get("channelId")
                .equals(record.get("channelId"))

                && "SIMULATED_SEGMENT"
                .equals(record.get("recordType"));
    }

    // ==================================================
    // SEGMENT CONTINUITY VALIDATION
    // ==================================================

    private List<Map<String, Object>> validateSegmentContinuity(
            List<Map<String, Object>> segments,
            Map<String, Object> context,
            int initialSequence
    ) {

        if (segments.size() != SEGMENT_COUNT
                || initialSequence < 1000
                || initialSequence > 9999) {

            throw new IllegalStateException(
                    "Invalid transport sequence context."
            );
        }

        validateUniqueIdentifiers(segments);

        List<Map<String, Object>> ordered =
                sortByNumber(
                        segments,
                        "sequence"
                );

        int expectedSequence =
                initialSequence;

        for (Map<String, Object> record : ordered) {

            if (!matchesContext(record, context)) {

                throw new IllegalStateException(
                        "Transport segment context mismatch."
                );
            }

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

            String segmentContent =
                    requireSegmentContent(record);

            int actualLength =
                    byteLength(segmentContent);

            if (sequence != expectedSequence
                    || payloadLength <= 0
                    || payloadLength != actualLength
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
    // RECORD COLLECTION CONSISTENCY
    // ==================================================

    private void validateSameRecords(
            List<Map<String, Object>> expected,
            List<Map<String, Object>> actual
    ) {

        validateUniqueIdentifiers(expected);
        validateUniqueIdentifiers(actual);

        if (expected.size() != actual.size()
                || !new HashSet<>(expected)
                .equals(new HashSet<>(actual))) {

            throw new IllegalStateException(
                    "Transport artifact record mismatch."
            );
        }
    }

    // ==================================================
    // EXPECTED ARCHIVE MANIFEST
    // ==================================================

    private String buildExpectedManifest(
            Map<String, Object> context
    ) {

        return String.join(
                "\n",

                "ARCHIVE=" + artifactCodec.requireString(
                        context,
                        "archiveId"
                ),

                "ORIGIN=" + artifactCodec.requireString(
                        context,
                        "originStation"
                ),

                "DESTINATION=" + artifactCodec.requireString(
                        context,
                        "destinationStation"
                ),

                "CHANNEL=" + artifactCodec.requireString(
                        context,
                        "channelId"
                ),

                "TRANSMISSION=" + artifactCodec.requireString(
                        context,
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
                    requireSegmentContent(segment)
            );
        }

        return stream.toString();
    }

    // ==================================================
    // EXACT SEGMENT CONTENT EXTRACTION
    // ==================================================

    private String requireSegmentContent(
            Map<String, Object> record
    ) {

        Object value =
                record.get("content");

        if (!(value instanceof String text)
                || text.isEmpty()) {

            throw new IllegalStateException(
                    "Invalid transport segment content."
            );
        }

        // Preserve all original whitespace and line breaks.

        return text;
    }

    // ==================================================
    // UTF-8 BYTE LENGTH
    // ==================================================

    private int byteLength(String value) {

        return value.getBytes(
                StandardCharsets.UTF_8
        ).length;
    }

    // ==================================================
    // SOURCE ARTIFACT VALIDATION
    // ==================================================

    private void validateSourceReference(
            OSIVaultMissionContent content,
            OSIVaultArtifact parent
    ) {

        requireField(
                content.metadata(),
                "sourceArtifactId",
                parent.id()
        );
    }

    // ==================================================
    // REQUIRED STRING FIELD VALIDATION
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
                    "Transport field mismatch: " + field
            );
        }
    }

    // ==================================================
    // REQUIRED INTEGER FIELD VALIDATION
    // ==================================================

    private void requireIntegerField(
            Map<String, Object> record,
            String field,
            int expected
    ) {

        int actual =
                artifactCodec.requireInteger(
                        record,
                        field
                );

        if (actual != expected) {

            throw new IllegalStateException(
                    "Transport integer field mismatch: "
                            + field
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
        }
    }

    // ==================================================
    // VERIFIED ARTIFACT RECORD EXTRACTION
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
                            "Invalid transport artifact field."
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
