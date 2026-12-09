package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@Component
public class OSIVaultSessionContentProvider
        extends OSIVaultAbstractContentProvider {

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

    public OSIVaultSessionContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.SESSION;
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

        validateSessionContext(
                dataset,
                parentPayload
        );

        return switch (mission.sequence()) {

            case 1 -> sessionIdentification(
                    dataset,
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 2 -> timelineAnalysis(
                    dataset,
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 3 -> sessionRecovery(
                    dataset,
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            default -> throw new IllegalArgumentException(
                    "Unknown session mission."
            );
        };
    }

    // ==================================================
    // L5-M1: SESSION IDENTIFICATION
    // ==================================================

    private OSIVaultMissionContent sessionIdentification(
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

        String origin =
                artifactCodec.requireString(
                        payload,
                        "originStation"
                );

        String channelId =
                artifactCodec.requireString(
                        payload,
                        "channelId"
                );

        String stream =
                artifactCodec.requireString(
                        payload,
                        "reassembledStream"
                );

        int streamByteCount =
                artifactCodec.requireInteger(
                        payload,
                        "byteCount"
                );

        if (streamByteCount != byteLength(stream)
                || !buildExpectedManifest(payload)
                .equals(stream)) {

            throw new IllegalStateException(
                    "Invalid recovered transport stream."
            );
        }

        String sessionReference =
                dataset.requireResource(
                        "session-reference"
                );

        String protocol =
                dataset.requireResource(
                        "session-protocol"
                );

        String streamChecksum =
                checksum(stream);

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        // Matching fictional session record.

        candidates.add(
                sessionRecord(
                        archiveId,
                        transmissionId,
                        conversationId,
                        sessionReference,
                        origin,
                        channelId,
                        protocol,
                        "RECOVERABLE",
                        streamChecksum
                )
        );

        // Unrelated archive.

        candidates.add(
                sessionRecord(
                        archiveId + "-OTHER",
                        transmissionId,
                        conversationId,
                        sessionReference,
                        origin,
                        channelId,
                        protocol,
                        "RECOVERABLE",
                        streamChecksum
                )
        );

        // Unrelated transmission.

        candidates.add(
                sessionRecord(
                        archiveId,
                        "TX-OTHER",
                        "CONV-TX-OTHER",
                        sessionReference,
                        origin,
                        channelId,
                        protocol,
                        "RECOVERABLE",
                        streamChecksum
                )
        );

        // Unrelated session reference.

        candidates.add(
                sessionRecord(
                        archiveId,
                        transmissionId,
                        conversationId,
                        sessionReference + "-OTHER",
                        origin,
                        channelId,
                        protocol,
                        "RECOVERABLE",
                        streamChecksum
                )
        );

        // Incomplete session.

        candidates.add(
                sessionRecord(
                        archiveId,
                        transmissionId,
                        conversationId,
                        sessionReference,
                        origin,
                        channelId,
                        protocol,
                        "INCOMPLETE",
                        streamChecksum
                )
        );

        // Incorrect stream checksum.

        candidates.add(
                sessionRecord(
                        archiveId,
                        transmissionId,
                        conversationId,
                        sessionReference,
                        origin,
                        channelId,
                        protocol,
                        "RECOVERABLE",
                        checksum(stream + "-OTHER")
                )
        );

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "SESSION-RECORD",
                        random
                );

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put("sourceArtifactId", parent.id());
        metadata.put("archiveId", archiveId);
        metadata.put("transmissionId", transmissionId);
        metadata.put("referenceConversation", conversationId);
        metadata.put("referenceSession", sessionReference);
        metadata.put("referenceStation", origin);
        metadata.put("channelId", channelId);
        metadata.put("protocol", protocol);
        metadata.put("requiredState", "RECOVERABLE");
        metadata.put("streamChecksum", streamChecksum);
        metadata.put("checksumAlgorithm", "SHA-256");
        metadata.put("candidateCount", SESSION_CANDIDATE_COUNT);
        metadata.put("simulation", true);

        return content(
                mission,
                """
                Examine the fictional session archive.

                Identify the recoverable session matching
                the verified archive, transmission,
                conversation, station, and channel.

                Compare the session reference and
                stream checksum with the supplied
                recovery metadata.

                Select exactly one matching record.

                Exclude unrelated, incomplete, or
                inconsistent session records.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                records,
                metadata
        );
    }

    // ==================================================
    // L5-M2: SESSION TIMELINE ANALYSIS
    // ==================================================

    private OSIVaultMissionContent timelineAnalysis(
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

        String sessionReference =
                artifactCodec.requireString(
                        payload,
                        "sessionReference"
                );

        String protocol =
                artifactCodec.requireString(
                        payload,
                        "protocol"
                );

        String stream =
                artifactCodec.requireString(
                        payload,
                        "reassembledStream"
                );

        String streamChecksum =
                artifactCodec.requireString(
                        payload,
                        "streamChecksum"
                );

        Map<String, Object> sessionRecord =
                artifactCodec.requireObject(
                        payload,
                        "sessionRecord"
                );

        requireField(
                sessionRecord,
                "sessionReference",
                sessionReference
        );

        requireField(
                sessionRecord,
                "archiveId",
                archiveId
        );

        requireField(
                sessionRecord,
                "transmissionId",
                transmissionId
        );

        requireField(
                sessionRecord,
                "conversation",
                conversationId
        );

        requireField(
                sessionRecord,
                "state",
                "RECOVERABLE"
        );

        requireField(
                sessionRecord,
                "streamChecksum",
                streamChecksum
        );

        if (!checksum(stream).equals(streamChecksum)) {

            throw new IllegalStateException(
                    "Session stream checksum mismatch."
            );
        }

        String checkpointReference =
                "CP-" + dataset.requireResource(
                        "recovery-reference"
                );

        List<String> states = List.of(
                "OPEN",
                "ACTIVE",
                "CHECKPOINTED",
                "INTERRUPTED",
                "RESTORED",
                "CLOSED"
        );

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        int elapsed =
                10 + random.nextInt(90);

        for (int index = 0;
             index < SESSION_EVENTS.size();
             index++) {

            elapsed += 10 + random.nextInt(40);

            String event =
                    SESSION_EVENTS.get(index);

            Map<String, Object> record =
                    new LinkedHashMap<>();

            record.put("archiveId", archiveId);
            record.put("transmissionId", transmissionId);
            record.put("conversation", conversationId);
            record.put("sessionReference", sessionReference);
            record.put("protocol", protocol);
            record.put("event", event);
            record.put("state", states.get(index));
            record.put("elapsedSeconds", elapsed);
            record.put("recordType", "FICTIONAL_SESSION_EVENT");

            if (index >= 2) {

                record.put(
                        "checkpointReference",
                        checkpointReference
                );

                record.put(
                        "streamChecksum",
                        streamChecksum
                );
            }

            candidates.add(Map.copyOf(record));
        }

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "EVENT",
                        random
                );

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put("sourceArtifactId", parent.id());
        metadata.put("archiveId", archiveId);
        metadata.put("transmissionId", transmissionId);
        metadata.put("referenceConversation", conversationId);
        metadata.put("referenceSession", sessionReference);
        metadata.put("protocol", protocol);
        metadata.put("eventCount", TIMELINE_EVENT_COUNT);
        metadata.put("timeUnit", "SECOND");
        metadata.put("streamChecksum", streamChecksum);
        metadata.put("checkpointReference", checkpointReference);
        metadata.put("simulation", true);

        return content(
                mission,
                """
                Examine the verified fictional session events.

                Reconstruct the session timeline by
                arranging every event in ascending
                elapsed-time order.

                Trace the session from opening through
                checkpoint creation, interruption,
                restoration, and closure.

                Verify that checkpoint references and
                stream checksums remain consistent.

                Preserve every event exactly once.
                """,
                OSIVaultInteractionType.ORDERING,
                records,
                metadata
        );
    }

    // ==================================================
    // L5-M3: SESSION RECOVERY
    // ==================================================

    private OSIVaultMissionContent sessionRecovery(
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

        String sessionReference =
                artifactCodec.requireString(
                        payload,
                        "sessionReference"
                );

        String protocol =
                artifactCodec.requireString(
                        payload,
                        "protocol"
                );

        String checkpointReference =
                artifactCodec.requireString(
                        payload,
                        "checkpointReference"
                );

        String stream =
                artifactCodec.requireString(
                        payload,
                        "reassembledStream"
                );

        String streamChecksum =
                artifactCodec.requireString(
                        payload,
                        "streamChecksum"
                );

        int eventCount =
                artifactCodec.requireInteger(
                        payload,
                        "eventCount"
                );

        List<Map<String, Object>> timeline =
                requireRecords(
                        payload,
                        "timeline"
                );

        if (eventCount != TIMELINE_EVENT_COUNT
                || timeline.size() != eventCount) {

            throw new IllegalStateException(
                    "Invalid verified session timeline."
            );
        }

        validateTimeline(
                timeline,
                payload
        );

        String expectedCheckpoint =
                "CP-" + dataset.requireResource(
                        "recovery-reference"
                );

        if (!expectedCheckpoint.equals(checkpointReference)
                || !checksum(stream).equals(streamChecksum)) {

            throw new IllegalStateException(
                    "Session checkpoint consistency mismatch."
            );
        }

        String checkpointChecksum =
                checksum(
                        sessionReference
                                + "\n"
                                + checkpointReference
                                + "\n"
                                + streamChecksum
                );

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        // Complete and consistent checkpoint.

        candidates.add(
                recoveryRecord(
                        archiveId,
                        transmissionId,
                        conversationId,
                        sessionReference,
                        protocol,
                        checkpointReference,
                        "COMPLETE",
                        streamChecksum,
                        checkpointChecksum,
                        "MATCH",
                        "READY"
                )
        );

        // Incomplete checkpoint.

        candidates.add(
                recoveryRecord(
                        archiveId,
                        transmissionId,
                        conversationId,
                        sessionReference,
                        protocol,
                        checkpointReference,
                        "INCOMPLETE",
                        streamChecksum,
                        checkpointChecksum,
                        "MATCH",
                        "WAITING"
                )
        );

        // Incorrect checkpoint reference.

        candidates.add(
                recoveryRecord(
                        archiveId,
                        transmissionId,
                        conversationId,
                        sessionReference,
                        protocol,
                        checkpointReference + "-OTHER",
                        "COMPLETE",
                        streamChecksum,
                        checkpointChecksum,
                        "MISMATCH",
                        "INVALID"
                )
        );

        // Incorrect stream and checkpoint checksums.

        candidates.add(
                recoveryRecord(
                        archiveId,
                        transmissionId,
                        conversationId,
                        sessionReference,
                        protocol,
                        checkpointReference,
                        "COMPLETE",
                        checksum(stream + "-OTHER"),
                        checksum(checkpointChecksum + "-OTHER"),
                        "MISMATCH",
                        "INVALID"
                )
        );

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "RECOVERY-STATE",
                        random
                );

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put("sourceArtifactId", parent.id());
        metadata.put("archiveId", archiveId);
        metadata.put("transmissionId", transmissionId);
        metadata.put("referenceConversation", conversationId);
        metadata.put("referenceSession", sessionReference);
        metadata.put("protocol", protocol);
        metadata.put("checkpointReference", checkpointReference);
        metadata.put("expectedStreamChecksum", streamChecksum);
        metadata.put("expectedCheckpointChecksum", checkpointChecksum);
        metadata.put("checksumAlgorithm", "SHA-256");
        metadata.put("requiredCheckpoint", "COMPLETE");
        metadata.put("requiredRecoveryState", "READY");
        metadata.put("candidateCount", RECOVERY_CANDIDATE_COUNT);
        metadata.put("simulation", true);

        return content(
                mission,
                """
                Examine the fictional session recovery states.

                Use the verified session timeline to
                identify the correct recovery checkpoint.

                Compare the session reference,
                checkpoint reference, stream checksum,
                and checkpoint checksum.

                Select the record with a complete
                checkpoint, matching integrity,
                and ready recovery status.

                The verified session payload will become
                the input for the Presentation Layer.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                records,
                metadata
        );
    }

    // ==================================================
    // SYNTHETIC SESSION RECORD
    // ==================================================

    private Map<String, Object> sessionRecord(
            String archiveId,
            String transmissionId,
            String conversationId,
            String sessionReference,
            String station,
            String channelId,
            String protocol,
            String state,
            String streamChecksum
    ) {

        return OSIVaultContentSupport.record(
                "archiveId", archiveId,
                "transmissionId", transmissionId,
                "conversation", conversationId,
                "sessionReference", sessionReference,
                "station", station,
                "channelId", channelId,
                "protocol", protocol,
                "state", state,
                "streamChecksum", streamChecksum,
                "recordType", "FICTIONAL_SESSION_RECORD"
        );
    }

    // ==================================================
    // SYNTHETIC RECOVERY STATE
    // ==================================================

    private Map<String, Object> recoveryRecord(
            String archiveId,
            String transmissionId,
            String conversationId,
            String sessionReference,
            String protocol,
            String checkpointReference,
            String checkpoint,
            String streamChecksum,
            String checkpointChecksum,
            String integrity,
            String recoveryState
    ) {

        return OSIVaultContentSupport.record(
                "archiveId", archiveId,
                "transmissionId", transmissionId,
                "conversation", conversationId,
                "sessionReference", sessionReference,
                "protocol", protocol,
                "checkpointReference", checkpointReference,
                "checkpoint", checkpoint,
                "streamChecksum", streamChecksum,
                "checkpointChecksum", checkpointChecksum,
                "integrity", integrity,
                "recoveryState", recoveryState,
                "recordType", "FICTIONAL_RECOVERY_STATE"
        );
    }

    // ==================================================
    // SHARED SESSION CONTEXT VALIDATION
    // ==================================================

    private void validateSessionContext(
            OSIVaultDataset dataset,
            Map<String, Object> payload
    ) {

        requireField(
                payload,
                "archiveId",
                dataset.requireResource("archive-id")
        );

        requireField(
                payload,
                "transmissionId",
                dataset.requireResource("transmission-id")
        );

        requireField(
                payload,
                "originStation",
                dataset.requireResource("origin-station")
        );

        requireField(
                payload,
                "destinationStation",
                dataset.requireResource("destination-station")
        );

        requireField(
                payload,
                "channelId",
                dataset.requireResource("channel-id")
        );

        requireField(
                payload,
                "conversationId",
                "CONV-" + dataset.requireResource(
                        "transmission-id"
                )
        );

        if (payload.containsKey("sessionReference")) {

            requireField(
                    payload,
                    "sessionReference",
                    dataset.requireResource(
                            "session-reference"
                    )
            );
        }

        if (payload.containsKey("protocol")) {

            requireField(
                    payload,
                    "protocol",
                    dataset.requireResource(
                            "session-protocol"
                    )
            );
        }

        String stream =
                artifactCodec.requireString(
                        payload,
                        "reassembledStream"
                );

        if (!buildExpectedManifest(payload)
                .equals(stream)) {

            throw new IllegalStateException(
                    "Session archive manifest mismatch."
            );
        }

        int byteCount =
                artifactCodec.requireInteger(
                        payload,
                        "byteCount"
                );

        if (byteCount != byteLength(stream)) {

            throw new IllegalStateException(
                    "Session stream byte count mismatch."
            );
        }

        if (payload.containsKey("streamChecksum")) {

            requireField(
                    payload,
                    "streamChecksum",
                    checksum(stream)
            );
        }
    }

    // ==================================================
    // VERIFIED TIMELINE VALIDATION
    // ==================================================

    private void validateTimeline(
            List<Map<String, Object>> timeline,
            Map<String, Object> payload
    ) {

        if (timeline.size() != TIMELINE_EVENT_COUNT) {

            throw new IllegalStateException(
                    "Invalid session timeline event count."
            );
        }

        List<Map<String, Object>> ordered =
                timeline.stream()
                        .sorted(
                                Comparator.comparingInt(
                                        record ->
                                                artifactCodec.requireInteger(
                                                        record,
                                                        "elapsedSeconds"
                                                )
                                )
                        )
                        .toList();

        if (!timeline.equals(ordered)) {

            throw new IllegalStateException(
                    "Stored session timeline order mismatch."
            );
        }

        Set<String> identifiers =
                new HashSet<>();

        int previousElapsed = -1;

        List<String> expectedStates = List.of(
                "OPEN",
                "ACTIVE",
                "CHECKPOINTED",
                "INTERRUPTED",
                "RESTORED",
                "CLOSED"
        );

        for (int index = 0;
             index < ordered.size();
             index++) {

            Map<String, Object> record =
                    ordered.get(index);

            String id =
                    artifactCodec.requireString(
                            record,
                            "id"
                    );

            if (!identifiers.add(id)) {

                throw new IllegalStateException(
                        "Duplicate session event identifier."
                );
            }

            requireField(
                    record,
                    "archiveId",
                    artifactCodec.requireString(
                            payload,
                            "archiveId"
                    )
            );

            requireField(
                    record,
                    "transmissionId",
                    artifactCodec.requireString(
                            payload,
                            "transmissionId"
                    )
            );

            requireField(
                    record,
                    "conversation",
                    artifactCodec.requireString(
                            payload,
                            "conversationId"
                    )
            );

            requireField(
                    record,
                    "sessionReference",
                    artifactCodec.requireString(
                            payload,
                            "sessionReference"
                    )
            );

            requireField(
                    record,
                    "protocol",
                    artifactCodec.requireString(
                            payload,
                            "protocol"
                    )
            );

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
                    expectedStates.get(index)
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

            if (index >= 2) {

                requireField(
                        record,
                        "checkpointReference",
                        artifactCodec.requireString(
                                payload,
                                "checkpointReference"
                        )
                );

                requireField(
                        record,
                        "streamChecksum",
                        artifactCodec.requireString(
                                payload,
                                "streamChecksum"
                        )
                );
            }
        }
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
                    "Session field mismatch: " + field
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
