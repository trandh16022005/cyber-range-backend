package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class OSIVaultSessionMissionValidator
        extends OSIVaultAbstractMissionValidator {

    private static final int SESSION_CANDIDATE_COUNT = 6;
    private static final int TIMELINE_EVENT_COUNT = 6;
    private static final int RECOVERY_CANDIDATE_COUNT = 4;

    private static final List<String> SESSION_EVENTS = List.of(
            "SESSION_OPEN",
            "SESSION_ACTIVE",
            "CHECKPOINT_CREATED",
            "SESSION_INTERRUPTED",
            "SESSION_RESTORE",
            "SESSION_CLOSE"
    );

    private static final List<String> SESSION_STATES = List.of(
            "OPEN",
            "ACTIVE",
            "CHECKPOINTED",
            "INTERRUPTED",
            "RESTORED",
            "CLOSED"
    );

    public OSIVaultSessionMissionValidator(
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
        return OSIVaultLayer.SESSION;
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

        requireField(
                content.metadata(),
                "sourceArtifactId",
                parent.id()
        );

        Map<String, Object> context =
                requireSessionContext(
                        dataset,
                        parentPayload,
                        mission.sequence()
                );

        validateContentContext(content, context);

        return switch (mission.sequence()) {

            case 1 -> validateSession(
                    mission,
                    content,
                    parent,
                    context,
                    answer
            );

            case 2 -> validateTimeline(
                    dataset,
                    mission,
                    content,
                    parent,
                    parentPayload,
                    context,
                    answer
            );

            case 3 -> validateRecovery(
                    dataset,
                    mission,
                    content,
                    parent,
                    parentPayload,
                    context,
                    answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown session mission."
            );
        };
    }

    // ==================================================
    // L5-M1: SESSION IDENTIFICATION
    // ==================================================

    private OSIVaultValidationResult validateSession(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        requireIntegerField(
                content.metadata(),
                "candidateCount",
                SESSION_CANDIDATE_COUNT
        );

        if (content.records().size()
                != SESSION_CANDIDATE_COUNT) {

            throw new IllegalStateException(
                    "Invalid session candidate count."
            );
        }

        requireField(
                content.metadata(),
                "referenceStation",
                stringValue(context, "originStation")
        );

        requireField(
                content.metadata(),
                "channelId",
                stringValue(context, "channelId")
        );

        requireField(
                content.metadata(),
                "requiredState",
                "RECOVERABLE"
        );

        requireField(
                content.metadata(),
                "streamChecksum",
                stringValue(context, "streamChecksum")
        );

        requireField(
                content.metadata(),
                "checksumAlgorithm",
                "SHA-256"
        );

        // Identify the matching fictional session record.

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record ->
                                        matchesSessionRecord(
                                                record,
                                                context
                                        )
                        )
                );

        // Validate the student's selection.

        if (!matcher.matchesSingle(
                answer,
                stringValue(selected, "id")
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "station",
                context.get("originStation")
        );

        result.put(
                "sessionRecord",
                selected
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L5-M2: SESSION TIMELINE ANALYSIS
    // ==================================================

    private OSIVaultValidationResult validateTimeline(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> parentPayload,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> sessionRecord =
                artifactCodec.requireObject(
                        parentPayload,
                        "sessionRecord"
                );

        if (!matchesSessionRecord(
                sessionRecord,
                context
        )) {

            throw new IllegalStateException(
                    "Verified session record mismatch."
            );
        }

        String checkpointReference =
                expectedCheckpointReference(dataset);

        requireField(
                content.metadata(),
                "checkpointReference",
                checkpointReference
        );

        requireField(
                content.metadata(),
                "streamChecksum",
                stringValue(context, "streamChecksum")
        );

        requireField(
                content.metadata(),
                "timeUnit",
                "SECOND"
        );

        requireIntegerField(
                content.metadata(),
                "eventCount",
                TIMELINE_EVENT_COUNT
        );

        if (content.records().size()
                != TIMELINE_EVENT_COUNT) {

            throw new IllegalStateException(
                    "Invalid session timeline event count."
            );
        }

        List<Map<String, Object>> ordered =
                sortByNumber(
                        content.records(),
                        "elapsedSeconds"
                );

        validateTimelineRecords(
                ordered,
                context,
                checkpointReference
        );

        // Validate the student's chronological ordering.

        if (!matcher.matchesOrder(
                answer,
                recordIds(ordered)
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "checkpointReference",
                checkpointReference
        );

        result.put(
                "timeline",
                ordered
        );

        result.put(
                "eventCount",
                ordered.size()
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L5-M3: SESSION RECOVERY
    // ==================================================

    private OSIVaultValidationResult validateRecovery(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> parentPayload,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        String checkpointReference =
                expectedCheckpointReference(dataset);

        requireField(
                parentPayload,
                "checkpointReference",
                checkpointReference
        );

        requireIntegerField(
                parentPayload,
                "eventCount",
                TIMELINE_EVENT_COUNT
        );

        List<Map<String, Object>> timeline =
                requireRecords(
                        parentPayload,
                        "timeline"
                );

        validateTimelineRecords(
                timeline,
                context,
                checkpointReference
        );

        String sessionReference =
                stringValue(
                        context,
                        "sessionReference"
                );

        String streamChecksum =
                stringValue(
                        context,
                        "streamChecksum"
                );

        // Recalculate the expected checkpoint checksum.

        String checkpointChecksum =
                checksum(
                        sessionReference
                                + "\n"
                                + checkpointReference
                                + "\n"
                                + streamChecksum
                );

        requireField(
                content.metadata(),
                "checkpointReference",
                checkpointReference
        );

        requireField(
                content.metadata(),
                "expectedStreamChecksum",
                streamChecksum
        );

        requireField(
                content.metadata(),
                "expectedCheckpointChecksum",
                checkpointChecksum
        );

        requireField(
                content.metadata(),
                "checksumAlgorithm",
                "SHA-256"
        );

        requireField(
                content.metadata(),
                "requiredCheckpoint",
                "COMPLETE"
        );

        requireField(
                content.metadata(),
                "requiredRecoveryState",
                "READY"
        );

        requireIntegerField(
                content.metadata(),
                "candidateCount",
                RECOVERY_CANDIDATE_COUNT
        );

        if (content.records().size()
                != RECOVERY_CANDIDATE_COUNT) {

            throw new IllegalStateException(
                    "Invalid session recovery candidate count."
            );
        }

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record ->
                                        matchesRecoveryRecord(
                                                record,
                                                context,
                                                checkpointReference,
                                                checkpointChecksum
                                        )
                        )
                );

        // Validate the student's recovery state selection.

        if (!matcher.matchesSingle(
                answer,
                stringValue(selected, "id")
        )) {
            return incorrect();
        }

        // Preserve the verified synthetic stream.
        // Presentation Layer will consume this payload.

        String sessionPayload =
                stringValue(
                        context,
                        "reassembledStream"
                );

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "checkpointReference",
                checkpointReference
        );

        result.put(
                "checkpointChecksum",
                checkpointChecksum
        );

        result.put(
                "eventCount",
                timeline.size()
        );

        result.put(
                "recoveryState",
                "READY"
        );

        result.put(
                "verifiedState",
                selected
        );

        result.put(
                "sessionPayload",
                sessionPayload
        );

        result.put(
                "sessionPayloadChecksum",
                checksum(sessionPayload)
        );

        result.put(
                "sessionPayloadByteCount",
                byteLength(sessionPayload)
        );

        result.put(
                "checksumAlgorithm",
                "SHA-256"
        );

        result.put(
                "characterSet",
                "UTF-8"
        );

        result.put(
                "contentFormat",
                "OSIVAULT_ARCHIVE_MANIFEST"
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // SHARED SESSION CONTEXT
    // ==================================================

    private Map<String, Object> requireSessionContext(
            OSIVaultDataset dataset,
            Map<String, Object> payload,
            int missionSequence
    ) {

        String archiveId =
                dataset.requireResource("archive-id");

        String transmissionId =
                dataset.requireResource("transmission-id");

        String origin =
                dataset.requireResource("origin-station");

        String destination =
                dataset.requireResource("destination-station");

        String channelId =
                dataset.requireResource("channel-id");

        String conversationId =
                "CONV-" + transmissionId;

        String sessionReference =
                dataset.requireResource("session-reference");

        String protocol =
                dataset.requireResource("session-protocol");

        requireField(payload, "archiveId", archiveId);
        requireField(payload, "transmissionId", transmissionId);
        requireField(payload, "originStation", origin);
        requireField(payload, "destinationStation", destination);
        requireField(payload, "channelId", channelId);
        requireField(payload, "conversationId", conversationId);

        String stream =
                artifactCodec.requireString(
                        payload,
                        "reassembledStream"
                );

        int byteCount =
                artifactCodec.requireInteger(
                        payload,
                        "byteCount"
                );

        String expectedManifest =
                String.join(
                        "\n",
                        "ARCHIVE=" + archiveId,
                        "ORIGIN=" + origin,
                        "DESTINATION=" + destination,
                        "CHANNEL=" + channelId,
                        "TRANSMISSION=" + transmissionId
                );

        if (!expectedManifest.equals(stream)) {

            throw new IllegalStateException(
                    "Session archive manifest mismatch."
            );
        }

        if (byteCount != byteLength(stream)) {

            throw new IllegalStateException(
                    "Session stream byte count mismatch."
            );
        }

        String streamChecksum =
                checksum(stream);

        // Session-specific fields must already exist
        // after successful completion of L5-M1.

        if (missionSequence > 1) {

            requireField(
                    payload,
                    "sessionReference",
                    sessionReference
            );

            requireField(
                    payload,
                    "protocol",
                    protocol
            );

            requireField(
                    payload,
                    "streamChecksum",
                    streamChecksum
            );
        }

        Map<String, Object> context =
                new LinkedHashMap<>();

        context.put("archiveId", archiveId);
        context.put("transmissionId", transmissionId);
        context.put("originStation", origin);
        context.put("destinationStation", destination);
        context.put("channelId", channelId);
        context.put("conversationId", conversationId);
        context.put("sessionReference", sessionReference);
        context.put("protocol", protocol);
        context.put("reassembledStream", stream);
        context.put("byteCount", byteCount);
        context.put("streamChecksum", streamChecksum);

        return Map.copyOf(context);
    }

    // ==================================================
    // CONTENT CONTEXT VALIDATION
    // ==================================================

    private void validateContentContext(
            OSIVaultMissionContent content,
            Map<String, Object> context
    ) {

        Map<String, Object> metadata =
                content.metadata();

        requireField(
                metadata,
                "archiveId",
                stringValue(context, "archiveId")
        );

        requireField(
                metadata,
                "transmissionId",
                stringValue(context, "transmissionId")
        );

        requireField(
                metadata,
                "referenceConversation",
                stringValue(context, "conversationId")
        );

        requireField(
                metadata,
                "referenceSession",
                stringValue(context, "sessionReference")
        );

        requireField(
                metadata,
                "protocol",
                stringValue(context, "protocol")
        );
    }

    // ==================================================
    // SESSION RECORD MATCHING
    // ==================================================

    private boolean matchesSessionRecord(
            Map<String, Object> record,
            Map<String, Object> context
    ) {

        return matchesRecordContext(record, context)

                && context.get("originStation")
                .equals(record.get("station"))

                && context.get("channelId")
                .equals(record.get("channelId"))

                && context.get("streamChecksum")
                .equals(record.get("streamChecksum"))

                && "RECOVERABLE"
                .equals(record.get("state"))

                && "FICTIONAL_SESSION_RECORD"
                .equals(record.get("recordType"));
    }

    // ==================================================
    // SHARED RECORD CONTEXT MATCHING
    // ==================================================

    private boolean matchesRecordContext(
            Map<String, Object> record,
            Map<String, Object> context
    ) {

        return context.get("archiveId")
                .equals(record.get("archiveId"))

                && context.get("transmissionId")
                .equals(record.get("transmissionId"))

                && context.get("conversationId")
                .equals(record.get("conversation"))

                && context.get("sessionReference")
                .equals(record.get("sessionReference"))

                && context.get("protocol")
                .equals(record.get("protocol"));
    }

    // ==================================================
    // RECOVERY RECORD MATCHING
    // ==================================================

    private boolean matchesRecoveryRecord(
            Map<String, Object> record,
            Map<String, Object> context,
            String checkpointReference,
            String checkpointChecksum
    ) {

        return matchesRecordContext(record, context)

                && checkpointReference
                .equals(record.get("checkpointReference"))

                && context.get("streamChecksum")
                .equals(record.get("streamChecksum"))

                && checkpointChecksum
                .equals(record.get("checkpointChecksum"))

                && "COMPLETE"
                .equals(record.get("checkpoint"))

                && "MATCH"
                .equals(record.get("integrity"))

                && "READY"
                .equals(record.get("recoveryState"))

                && "FICTIONAL_RECOVERY_STATE"
                .equals(record.get("recordType"));
    }

    // ==================================================
    // VERIFIED TIMELINE VALIDATION
    // ==================================================

    private void validateTimelineRecords(
            List<Map<String, Object>> timeline,
            Map<String, Object> context,
            String checkpointReference
    ) {

        if (timeline.size() != TIMELINE_EVENT_COUNT) {

            throw new IllegalStateException(
                    "Invalid verified timeline size."
            );
        }

        // Shared validator rejects duplicate or blank IDs.

        recordIds(timeline);

        int previousElapsed = -1;

        for (int index = 0;
             index < timeline.size();
             index++) {

            Map<String, Object> record =
                    timeline.get(index);

            if (!matchesRecordContext(
                    record,
                    context
            )) {

                throw new IllegalStateException(
                        "Session timeline context mismatch."
                );
            }

            requireField(
                    record,
                    "recordType",
                    "FICTIONAL_SESSION_EVENT"
            );

            requireField(
                    record,
                    "event",
                    SESSION_EVENTS.get(index)
            );

            requireField(
                    record,
                    "state",
                    SESSION_STATES.get(index)
            );

            int elapsed =
                    artifactCodec.requireInteger(
                            record,
                            "elapsedSeconds"
                    );

            if (elapsed < 0
                    || elapsed <= previousElapsed) {

                throw new IllegalStateException(
                        "Invalid session event chronology."
                );
            }

            previousElapsed = elapsed;

            // Checkpoint data begins at CHECKPOINT_CREATED.

            if (index >= 2) {

                requireField(
                        record,
                        "checkpointReference",
                        checkpointReference
                );

                requireField(
                        record,
                        "streamChecksum",
                        stringValue(
                                context,
                                "streamChecksum"
                        )
                );

            } else {

                if (record.containsKey("checkpointReference")
                        || record.containsKey("streamChecksum")) {

                    throw new IllegalStateException(
                            "Unexpected checkpoint data "
                                    + "before checkpoint creation."
                    );
                }
            }
        }
    }

    // ==================================================
    // EXPECTED CHECKPOINT REFERENCE
    // ==================================================

    private String expectedCheckpointReference(
            OSIVaultDataset dataset
    ) {

        return "CP-" + dataset.requireResource(
                "recovery-reference"
        );
    }

    // ==================================================
    // SHA-256 CHECKSUM
    // ==================================================

    private String checksum(String value) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash =
                    digest.digest(
                            value.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 is unavailable.",
                    exception
            );
        }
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
                    "Session field mismatch: " + field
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
                    "Session integer field mismatch: "
                            + field
            );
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
                    "Missing session artifact records: "
                            + field
            );
        }

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (Object item : source) {

            if (!(item instanceof Map<?, ?> rawRecord)) {

                throw new IllegalStateException(
                        "Invalid session artifact record."
                );
            }

            Map<String, Object> record =
                    new LinkedHashMap<>();

            for (var entry : rawRecord.entrySet()) {

                if (!(entry.getKey() instanceof String key)
                        || key.isBlank()
                        || entry.getValue() == null) {

                    throw new IllegalStateException(
                            "Invalid session artifact field."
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
