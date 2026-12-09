package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
public class OSIVaultFinalArtifactEngine {

    public static final int SCHEMA_VERSION = 1;

    private final OSIVaultArtifactEngine artifactEngine;

    private final OSIVaultArtifactCodec artifactCodec;

    public OSIVaultFinalArtifactEngine(
            OSIVaultArtifactEngine artifactEngine,
            OSIVaultArtifactCodec artifactCodec
    ) {

        this.artifactEngine =
                Objects.requireNonNull(artifactEngine);

        this.artifactCodec =
                Objects.requireNonNull(artifactCodec);
    }

    // ==================================================
    // CREATE VERIFIED FINAL ARTIFACT
    // ==================================================

    public OSIVaultFinalArtifact createVerifiedArtifact(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultFinalPhase phase,
            Map<String, Object> verifiedPayload
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);
        Objects.requireNonNull(phase);
        Objects.requireNonNull(verifiedPayload);

        session.requireFinalChallengeUnlocked();

        if (!session.isFinalPhaseAccessible(phase)) {

            throw new IllegalStateException(
                    "Final phase is not accessible."
            );
        }

        if (verifiedPayload.isEmpty()) {

            throw new IllegalArgumentException(
                    "Verified final payload cannot be empty."
            );
        }

        for (var entry : verifiedPayload.entrySet()) {

            if (entry.getKey() == null
                    || entry.getKey().isBlank()
                    || entry.getValue() == null) {

                throw new IllegalArgumentException(
                        "Invalid final payload entry."
                );
            }
        }

        OSIVaultFinalArtifact parent =
                session.finalProgress()
                        .requireParentArtifact(phase);

        validateExistingChain(
                dataset,
                session
        );

        String artifactId =
                UUID.randomUUID().toString();

        String artifactType =
                OSIVaultFinalArtifact.expectedType(phase);

        Map<String, Object> envelope =
                new LinkedHashMap<>();

        envelope.put(
                "schemaVersion",
                SCHEMA_VERSION
        );

        envelope.put(
                "datasetId",
                dataset.datasetId()
        );

        envelope.put(
                "artifactId",
                artifactId
        );

        envelope.put(
                "phase",
                phase.name()
        );

        envelope.put(
                "phaseSequence",
                phase.getSequence()
        );

        envelope.put(
                "artifactType",
                artifactType
        );

        if (parent != null) {

            envelope.put(
                    "parentArtifactId",
                    parent.id()
            );

            envelope.put(
                    "parentChecksum",
                    parent.checksum()
            );
        }

        envelope.put(
                "payload",
                new LinkedHashMap<>(verifiedPayload)
        );

        String content =
                artifactCodec.encode(envelope);

        OSIVaultFinalArtifact artifact =
                new OSIVaultFinalArtifact(
                        artifactId,
                        phase,
                        artifactType,
                        OSIVaultFinalArtifact.CONTENT_TYPE,
                        content,
                        artifactEngine.checksum(content),
                        parent == null
                                ? null
                                : parent.id()
                );

        requireVerifiedPayload(
                dataset,
                artifact,
                parent
        );

