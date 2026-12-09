package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultCrossLayerIntegrityEngine {

    private static final int TOTAL_LAYERS = 7;

    private static final int TOTAL_MISSIONS = 21;

    private static final String CHECKSUM_ALGORITHM =
            "SHA-256";

    private final OSIVaultDependencyValidator dependencyValidator;

    private final OSIVaultArtifactEngine artifactEngine;

    private final OSIVaultArtifactCodec artifactCodec;

    private final OSIVaultLayerKeyEngine layerKeyEngine;

    public OSIVaultCrossLayerIntegrityEngine(
            OSIVaultDependencyValidator dependencyValidator,
            OSIVaultArtifactEngine artifactEngine,
            OSIVaultArtifactCodec artifactCodec,
            OSIVaultLayerKeyEngine layerKeyEngine
    ) {

        this.dependencyValidator =
                Objects.requireNonNull(dependencyValidator);

        this.artifactEngine =
                Objects.requireNonNull(artifactEngine);

        this.artifactCodec =
                Objects.requireNonNull(artifactCodec);

        this.layerKeyEngine =
                Objects.requireNonNull(layerKeyEngine);
    }

    // ==================================================
    // VERIFY COMPLETE CROSS-LAYER CHAIN
    // ==================================================

    public Map<String, Object> verifyChain(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        session.requireFinalChallengeUnlocked();

        dependencyValidator.validateCompletedChain(
                session
        );

        if (session.completedMissions() != TOTAL_MISSIONS
                || session.artifacts().size() != TOTAL_MISSIONS
                || session.layerKeys().size() != TOTAL_LAYERS) {

            throw new IllegalStateException(
                    "Incomplete OSI recovery chain."
            );
        }

        // Validate every mission artifact envelope.

        for (OSIVaultArtifact artifact :
                session.orderedMissionArtifacts()) {

            if (!OSIVaultArtifactCodec.CONTENT_TYPE.equals(
                    artifact.contentType()
            )) {

                throw new IllegalStateException(
                        "Invalid mission artifact content type."
                );
            }

            artifactCodec.requirePayload(artifact);
        }

        Map<Integer, Map<String, Object>> payloads =
                new LinkedHashMap<>();

        List<Map<String, Object>> verifiedArtifacts =
                new ArrayList<>();

        for (int number = 1;
             number <= TOTAL_LAYERS;
             number++) {

            OSIVaultLayer layer =
                    OSIVaultLayer.fromNumber(number);

            OSIVaultArtifact artifact =
                    session.requireLayerArtifact(number);

            String layerKey =
                    session.requireLayerKey(number);

            if (!layerKeyEngine.verifyKey(
                    dataset,
                    layer,
                    artifact,
                    layerKey
            )) {

                throw new IllegalStateException(
                        "Layer key verification failed: "
                                + number
                );
            }

            Map<String, Object> payload =
                    artifactCodec.requirePayload(artifact);

            payloads.put(number, payload);

            verifiedArtifacts.add(
                    createArtifactReference(
                            layer,
                            artifact
                    )
            );
        }

        Map<String, Object> physical =
                payloads.get(1);

        Map<String, Object> dataLink =
                payloads.get(2);

        Map<String, Object> network =
                payloads.get(3);

        Map<String, Object> transport =
                payloads.get(4);

        Map<String, Object> sessionPayload =
                payloads.get(5);

        Map<String, Object> presentation =
                payloads.get(6);

        Map<String, Object> application =
                payloads.get(7);

        verifyPhysicalToDataLink(
                dataset,
                physical,
                dataLink
        );

        verifyDataLinkToNetwork(
                dataset,
                dataLink,
                network
        );

        verifyNetworkToTransport(
                dataset,
                network,
                transport
        );

        verifyTransportToSession(
                dataset,
                transport,
                sessionPayload
        );

        verifySessionToPresentation(
                dataset,
                sessionPayload,
                presentation
        );

        verifyPresentationToApplication(
                dataset,
                presentation,
                application
        );

        return buildVerifiedPayload(
                dataset,
                session,
                verifiedArtifacts,
                application
        );
    }

    // ==================================================
    // L1 -> L2
    // PHYSICAL TO DATA LINK
    // ==================================================

    private void verifyPhysicalToDataLink(
            OSIVaultDataset dataset,
            Map<String, Object> physical,
            Map<String, Object> dataLink
    ) {

        String bitstream =
                text(physical, "bitstream");

        require(
                bitstream.matches("[01]{72}"),
                "Invalid recovered physical bitstream."
        );

        requireNumber(physical, "bitCount", 72);

        requireNumber(physical, "byteCount", 9);

        StringBuilder decoded =
                new StringBuilder();

        StringBuilder hexadecimal =
                new StringBuilder();

        for (int offset = 0;
             offset < bitstream.length();
             offset += 8) {

            int value =
                    Integer.parseInt(
                            bitstream.substring(
                                    offset,
                                    offset + 8
                            ),
                            2
                    );

            require(
                    value <= 127,
                    "Invalid ASCII byte in physical artifact."
            );

            decoded.append((char) value);

            hexadecimal.append(
                    java.util.HexFormat.of()
                            .withUpperCase()
                            .toHexDigits((byte) value)
            );
        }

        String recoveredText =
                decoded.toString();

        require(
                recoveredText.matches("NX:[0-9]{6}"),
                "Invalid recovered archive reference."
        );

        String archiveId =
                "NX07-" + recoveredText.substring(3);

        require(
                archiveId.equals(
                        dataset.requireResource("archive-id")
                ),
                "Physical archive reference mismatch."
        );

        requireText(
                dataLink,
                "recoveredText",
                recoveredText
        );

        requireText(
                dataLink,
                "archiveId",
                archiveId
        );

        require(
                hexadecimal.toString().equalsIgnoreCase(
                        text(dataLink, "payloadHex")
                ),
                "Data link payload does not match bitstream."
        );

        requireNumber(dataLink, "frameCount", 3);

        requireNumber(dataLink, "byteCount", 9);

        requireText(
                dataLink,
                "characterSet",
                "US-ASCII"
        );

        requireText(
                dataLink,
                "integrityAlgorithm",
                "CRC32"
        );
    }

    // ==================================================
    // L2 -> L3
    // DATA LINK TO NETWORK
    // ==================================================

    private void verifyDataLinkToNetwork(
            OSIVaultDataset dataset,
            Map<String, Object> dataLink,
            Map<String, Object> network
    ) {

        requireText(
                network,
                "archiveId",
                text(dataLink, "archiveId")
        );

        verifyNetworkContext(
                dataset,
                network
        );

        requireText(
                network,
                "recoveredText",
                expectedManifest(dataset)
        );

        requireNumber(
                network,
                "fragmentCount",
                5
        );

        requireText(
                network,
                "characterSet",
                "UTF-8"
        );

        requireText(
                network,
                "contentFormat",
                "OSIVAULT_ARCHIVE_MANIFEST"
        );
    }

    // ==================================================
    // L3 -> L4
    // NETWORK TO TRANSPORT
    // ==================================================

    private void verifyNetworkToTransport(
            OSIVaultDataset dataset,
            Map<String, Object> network,
            Map<String, Object> transport
    ) {

        verifyNetworkContext(
                dataset,
                transport
        );

        requireSharedNetworkContext(
                network,
                transport
        );

        String manifest =
                text(network, "recoveredText");

        requireText(
                transport,
                "reassembledStream",
                manifest
        );

        requireText(
                transport,
                "conversationId",
                expectedConversationId(dataset)
        );

        requireNumber(
                transport,
                "segmentCount",
                5
        );

        requireNumber(
                transport,
                "byteCount",
                byteCount(manifest)
        );

        int initialSequence =
                artifactCodec.requireInteger(
                        transport,
                        "initialSequence"
                );

        int nextSequence =
                artifactCodec.requireInteger(
                        transport,
                        "nextSequence"
                );

        require(
                initialSequence >= 1000
                        && initialSequence <= 9999,
                "Invalid initial transport sequence."
        );

        require(
                nextSequence
                        == Math.addExact(
                        initialSequence,
                        byteCount(manifest)
                ),
                "Transport sequence length mismatch."
        );

        requireText(
                transport,
                "characterSet",
                "UTF-8"
        );

        requireText(
                transport,
                "contentFormat",
                "OSIVAULT_ARCHIVE_MANIFEST"
        );
    }

    // ==================================================
    // L4 -> L5
    // TRANSPORT TO SESSION
    // ==================================================

    private void verifyTransportToSession(
            OSIVaultDataset dataset,
            Map<String, Object> transport,
            Map<String, Object> session
    ) {

        verifyNetworkContext(dataset, session);

        requireSharedNetworkContext(
                transport,
                session
        );

        String stream =
                text(transport, "reassembledStream");

        String checksum =
                artifactEngine.checksum(stream);

        requireText(
                session,
                "reassembledStream",
                stream
        );

        requireText(
                session,
                "sessionPayload",
                stream
        );

        requireText(
                session,
                "streamChecksum",
                checksum
        );

        requireText(
                session,
                "sessionPayloadChecksum",
                checksum
        );

        requireNumber(
                session,
                "byteCount",
                byteCount(stream)
        );

        requireNumber(
                session,
                "sessionPayloadByteCount",
                byteCount(stream)
        );

        verifySessionContext(
                dataset,
                session
        );

        requireNumber(session, "eventCount", 6);

        requireText(
                session,
                "contentFormat",
                "OSIVAULT_ARCHIVE_MANIFEST"
        );
    }

    // ==================================================
    // L5 -> L6
    // SESSION TO PRESENTATION
    // ==================================================

    private void verifySessionToPresentation(
            OSIVaultDataset dataset,
            Map<String, Object> session,
            Map<String, Object> presentation
    ) {

        verifyNetworkContext(
                dataset,
                presentation
        );

        requireSharedNetworkContext(
                session,
                presentation
        );

        verifySessionContext(
                dataset,
                presentation
        );

        requireSharedSessionContext(
                session,
                presentation
        );

        verifyPresentationContext(
                dataset,
                presentation
        );
    }

    // ==================================================
    // L6 -> L7
    // PRESENTATION TO APPLICATION
    // ==================================================

    private void verifyPresentationToApplication(
            OSIVaultDataset dataset,
            Map<String, Object> presentation,
            Map<String, Object> application
    ) {

        verifyNetworkContext(
                dataset,
                application
        );

        requireSharedNetworkContext(
                presentation,
                application
        );

        verifySessionContext(
                dataset,
                application
        );

        requireSharedSessionContext(
                presentation,
                application
        );

        verifyPresentationContext(
                dataset,
                application
        );

        String originalMessage =
                dataset.requireResource(
                        "original-message"
                );

        String messageChecksum =
                artifactEngine.checksum(
                        originalMessage
                );

        requireText(
                application,
                "decodedText",
                text(presentation, "decodedText")
        );

        requireText(
                application,
                "decodedChecksum",
                text(presentation, "decodedChecksum")
        );

        requireText(
                application,
                "originalMessage",
                originalMessage
        );

        requireText(
                application,
                "recoveredMessage",
                originalMessage
        );

        requireText(
                application,
                "recoveredChecksum",
                messageChecksum
        );

        requireText(
                application,
                "messageIntegrity",
                messageChecksum
        );

        requireNumber(
                application,
                "recoveredByteCount",
                byteCount(originalMessage)
        );

        requireNumber(
                application,
                "fragmentCount",
                7
        );

        requireText(
                application,
                "sessionProtocol",
                dataset.requireResource(
                        "session-protocol"
                )
        );

        requireText(
                application,
                "applicationProtocol",
                dataset.requireResource(
                        "application-protocol"
                )
        );

        require(
                Boolean.TRUE.equals(
                        application.get("messageVerified")
                ),
                "Application message is not verified."
        );

        Map<String, Object> structure =
                artifactCodec.requireObject(
                        application,
                        "messageStructure"
                );

        Map<String, Object> verifiedRecord =
                artifactCodec.requireObject(
                        application,
                        "verifiedMessageRecord"
                );

        verifyApplicationHeader(
                dataset,
                structure,
                messageChecksum,
                byteCount(originalMessage)
        );

        verifyApplicationHeader(
                dataset,
                verifiedRecord,
                messageChecksum,
                byteCount(originalMessage)
        );

        requireText(
                verifiedRecord,
                "body",
                originalMessage
        );

        requireText(
                verifiedRecord,
                "expectedChecksum",
                messageChecksum
        );

        requireText(
                verifiedRecord,
                "observedChecksum",
                messageChecksum
        );

        requireText(
                verifiedRecord,
                "integrityLabel",
                messageChecksum
        );

        requireText(
                verifiedRecord,
                "recordType",
                "FICTIONAL_APPLICATION_MESSAGE"
        );
    }

    // ==================================================
    // NETWORK CONTEXT
    // ==================================================

    private void verifyNetworkContext(
            OSIVaultDataset dataset,
            Map<String, Object> payload
    ) {

        requireText(
                payload,
                "archiveId",
                dataset.requireResource("archive-id")
        );

        requireText(
                payload,
                "transmissionId",
                dataset.requireResource("transmission-id")
        );

        requireText(
                payload,
                "originStation",
                dataset.requireResource("origin-station")
        );

        requireText(
                payload,
                "destinationStation",
                dataset.requireResource("destination-station")
        );

        requireText(
                payload,
                "channelId",
                dataset.requireResource("channel-id")
        );
    }

    private void requireSharedNetworkContext(
            Map<String, Object> previous,
            Map<String, Object> current
    ) {

        for (String field : List.of(
                "archiveId",
                "transmissionId",
                "originStation",
                "destinationStation",
                "channelId"
        )) {

            requireText(
                    current,
                    field,
                    text(previous, field)
            );
        }
    }

    // ==================================================
    // SESSION CONTEXT
    // ==================================================

    private void verifySessionContext(
            OSIVaultDataset dataset,
            Map<String, Object> payload
    ) {

        String manifest =
                expectedManifest(dataset);

        String streamChecksum =
                artifactEngine.checksum(manifest);

        String sessionReference =
                dataset.requireResource(
                        "session-reference"
                );

        String checkpointReference =
                "CP-" + dataset.requireResource(
                        "recovery-reference"
                );

        String checkpointChecksum =
                artifactEngine.checksum(
                        sessionReference
                                + "\n"
                                + checkpointReference
                                + "\n"
                                + streamChecksum
                );

        requireText(
                payload,
                "conversationId",
                expectedConversationId(dataset)
        );

        requireText(
                payload,
                "sessionReference",
                sessionReference
        );

        requireText(
                payload,
                "protocol",
                dataset.requireResource(
                        "session-protocol"
                )
        );

        requireText(
                payload,
                "checkpointReference",
                checkpointReference
        );

        requireText(
                payload,
                "checkpointChecksum",
                checkpointChecksum
        );

        requireText(
                payload,
                "recoveryState",
                "READY"
        );

        requireText(
                payload,
                "reassembledStream",
                manifest
        );

        requireText(
                payload,
                "sessionPayload",
                manifest
        );

        requireText(
                payload,
                "streamChecksum",
                streamChecksum
        );

        requireText(
                payload,
                "sessionPayloadChecksum",
                streamChecksum
        );

        requireNumber(
                payload,
                "byteCount",
                byteCount(manifest)
        );

        requireNumber(
                payload,
                "sessionPayloadByteCount",
                byteCount(manifest)
        );

        requireText(
                payload,
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        requireText(
                payload,
                "characterSet",
                "UTF-8"
        );
    }

    private void requireSharedSessionContext(
            Map<String, Object> previous,
            Map<String, Object> current
    ) {

        for (String field : List.of(
                "conversationId",
                "sessionReference",
                "protocol",
                "checkpointReference",
                "checkpointChecksum",
                "recoveryState",
                "reassembledStream",
                "sessionPayload",
                "streamChecksum",
                "sessionPayloadChecksum"
        )) {

            requireText(
                    current,
                    field,
                    text(previous, field)
            );
        }
    }

    // ==================================================
    // PRESENTATION CONTEXT
    // ==================================================

    private void verifyPresentationContext(
            OSIVaultDataset dataset,
            Map<String, Object> payload
    ) {

        String originalMessage =
                dataset.requireResource(
                        "original-message"
                );

        String checksum =
                artifactEngine.checksum(
                        originalMessage
                );

        int length =
                byteCount(originalMessage);

        requireText(
                payload,
                "messageId",
                dataset.requireResource("message-id")
        );

        requireText(
                payload,
                "contentFormat",
                dataset.requireResource("content-format")
        );

        requireText(
                payload,
                "characterSet",
                dataset.requireResource("character-set")
        );

        requireText(
                payload,
                "encoding",
                dataset.requireResource("content-encoding")
        );

        requireText(
                payload,
                "operation",
                "ENCODING"
        );

        requireText(
                payload,
                "decodedText",
                originalMessage
        );

        requireText(
                payload,
                "decodedChecksum",
                checksum
        );

        requireText(
                payload,
                "messageChecksum",
                checksum
        );

        requireText(
                payload,
                "integrityLabel",
                checksum
        );

        requireNumber(
                payload,
                "decodedByteCount",
                length
        );

        requireNumber(
                payload,
                "messageByteCount",
                length
        );

        requireNumber(
                payload,
                "blockCount",
                5
        );

        requireText(
                payload,
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );
    }

    // ==================================================
    // APPLICATION HEADER
    // ==================================================

    private void verifyApplicationHeader(
            OSIVaultDataset dataset,
            Map<String, Object> header,
            String checksum,
            int length
    ) {

        requireText(
                header,
                "protocol",
                dataset.requireResource(
                        "application-protocol"
                )
        );

        requireText(
                header,
                "archiveId",
                dataset.requireResource("archive-id")
        );

        requireText(
                header,
                "transmissionId",
                dataset.requireResource("transmission-id")
        );

        requireText(
                header,
                "sessionReference",
                dataset.requireResource("session-reference")
        );

        requireText(
                header,
                "messageId",
                dataset.requireResource("message-id")
        );

        requireText(
                header,
                "origin",
                dataset.requireResource("origin-station")
        );

        requireText(
                header,
                "destination",
                dataset.requireResource("destination-station")
        );

        requireText(
                header,
                "channelId",
                dataset.requireResource("channel-id")
        );

        requireText(
                header,
                "checkpointReference",
                "CP-" + dataset.requireResource(
                        "recovery-reference"
                )
        );

        requireText(
                header,
                "contentFormat",
                dataset.requireResource("content-format")
        );

        requireText(
                header,
                "characterSet",
                dataset.requireResource("character-set")
        );

        requireText(
                header,
                "messageIntegrity",
                checksum
        );

        requireNumber(
                header,
                "bodyByteCount",
                length
        );

        requireText(
                header,
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        requireText(
                header,
                "status",
                "COMPLETE"
        );
    }

    // ==================================================
    // VERIFIED ARTIFACT REFERENCE
    // ==================================================

    private Map<String, Object> createArtifactReference(
            OSIVaultLayer layer,
            OSIVaultArtifact artifact
    ) {

        Map<String, Object> reference =
                new LinkedHashMap<>();

        reference.put(
                "layerNumber",
                layer.getNumber()
        );

        reference.put(
                "missionId",
                artifact.missionId()
        );

        reference.put(
                "artifactId",
                artifact.id()
        );

        reference.put(
                "artifactType",
                artifact.type()
        );

        reference.put(
                "checksum",
                artifact.checksum()
        );

        reference.put(
                "verified",
                true
        );

        return Map.copyOf(reference);
    }

    // ==================================================
    // BUILD VERIFIED CROSS-LAYER PAYLOAD
    // ==================================================

    private Map<String, Object> buildVerifiedPayload(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            List<Map<String, Object>> verifiedArtifacts,
            Map<String, Object> application
    ) {

        List<Map<String, Object>> dependencies =
                new ArrayList<>();

        for (int layer = 1;
             layer < TOTAL_LAYERS;
             layer++) {

            OSIVaultArtifact source =
                    session.requireLayerArtifact(layer);

            OSIVaultArtifact nextMission =
                    session.requireMissionArtifact(
                            "L" + (layer + 1) + "-M1"
                    );

            OSIVaultArtifact destination =
                    session.requireLayerArtifact(
                            layer + 1
                    );

            require(
                    source.id().equals(
                            nextMission.parentArtifactId()
                    ),
                    "Cross-layer artifact dependency mismatch."
            );

            dependencies.add(
                    Map.of(
                            "sourceLayer", layer,
                            "destinationLayer", layer + 1,
                            "sourceArtifactId", source.id(),
                            "entryArtifactId", nextMission.id(),
                            "destinationArtifactId", destination.id(),
                            "verified", true
                    )
            );
        }

        String chainChecksum =
                calculateChainChecksum(
                        dataset,
                        session
                );

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put(
                "datasetId",
                dataset.datasetId()
        );

        result.put(
                "archiveId",
                text(application, "archiveId")
        );

        result.put(
                "originStation",
                text(application, "originStation")
        );

        result.put(
                "destinationStation",
                text(application, "destinationStation")
        );

        result.put(
                "transmissionId",
                text(application, "transmissionId")
        );

        result.put(
                "channelId",
                text(application, "channelId")
        );

        result.put(
                "conversationId",
                text(application, "conversationId")
        );

        result.put(
                "sessionReference",
                text(application, "sessionReference")
        );

        result.put(
                "checkpointReference",
                text(application, "checkpointReference")
        );

        result.put(
                "checkpointChecksum",
                text(application, "checkpointChecksum")
        );

        result.put(
                "contentFormat",
                text(application, "contentFormat")
        );

        result.put(
                "characterSet",
                text(application, "characterSet")
        );

        result.put(
                "encoding",
                text(application, "encoding")
        );

        result.put(
                "applicationProtocol",
                text(application, "applicationProtocol")
        );

        result.put(
                "messageId",
                text(application, "messageId")
        );

        result.put(
                "messageIntegrity",
                text(application, "messageIntegrity")
        );

        result.put(
                "messageByteCount",
                artifactCodec.requireInteger(
                        application,
                        "messageByteCount"
                )
        );

        result.put(
                "verifiedArtifacts",
                List.copyOf(verifiedArtifacts)
        );

        result.put(
                "verifiedDependencies",
                List.copyOf(dependencies)
        );

        result.put(
                "verifiedLayerCount",
                TOTAL_LAYERS
        );

        result.put(
                "verifiedMissionCount",
                TOTAL_MISSIONS
        );

        result.put(
                "verifiedKeyCount",
                TOTAL_LAYERS
        );

        result.put(
                "verifiedDependencyCount",
                TOTAL_LAYERS - 1
        );

        result.put(
                "chainChecksum",
                chainChecksum
        );

        result.put(
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        result.put(
                "integrityVerified",
                true
        );

        result.put(
                "verificationStatus",
                "VERIFIED"
        );

        return Map.copyOf(result);
    }

    // ==================================================
    // DETERMINISTIC CHAIN CHECKSUM
    // ==================================================

    private String calculateChainChecksum(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        StringBuilder material =
                new StringBuilder(
                        "OSIVAULT-CROSS-LAYER-CHAIN-V1"
                );

        material.append('\n')
                .append(dataset.datasetId());

        for (OSIVaultArtifact artifact :
                session.orderedMissionArtifacts()) {

            material.append('\n')
                    .append(artifact.missionId())
                    .append('|')
                    .append(artifact.id())
                    .append('|')
                    .append(artifact.type())
                    .append('|')
                    .append(artifact.checksum())
                    .append('|')
                    .append(
                            Objects.toString(
                                    artifact.parentArtifactId(),
                                    "ROOT"
                            )
                    );
        }

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            material.append('\n')
                    .append("L")
                    .append(layer)
                    .append('|')
                    .append(
                            session.requireLayerKey(layer)
                    );
        }

        return artifactEngine.checksum(
                material.toString()
        );
    }

    // ==================================================
    // EXPECTED SYNTHETIC ARCHIVE MANIFEST
    // ==================================================

    private String expectedManifest(
            OSIVaultDataset dataset
    ) {

        return String.join(
                "\n",
                "ARCHIVE="
                        + dataset.requireResource("archive-id"),
                "ORIGIN="
                        + dataset.requireResource("origin-station"),
                "DESTINATION="
                        + dataset.requireResource("destination-station"),
                "CHANNEL="
                        + dataset.requireResource("channel-id"),
                "TRANSMISSION="
                        + dataset.requireResource("transmission-id")
        );
    }

    private String expectedConversationId(
            OSIVaultDataset dataset
    ) {

        return "CONV-"
                + dataset.requireResource(
                "transmission-id"
        );
    }

    // ==================================================
    // COMMON VALIDATION HELPERS
    // ==================================================

    private String text(
            Map<String, Object> payload,
            String field
    ) {

        return artifactCodec.requireString(
                payload,
                field
        );
    }

    private void requireText(
            Map<String, Object> payload,
            String field,
            String expected
    ) {

        require(
                Objects.equals(
                        expected,
                        text(payload, field)
                ),
                "Cross-layer field mismatch: " + field
        );
    }

    private void requireNumber(
            Map<String, Object> payload,
            String field,
            int expected
    ) {

        require(
                artifactCodec.requireInteger(
                        payload,
                        field
                ) == expected,
                "Cross-layer number mismatch: " + field
        );
    }

    private int byteCount(String value) {

        return value.getBytes(
                StandardCharsets.UTF_8
        ).length;
    }

    private void require(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new IllegalStateException(
                    message
            );
        }
    }
}
