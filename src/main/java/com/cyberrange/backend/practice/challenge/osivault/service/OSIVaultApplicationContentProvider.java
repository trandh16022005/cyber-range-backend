package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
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
import java.util.Random;

@Component
public class OSIVaultApplicationContentProvider
        extends OSIVaultAbstractContentProvider {

    private static final int PROTOCOL_CANDIDATE_COUNT = 6;
    private static final int MESSAGE_FRAGMENT_COUNT = 7;
    private static final int VERIFICATION_CANDIDATE_COUNT = 6;

    private static final String APPLICATION_PROTOCOL =
            "AETHER/1.0";

    private static final String CHECKSUM_ALGORITHM =
            "SHA-256";

    private static final String CONTENT_FORMAT =
            "text/plain";

    private static final String CHARACTER_SET =
            "UTF-8";

    public OSIVaultApplicationContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.APPLICATION;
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

        Map<String, Object> context =
                requireApplicationContext(
                        dataset,
                        parentPayload
                );

        if (mission.sequence() > 1) {

            validateMessageStructure(
                    parentPayload,
                    context
            );
        }

        return switch (mission.sequence()) {

            case 1 -> protocolInvestigation(
                    mission,
                    parentArtifact,
                    context,
                    random
            );

            case 2 -> messageReconstruction(
                    mission,
                    parentArtifact,
                    context,
                    random
            );

            case 3 -> messageVerification(
                    mission,
                    parentArtifact,
                    parentPayload,
                    context,
                    random
            );

            default -> throw new IllegalArgumentException(
                    "Unknown application mission."
            );
        };
    }

    // ==================================================
    // L7-M1: PROTOCOL INVESTIGATION
    // ==================================================

    private OSIVaultMissionContent protocolInvestigation(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> context,
            Random random
    ) {

        Map<String, Object> verifiedHeader =
                buildMessageHeader(context);

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        // Correct application message header.

        candidates.add(
                protocolRecord(verifiedHeader)
        );

        // Unrelated archive.

        candidates.add(
                protocolRecord(
                        replaceField(
                                verifiedHeader,
                                "archiveId",
                                stringValue(
                                        context,
                                        "archiveId"
                                ) + "-OTHER"
                        )
                )
        );

        // Unrelated message identifier.

        candidates.add(
                protocolRecord(
                        replaceField(
                                verifiedHeader,
                                "messageId",
                                stringValue(
                                        context,
                                        "messageId"
                                ) + "-OTHER"
                        )
                )
        );

        // Unrelated session.

        candidates.add(
                protocolRecord(
                        replaceField(
                                verifiedHeader,
                                "sessionReference",
                                stringValue(
                                        context,
                                        "sessionReference"
                                ) + "-OTHER"
                        )
                )
        );

        // Unsupported fictional protocol version.

        candidates.add(
                protocolRecord(
                        replaceField(
                                verifiedHeader,
                                "protocol",
                                "AETHER/2.0"
                        )
                )
        );

        // Incorrect message integrity.

        candidates.add(
                protocolRecord(
                        replaceField(
                                verifiedHeader,
                                "messageIntegrity",
                                checksum(
                                        stringValue(
                                                context,
                                                "decodedText"
                                        ) + "\nUNVERIFIED"
                                )
                        )
                )
        );

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "HEADER",
                        random
                );

        Map<String, Object> metadata =
                buildReferenceMetadata(
                        parent,
                        context
                );

        metadata.put(
                "candidateCount",
                PROTOCOL_CANDIDATE_COUNT
        );

        metadata.put(
                "requiredRecordType",
                "FICTIONAL_APPLICATION_HEADER"
        );

        metadata.put(
                "requiredStatus",
                "COMPLETE"
        );

        return content(
                mission,
                """
                Examine the fictional AETHER/1.0
                application message headers.

                Correlate the archive identifier,
                transmission identifier, session reference,
                message identifier, origin and destination.

                Verify the content format, character set,
                body byte count and SHA-256 checksum.

                Select exactly one header consistent
                with the verified Presentation Layer
                artifact and recovery metadata.

                All records belong to an educational
                simulation of an application protocol.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                records,
                metadata
        );
    }

    // ==================================================
    // L7-M2: MESSAGE RECONSTRUCTION
    // ==================================================

    private OSIVaultMissionContent messageReconstruction(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> context,
            Random random
    ) {

        String message =
                stringValue(
                        context,
                        "decodedText"
                );

        List<String> fragments =
                splitMessage(message);

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        int byteOffset = 0;

        for (int index = 0;
             index < fragments.size();
             index++) {

            String fragment =
                    fragments.get(index);

            int fragmentByteCount =
                    byteLength(fragment);

            Map<String, Object> record =
                    new LinkedHashMap<>();

            record.put(
                    "archiveId",
                    context.get("archiveId")
            );

            record.put(
                    "transmissionId",
                    context.get("transmissionId")
            );

            record.put(
                    "sessionReference",
                    context.get("sessionReference")
            );

            record.put(
                    "messageId",
                    context.get("messageId")
            );

            record.put(
                    "protocol",
                    APPLICATION_PROTOCOL
            );

            record.put(
                    "position",
                    index + 1
            );

            record.put(
                    "byteOffset",
                    byteOffset
            );

            record.put(
                    "byteCount",
                    fragmentByteCount
            );

            record.put(
                    "text",
                    fragment
            );

            record.put(
                    "fragmentChecksum",
                    checksum(fragment)
            );

            record.put(
                    "checksumAlgorithm",
                    CHECKSUM_ALGORITHM
            );

            record.put(
                    "characterSet",
                    CHARACTER_SET
            );

            record.put(
                    "recordType",
                    "FICTIONAL_MESSAGE_FRAGMENT"
            );

            candidates.add(
                    Map.copyOf(record)
            );

            byteOffset =
                    Math.addExact(
                            byteOffset,
                            fragmentByteCount
                    );
        }

        if (byteOffset != byteLength(message)) {

            throw new IllegalStateException(
                    "Application fragment coverage mismatch."
            );
        }

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "MESSAGE-PART",
                        random
                );

        Map<String, Object> metadata =
                buildReferenceMetadata(
                        parent,
                        context
                );

        metadata.put(
                "fragmentCount",
                MESSAGE_FRAGMENT_COUNT
        );

        metadata.put(
                "separator",
                ""
        );

        metadata.put(
                "preserveWhitespace",
                true
        );

        metadata.put(
                "requiredRecordType",
                "FICTIONAL_MESSAGE_FRAGMENT"
        );

        return content(
                mission,
                """
                Reconstruct the fictional application
                message from seven archived fragments.

                Correlate each fragment with the verified
                archive, transmission, session and message.

                Examine the documented position,
                byte offset and fragment byte count.

                Arrange all fragments in their original
                ascending position order.

                The recovered message must preserve
                every original character, space,
                newline and punctuation mark.

                Do not insert additional separators.

                Submit the complete ordered sequence
                of fragment identifiers.
                """,
                OSIVaultInteractionType.ORDERING,
                records,
                metadata
        );
    }

    // ==================================================
    // L7-M3: MESSAGE VERIFICATION
    // ==================================================

    private OSIVaultMissionContent messageVerification(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload,
            Map<String, Object> context,
            Random random
    ) {

        String recoveredMessage =
                artifactCodec.requireString(
                        payload,
                        "recoveredMessage"
                );

        String decodedText =
                stringValue(
                        context,
                        "decodedText"
                );

        if (!decodedText.equals(recoveredMessage)) {

            throw new IllegalStateException(
                    "Recovered application message mismatch."
            );
        }

        String recoveredChecksum =
                checksum(recoveredMessage);

        int recoveredByteCount =
                byteLength(recoveredMessage);

        requireField(
                payload,
                "recoveredChecksum",
                recoveredChecksum
        );

        requireIntegerField(
                payload,
                "recoveredByteCount",
                recoveredByteCount
        );

        requireIntegerField(
                payload,
                "fragmentCount",
                MESSAGE_FRAGMENT_COUNT
        );

        validateRecoveredFragments(
                payload,
                context,
                recoveredMessage
        );

        Map<String, Object> verifiedMessage =
                buildVerificationRecord(
                        context,
                        recoveredMessage,
                        "COMPLETE"
                );

        List<Map<String, Object>> candidates =
                new ArrayList<>();

        // Correct complete message.

        candidates.add(
                verifiedMessage
        );

        // Incorrect origin.

        candidates.add(
                replaceField(
                        verifiedMessage,
                        "origin",
                        "NEXUS-02"
                )
        );

        // Incorrect message identifier.

        candidates.add(
                replaceField(
                        verifiedMessage,
                        "messageId",
                        stringValue(
                                context,
                                "messageId"
                        ) + "-OTHER"
                )
        );

        // Modified message body.

        candidates.add(
                buildVerificationRecord(
                        context,
                        recoveredMessage + "\nUNVERIFIED",
                        "COMPLETE"
                )
        );

        // Truncated message body.

        int codePointCount =
                recoveredMessage.codePointCount(
                        0,
                        recoveredMessage.length()
                );

        String truncatedMessage =
                recoveredMessage.substring(
                        0,
                        recoveredMessage.offsetByCodePoints(
                                0,
                                codePointCount - 1
                        )
                );

        candidates.add(
                buildVerificationRecord(
                        context,
                        truncatedMessage,
                        "INCOMPLETE"
                )
        );

        // Incorrect character representation.

        candidates.add(
                replaceField(
                        verifiedMessage,
                        "characterSet",
                        "UTF-16"
                )
        );

        List<Map<String, Object>> records =
                assignIdentifiers(
                        candidates,
                        "MESSAGE",
                        random
                );

        Map<String, Object> metadata =
                buildReferenceMetadata(
                        parent,
                        context
                );

        metadata.put(
                "referenceOrigin",
                context.get("originStation")
        );

        metadata.put(
                "referenceIntegrity",
                recoveredChecksum
        );

        metadata.put(
                "expectedChecksum",
                recoveredChecksum
        );

        metadata.put(
                "expectedByteCount",
                recoveredByteCount
        );

        metadata.put(
                "requiredStatus",
                "COMPLETE"
        );

        metadata.put(
                "candidateCount",
                VERIFICATION_CANDIDATE_COUNT
        );

        metadata.put(
                "requiredRecordType",
                "FICTIONAL_APPLICATION_MESSAGE"
        );

        return content(
                mission,
                """
                Perform the final application message
                verification for Operation Last Signal.

                Compare the archived message candidates
                with the verified recovery metadata.

                Verify the archive, transmission,
                session, message identifier, origin,
                destination and protocol.

                Examine the content format, character set,
                body byte count and SHA-256 checksum.

                Exclude modified, truncated, incorrectly
                formatted and unrelated messages.

                Select exactly one complete message
                consistent with the verified artifact chain.

                Successful verification will produce
                the ORIGINAL_MESSAGE artifact required
                for the Final Vault.
                """,
                OSIVaultInteractionType.INTEGRITY_VERIFICATION,
                records,
                metadata
        );
    }

    // ==================================================
    // APPLICATION CONTEXT VALIDATION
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

        String checkpointReference =
                "CP-" + recoveryReference;

        String conversationId =
                "CONV-" + transmissionId;

        requireField(
                payload,
                "archiveId",
                archiveId
        );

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

        requireField(
                payload,
                "channelId",
                channelId
        );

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

        // Preserve the Session Layer protocol separately
        // from the Application Layer protocol.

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
                5
        );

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

        String decodedText =
                artifactCodec.requireString(
                        payload,
                        "decodedText"
                );

        String originalMessage =
                dataset.requireResource(
                        "original-message"
                );

        if (!originalMessage.equals(decodedText)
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

        Map<String, Object> context =
                new LinkedHashMap<>(payload);

        context.put(
                "sessionProtocol",
                sessionProtocol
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
    // APPLICATION MESSAGE HEADER
    // ==================================================

    private Map<String, Object> buildMessageHeader(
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
    // VERIFIED MESSAGE STRUCTURE
    // ==================================================

    private void validateMessageStructure(
            Map<String, Object> payload,
            Map<String, Object> context
    ) {

        requireField(
                payload,
                "applicationProtocol",
                APPLICATION_PROTOCOL
        );

        requireField(
                payload,
                "sessionProtocol",
                stringValue(
                        context,
                        "protocol"
                )
        );

        requireField(
                payload,
                "messageIntegrity",
                stringValue(
                        context,
                        "decodedChecksum"
                )
        );

        Map<String, Object> structure =
                artifactCodec.requireObject(
                        payload,
                        "messageStructure"
                );

        Map<String, Object> expectedHeader =
                buildMessageHeader(context);

        for (var entry : expectedHeader.entrySet()) {

            String field =
                    entry.getKey();

            Object expected =
                    entry.getValue();

            if (expected instanceof Number number) {

                requireIntegerField(
                        structure,
                        field,
                        number.intValue()
                );

            } else if (!expected.equals(
                    structure.get(field)
            )) {

                throw new IllegalStateException(
                        "Application header mismatch: "
                                + field
                );
            }
        }
    }

    // ==================================================
    // PROTOCOL CANDIDATE RECORD
    // ==================================================

    private Map<String, Object> protocolRecord(
            Map<String, Object> header
    ) {

        Map<String, Object> record =
                new LinkedHashMap<>(header);

        record.put(
                "field",
                "Message Header"
        );

        record.put(
                "value",
                header.get("messageId")
        );

        record.put(
                "recordType",
                "FICTIONAL_APPLICATION_HEADER"
        );

        return Map.copyOf(record);
    }

    // ==================================================
    // MESSAGE VERIFICATION RECORD
    // ==================================================

    private Map<String, Object> buildVerificationRecord(
            Map<String, Object> context,
            String message,
            String status
    ) {

        Map<String, Object> record =
                new LinkedHashMap<>(
                        buildMessageHeader(context)
                );

        String observedChecksum =
                checksum(message);

        record.put(
                "body",
                message
        );

        record.put(
                "bodyByteCount",
                byteLength(message)
        );

        record.put(
                "expectedChecksum",
                context.get("decodedChecksum")
        );

        record.put(
                "observedChecksum",
                observedChecksum
        );

        record.put(
                "integrityLabel",
                observedChecksum
        );

        record.put(
                "status",
                status
        );

        record.put(
                "recordType",
                "FICTIONAL_APPLICATION_MESSAGE"
        );

        return Map.copyOf(record);
    }

    // ==================================================
    // SHARED REFERENCE METADATA
    // ==================================================

    private Map<String, Object> buildReferenceMetadata(
            OSIVaultArtifact parent,
            Map<String, Object> context
    ) {

        Map<String, Object> metadata =
                new LinkedHashMap<>(
                        buildMessageHeader(context)
                );

        metadata.put(
                "sourceArtifactId",
                parent.id()
        );

        metadata.put(
                "originStation",
                context.get("originStation")
        );

        metadata.put(
                "destinationStation",
                context.get("destinationStation")
        );

        metadata.put(
                "sessionProtocol",
                context.get("protocol")
        );

        metadata.put(
                "applicationProtocol",
                APPLICATION_PROTOCOL
        );

        metadata.put(
                "referenceOrigin",
                context.get("originStation")
        );

        metadata.put(
                "referenceMessageId",
                context.get("messageId")
        );

        metadata.put(
                "referenceIntegrity",
                context.get("decodedChecksum")
        );

        metadata.put(
                "expectedChecksum",
                context.get("decodedChecksum")
        );

        metadata.put(
                "expectedByteCount",
                context.get("decodedByteCount")
        );

        metadata.put(
                "simulation",
                true
        );

        return metadata;
    }

    // ==================================================
    // VERIFIED RECOVERED FRAGMENTS
    // ==================================================

    private void validateRecoveredFragments(
            Map<String, Object> payload,
            Map<String, Object> context,
            String expectedMessage
    ) {

        Object rawFragments =
                payload.get("messageFragments");

        if (!(rawFragments instanceof List<?> fragments)
                || fragments.size()
                != MESSAGE_FRAGMENT_COUNT) {

            throw new IllegalStateException(
                    "Invalid recovered message fragments."
            );
        }

        StringBuilder reconstructed =
                new StringBuilder();

        java.util.Set<String> identifiers =
                new java.util.HashSet<>();

        int expectedOffset = 0;

        for (int index = 0;
             index < fragments.size();
             index++) {

            Object item =
                    fragments.get(index);

            if (!(item instanceof Map<?, ?> rawRecord)) {

                throw new IllegalStateException(
                        "Invalid message fragment record."
                );
            }

            Map<String, Object> record =
                    new LinkedHashMap<>();

            for (var entry : rawRecord.entrySet()) {

                if (!(entry.getKey() instanceof String key)
                        || key.isBlank()
                        || entry.getValue() == null) {

                    throw new IllegalStateException(
                            "Invalid message fragment field."
                    );
                }

                record.put(
                        key,
                        entry.getValue()
                );
            }

            String identifier =
                    artifactCodec.requireString(
                            record,
                            "id"
                    );

            if (!identifiers.add(identifier)) {

                throw new IllegalStateException(
                        "Duplicate message fragment identifier."
                );
            }

            requireField(
                    record,
                    "archiveId",
                    stringValue(context, "archiveId")
            );

            requireField(
                    record,
                    "transmissionId",
                    stringValue(context, "transmissionId")
            );

            requireField(
                    record,
                    "sessionReference",
                    stringValue(context, "sessionReference")
            );

            requireField(
                    record,
                    "messageId",
                    stringValue(context, "messageId")
            );

            requireField(
                    record,
                    "protocol",
                    APPLICATION_PROTOCOL
            );

            requireField(
                    record,
                    "characterSet",
                    CHARACTER_SET
            );

            requireField(
                    record,
                    "checksumAlgorithm",
                    CHECKSUM_ALGORITHM
            );

            requireField(
                    record,
                    "recordType",
                    "FICTIONAL_MESSAGE_FRAGMENT"
            );

            requireIntegerField(
                    record,
                    "position",
                    index + 1
            );

            requireIntegerField(
                    record,
                    "byteOffset",
                    expectedOffset
            );

            String text =
                    stringValue(record, "text");

            if (text.isEmpty()) {

                throw new IllegalStateException(
                        "Empty message fragment."
                );
            }

            int fragmentByteCount =
                    byteLength(text);

            requireIntegerField(
                    record,
                    "byteCount",
                    fragmentByteCount
            );

            requireField(
                    record,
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

        if (!expectedMessage.equals(
                reconstructed.toString()
        )
                || expectedOffset
                != byteLength(expectedMessage)) {

            throw new IllegalStateException(
                    "Recovered fragment coverage mismatch."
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

        if (codePointCount < MESSAGE_FRAGMENT_COUNT) {

            throw new IllegalStateException(
                    "Message is too short for fragmentation."
            );
        }

        List<String> fragments =
                new ArrayList<>();

        int baseSize =
                codePointCount / MESSAGE_FRAGMENT_COUNT;

        int remainder =
                codePointCount % MESSAGE_FRAGMENT_COUNT;

        int start = 0;

        for (int index = 0;
             index < MESSAGE_FRAGMENT_COUNT;
             index++) {

            int fragmentSize =
                    baseSize
                            + (index < remainder ? 1 : 0);

            int end =
                    message.offsetByCodePoints(
                            start,
                            fragmentSize
                    );

            fragments.add(
                    message.substring(start, end)
            );

            start = end;
        }

        if (start != message.length()
                || !String.join("", fragments)
                .equals(message)) {

            throw new IllegalStateException(
                    "Application fragmentation mismatch."
            );
        }

        return List.copyOf(fragments);
    }

    // ==================================================
    // CANDIDATE FIELD REPLACEMENT
    // ==================================================

    private Map<String, Object> replaceField(
            Map<String, Object> source,
            String field,
            Object value
    ) {

        Map<String, Object> record =
                new LinkedHashMap<>(source);

        record.put(field, value);

        return Map.copyOf(record);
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
    // STRING FIELD EXTRACTION
    // ==================================================

    private String stringValue(
            Map<String, Object> record,
            String field
    ) {

        Object value =
                record.get(field);

        if (!(value instanceof String text)) {

            throw new IllegalStateException(
                    "Invalid application string field: "
                            + field
            );
        }

        return text;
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
