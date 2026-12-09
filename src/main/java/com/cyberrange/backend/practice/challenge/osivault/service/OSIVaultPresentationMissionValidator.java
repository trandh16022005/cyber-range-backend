package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class OSIVaultPresentationMissionValidator
        extends OSIVaultAbstractMissionValidator {

    private static final int FORMAT_CANDIDATE_COUNT = 6;
    private static final int ENCODED_BLOCK_COUNT = 5;
    private static final int INTEGRITY_CANDIDATE_COUNT = 5;

    private static final String CHECKSUM_ALGORITHM = "SHA-256";
    private static final String ENCODING = "BASE64";
    private static final String CHARACTER_SET = "UTF-8";
    private static final String CONTENT_FORMAT = "text/plain";

    public OSIVaultPresentationMissionValidator(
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
        return OSIVaultLayer.PRESENTATION;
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
                requirePresentationContext(
                        dataset,
                        parentPayload
                );

        requireField(
                content.metadata(),
                "sourceArtifactId",
                parent.id()
        );

        validateContentContext(
                content,
                context
        );

        if (mission.sequence() > 1) {

            validateFormatMetadata(
                    parentPayload,
                    context
            );
        }

        return switch (mission.sequence()) {

            case 1 -> validateFormat(
                    mission,
                    content,
                    parent,
                    context,
                    answer
            );

            case 2 -> validateDecoding(
                    dataset,
                    mission,
                    content,
                    parent,
                    context,
                    answer
            );

            case 3 -> validateIntegrity(
                    dataset,
                    mission,
                    content,
                    parent,
                    parentPayload,
                    context,
                    answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown presentation mission."
            );
        };
    }

    // ==================================================
    // L6-M1: DATA FORMAT IDENTIFICATION
    // ==================================================

    private OSIVaultValidationResult validateFormat(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> metadata =
                content.metadata();

        requireCandidateCount(
                content,
                FORMAT_CANDIDATE_COUNT
        );

        requireField(
                metadata,
                "checkpointChecksum",
                stringValue(context, "checkpointChecksum")
        );

        requireField(
                metadata,
                "referenceFormat",
                CONTENT_FORMAT
        );

        requireField(
                metadata,
                "referenceCharacterSet",
                CHARACTER_SET
        );

        requireField(
                metadata,
                "referenceEncoding",
                ENCODING
        );

        requireField(
                metadata,
                "requiredOperation",
                "ENCODING"
        );

        validateExpectedMessageMetadata(
                metadata,
                context
        );

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> matchesFormatRecord(
                                        record,
                                        context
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
                "formatRecord",
                selected
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L6-M2: ENCODING RECONSTRUCTION
    // ==================================================

    private OSIVaultValidationResult validateDecoding(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> metadata =
                content.metadata();

        requireField(
                metadata,
                "contentFormat",
                CONTENT_FORMAT
        );

        requireField(
                metadata,
                "characterSet",
                CHARACTER_SET
        );

        requireField(
                metadata,
                "encoding",
                ENCODING
        );

        requireIntegerField(
                metadata,
                "blockCount",
                ENCODED_BLOCK_COUNT
        );

        validateExpectedMessageMetadata(
                metadata,
                context
        );

        // The separator is intentionally an empty string.

        if (!"".equals(metadata.get("separator"))) {

            throw new IllegalStateException(
                    "Invalid presentation block separator."
            );
        }

        if (!Boolean.TRUE.equals(
                metadata.get("preserveWhitespace")
        )) {

            throw new IllegalStateException(
                    "Whitespace preservation is required."
            );
        }

        if (content.records().size()
                != ENCODED_BLOCK_COUNT) {

            throw new IllegalStateException(
                    "Invalid encoded block count."
            );
        }

        List<Map<String, Object>> ordered =
                sortByNumber(
                        content.records(),
                        "position"
                );

        recordIds(ordered);

        List<Map<String, Object>> decodedBlocks =
                new ArrayList<>();

        StringBuilder reconstructed =
                new StringBuilder();

        int expectedOffset = 0;

        for (int index = 0;
             index < ordered.size();
             index++) {

            Map<String, Object> block =
                    ordered.get(index);

            validateBlockContext(
                    block,
                    context
            );

            requireField(
                    block,
                    "recordType",
                    "FICTIONAL_ENCODED_BLOCK"
            );

            requireField(
                    block,
                    "format",
                    ENCODING
            );

            requireField(
                    block,
                    "characterSet",
                    CHARACTER_SET
            );

            requireField(
                    block,
                    "checksumAlgorithm",
                    CHECKSUM_ALGORITHM
            );

            requireIntegerField(
                    block,
                    "position",
                    index + 1
            );

            requireIntegerField(
                    block,
                    "byteOffset",
                    expectedOffset
            );

            String encoded =
                    artifactCodec.requireString(
                            block,
                            "content"
                    );

            requireIntegerField(
                    block,
                    "encodedLength",
                    encoded.length()
            );

            byte[] bytes =
                    decodeBase64(encoded);

            if (bytes.length == 0) {

                throw new IllegalStateException(
                        "Encoded block must not be empty."
                );
            }

            requireIntegerField(
                    block,
                    "byteCount",
                    bytes.length
            );

            String decoded =
                    decodeUtf8(bytes);

            String blockChecksum =
                    checksum(decoded);

            requireField(
                    block,
                    "blockChecksum",
                    blockChecksum
            );

            Map<String, Object> verifiedBlock =
                    new LinkedHashMap<>(block);

            verifiedBlock.put(
                    "decodedText",
                    decoded
            );

            verifiedBlock.put(
                    "decodedByteCount",
                    bytes.length
            );

            verifiedBlock.put(
                    "decodedChecksum",
                    blockChecksum
            );

            decodedBlocks.add(
                    Map.copyOf(verifiedBlock)
            );

            reconstructed.append(decoded);

            expectedOffset =
                    Math.addExact(
                            expectedOffset,
                            bytes.length
                    );
        }

        String decodedText =
                reconstructed.toString();

        validateDecodedMessage(
                dataset,
                context,
                decodedText,
                expectedOffset
        );

        // Preserve exact spaces, newlines and case.

        if (!matcher.matchesText(
                answer,
                decodedText
        )) {
            return incorrect();
        }

        Map<String, Object> result =
                new LinkedHashMap<>(context);

        result.put(
                "decodedBlocks",
                List.copyOf(decodedBlocks)
        );

        result.put(
                "blockCount",
                decodedBlocks.size()
        );

        result.put(
                "decodedText",
                decodedText
        );

        result.put(
                "decodedByteCount",
                byteLength(decodedText)
        );

        result.put(
                "decodedChecksum",
                checksum(decodedText)
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // L6-M3: DATA INTEGRITY RECOVERY
    // ==================================================

    private OSIVaultValidationResult validateIntegrity(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            Map<String, Object> parentPayload,
            Map<String, Object> context,
            OSIVaultMissionAnswer answer
    ) {

        requireIntegerField(
                parentPayload,
                "blockCount",
                ENCODED_BLOCK_COUNT
        );

        String decodedText =
                artifactCodec.requireString(
                        parentPayload,
                        "decodedText"
                );

        int decodedByteCount =
                byteLength(decodedText);

        String decodedChecksum =
                checksum(decodedText);

        requireIntegerField(
                parentPayload,
                "decodedByteCount",
                decodedByteCount
        );

        requireField(
                parentPayload,
                "decodedChecksum",
                decodedChecksum
        );

        validateDecodedMessage(
                dataset,
                context,
                decodedText,
                decodedByteCount
        );

        // Revalidate the verified decoded blocks.

        validateDecodedBlocks(
                parentPayload,
                context,
                decodedText
        );

        Map<String, Object> metadata =
                content.metadata();

        requireCandidateCount(
                content,
                INTEGRITY_CANDIDATE_COUNT
        );

        requireField(
                metadata,
                "referenceFormat",
                CONTENT_FORMAT
        );

        requireField(
                metadata,
                "referenceCharacterSet",
                CHARACTER_SET
        );

        requireField(
                metadata,
                "referenceLabel",
                decodedChecksum
        );

        requireField(
                metadata,
                "requiredStatus",
                "COMPLETE"
        );

        validateExpectedMessageMetadata(
                metadata,
                context
        );

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> matchesIntegrityRecord(
                                        record,
                                        context,
                                        decodedChecksum,
                                        decodedByteCount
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
                "blockCount",
                ENCODED_BLOCK_COUNT
        );

        result.put(
                "decodedText",
                decodedText
        );

        result.put(
                "decodedByteCount",
                decodedByteCount
        );

        result.put(
                "decodedChecksum",
                decodedChecksum
        );

        result.put(
                "integrityLabel",
                decodedChecksum
        );

        result.put(
                "verifiedRecord",
                selected
        );

        return success(
                mission,
                parent,
                result
        );
    }

    // ==================================================
    // SHARED PRESENTATION CONTEXT
    // ==================================================

    private Map<String, Object> requirePresentationContext(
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

        String conversationId =
                "CONV-" + transmissionId;

        String sessionReference =
                dataset.requireResource("session-reference");

        String protocol =
                dataset.requireResource("session-protocol");

        String recoveryReference =
                dataset.requireResource("recovery-reference");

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

        requireField(payload, "protocol", protocol);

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

        String stream =
                artifactCodec.requireString(
                        payload,
                        "reassembledStream"
                );

        String sessionPayload =
                artifactCodec.requireString(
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
                    "Presentation source manifest mismatch."
            );
        }

        String streamChecksum =
                checksum(stream);

        String sessionPayloadChecksum =
                checksum(sessionPayload);

        int streamByteCount =
                byteLength(stream);

        int sessionPayloadByteCount =
                byteLength(sessionPayload);

        requireField(
                payload,
                "streamChecksum",
                streamChecksum
        );

        requireField(
                payload,
                "sessionPayloadChecksum",
                sessionPayloadChecksum
        );

        requireIntegerField(
                payload,
                "byteCount",
                streamByteCount
        );

        requireIntegerField(
                payload,
                "sessionPayloadByteCount",
                sessionPayloadByteCount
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

        String messageId =
                dataset.requireResource("message-id");

        String message =
                dataset.requireResource("original-message");

        if (message.isBlank()
                || !message.contains(archiveId)
                || !message.contains(recoveryReference)) {

            throw new IllegalStateException(
                    "Invalid dataset message reference."
            );
        }

        if (!CONTENT_FORMAT.equals(
                dataset.requireResource("content-format")
        )
                || !CHARACTER_SET.equals(
                dataset.requireResource("character-set")
        )
                || !ENCODING.equals(
                dataset.requireResource("content-encoding")
        )) {

            throw new IllegalStateException(
                    "Unsupported presentation format."
            );
        }

        Map<String, Object> context =
                new LinkedHashMap<>();

        // Preserve verified Session Context.

        context.put("archiveId", archiveId);
        context.put("transmissionId", transmissionId);
        context.put("originStation", originStation);
        context.put("destinationStation", destinationStation);
        context.put("channelId", channelId);
        context.put("conversationId", conversationId);
        context.put("sessionReference", sessionReference);
        context.put("protocol", protocol);
        context.put("reassembledStream", stream);
        context.put("byteCount", streamByteCount);
        context.put("streamChecksum", streamChecksum);
        context.put("checkpointReference", checkpointReference);
        context.put("checkpointChecksum", checkpointChecksum);
        context.put("recoveryState", "READY");
        context.put("sessionPayload", sessionPayload);

        context.put(
                "sessionPayloadChecksum",
                sessionPayloadChecksum
        );

        context.put(
                "sessionPayloadByteCount",
                sessionPayloadByteCount
        );

        // Add verified Presentation Context.

        context.put("messageId", messageId);
        context.put("contentFormat", CONTENT_FORMAT);
        context.put("characterSet", CHARACTER_SET);
        context.put("encoding", ENCODING);
        context.put("operation", "ENCODING");
        context.put("messageByteCount", byteLength(message));
        context.put("messageChecksum", checksum(message));
        context.put("checksumAlgorithm", CHECKSUM_ALGORITHM);

        return Map.copyOf(context);
    }

    // ==================================================
    // CONTENT CONTEXT VALIDATION
    // ==================================================

    private void validateContentContext(
            OSIVaultMissionContent content,
            Map<String, Object> context
    ) {

        validateBlockContext(
                content.metadata(),
                context
        );

        requireField(
                content.metadata(),
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );
    }

    // ==================================================
    // VERIFIED FORMAT METADATA
    // ==================================================

    private void validateFormatMetadata(
            Map<String, Object> payload,
            Map<String, Object> context
    ) {

        validateBlockContext(
                payload,
                context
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
                ENCODING
        );

        requireField(
                payload,
                "operation",
                "ENCODING"
        );

        requireField(
                payload,
                "messageChecksum",
                stringValue(context, "messageChecksum")
        );

        requireIntegerField(
                payload,
                "messageByteCount",
                intValue(context, "messageByteCount")
        );

        requireField(
                payload,
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );
    }

    // ==================================================
    // FORMAT RECORD MATCHING
    // ==================================================

    private boolean matchesFormatRecord(
            Map<String, Object> record,
            Map<String, Object> context
    ) {

        return matchesRecordContext(record, context)

                && context.get("checkpointChecksum")
                .equals(record.get("checkpointChecksum"))

                && CONTENT_FORMAT.equals(
                record.get("contentFormat")
        )

                && CHARACTER_SET.equals(
                record.get("characterSet")
        )

                && ENCODING.equals(
                record.get("encoding")
        )

                && "ENCODING".equals(
                record.get("operation")
        )

                && intValue(record, "byteCount")
                == intValue(context, "messageByteCount")

                && context.get("messageChecksum")
                .equals(record.get("messageChecksum"))

                && CHECKSUM_ALGORITHM.equals(
                record.get("checksumAlgorithm")
        )

                && "FICTIONAL_FORMAT_DESCRIPTOR".equals(
                record.get("recordType")
        );
    }

    // ==================================================
    // INTEGRITY RECORD MATCHING
    // ==================================================

    private boolean matchesIntegrityRecord(
            Map<String, Object> record,
            Map<String, Object> context,
            String expectedChecksum,
            int expectedByteCount
    ) {

        return matchesRecordContext(record, context)

                && CONTENT_FORMAT.equals(
                record.get("contentFormat")
        )

                && CHARACTER_SET.equals(
                record.get("characterSet")
        )

                && CHARACTER_SET.equals(
                record.get("format")
        )

                && intValue(record, "byteCount")
                == expectedByteCount

                && expectedChecksum.equals(
                record.get("expectedChecksum")
        )

                && expectedChecksum.equals(
                record.get("observedChecksum")
        )

                && expectedChecksum.equals(
                record.get("observedLabel")
        )

                && CHECKSUM_ALGORITHM.equals(
                record.get("checksumAlgorithm")
        )

                && "COMPLETE".equals(
                record.get("status")
        )

                && "FICTIONAL_INTEGRITY_RECORD".equals(
                record.get("recordType")
        );
    }

    // ==================================================
    // SHARED RECORD CONTEXT
    // ==================================================

    private boolean matchesRecordContext(
            Map<String, Object> record,
            Map<String, Object> context
    ) {

        return context.get("archiveId")
                .equals(record.get("archiveId"))

                && context.get("sessionReference")
                .equals(record.get("sessionReference"))

                && context.get("messageId")
                .equals(record.get("messageId"));
    }

    private void validateBlockContext(
            Map<String, Object> record,
            Map<String, Object> context
    ) {

        if (!matchesRecordContext(record, context)) {

            throw new IllegalStateException(
                    "Presentation record context mismatch."
            );
        }
    }

    // ==================================================
    // EXPECTED MESSAGE METADATA
    // ==================================================

    private void validateExpectedMessageMetadata(
            Map<String, Object> metadata,
            Map<String, Object> context
    ) {

        requireField(
                metadata,
                "expectedChecksum",
                stringValue(context, "messageChecksum")
        );

        requireIntegerField(
                metadata,
                "expectedByteCount",
                intValue(context, "messageByteCount")
        );

        requireField(
                metadata,
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );
    }

    // ==================================================
    // COMPLETE DECODED MESSAGE VALIDATION
    // ==================================================

    private void validateDecodedMessage(
            OSIVaultDataset dataset,
            Map<String, Object> context,
            String decodedText,
            int decodedByteCount
    ) {

        String originalMessage =
                dataset.requireResource("original-message");

        if (!originalMessage.equals(decodedText)) {

            throw new IllegalStateException(
                    "Decoded message differs from dataset."
            );
        }

        if (decodedByteCount != byteLength(decodedText)
                || decodedByteCount
                != intValue(context, "messageByteCount")) {

            throw new IllegalStateException(
                    "Decoded message byte count mismatch."
            );
        }

        if (!checksum(decodedText).equals(
                context.get("messageChecksum")
        )) {

            throw new IllegalStateException(
                    "Decoded message checksum mismatch."
            );
        }
    }

    // ==================================================
    // VERIFIED DECODED BLOCK VALIDATION
    // ==================================================

    private void validateDecodedBlocks(
            Map<String, Object> payload,
            Map<String, Object> context,
            String expectedText
    ) {

        List<Map<String, Object>> blocks =
                requireRecords(
                        payload,
                        "decodedBlocks"
                );

        if (blocks.size() != ENCODED_BLOCK_COUNT) {

            throw new IllegalStateException(
                    "Invalid verified decoded block count."
            );
        }

        recordIds(blocks);

        StringBuilder reconstructed =
                new StringBuilder();

        int expectedOffset = 0;

        for (int index = 0;
             index < blocks.size();
             index++) {

            Map<String, Object> block =
                    blocks.get(index);

            validateBlockContext(
                    block,
                    context
            );

            requireField(
                    block,
                    "recordType",
                    "FICTIONAL_ENCODED_BLOCK"
            );

            requireField(
                    block,
                    "format",
                    ENCODING
            );

            requireField(
                    block,
                    "characterSet",
                    CHARACTER_SET
            );

            requireField(
                    block,
                    "checksumAlgorithm",
                    CHECKSUM_ALGORITHM
            );

            requireIntegerField(
                    block,
                    "position",
                    index + 1
            );

            requireIntegerField(
                    block,
                    "byteOffset",
                    expectedOffset
            );

            String encoded =
                    artifactCodec.requireString(
                            block,
                            "content"
                    );

            requireIntegerField(
                    block,
                    "encodedLength",
                    encoded.length()
            );

            byte[] bytes =
                    decodeBase64(encoded);

            if (bytes.length == 0) {

                throw new IllegalStateException(
                        "Verified block must not be empty."
                );
            }

            String decoded =
                    decodeUtf8(bytes);

            requireField(
                    block,
                    "decodedText",
                    decoded
            );

            requireIntegerField(
                    block,
                    "byteCount",
                    bytes.length
            );

            requireIntegerField(
                    block,
                    "decodedByteCount",
                    bytes.length
            );

            String expectedChecksum =
                    checksum(decoded);

            requireField(
                    block,
                    "blockChecksum",
                    expectedChecksum
            );

            requireField(
                    block,
                    "decodedChecksum",
                    expectedChecksum
            );

            reconstructed.append(decoded);

            expectedOffset =
                    Math.addExact(
                            expectedOffset,
                            bytes.length
                    );
        }

        if (!expectedText.equals(
                reconstructed.toString()
        )
                || expectedOffset
                != byteLength(expectedText)) {

            throw new IllegalStateException(
                    "Verified decoded block coverage mismatch."
            );
        }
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
                    "Presentation candidate count mismatch."
            );
        }
    }

    // ==================================================
    // STRICT BASE64 DECODING
    // ==================================================

    private byte[] decodeBase64(
            String encoded
    ) {

        try {

            byte[] bytes =
                    Base64.getDecoder()
                            .decode(encoded);

            String canonical =
                    Base64.getEncoder()
                            .encodeToString(bytes);

            if (!canonical.equals(encoded)) {

                throw new IllegalStateException(
                        "Non-canonical Base64 archive block."
                );
            }

            return bytes;

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    "Invalid educational Base64 archive block.",
                    exception
            );
        }
    }

    // ==================================================
    // STRICT UTF-8 DECODING
    // ==================================================

    private String decodeUtf8(
            byte[] bytes
    ) {

        try {

            return StandardCharsets.UTF_8
                    .newDecoder()
                    .onMalformedInput(
                            CodingErrorAction.REPORT
                    )
                    .onUnmappableCharacter(
                            CodingErrorAction.REPORT
                    )
                    .decode(
                            ByteBuffer.wrap(bytes)
                    )
                    .toString();

        } catch (CharacterCodingException exception) {

            throw new IllegalStateException(
                    "Invalid UTF-8 archive block.",
                    exception
            );
        }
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

        // Preserve valid whitespace-only decoded fragments.

        String actual =
                stringValue(record, field);

        if (!expected.equals(actual)) {

            throw new IllegalStateException(
                    "Presentation field mismatch: "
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
                    "Presentation integer field mismatch: "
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
                    "Missing presentation artifact records: "
                            + field
            );
        }

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (Object item : source) {

            if (!(item instanceof Map<?, ?> rawRecord)) {

                throw new IllegalStateException(
                        "Invalid presentation artifact record."
                );
            }

            Map<String, Object> record =
                    new LinkedHashMap<>();

            for (var entry : rawRecord.entrySet()) {

                if (!(entry.getKey() instanceof String key)
                        || key.isBlank()
                        || entry.getValue() == null) {

                    throw new IllegalStateException(
                            "Invalid presentation artifact field."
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
}
