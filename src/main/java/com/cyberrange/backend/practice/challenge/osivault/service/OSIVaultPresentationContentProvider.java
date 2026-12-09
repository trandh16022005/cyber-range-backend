package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultPresentationContentProvider
        extends OSIVaultAbstractContentProvider {

    private static final int FORMAT_CANDIDATE_COUNT = 6;
    private static final int ENCODED_BLOCK_COUNT = 5;
    private static final int INTEGRITY_CANDIDATE_COUNT = 5;

    private static final String CHECKSUM_ALGORITHM = "SHA-256";
    private static final String RECORD_ENCODING = "BASE64";
    private static final String CHARACTER_SET = "UTF-8";
    private static final String CONTENT_FORMAT = "text/plain";

    public OSIVaultPresentationContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.PRESENTATION;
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

        validatePresentationContext(
                dataset,
                parentPayload
        );

        return switch (mission.sequence()) {

            case 1 -> formatIdentification(
                    dataset,
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 2 -> encodingReconstruction(
                    dataset,
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 3 -> integrityRecovery(
                    dataset,
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            default -> throw new IllegalArgumentException(
                    "Unknown presentation mission."
            );
        };
    }

    // ==================================================
    // L6-M1: DATA FORMAT IDENTIFICATION
    // ==================================================

    private OSIVaultMissionContent formatIdentification(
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

        String sessionReference =
                artifactCodec.requireString(
                        payload,
                        "sessionReference"
                );

        String checkpointChecksum =
                artifactCodec.requireString(
                        payload,
                        "checkpointChecksum"
                );

        String messageId =
                dataset.requireResource("message-id");

        String contentFormat =
                dataset.requireResource("content-format");

        String characterSet =
                dataset.requireResource("character-set");

        String encoding =
                dataset.requireResource("content-encoding");

        validateSupportedFormat(
                contentFormat,
                characterSet,
                encoding
        );

        String message =
                requireOriginalMessage(dataset, payload);

        String messageChecksum =
                checksum(message);

        int messageByteCount =
                byteLength(message);

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        // Correct presentation descriptor.

        candidates.add(
                formatRecord(
                        archiveId,
                        sessionReference,
                        messageId,
                        checkpointChecksum,
                        contentFormat,
                        characterSet,
                        encoding,
                        "ENCODING",
                        messageByteCount,
                        messageChecksum
                )
        );

        // Unrelated archive.

        candidates.add(
                formatRecord(
                        archiveId + "-OTHER",
                        sessionReference,
                        messageId,
                        checkpointChecksum,
                        contentFormat,
                        characterSet,
                        encoding,
                        "ENCODING",
                        messageByteCount,
                        messageChecksum
                )
        );

        // Unrelated message.

        candidates.add(
                formatRecord(
                        archiveId,
                        sessionReference,
                        messageId + "-OTHER",
                        checkpointChecksum,
                        contentFormat,
                        characterSet,
                        encoding,
                        "ENCODING",
                        messageByteCount,
                        messageChecksum
                )
        );

        // Incorrect character set.

        candidates.add(
                formatRecord(
                        archiveId,
                        sessionReference,
                        messageId,
                        checkpointChecksum,
                        contentFormat,
                        "UTF-16",
                        encoding,
                        "ENCODING",
                        messageByteCount,
                        messageChecksum
                )
        );

        // Incorrect representation.

        candidates.add(
                formatRecord(
                        archiveId,
                        sessionReference,
                        messageId,
                        checkpointChecksum,
                        contentFormat,
                        characterSet,
                        "HEX",
                        "ENCODING",
                        messageByteCount,
                        messageChecksum
                )
        );

        // Incorrect checkpoint and operation.

        candidates.add(
                formatRecord(
                        archiveId,
                        sessionReference,
                        messageId,
                        checksum(checkpointChecksum + "-OTHER"),
                        "application/octet-stream",
                        characterSet,
                        "GZIP",
                        "COMPRESSION",
                        messageByteCount,
                        messageChecksum
                )
        );

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "FORMAT",
                        random
                );

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put("sourceArtifactId", parent.id());
        metadata.put("archiveId", archiveId);
        metadata.put("sessionReference", sessionReference);
        metadata.put("messageId", messageId);
        metadata.put("checkpointChecksum", checkpointChecksum);
        metadata.put("referenceFormat", contentFormat);
        metadata.put("referenceCharacterSet", characterSet);
        metadata.put("referenceEncoding", encoding);
        metadata.put("requiredOperation", "ENCODING");
        metadata.put("expectedByteCount", messageByteCount);
        metadata.put("expectedChecksum", messageChecksum);
        metadata.put("checksumAlgorithm", CHECKSUM_ALGORITHM);
        metadata.put("candidateCount", FORMAT_CANDIDATE_COUNT);
        metadata.put("simulation", true);

        return content(
                mission,
                """
                Examine the fictional presentation descriptors.

                Identify the descriptor associated with
                the verified archive, session, message,
                and recovery checkpoint.

                Determine the correct content format,
                character set, and representation method.

                Select exactly one matching descriptor.

                Encoding changes data representation.
                It does not provide confidentiality.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                records,
                metadata
        );
    }

    // ==================================================
    // L6-M2: ENCODING RECONSTRUCTION
    // ==================================================

    private OSIVaultMissionContent encodingReconstruction(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload,
            Random random
    ) {

        validateFormatMetadata(
                dataset,
                payload
        );

        String archiveId =
                artifactCodec.requireString(
                        payload,
                        "archiveId"
                );

        String sessionReference =
                artifactCodec.requireString(
                        payload,
                        "sessionReference"
                );

        String messageId =
                artifactCodec.requireString(
                        payload,
                        "messageId"
                );

        String contentFormat =
                artifactCodec.requireString(
                        payload,
                        "contentFormat"
                );

        String characterSet =
                artifactCodec.requireString(
                        payload,
                        "characterSet"
                );

        String encoding =
                artifactCodec.requireString(
                        payload,
                        "encoding"
                );

        String message =
                requireOriginalMessage(
                        dataset,
                        payload
                );

        List<String> blocks =
                splitMessage(message);

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        int byteOffset = 0;

        for (int index = 0;
             index < blocks.size();
             index++) {

            String block =
                    blocks.get(index);

            byte[] bytes =
                    block.getBytes(
                            StandardCharsets.UTF_8
                    );

            String encoded =
                    Base64.getEncoder()
                            .encodeToString(bytes);

            Map<String, Object> record =
                    new LinkedHashMap<>();

            record.put("archiveId", archiveId);
            record.put("sessionReference", sessionReference);
            record.put("messageId", messageId);
            record.put("position", index + 1);
            record.put("byteOffset", byteOffset);
            record.put("byteCount", bytes.length);
            record.put("format", encoding);
            record.put("characterSet", characterSet);
            record.put("content", encoded);
            record.put("encodedLength", encoded.length());
            record.put("blockChecksum", checksum(block));
            record.put("checksumAlgorithm", CHECKSUM_ALGORITHM);
            record.put("recordType", "FICTIONAL_ENCODED_BLOCK");

            candidates.add(
                    Map.copyOf(record)
            );

            byteOffset += bytes.length;
        }

        if (byteOffset != byteLength(message)) {

            throw new IllegalStateException(
                    "Encoded block byte coverage mismatch."
            );
        }

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "ENCODED-BLOCK",
                        random
                );

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put("sourceArtifactId", parent.id());
        metadata.put("archiveId", archiveId);
        metadata.put("sessionReference", sessionReference);
        metadata.put("messageId", messageId);
        metadata.put("contentFormat", contentFormat);
        metadata.put("characterSet", characterSet);
        metadata.put("encoding", encoding);
        metadata.put("blockCount", ENCODED_BLOCK_COUNT);
        metadata.put("expectedByteCount", byteLength(message));
        metadata.put("expectedChecksum", checksum(message));
        metadata.put("checksumAlgorithm", CHECKSUM_ALGORITHM);
        metadata.put("separator", "");
        metadata.put("preserveWhitespace", true);
        metadata.put("simulation", true);

        return content(
                mission,
                """
                Recover the fictional encoded message.

                Examine all five encoded blocks and
                determine their original position.

                Decode each Base64 block independently
                using the UTF-8 character set.

                Reconstruct the complete message by
                joining the decoded blocks in ascending
                position order.

                Do not insert additional separators.

                Preserve every original space, newline,
                punctuation mark, and character case.

                Submit the complete reconstructed text.
                """,
                OSIVaultInteractionType.TEXT_RECONSTRUCTION,
                records,
                metadata
        );
    }

    // ==================================================
    // L6-M3: DATA INTEGRITY RECOVERY
    // ==================================================

    private OSIVaultMissionContent integrityRecovery(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload,
            Random random
    ) {

        validateFormatMetadata(
                dataset,
                payload
        );

        String archiveId =
                artifactCodec.requireString(
                        payload,
                        "archiveId"
                );

        String sessionReference =
                artifactCodec.requireString(
                        payload,
                        "sessionReference"
                );

        String messageId =
                artifactCodec.requireString(
                        payload,
                        "messageId"
                );

        String contentFormat =
                artifactCodec.requireString(
                        payload,
                        "contentFormat"
                );

        String characterSet =
                artifactCodec.requireString(
                        payload,
                        "characterSet"
                );

        String decodedText =
                artifactCodec.requireString(
                        payload,
                        "decodedText"
                );

        String expectedMessage =
                requireOriginalMessage(
                        dataset,
                        payload
                );

        if (!expectedMessage.equals(decodedText)) {

            throw new IllegalStateException(
                    "Decoded message differs from archive data."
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

        requireIntegerField(
                payload,
                "decodedByteCount",
                decodedByteCount
        );

        requireIntegerField(
                payload,
                "blockCount",
                ENCODED_BLOCK_COUNT
        );

        String modifiedText =
                decodedText + "\nUNVERIFIED";

        String truncatedText =
                decodedText.substring(
                        0,
                        decodedText.offsetByCodePoints(
                                0,
                                decodedText.codePointCount(
                                        0,
                                        decodedText.length()
                                ) - 1
                        )
                );

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        // Correct decoded message integrity.

        candidates.add(
                integrityRecord(
                        archiveId,
                        sessionReference,
                        messageId,
                        contentFormat,
                        characterSet,
                        decodedByteCount,
                        decodedChecksum,
                        decodedChecksum,
                        "COMPLETE"
                )
        );

        // Modified message.

        candidates.add(
                integrityRecord(
                        archiveId,
                        sessionReference,
                        messageId,
                        contentFormat,
                        characterSet,
                        byteLength(modifiedText),
                        decodedChecksum,
                        checksum(modifiedText),
                        "COMPLETE"
                )
        );

        // Truncated message.

        candidates.add(
                integrityRecord(
                        archiveId,
                        sessionReference,
                        messageId,
                        contentFormat,
                        characterSet,
                        byteLength(truncatedText),
                        decodedChecksum,
                        checksum(truncatedText),
                        "INCOMPLETE"
                )
        );

        // Incorrect character representation.

        candidates.add(
                integrityRecord(
                        archiveId,
                        sessionReference,
                        messageId,
                        contentFormat,
                        "UTF-16",
                        decodedByteCount,
                        decodedChecksum,
                        decodedChecksum,
                        "COMPLETE"
                )
        );

        // Unrelated message identity.

        candidates.add(
                integrityRecord(
                        archiveId,
                        sessionReference,
                        messageId + "-OTHER",
                        contentFormat,
                        characterSet,
                        decodedByteCount,
                        decodedChecksum,
                        decodedChecksum,
                        "COMPLETE"
                )
        );

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "INTEGRITY",
                        random
                );

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put("sourceArtifactId", parent.id());
        metadata.put("archiveId", archiveId);
        metadata.put("sessionReference", sessionReference);
        metadata.put("messageId", messageId);
        metadata.put("referenceFormat", contentFormat);
        metadata.put("referenceCharacterSet", characterSet);
        metadata.put("referenceLabel", decodedChecksum);
        metadata.put("expectedChecksum", decodedChecksum);
        metadata.put("expectedByteCount", decodedByteCount);
        metadata.put("checksumAlgorithm", CHECKSUM_ALGORITHM);
        metadata.put("requiredStatus", "COMPLETE");
        metadata.put("candidateCount", INTEGRITY_CANDIDATE_COUNT);
        metadata.put("simulation", true);

        return content(
                mission,
                """
                Verify the recovered fictional message.

                Examine the integrity records associated
                with the decoded archive content.

                Compare the archive identity, session,
                message identifier, character set,
                byte count, and SHA-256 checksum.

                Select the complete record whose
                expected and observed checksums match
                the verified recovery metadata.

                Exclude modified, truncated, incorrectly
                formatted, and unrelated records.

                The verified decoded message will become
                the input for the Application Layer.
                """,
                OSIVaultInteractionType.INTEGRITY_VERIFICATION,
                records,
                metadata
        );
    }

    // ==================================================
    // PRESENTATION FORMAT RECORD
    // ==================================================

    private Map<String, Object> formatRecord(
            String archiveId,
            String sessionReference,
            String messageId,
            String checkpointChecksum,
            String contentFormat,
            String characterSet,
            String encoding,
            String operation,
            int byteCount,
            String messageChecksum
    ) {

        return OSIVaultContentSupport.record(
                "archiveId", archiveId,
                "sessionReference", sessionReference,
                "messageId", messageId,
                "checkpointChecksum", checkpointChecksum,
                "contentFormat", contentFormat,
                "characterSet", characterSet,
                "encoding", encoding,
                "operation", operation,
                "byteCount", byteCount,
                "messageChecksum", messageChecksum,
                "checksumAlgorithm", CHECKSUM_ALGORITHM,
                "recordType", "FICTIONAL_FORMAT_DESCRIPTOR"
        );
    }

    // ==================================================
    // PRESENTATION INTEGRITY RECORD
    // ==================================================

    private Map<String, Object> integrityRecord(
            String archiveId,
            String sessionReference,
            String messageId,
            String contentFormat,
            String characterSet,
            int byteCount,
            String expectedChecksum,
            String observedChecksum,
            String status
    ) {

        return OSIVaultContentSupport.record(
                "archiveId", archiveId,
                "sessionReference", sessionReference,
                "messageId", messageId,
                "contentFormat", contentFormat,
                "format", characterSet,
                "characterSet", characterSet,
                "byteCount", byteCount,
                "expectedChecksum", expectedChecksum,
                "observedChecksum", observedChecksum,
                "observedLabel", observedChecksum,
                "checksumAlgorithm", CHECKSUM_ALGORITHM,
                "status", status,
                "recordType", "FICTIONAL_INTEGRITY_RECORD"
        );
    }

    // ==================================================
    // SHARED PRESENTATION CONTEXT VALIDATION
    // ==================================================

    private void validatePresentationContext(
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

        requireField(
                payload,
                "sessionReference",
                dataset.requireResource(
                        "session-reference"
                )
        );

        requireField(
                payload,
                "protocol",
                dataset.requireResource(
                        "session-protocol"
                )
        );

        requireField(
                payload,
                "recoveryState",
                "READY"
        );

        String expectedCheckpoint =
                "CP-" + dataset.requireResource(
                        "recovery-reference"
                );

        requireField(
                payload,
                "checkpointReference",
                expectedCheckpoint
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
                buildExpectedManifest(payload);

        if (!expectedManifest.equals(stream)
                || !stream.equals(sessionPayload)) {

            throw new IllegalStateException(
                    "Presentation source manifest mismatch."
            );
        }

        String streamChecksum =
                checksum(stream);

        requireField(
                payload,
                "streamChecksum",
                streamChecksum
        );

        requireField(
                payload,
                "sessionPayloadChecksum",
                checksum(sessionPayload)
        );

        requireIntegerField(
                payload,
                "byteCount",
                byteLength(stream)
        );

        requireIntegerField(
                payload,
                "sessionPayloadByteCount",
                byteLength(sessionPayload)
        );

        String sessionReference =
                artifactCodec.requireString(
                        payload,
                        "sessionReference"
                );

        String expectedCheckpointChecksum =
                checksum(
                        sessionReference
                                + "\n"
                                + expectedCheckpoint
                                + "\n"
                                + streamChecksum
                );

        requireField(
                payload,
                "checkpointChecksum",
                expectedCheckpointChecksum
        );
    }

    // ==================================================
    // VERIFIED FORMAT METADATA VALIDATION
    // ==================================================

    private void validateFormatMetadata(
            OSIVaultDataset dataset,
            Map<String, Object> payload
    ) {

        String message =
                requireOriginalMessage(
                        dataset,
                        payload
                );

        String contentFormat =
                dataset.requireResource(
                        "content-format"
                );

        String characterSet =
                dataset.requireResource(
                        "character-set"
                );

        String encoding =
                dataset.requireResource(
                        "content-encoding"
                );

        validateSupportedFormat(
                contentFormat,
                characterSet,
                encoding
        );

        requireField(
                payload,
                "messageId",
                dataset.requireResource("message-id")
        );

        requireField(
                payload,
                "contentFormat",
                contentFormat
        );

        requireField(
                payload,
                "characterSet",
                characterSet
        );

        requireField(
                payload,
                "encoding",
                encoding
        );

        requireField(
                payload,
                "operation",
                "ENCODING"
        );

        requireField(
                payload,
                "messageChecksum",
                checksum(message)
        );

        requireIntegerField(
                payload,
                "messageByteCount",
                byteLength(message)
        );

        requireField(
                payload,
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );
    }

    // ==================================================
    // DATASET MESSAGE RESOLUTION
    // ==================================================

    private String requireOriginalMessage(
            OSIVaultDataset dataset,
            Map<String, Object> payload
    ) {

        String archiveId =
                artifactCodec.requireString(
                        payload,
                        "archiveId"
                );

        String checkpointReference =
                artifactCodec.requireString(
                        payload,
                        "checkpointReference"
                );

        String recoveryReference =
                dataset.requireResource(
                        "recovery-reference"
                );

        if (!archiveId.equals(
                dataset.requireResource("archive-id")
        )) {

            throw new IllegalStateException(
                    "Message archive reference mismatch."
            );
        }

        if (!checkpointReference.equals(
                "CP-" + recoveryReference
        )) {

            throw new IllegalStateException(
                    "Message checkpoint reference mismatch."
            );
        }

        String message =
                dataset.requireResource(
                        "original-message"
                );

        if (message.isBlank()
                || !message.contains(archiveId)
                || !message.contains(recoveryReference)) {

            throw new IllegalStateException(
                    "Dataset message reference mismatch."
            );
        }

        return message;
    }

    // ==================================================
    // SUPPORTED FORMAT VALIDATION
    // ==================================================

    private void validateSupportedFormat(
            String contentFormat,
            String characterSet,
            String encoding
    ) {

        if (!CONTENT_FORMAT.equals(contentFormat)
                || !CHARACTER_SET.equals(characterSet)
                || !RECORD_ENCODING.equals(encoding)) {

            throw new IllegalStateException(
                    "Unsupported presentation format."
            );
        }
    }

    // ==================================================
    // UNICODE-SAFE MESSAGE FRAGMENTATION
    // ==================================================

    private List<String> splitMessage(
            String message
    ) {

        int codePointCount =
                message.codePointCount(
                        0,
                        message.length()
                );

        if (codePointCount < ENCODED_BLOCK_COUNT) {

            throw new IllegalStateException(
                    "Message is too short for fragmentation."
            );
        }

        List<String> blocks =
                new ArrayList<>();

        int baseSize =
                codePointCount / ENCODED_BLOCK_COUNT;

        int remainder =
                codePointCount % ENCODED_BLOCK_COUNT;

        int start = 0;

        for (int index = 0;
             index < ENCODED_BLOCK_COUNT;
             index++) {

            int blockSize =
                    baseSize
                            + (index < remainder ? 1 : 0);

            int end =
                    message.offsetByCodePoints(
                            start,
                            blockSize
                    );

            blocks.add(
                    message.substring(start, end)
            );

            start = end;
        }

        if (start != message.length()
                || !String.join("", blocks)
                .equals(message)) {

            throw new IllegalStateException(
                    "Message fragmentation mismatch."
            );
        }

        return List.copyOf(blocks);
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
                artifactCodec.requireString(
                        record,
                        field
                );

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
}
