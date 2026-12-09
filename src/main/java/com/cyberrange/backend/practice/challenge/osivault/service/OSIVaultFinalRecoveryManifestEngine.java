package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultFinalRecoveryManifestEngine {

    public static final int MANIFEST_VERSION = 1;

    public static final List<String> REQUIRED_FIELDS =
            List.of(
                    "originStation",
                    "transmissionId",
                    "sessionReference",
                    "contentFormat",
                    "messageId",
                    "messageIntegrity"
            );

    private static final String CHECKSUM_ALGORITHM =
            "SHA-256";

    private final OSIVaultCrossLayerIntegrityEngine
            crossLayerIntegrityEngine;

    private final OSIVaultFinalArtifactEngine
            finalArtifactEngine;

    private final OSIVaultArtifactEngine
            artifactEngine;

    private final OSIVaultArtifactCodec
            artifactCodec;

    public OSIVaultFinalRecoveryManifestEngine(
            OSIVaultCrossLayerIntegrityEngine
                    crossLayerIntegrityEngine,

            OSIVaultFinalArtifactEngine
                    finalArtifactEngine,

            OSIVaultArtifactEngine artifactEngine,

            OSIVaultArtifactCodec artifactCodec
    ) {

        this.crossLayerIntegrityEngine =
                Objects.requireNonNull(
                        crossLayerIntegrityEngine
                );

        this.finalArtifactEngine =
                Objects.requireNonNull(
                        finalArtifactEngine
                );

        this.artifactEngine =
                Objects.requireNonNull(
                        artifactEngine
                );

        this.artifactCodec =
                Objects.requireNonNull(
                        artifactCodec
                );
    }

    // ==================================================
    // BUILD VERIFIED RECOVERY MANIFEST
    // ==================================================

    public Map<String, Object> buildVerifiedManifest(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        session.requireFinalChallengeUnlocked();

        if (!session.finalProgress()
                .integrityVerified()) {

            throw new IllegalStateException(
                    "Cross-layer integrity verification is required."
            );
        }

        // Revalidate the complete synthetic recovery chain.

        Map<String, Object> currentChain =
                crossLayerIntegrityEngine.verifyChain(
                        dataset,
                        session
                );

        Map<String, Object> verifiedChain =
                finalArtifactEngine.requirePhasePayload(
                        dataset,
                        session,
                        OSIVaultFinalPhase
                                .CROSS_LAYER_INTEGRITY
                );

        validateVerifiedChain(
                dataset,
                currentChain,
                verifiedChain
        );

        // Recover the verified source artifacts.

        OSIVaultArtifact networkArtifact =
                session.requireLayerArtifact(3);

        OSIVaultArtifact transportArtifact =
                session.requireLayerArtifact(4);

        OSIVaultArtifact sessionArtifact =
                session.requireLayerArtifact(5);

        OSIVaultArtifact presentationArtifact =
                session.requireLayerArtifact(6);

        OSIVaultArtifact applicationArtifact =
                session.requireLayerArtifact(7);

        Map<String, Object> network =
                artifactCodec.requirePayload(
                        networkArtifact
                );

        Map<String, Object> transport =
                artifactCodec.requirePayload(
                        transportArtifact
                );

        Map<String, Object> sessionPayload =
                artifactCodec.requirePayload(
                        sessionArtifact
                );

        Map<String, Object> presentation =
                artifactCodec.requirePayload(
                        presentationArtifact
                );

        Map<String, Object> application =
                artifactCodec.requirePayload(
                        applicationArtifact
                );

        // ==================================================
        // RECOVER REQUIRED MANIFEST FIELDS
        // ==================================================

        Map<String, String> fields =
                new LinkedHashMap<>();

        fields.put(
                "originStation",
                text(network, "originStation")
        );

        fields.put(
                "transmissionId",
                text(transport, "transmissionId")
        );

        fields.put(
                "sessionReference",
                text(sessionPayload, "sessionReference")
        );

        fields.put(
                "contentFormat",
                text(presentation, "contentFormat")
        );

        fields.put(
                "messageId",
                text(application, "messageId")
        );

        fields.put(
                "messageIntegrity",
                text(application, "messageIntegrity")
        );

        validateManifestFields(
                dataset,
                fields,
                verifiedChain
        );

        // ==================================================
        // RECOVER ORIGINAL MESSAGE
        // ==================================================

        String recoveredMessage =
                text(application, "originalMessage");

        String recoveredChecksum =
                artifactEngine.checksum(
                        recoveredMessage
                );

        int recoveredByteCount =
                byteCount(recoveredMessage);

        validateRecoveredMessage(
                dataset,
                presentation,
                application,
                fields,
                recoveredMessage,
                recoveredChecksum,
                recoveredByteCount
        );

        // ==================================================
        // BUILD SOURCE REFERENCES
        // ==================================================

        Map<String, Object> sourceReferences =
                new LinkedHashMap<>();

        sourceReferences.put(
                "originStation",
                sourceReference(networkArtifact)
        );

        sourceReferences.put(
                "transmissionId",
                sourceReference(transportArtifact)
        );

        sourceReferences.put(
                "sessionReference",
                sourceReference(sessionArtifact)
        );

        sourceReferences.put(
                "contentFormat",
                sourceReference(presentationArtifact)
        );

        sourceReferences.put(
                "messageId",
                sourceReference(applicationArtifact)
        );

        sourceReferences.put(
                "messageIntegrity",
                sourceReference(applicationArtifact)
        );

        sourceReferences.put(
                "recoveredMessage",
                sourceReference(applicationArtifact)
        );

        // ==================================================
        // PARENT FINAL ARTIFACT
        // ==================================================

        OSIVaultFinalArtifact parentArtifact =
                session.requireFinalArtifact(
                        OSIVaultFinalPhase
                                .CROSS_LAYER_INTEGRITY
                );

        String chainChecksum =
                text(verifiedChain, "chainChecksum");

        String manifestChecksum =
                calculateManifestChecksum(
                        dataset,
                        parentArtifact,
                        chainChecksum,
                        fields,
                        recoveredMessage
                );

        // ==================================================
        // FINAL RECOVERY MANIFEST PAYLOAD
        // ==================================================

        Map<String, Object> manifest =
                new LinkedHashMap<>();

        manifest.put(
                "manifestVersion",
                MANIFEST_VERSION
        );

        manifest.put(
                "datasetId",
                dataset.datasetId()
        );

        manifest.put(
                "archiveId",
                dataset.requireResource("archive-id")
        );

        manifest.put(
                "parentFinalArtifactId",
                parentArtifact.id()
        );

        manifest.put(
                "parentFinalArtifactChecksum",
                parentArtifact.checksum()
        );

        manifest.put(
                "chainChecksum",
                chainChecksum
        );

        manifest.put(
                "fields",
                Map.copyOf(fields)
        );

        // Flat fields for subsequent final phases.

        manifest.putAll(fields);

        manifest.put(
                "destinationStation",
                text(application, "destinationStation")
        );

        manifest.put(
                "channelId",
                text(application, "channelId")
        );

        manifest.put(
                "checkpointReference",
                text(application, "checkpointReference")
        );

        manifest.put(
                "characterSet",
                text(application, "characterSet")
        );

        manifest.put(
                "encoding",
                text(application, "encoding")
        );

        manifest.put(
                "sessionProtocol",
                text(application, "sessionProtocol")
        );

        manifest.put(
                "applicationProtocol",
                text(application, "applicationProtocol")
        );

        manifest.put(
                "recoveredMessage",
                recoveredMessage
        );

        manifest.put(
                "recoveredChecksum",
                recoveredChecksum
        );

        manifest.put(
                "recoveredByteCount",
                recoveredByteCount
        );

        manifest.put(
                "sourceReferences",
                Map.copyOf(sourceReferences)
        );

        manifest.put(
                "requiredFieldCount",
                REQUIRED_FIELDS.size()
        );

        manifest.put(
                "manifestChecksum",
                manifestChecksum
        );

        manifest.put(
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        manifest.put(
                "messageVerified",
                true
        );

        manifest.put(
                "manifestVerified",
                true
        );

        manifest.put(
                "verificationStatus",
                "VERIFIED"
        );

        return Map.copyOf(manifest);
    }

    // ==================================================
    // VALIDATE STUDENT MANIFEST SUBMISSION
    // ==================================================

    public boolean matchesSubmission(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultMissionAnswer answer
    ) {

        Objects.requireNonNull(answer);

        if (!session.isFinalPhaseAccessible(
                OSIVaultFinalPhase
                        .FINAL_MESSAGE_RECONSTRUCTION
        )) {

            throw new IllegalStateException(
                    "Final message reconstruction is not accessible."
            );
        }

        Map<String, Object> expected =
                buildVerifiedManifest(
                        dataset,
                        session
                );

        Map<String, Object> expectedFields =
                artifactCodec.requireObject(
                        expected,
                        "fields"
                );

        Map<String, String> submittedFields =
                answer.fields();

        if (!submittedFields.keySet().equals(
                expectedFields.keySet()
        )) {

            return false;
        }

        for (String field : REQUIRED_FIELDS) {

            String submitted =
                    submittedFields.get(field);

            if (submitted == null
                    || !submitted.equals(
                    text(expectedFields, field)
            )) {

                return false;
            }
        }

        // This phase uses structured fields and message text.

        if (!answer.selectedIds().isEmpty()
                || !answer.orderedIds().isEmpty()) {

            return false;
        }

        String submittedMessage =
                normalizeLineEndings(
                        answer.text()
                );

        String expectedMessage =
                text(expected, "recoveredMessage");

        if (!expectedMessage.equals(
                submittedMessage
        )) {

            return false;
        }

        String submittedChecksum =
                artifactEngine.checksum(
                        submittedMessage
                );

        return submittedChecksum.equals(
                text(expected, "recoveredChecksum")
        ) && byteCount(submittedMessage)
                == artifactCodec.requireInteger(
                expected,
                "recoveredByteCount"
        );
    }

    // ==================================================
    // VALIDATE PERSISTED RECOVERY MANIFEST
    // ==================================================

    public Map<String, Object> requireVerifiedManifest(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        if (!session.finalProgress()
                .messageReconstructed()) {

            throw new IllegalStateException(
                    "Final recovery manifest is unavailable."
            );
        }

        Map<String, Object> storedManifest =
                finalArtifactEngine.requirePhasePayload(
                        dataset,
                        session,
                        OSIVaultFinalPhase
                                .FINAL_MESSAGE_RECONSTRUCTION
                );

        Map<String, Object> expectedManifest =
                buildVerifiedManifest(
                        dataset,
                        session
                );

        // Both payloads must represent the same verified state.

        String storedChecksum =
                text(
                        storedManifest,
                        "manifestChecksum"
                );

        String expectedChecksum =
                text(
                        expectedManifest,
                        "manifestChecksum"
                );

        require(
                storedChecksum.equals(expectedChecksum),
                "Recovery manifest checksum mismatch."
        );

        // Canonical JSON round-trip avoids differences
        // between in-memory and decoded numeric types.

        Map<String, Object> normalizedExpected =
                artifactCodec.decode(
                        artifactCodec.encode(
                                expectedManifest
                        )
                );

        require(
                normalizedExpected.equals(storedManifest),
                "Persisted recovery manifest mismatch."
        );

        return storedManifest;
    }

    // ==================================================
    // VALIDATE CROSS-LAYER RESULT
    // ==================================================

    private void validateVerifiedChain(
            OSIVaultDataset dataset,
            Map<String, Object> currentChain,
            Map<String, Object> verifiedChain
    ) {

        requireText(
                verifiedChain,
                "datasetId",
                dataset.datasetId()
        );

        requireText(
                verifiedChain,
                "archiveId",
                dataset.requireResource("archive-id")
        );

        requireText(
                verifiedChain,
                "verificationStatus",
                "VERIFIED"
        );

        require(
                Boolean.TRUE.equals(
                        verifiedChain.get(
                                "integrityVerified"
                        )
                ),
                "Cross-layer chain is not verified."
        );

        requireNumber(
                verifiedChain,
                "verifiedLayerCount",
                7
        );

        requireNumber(
                verifiedChain,
                "verifiedMissionCount",
                21
        );

        requireNumber(
                verifiedChain,
                "verifiedKeyCount",
                7
        );

        requireNumber(
                verifiedChain,
                "verifiedDependencyCount",
                6
        );

        requireText(
                verifiedChain,
                "chainChecksum",
                text(currentChain, "chainChecksum")
        );

        Map<String, Object> normalizedCurrent =
                artifactCodec.decode(
                        artifactCodec.encode(
                                currentChain
                        )
                );

        require(
                normalizedCurrent.equals(verifiedChain),
                "Stored cross-layer result is inconsistent."
        );
    }

    // ==================================================
    // VALIDATE MANIFEST FIELDS
    // ==================================================

    private void validateManifestFields(
            OSIVaultDataset dataset,
            Map<String, String> fields,
            Map<String, Object> verifiedChain
    ) {

        require(
                fields.size() == REQUIRED_FIELDS.size(),
                "Invalid manifest field count."
        );

        require(
                dataset.requireResource("origin-station")
                        .equals(fields.get("originStation")),
                "Origin station mismatch."
        );

        require(
                dataset.requireResource("transmission-id")
                        .equals(fields.get("transmissionId")),
                "Transmission identifier mismatch."
        );

        require(
                dataset.requireResource("session-reference")
                        .equals(fields.get("sessionReference")),
                "Session reference mismatch."
        );

        require(
                dataset.requireResource("content-format")
                        .equals(fields.get("contentFormat")),
                "Content format mismatch."
        );

        require(
                dataset.requireResource("message-id")
                        .equals(fields.get("messageId")),
                "Message identifier mismatch."
        );

        String expectedChecksum =
                artifactEngine.checksum(
                        dataset.requireResource(
                                "original-message"
                        )
                );

        require(
                expectedChecksum.equals(
                        fields.get("messageIntegrity")
                ),
                "Message integrity mismatch."
        );

        for (String field : REQUIRED_FIELDS) {

            requireText(
                    verifiedChain,
                    field,
                    fields.get(field)
            );
        }
    }

    // ==================================================
    // VALIDATE RECOVERED MESSAGE
    // ==================================================

    private void validateRecoveredMessage(
            OSIVaultDataset dataset,
            Map<String, Object> presentation,
            Map<String, Object> application,
            Map<String, String> fields,
            String recoveredMessage,
            String recoveredChecksum,
            int recoveredByteCount
    ) {

        require(
                dataset.requireResource("original-message")
                        .equals(recoveredMessage),
                "Recovered message does not match dataset."
        );

        requireText(
                presentation,
                "decodedText",
                recoveredMessage
        );

        requireText(
                presentation,
                "decodedChecksum",
                recoveredChecksum
        );

        requireNumber(
                presentation,
                "decodedByteCount",
                recoveredByteCount
        );

        requireText(
                application,
                "recoveredMessage",
                recoveredMessage
        );

        requireText(
                application,
                "recoveredChecksum",
                recoveredChecksum
        );

        requireText(
                application,
                "messageIntegrity",
                recoveredChecksum
        );

        requireNumber(
                application,
                "recoveredByteCount",
                recoveredByteCount
        );

        requireNumber(
                application,
                "messageByteCount",
                recoveredByteCount
        );

        require(
                recoveredChecksum.equals(
                        fields.get("messageIntegrity")
                ),
                "Manifest integrity field mismatch."
        );

        require(
                Boolean.TRUE.equals(
                        application.get("messageVerified")
                ),
                "Original message is not verified."
        );
    }

    // ==================================================
    // SOURCE ARTIFACT REFERENCE
    // ==================================================

    private Map<String, Object> sourceReference(
            OSIVaultArtifact artifact
    ) {

        return Map.of(
                "artifactId", artifact.id(),
                "missionId", artifact.missionId(),
                "layerNumber", artifact.layerNumber(),
                "artifactType", artifact.type(),
                "checksum", artifact.checksum()
        );
    }

    // ==================================================
    // DETERMINISTIC MANIFEST CHECKSUM
    // ==================================================

    private String calculateManifestChecksum(
            OSIVaultDataset dataset,
            OSIVaultFinalArtifact parentArtifact,
            String chainChecksum,
            Map<String, String> fields,
            String recoveredMessage
    ) {

        StringBuilder material =
                new StringBuilder(
                        "OSIVAULT-RECOVERY-MANIFEST-V1"
                );

        appendValue(
                material,
                dataset.datasetId()
        );

        appendValue(
                material,
                parentArtifact.id()
        );

        appendValue(
                material,
                parentArtifact.checksum()
        );

        appendValue(
                material,
                chainChecksum
        );

        for (String field : REQUIRED_FIELDS) {

            appendValue(
                    material,
                    field
            );

            appendValue(
                    material,
                    fields.get(field)
            );
        }

        appendValue(
                material,
                recoveredMessage
        );

        return artifactEngine.checksum(
                material.toString()
        );
    }

    // Length-prefixed values prevent ambiguous boundaries.

    private void appendValue(
            StringBuilder material,
            String value
    ) {

        Objects.requireNonNull(value);

        material.append('\n')
                .append(byteCount(value))
                .append(':')
                .append(value);
    }

    // ==================================================
    // MESSAGE NORMALIZATION
    // ==================================================

    private String normalizeLineEndings(
            String value
    ) {

        Objects.requireNonNull(value);

        return value.replace(
                "\r\n",
                "\n"
        );
    }

    // ==================================================
    // COMMON VALIDATION HELPERS
    // ==================================================

    private String text(
            Map<String, Object> content,
            String field
    ) {

        return artifactCodec.requireString(
                content,
                field
        );
    }

    private int byteCount(
            String value
    ) {

        return value.getBytes(
                StandardCharsets.UTF_8
        ).length;
    }

    private void requireText(
            Map<String, Object> content,
            String field,
            String expected
    ) {

        require(
                Objects.equals(
                        expected,
                        text(content, field)
                ),
                "Recovery manifest field mismatch: "
                        + field
        );
    }

    private void requireNumber(
            Map<String, Object> content,
            String field,
            int expected
    ) {

        require(
                artifactCodec.requireInteger(
                        content,
                        field
                ) == expected,
                "Recovery manifest number mismatch: "
                        + field
        );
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