        return artifact;
    }

    // ==================================================
    // CHECK ARTIFACT CONTENT INTEGRITY
    // ==================================================

    public boolean verifyIntegrity(
            OSIVaultFinalArtifact artifact
    ) {

        Objects.requireNonNull(artifact);

        String calculatedChecksum =
                artifactEngine.checksum(
                        artifact.content()
                );

        return MessageDigest.isEqual(
                calculatedChecksum.getBytes(
                        StandardCharsets.US_ASCII
                ),
                artifact.checksum().getBytes(
                        StandardCharsets.US_ASCII
                )
        );
    }

    // ==================================================
    // REQUIRE VERIFIED ARTIFACT PAYLOAD
    // ==================================================

    public Map<String, Object> requireVerifiedPayload(
            OSIVaultDataset dataset,
            OSIVaultFinalArtifact artifact,
            OSIVaultFinalArtifact parent
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(artifact);

        if (!verifyIntegrity(artifact)) {

            throw new IllegalStateException(
                    "Final artifact integrity verification failed."
            );
        }

        Map<String, Object> envelope =
                artifactCodec.decode(
                        artifact.content()
                );

        validateEnvelope(
                dataset,
                artifact,
                parent,
                envelope
        );

        Map<String, Object> payload =
                artifactCodec.requireObject(
                        envelope,
                        "payload"
                );

        if (payload.isEmpty()) {

            throw new IllegalStateException(
                    "Final artifact payload is empty."
            );
        }

        return payload;
    }

    // ==================================================
    // VALIDATE FINAL ARTIFACT ENVELOPE
    // ==================================================

    private void validateEnvelope(
            OSIVaultDataset dataset,
            OSIVaultFinalArtifact artifact,
            OSIVaultFinalArtifact parent,
            Map<String, Object> envelope
    ) {

        if (artifactCodec.requireInteger(
                envelope,
                "schemaVersion"
        ) != SCHEMA_VERSION) {

            throw new IllegalStateException(
                    "Unsupported final artifact schema."
            );
        }

        requireField(
                envelope,
                "datasetId",
                dataset.datasetId()
        );

        requireField(
                envelope,
                "artifactId",
                artifact.id()
        );

        requireField(
                envelope,
                "phase",
                artifact.phase().name()
        );

        requireField(
                envelope,
                "artifactType",
                artifact.type()
        );

        if (artifactCodec.requireInteger(
                envelope,
                "phaseSequence"
        ) != artifact.phase().getSequence()) {

            throw new IllegalStateException(
                    "Final artifact sequence mismatch."
            );
        }

        if (!OSIVaultFinalArtifact.expectedType(
                artifact.phase()
        ).equals(artifact.type())) {

            throw new IllegalStateException(
                    "Unexpected final artifact type."
            );
        }

        if (!OSIVaultFinalArtifact.CONTENT_TYPE.equals(
                artifact.contentType()
        )) {

            throw new IllegalStateException(
                    "Invalid final artifact content type."
            );
        }

        validateParent(
                artifact,
                parent,
                envelope
        );
    }

    // ==================================================
    // VALIDATE FINAL ARTIFACT DEPENDENCY
    // ==================================================

    private void validateParent(
            OSIVaultFinalArtifact artifact,
            OSIVaultFinalArtifact parent,
            Map<String, Object> envelope
    ) {

        if (artifact.phase()
                == OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY) {

            if (parent != null
                    || artifact.parentArtifactId() != null
                    || envelope.containsKey("parentArtifactId")
                    || envelope.containsKey("parentChecksum")) {

                throw new IllegalStateException(
                        "Root final artifact cannot have a parent."
                );
            }

            return;
        }

        if (parent == null) {

            throw new IllegalStateException(
                    "Parent final artifact is required."
            );
        }

        OSIVaultFinalPhase expectedParentPhase =
                switch (artifact.phase()) {

                    case FINAL_MESSAGE_RECONSTRUCTION ->
                            OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY;

                    case VAULT_AUTHORIZATION ->
                            OSIVaultFinalPhase.FINAL_MESSAGE_RECONSTRUCTION;

                    default -> throw new IllegalStateException(
                            "Invalid final artifact dependency."
                    );
                };

        if (parent.phase() != expectedParentPhase) {

            throw new IllegalStateException(
                    "Parent final artifact phase mismatch."
            );
        }

        if (!parent.id().equals(
                artifact.parentArtifactId()
        )) {

            throw new IllegalStateException(
                    "Parent final artifact identifier mismatch."
            );
        }

        if (!verifyIntegrity(parent)) {

            throw new IllegalStateException(
                    "Parent final artifact integrity check failed."
            );
        }

        requireField(
                envelope,
                "parentArtifactId",
                parent.id()
        );

        requireField(
                envelope,
                "parentChecksum",
                parent.checksum()
        );
    }

    // ==================================================
    // VALIDATE EXISTING FINAL ARTIFACT CHAIN
    // ==================================================

    public void validateExistingChain(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        session.requireFinalChallengeUnlocked();

        OSIVaultFinalProgress progress =
                session.finalProgress();

        OSIVaultFinalArtifact previous =
                null;

        int verifiedCount = 0;

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            OSIVaultFinalPhaseProgress phaseProgress =
                    progress.requirePhase(phase);

            if (!phaseProgress.completed()) {

                if (progress.hasArtifact(phase)) {

                    throw new IllegalStateException(
                            "Incomplete phase contains a final artifact."
                    );
                }

                continue;
            }

            OSIVaultFinalArtifact current =
                    progress.requireArtifact(phase);

            requireVerifiedPayload(
                    dataset,
                    current,
                    previous
            );

            previous = current;

            verifiedCount++;
        }

        if (verifiedCount != progress.completedPhases()
                || verifiedCount
                != progress.finalArtifacts().size()) {

            throw new IllegalStateException(
                    "Final artifact chain count mismatch."
            );
        }
    }

    // ==================================================
    // VALIDATE COMPLETED FINAL ARTIFACT CHAIN
    // ==================================================

    public void validateCompletedChain(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        validateExistingChain(
                dataset,
                session
        );

        if (session.completedFinalPhases()
                != OSIVaultFinalPhase.values().length) {

            throw new IllegalStateException(
                    "Final artifact chain is incomplete."
            );
        }

        if (!session.finalProgress().vaultAuthorized()) {

            throw new IllegalStateException(
                    "Vault authorization is incomplete."
            );
        }
    }

    // ==================================================
    // READ VERIFIED PAYLOAD FROM CURRENT SESSION
    // ==================================================

    public Map<String, Object> requirePhasePayload(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        validateExistingChain(
                dataset,
                session
        );

        OSIVaultFinalArtifact artifact =
                session.requireFinalArtifact(phase);

        OSIVaultFinalArtifact parent =
                session.finalProgress()
                        .requireParentArtifact(phase);

        return requireVerifiedPayload(
                dataset,
                artifact,
                parent
        );
    }

    // ==================================================
    // FIELD VALIDATION
    // ==================================================

    private void requireField(
            Map<String, Object> envelope,
            String field,
            String expected
    ) {

        String actual =
                artifactCodec.requireString(
                        envelope,
                        field
                );

        if (!Objects.equals(expected, actual)) {

            throw new IllegalStateException(
                    "Final artifact field mismatch: "
                            + field
            );
        }
    }
}
