package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class OSIVaultApplicationMissionValidator
        extends OSIVaultAbstractMissionValidator {

    private static final int PROTOCOL_CANDIDATE_COUNT = 6;
    private static final int MESSAGE_FRAGMENT_COUNT = 7;
    private static final int VERIFICATION_CANDIDATE_COUNT = 6;
    private static final int PRESENTATION_BLOCK_COUNT = 5;

    private static final String APPLICATION_PROTOCOL =
            "AETHER/1.0";

    private static final String CHECKSUM_ALGORITHM =
            "SHA-256";

    private static final String CONTENT_FORMAT =
            "text/plain";

    private static final String CHARACTER_SET =
            "UTF-8";

    public OSIVaultApplicationMissionValidator(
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
        return OSIVaultLayer.APPLICATION;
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

        Map<String, Object> context =
                requireApplicationContext(
                        dataset,
                        parentPayload
                );

        Map<String, Object> expectedHeader =
                buildExpectedHeader(context);

        validateReferenceMetadata(
                content.metadata(),
                parent,
                context,
                expectedHeader
        );

        validateUniqueIdentifiers(
                content.records()
        );

        if (mission.sequence() > 1) {

            validateMessageStructure(
                    parentPayload,
                    context,
                    expectedHeader
            );
        }

        return switch (mission.sequence()) {

            case 1 -> validateProtocol(
                    mission,
                    content,
                    parent,
                    context,
                    expectedHeader,
                    answer
            );

            case 2 -> validateMessageOrder(
                    mission,
                    content,
                    parent,
                    parentPayload,
                    context,
                    answer
            );

            case 3 -> validateMessageIntegrity(
                    mission,
                    content,
                    parent,
                    parentPayload,
                    context,
                    expectedHeader,
                    answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown application mission."
            );
        };
    }

    // ==================================================
    // L7-M1: PROTOCOL INVESTIGATION
    // ==================================================

    private OSIVaultValidationResult validateProtocol(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> context,
            Map<String, Object> expectedHeader,
            OSIVaultMissionAnswer answer
    ) {

        requireCandidateCount(
                content,
                PROTOCOL_CANDIDATE_COUNT
        );

        requireField(
                content.metadata(),
                "requiredRecordType",
                "FICTIONAL_APPLICATION_HEADER"
        );

        requireField(
                content.metadata(),
                "requiredStatus",
                "COMPLETE"
        );

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record ->
                                        matchesHeader(
                                                record,
                                                expectedHeader
                                        )
                                                && "Message Header".equals(
                                                record.get("field")
                                        )
                                                && context.get("messageId")
                                                .equals(
                                                        record.get("value")
                                                )
                                                && "FICTIONAL_APPLICATION_HEADER"
                                                .equals(
                                                        record.get("recordType")
                                                )
                        )
                );

        if (!matcher.matchesSingle(
                answer,
                stringValue(selected, "id")
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "messageStructure",
                Map.copyOf(selected)
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L7-M2: MESSAGE RECONSTRUCTION
    // ==================================================

    private OSIVaultValidationResult validateMessageOrder(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> parentPayload,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> metadata =
                content.metadata();

        requireIntegerField(
                metadata,
                "fragmentCount",
                MESSAGE_FRAGMENT_COUNT
        );

        requireField(
                metadata,
                "requiredRecordType",
                "FICTIONAL_MESSAGE_FRAGMENT"
        );

        if (!"".equals(metadata.get("separator"))) {

            throw new IllegalStateException(
                    "Invalid application fragment separator."
            );
        }

        if (!Boolean.TRUE.equals(
                metadata.get("preserveWhitespace")
        )) {

            throw new IllegalStateException(
                    "Message whitespace preservation is required."
            );
        }

        if (content.records().size()
                != MESSAGE_FRAGMENT_COUNT) {

            throw new IllegalStateException(
                    "Invalid application fragment count."
            );
        }

        List<Map<String, Object>> ordered =
                sortByNumber(
                        content.records(),
                        "position"
                );

        String recoveredMessage =
                reconstructFragments(
                        ordered,
                        context
                );

        validateRecoveredMessage(
                recoveredMessage,
                context
        );

        if (!matcher.matchesOrder(
                answer,
                recordIds(ordered)
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "messageStructure",
                artifactCodec.requireObject(
                        parentPayload,
                        "messageStructure"
                )
        );

        result.put(
                "messageFragments",
                List.copyOf(ordered)
        );

        result.put(
                "fragmentCount",
                ordered.size()
        );

        result.put(
                "recoveredMessage",
                recoveredMessage
        );

        result.put(
                "recoveredByteCount",
                byteLength(recoveredMessage)
        );

        result.put(
                "recoveredChecksum",
                checksum(recoveredMessage)
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L7-M3: MESSAGE VERIFICATION
    // ==================================================

    private OSIVaultValidationResult validateMessageIntegrity(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> parentPayload,
            Map<String, Object> context,
            Map<String, Object> expectedHeader,
            OSIVaultMissionAnswer answer
    ) {

        requireIntegerField(
                parentPayload,
                "fragmentCount",
                MESSAGE_FRAGMENT_COUNT
        );

        String recoveredMessage =
                stringValue(
                        parentPayload,
                        "recoveredMessage"
                );

        validateRecoveredMessage(
                recoveredMessage,
                context
        );

        String recoveredChecksum =
                checksum(recoveredMessage);

        int recoveredByteCount =
                byteLength(recoveredMessage);

        requireField(
                parentPayload,
                "recoveredChecksum",
                recoveredChecksum
        );

        requireIntegerField(
                parentPayload,
                "recoveredByteCount",
                recoveredByteCount
        );

        List<Map<String, Object>> fragments =
                requireRecords(
                        parentPayload,
                        "messageFragments"
                );

        String reconstructed =
                reconstructFragments(
                        fragments,
                        context
                );

        if (!recoveredMessage.equals(reconstructed)) {

            throw new IllegalStateException(
                    "Verified message fragment mismatch."
            );
        }

        requireCandidateCount(
                content,
                VERIFICATION_CANDIDATE_COUNT
        );

        Map<String, Object> metadata =
                content.metadata();

        requireField(
                metadata,
                "requiredRecordType",
                "FICTIONAL_APPLICATION_MESSAGE"
        );

        requireField(
                metadata,
                "requiredStatus",
                "COMPLETE"
        );

        requireField(
                metadata,
                "referenceOrigin",
                stringValue(context, "originStation")
        );

        requireField(
                metadata,
                "referenceIntegrity",
                recoveredChecksum
        );

        requireField(
                metadata,
                "expectedChecksum",
                recoveredChecksum
        );

        requireIntegerField(
                metadata,
                "expectedByteCount",
                recoveredByteCount
        );

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record ->
                                        matchesVerificationRecord(
                                                record,
                                                expectedHeader,
                                                recoveredMessage,
                                                recoveredChecksum,
                                                recoveredByteCount
                                        )
                        )
                );

        if (!matcher.matchesSingle(
                answer,
                stringValue(selected, "id")
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        // Preserve the verified application structure.

        result.put(
                "messageStructure",
                artifactCodec.requireObject(
                        parentPayload,
                        "messageStructure"
                )
        );

        result.put(
                "messageFragments",
                List.copyOf(fragments)
        );

        result.put(
                "fragmentCount",
                MESSAGE_FRAGMENT_COUNT
        );

        result.put(
                "recoveredMessage",
                recoveredMessage
        );

        result.put(
                "recoveredByteCount",
                recoveredByteCount
        );

        result.put(
                "recoveredChecksum",
                recoveredChecksum
        );

        // Final Application Layer output.

        result.put(
                "originalMessage",
                recoveredMessage
        );

        result.put(
                "messageIntegrity",
                recoveredChecksum
        );

        result.put(
                "verifiedMessageRecord",
                Map.copyOf(selected)
        );

        result.put(
                "messageVerified",
                true
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // VERIFIED APPLICATION CONTEXT
    // ==================================================

    private Map<String, Object> requireApplicationContext(
            OSIVaultDataset dataset,
            Map<String, Object> payload
    ) {

        String archiveId =
                dataset.requireResource("archive-id");

        String transmissionId =
                dataset.requireResource("transmission-id");

        String originStation =
                dataset.requireResource("origin-station");

        String destinationStation =
                dataset.requireResource("destination-station");

        String channelId =
                dataset.requireResource("channel-id");

        String sessionReference =
                dataset.requireResource("session-reference");

        String sessionProtocol =
                dataset.requireResource("session-protocol");

        String messageId =
                dataset.requireResource("message-id");

        String recoveryReference =
                dataset.requireResource("recovery-reference");

        String conversationId =
                "CONV-" + transmissionId;

        String checkpointReference =
                "CP-" + recoveryReference;

        requireField(payload, "archiveId", archiveId);

        requireField(
                payload,
                "transmissionId",
                transmissionId
        );

        requireField(
                payload,
                "originStation",
                originStation
        );

        requireField(
                payload,
                "destinationStation",
                destinationStation
        );

        requireField(payload, "channelId", channelId);

        requireField(
                payload,
                "conversationId",
                conversationId
        );

        requireField(
                payload,
                "sessionReference",
                sessionReference
        );

        requireField(
                payload,
                "protocol",
                sessionProtocol
        );

        requireField(
                payload,
                "checkpointReference",
                checkpointReference
        );

        requireField(
                payload,
                "recoveryState",
                "READY"
        );

        requireField(
                payload,
                "messageId",
                messageId
        );

        requireField(
                payload,
                "contentFormat",
                CONTENT_FORMAT
        );

        requireField(
                payload,
                "characterSet",
                CHARACTER_SET
        );

        requireField(
                payload,
                "encoding",
                "BASE64"
        );

        requireField(
                payload,
                "operation",
                "ENCODING"
        );

        requireField(
                payload,
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        requireIntegerField(
                payload,
                "blockCount",
                PRESENTATION_BLOCK_COUNT
        );

        validateDatasetFormat(dataset);

        // ==============================================
        // Validate Transport and Session Context.
        // ==============================================

        String stream =
                stringValue(
                        payload,
                        "reassembledStream"
                );

        String sessionPayload =
                stringValue(
                        payload,
                        "sessionPayload"
                );

        String expectedManifest =
                String.join(
                        "\n",
                        "ARCHIVE=" + archiveId,
                        "ORIGIN=" + originStation,
                        "DESTINATION=" + destinationStation,
                        "CHANNEL=" + channelId,
                        "TRANSMISSION=" + transmissionId
                );

        if (!expectedManifest.equals(stream)
                || !stream.equals(sessionPayload)) {

            throw new IllegalStateException(
                    "Application source manifest mismatch."
            );
        }

        String streamChecksum =
                checksum(stream);

        requireField(
                payload,
                "streamChecksum",
                streamChecksum
        );

        requireIntegerField(
                payload,
                "byteCount",
                byteLength(stream)
        );

        requireField(
                payload,
                "sessionPayloadChecksum",
                checksum(sessionPayload)
        );

        requireIntegerField(
                payload,
                "sessionPayloadByteCount",
                byteLength(sessionPayload)
        );

        String checkpointChecksum =
                checksum(
                        sessionReference
                                + "\n"
                                + checkpointReference
                                + "\n"
                                + streamChecksum
                );

        requireField(
                payload,
                "checkpointChecksum",
                checkpointChecksum
        );

        // ==============================================
        // Validate Presentation Context.
        // ==============================================

        String decodedText =
                stringValue(
                        payload,
                        "decodedText"
                );

        String originalMessage =
                dataset.requireResource(
                        "original-message"
                );

        if (decodedText.isBlank()
                || !originalMessage.equals(decodedText)
                || !decodedText.contains(archiveId)
                || !decodedText.contains(recoveryReference)) {

            throw new IllegalStateException(
                    "Application source message mismatch."
            );
        }

        String decodedChecksum =
                checksum(decodedText);

        int decodedByteCount =
                byteLength(decodedText);

        requireField(
                payload,
                "decodedChecksum",
                decodedChecksum
        );

        requireField(
                payload,
                "messageChecksum",
                decodedChecksum
        );

        requireField(
                payload,
                "integrityLabel",
                decodedChecksum
        );

        requireIntegerField(
                payload,
                "decodedByteCount",
                decodedByteCount
        );

        requireIntegerField(
                payload,
                "messageByteCount",
                decodedByteCount
        );

        validatePresentationEvidence(
                payload,
                decodedChecksum,
                decodedByteCount
        );

        // ==============================================
        // Build verified cross-layer context.
        // ==============================================

        Map<String, Object> context =
                new LinkedHashMap<>();

        context.put("archiveId", archiveId);
        context.put("transmissionId", transmissionId);
        context.put("originStation", originStation);
        context.put("destinationStation", destinationStation);
        context.put("channelId", channelId);
        context.put("conversationId", conversationId);

        context.put("sessionReference", sessionReference);
        context.put("protocol", sessionProtocol);
        context.put("sessionProtocol", sessionProtocol);

        context.put("reassembledStream", stream);
        context.put("byteCount", byteLength(stream));
        context.put("streamChecksum", streamChecksum);

        context.put(
                "checkpointReference",
                checkpointReference
        );

        context.put(
                "checkpointChecksum",
                checkpointChecksum
        );

        context.put("recoveryState", "READY");
        context.put("sessionPayload", sessionPayload);

        context.put(
                "sessionPayloadChecksum",
                checksum(sessionPayload)
        );

        context.put(
                "sessionPayloadByteCount",
                byteLength(sessionPayload)
        );

        context.put("messageId", messageId);
        context.put("contentFormat", CONTENT_FORMAT);
        context.put("characterSet", CHARACTER_SET);
        context.put("encoding", "BASE64");
        context.put("operation", "ENCODING");

        context.put(
                "messageByteCount",
                decodedByteCount
        );

        context.put(
                "messageChecksum",
                decodedChecksum
        );

        context.put(
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        context.put(
                "blockCount",
                PRESENTATION_BLOCK_COUNT
        );

        context.put("decodedText", decodedText);

        context.put(
                "decodedByteCount",
                decodedByteCount
        );

        context.put(
                "decodedChecksum",
                decodedChecksum
        );

        context.put(
                "integrityLabel",
                decodedChecksum
        );

        context.put(
                "verifiedRecord",
                artifactCodec.requireObject(
                        payload,
                        "verifiedRecord"
                )
        );

        context.put(
                "applicationProtocol",
                APPLICATION_PROTOCOL
        );

        context.put(
                "messageIntegrity",
                decodedChecksum
        );

        return Map.copyOf(context);
    }

    // ==================================================
    // DATASET FORMAT VALIDATION
    // ==================================================

    private void validateDatasetFormat(
            OSIVaultDataset dataset
    ) {

        if (!APPLICATION_PROTOCOL.equals(
                dataset.requireResource(
                        "application-protocol"
                )
        )
                || !CONTENT_FORMAT.equals(
                dataset.requireResource(
                        "content-format"
                )
        )
                || !CHARACTER_SET.equals(
                dataset.requireResource(
                        "character-set"
                )
        )
                || !"BASE64".equals(
                dataset.requireResource(
                        "content-encoding"
                )
        )) {

            throw new IllegalStateException(
                    "Unsupported application dataset format."
            );
        }
    }

    // ==================================================
    // PRESENTATION EVIDENCE VALIDATION
    // ==================================================

    private void validatePresentationEvidence(
            Map<String, Object> payload,
            String expectedChecksum,
            int expectedByteCount
    ) {

        Map<String, Object> record =
                artifactCodec.requireObject(
                        payload,
                        "verifiedRecord"
                );

        requireField(
                record,
                "archiveId",
                stringValue(payload, "archiveId")
        );

        requireField(
                record,
                "sessionReference",
                stringValue(payload, "sessionReference")
        );

        requireField(
                record,
                "messageId",
                stringValue(payload, "messageId")
        );

        requireField(
                record,
                "contentFormat",
                CONTENT_FORMAT
        );

        requireField(
                record,
                "characterSet",
                CHARACTER_SET
        );

        requireField(
                record,
                "format",
                CHARACTER_SET
        );

        requireField(
                record,
                "expectedChecksum",
                expectedChecksum
        );

        requireField(
                record,
                "observedChecksum",
                expectedChecksum
        );

        requireField(
                record,
                "observedLabel",
                expectedChecksum
        );

        requireIntegerField(
                record,
                "byteCount",
                expectedByteCount
        );

        requireField(
                record,
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        requireField(
                record,
                "status",
                "COMPLETE"
        );

        requireField(
                record,
                "recordType",
                "FICTIONAL_INTEGRITY_RECORD"
        );
    }

    // ==================================================
    // EXPECTED APPLICATION HEADER
    // ==================================================

    private Map<String, Object> buildExpectedHeader(
            Map<String, Object> context
    ) {

        Map<String, Object> header =
                new LinkedHashMap<>();

        header.put(
                "protocol",
                APPLICATION_PROTOCOL
        );

        header.put(
                "archiveId",
                context.get("archiveId")
        );

        header.put(
                "transmissionId",
                context.get("transmissionId")
        );

        header.put(
                "sessionReference",
                context.get("sessionReference")
        );

        header.put(
                "messageId",
                context.get("messageId")
        );

        header.put(
                "origin",
                context.get("originStation")
        );

        header.put(
                "destination",
                context.get("destinationStation")
        );

        header.put(
                "channelId",
                context.get("channelId")
        );

        header.put(
                "checkpointReference",
                context.get("checkpointReference")
        );

        header.put(
                "contentFormat",
                CONTENT_FORMAT
        );

        header.put(
                "characterSet",
                CHARACTER_SET
        );

        header.put(
                "bodyByteCount",
                context.get("decodedByteCount")
        );

        header.put(
                "messageIntegrity",
                context.get("decodedChecksum")
        );

        header.put(
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        header.put(
                "status",
                "COMPLETE"
        );

        return Map.copyOf(header);
    }

    // ==================================================
    // SHARED REFERENCE METADATA VALIDATION
    // ==================================================

    private void validateReferenceMetadata(
            Map<String, Object> metadata,
            OSIVaultArtifact parent,
            Map<String, Object> context,
            Map<String, Object> expectedHeader
    ) {

        requireField(
                metadata,
                "sourceArtifactId",
                parent.id()
        );

        if (!matchesHeader(
                metadata,
                expectedHeader
        )) {

            throw new IllegalStateException(
                    "Application reference header mismatch."
            );
        }

        requireField(
                metadata,
                "originStation",
                stringValue(context, "originStation")
        );

        requireField(
                metadata,
                "destinationStation",
                stringValue(context, "destinationStation")
        );

        requireField(
                metadata,
                "sessionProtocol",
                stringValue(context, "sessionProtocol")
        );

        requireField(
                metadata,
                "applicationProtocol",
                APPLICATION_PROTOCOL
        );

        requireField(
                metadata,
                "referenceOrigin",
                stringValue(context, "originStation")
        );

        requireField(
                metadata,
                "referenceMessageId",
                stringValue(context, "messageId")
        );

        requireField(
                metadata,
                "referenceIntegrity",
                stringValue(context, "decodedChecksum")
        );

        requireField(
                metadata,
                "expectedChecksum",
                stringValue(context, "decodedChecksum")
        );

        requireIntegerField(
                metadata,
                "expectedByteCount",
                intValue(context, "decodedByteCount")
        );

        if (!Boolean.TRUE.equals(
                metadata.get("simulation")
        )) {

            throw new IllegalStateException(
                    "Application simulation metadata is invalid."
            );
        }
    }

    // ==================================================
    // VERIFIED MESSAGE STRUCTURE
    // ==================================================

    private void validateMessageStructure(
            Map<String, Object> payload,
            Map<String, Object> context,
            Map<String, Object> expectedHeader
    ) {

        requireField(
                payload,
                "applicationProtocol",
                APPLICATION_PROTOCOL
        );

        requireField(
                payload,
                "sessionProtocol",
                stringValue(context, "sessionProtocol")
        );

        requireField(
                payload,
                "messageIntegrity",
                stringValue(context, "decodedChecksum")
        );

        Map<String, Object> structure =
                artifactCodec.requireObject(
                        payload,
                        "messageStructure"
                );

        if (!matchesHeader(
                structure,
                expectedHeader
        )) {

            throw new IllegalStateException(
                    "Verified application header mismatch."
            );
        }

        requireField(
                structure,
                "field",
                "Message Header"
        );

        requireField(
                structure,
                "value",
                stringValue(context, "messageId")
        );

        requireField(
                structure,
                "recordType",
                "FICTIONAL_APPLICATION_HEADER"
        );

        if (stringValue(structure, "id").isBlank()) {

            throw new IllegalStateException(
                    "Missing application header identifier."
            );
        }
    }

    // ==================================================
    // APPLICATION HEADER MATCHING
    // ==================================================

    private boolean matchesHeader(
            Map<String, Object> record,
            Map<String, Object> expectedHeader
    ) {

        for (var entry : expectedHeader.entrySet()) {

            String field =
                    entry.getKey();

            Object expected =
                    entry.getValue();

            if (expected instanceof Number number) {

                Object actual =
                        record.get(field);

                if (!(actual instanceof Number)) {
                    return false;
                }

                if (artifactCodec.requireInteger(
                        record,
                        field
                ) != number.intValue()) {

                    return false;
                }

            } else if (!expected.equals(
                    record.get(field)
            )) {

                return false;
            }
        }

        return true;
    }

    // ==================================================
    // MESSAGE FRAGMENT RECONSTRUCTION
    // ==================================================

    private String reconstructFragments(
            List<Map<String, Object>> fragments,
            Map<String, Object> context
    ) {

        if (fragments.size()
                != MESSAGE_FRAGMENT_COUNT) {

            throw new IllegalStateException(
                    "Invalid message fragment count."
            );
        }

        validateUniqueIdentifiers(fragments);

        StringBuilder reconstructed =
                new StringBuilder();

        int expectedOffset = 0;

        for (int index = 0;
             index < fragments.size();
             index++) {

            Map<String, Object> fragment =
                    fragments.get(index);

            requireField(
                    fragment,
                    "archiveId",
                    stringValue(context, "archiveId")
            );

            requireField(
                    fragment,
                    "transmissionId",
                    stringValue(context, "transmissionId")
            );

            requireField(
                    fragment,
                    "sessionReference",
                    stringValue(context, "sessionReference")
            );

            requireField(
                    fragment,
                    "messageId",
                    stringValue(context, "messageId")
            );

            requireField(
                    fragment,
                    "protocol",
                    APPLICATION_PROTOCOL
            );

            requireField(
                    fragment,
                    "characterSet",
                    CHARACTER_SET
            );

            requireField(
                    fragment,
                    "checksumAlgorithm",
                    CHECKSUM_ALGORITHM
            );

            requireField(
                    fragment,
                    "recordType",
                    "FICTIONAL_MESSAGE_FRAGMENT"
            );

            requireIntegerField(
                    fragment,
                    "position",
                    index + 1
            );

            requireIntegerField(
                    fragment,
                    "byteOffset",
                    expectedOffset
            );

            String text =
                    stringValue(
                            fragment,
                            "text"
                    );

            // Do not trim fragments.
            // Whitespace-only fragments can be valid.

            if (text.isEmpty()) {

                throw new IllegalStateException(
                        "Message fragment must not be empty."
                );
            }

            int fragmentByteCount =
                    byteLength(text);

            requireIntegerField(
                    fragment,
                    "byteCount",
                    fragmentByteCount
            );

            requireField(
                    fragment,
                    "fragmentChecksum",
                    checksum(text)
            );

            reconstructed.append(text);

            expectedOffset =
                    Math.addExact(
                            expectedOffset,
                            fragmentByteCount
                    );
        }

        String message =
                reconstructed.toString();

        if (expectedOffset != byteLength(message)
                || expectedOffset != intValue(
                context,
                "decodedByteCount"
        )) {

            throw new IllegalStateException(
                    "Application fragment byte coverage mismatch."
            );
        }

        return message;
    }

    // ==================================================
    // RECOVERED MESSAGE VALIDATION
    // ==================================================

    private void validateRecoveredMessage(
            String message,
            Map<String, Object> context
    ) {

        String expectedMessage =
                stringValue(
                        context,
                        "decodedText"
                );

        if (!expectedMessage.equals(message)) {

            throw new IllegalStateException(
                    "Recovered message differs from verified data."
            );
        }

        if (byteLength(message) != intValue(
                context,
                "decodedByteCount"
        )) {

            throw new IllegalStateException(
                    "Recovered message byte count mismatch."
            );
        }

        if (!checksum(message).equals(
                context.get("decodedChecksum")
        )) {

            throw new IllegalStateException(
                    "Recovered message checksum mismatch."
            );
        }
    }

    // ==================================================
    // APPLICATION MESSAGE VERIFICATION MATCHING
    // ==================================================

    private boolean matchesVerificationRecord(
            Map<String, Object> record,
            Map<String, Object> expectedHeader,
            String expectedMessage,
            String expectedChecksum,
            int expectedByteCount
    ) {

        if (!matchesHeader(
                record,
                expectedHeader
        )) {

            return false;
        }

        if (!"FICTIONAL_APPLICATION_MESSAGE".equals(
                record.get("recordType")
        )) {

            return false;
        }

        if (!"COMPLETE".equals(
                record.get("status")
        )) {

            return false;
        }

        Object rawBody =
                record.get("body");

        if (!(rawBody instanceof String body)) {

            return false;
        }

        if (!expectedMessage.equals(body)) {

            return false;
        }

        if (byteLength(body) != expectedByteCount) {

            return false;
        }

        String calculatedChecksum =
                checksum(body);

        return expectedChecksum.equals(
                calculatedChecksum
        )

                && expectedChecksum.equals(
                record.get("expectedChecksum")
        )

                && expectedChecksum.equals(
                record.get("observedChecksum")
        )

                && expectedChecksum.equals(
                record.get("integrityLabel")
        )

                && expectedChecksum.equals(
                record.get("messageIntegrity")
        )

                && intValue(
                record,
                "bodyByteCount"
        ) == expectedByteCount

                && CHECKSUM_ALGORITHM.equals(
                record.get("checksumAlgorithm")
        );
    }

    // ==================================================
    // CANDIDATE COUNT VALIDATION
    // ==================================================

    private void requireCandidateCount(
            OSIVaultMissionContent content,
            int expected
    ) {

        requireIntegerField(
                content.metadata(),
                "candidateCount",
                expected
        );

        if (content.records().size() != expected) {

            throw new IllegalStateException(
                    "Application candidate count mismatch."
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
                    stringValue(
                            record,
                            "id"
                    );

            if (identifier.isBlank()) {

                throw new IllegalStateException(
                        "Missing application record identifier."
                );
            }

            if (!identifiers.add(identifier)) {

                throw new IllegalStateException(
                        "Duplicate application record identifier."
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
                    "Missing application artifact records: "
                            + field
            );
        }

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (Object item : source) {

            if (!(item instanceof Map<?, ?> rawRecord)) {

                throw new IllegalStateException(
                        "Invalid application artifact record."
                );
            }

            Map<String, Object> record =
                    new LinkedHashMap<>();

            for (var entry : rawRecord.entrySet()) {

                if (!(entry.getKey() instanceof String key)
                        || key.isBlank()
                        || entry.getValue() == null) {

                    throw new IllegalStateException(
                            "Invalid application artifact field."
                    );
                }

                record.put(
                        key,
                        entry.getValue()
                );
            }

            records.add(
                    Map.copyOf(record)
            );
        }

        return List.copyOf(records);
    }

    // ==================================================
    // SHA-256 CHECKSUM
    // ==================================================

    private String checksum(
            String value
    ) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance(
                            CHECKSUM_ALGORITHM
                    );

            byte[] hash =
                    digest.digest(
                            value.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            return HexFormat.of()
                    .formatHex(hash);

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

    private int byteLength(
            String value
    ) {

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
                stringValue(
                        record,
                        field
                );

        if (!expected.equals(actual)) {

            throw new IllegalStateException(
                    "Application field mismatch: "
                            + field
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
                    "Application integer field mismatch: "
                            + field
            );
        }
    }
}
