package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

@Service
public class OSIVaultFinalContentService {

    private static final int TOTAL_LAYERS = 7;

    private static final int CANDIDATES_PER_LAYER = 3;

    private final OSIVaultCrossLayerIntegrityEngine
            crossLayerIntegrityEngine;

    private final OSIVaultFinalRecoveryManifestEngine
            manifestEngine;

    private final OSIVaultVaultAuthorizationEngine
            authorizationEngine;

    private final OSIVaultArtifactEngine
            artifactEngine;

    private final OSIVaultArtifactCodec
            artifactCodec;

    public OSIVaultFinalContentService(
            OSIVaultCrossLayerIntegrityEngine
                    crossLayerIntegrityEngine,
            OSIVaultFinalRecoveryManifestEngine
                    manifestEngine,
            OSIVaultVaultAuthorizationEngine
                    authorizationEngine,
            OSIVaultArtifactEngine artifactEngine,
            OSIVaultArtifactCodec artifactCodec
    ) {

        this.crossLayerIntegrityEngine =
                Objects.requireNonNull(
                        crossLayerIntegrityEngine
                );

        this.manifestEngine =
                Objects.requireNonNull(manifestEngine);

        this.authorizationEngine =
                Objects.requireNonNull(authorizationEngine);

        this.artifactEngine =
                Objects.requireNonNull(artifactEngine);

        this.artifactCodec =
                Objects.requireNonNull(artifactCodec);
    }

    // ==================================================
    // INTERNAL ARTIFACT CANDIDATE
    // ==================================================

    private record ArtifactCandidate(
            String id,
            int layerNumber,
            String artifactId,
            String artifactType,
            String checksum,
            String evidenceReference,
            boolean valid
    ) {
    }

    // ==================================================
    // GET FINAL PHASE CONTENT
    // ==================================================

    public OSIVaultFinalContent getContent(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);
        Objects.requireNonNull(phase);

        requireAccessible(session, phase);

        return switch (phase) {

            case CROSS_LAYER_INTEGRITY ->
                    buildIntegrityContent(
                            dataset,
                            session
                    );

            case FINAL_MESSAGE_RECONSTRUCTION ->
                    buildManifestContent(
                            dataset,
                            session
                    );

            case VAULT_AUTHORIZATION ->
                    buildAuthorizationContent(
                            dataset,
                            session
                    );
        };
    }

    // ==================================================
    // PHASE I - CROSS-LAYER INTEGRITY
    // ==================================================

    private OSIVaultFinalContent buildIntegrityContent(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        crossLayerIntegrityEngine.verifyChain(
                dataset,
                session
        );

        List<ArtifactCandidate> candidates =
                createIntegrityCandidates(
                        dataset,
                        session
                );

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (ArtifactCandidate candidate : candidates) {

            Map<String, Object> record =
                    new LinkedHashMap<>();

            record.put(
                    "id",
                    candidate.id()
            );

            record.put(
                    "layerNumber",
                    candidate.layerNumber()
            );

            record.put(
                    "artifactId",
                    candidate.artifactId()
            );

            record.put(
                    "artifactType",
                    candidate.artifactType()
            );

            record.put(
                    "checksum",
                    candidate.checksum()
            );

            record.put(
                    "evidenceReference",
                    candidate.evidenceReference()
            );

            record.put(
                    "recordType",
                    "FICTIONAL_ARTIFACT_CANDIDATE"
            );

            records.add(
                    Map.copyOf(record)
            );
        }

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put("simulation", true);

        metadata.put(
                "requiredSelectionCount",
                TOTAL_LAYERS
        );

        metadata.put(
                "candidateCount",
                records.size()
        );

        metadata.put(
                "candidatesPerLayer",
                CANDIDATES_PER_LAYER
        );

        metadata.put(
                "requiredDependencyCount",
                TOTAL_LAYERS - 1
        );

        metadata.put(
                "checksumAlgorithm",
                "SHA-256"
        );

        metadata.put(
                "orderingRequired",
                true
        );

        metadata.put(
                "orderingDirection",
                "PHYSICAL_TO_APPLICATION"
        );

        metadata.put(
                "answerField",
                "orderedIds"
        );

        metadata.put(
                "referenceArtifacts",
                buildReferenceArtifacts(session)
        );

        return OSIVaultFinalContent.create(
                OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY,

                """
                Investigate the recovered artifact candidates.
                Compare their identifiers, evidence references
                and checksums against your recovered evidence.
                Select one valid artifact for each OSI layer.
                Arrange the seven selected records from the
                Physical layer to the Application layer.
                """.strip(),

                records,
                metadata
        );
    }

    // ==================================================
    // CREATE DETERMINISTIC INTEGRITY CANDIDATES
    // ==================================================

    private List<ArtifactCandidate> createIntegrityCandidates(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        List<ArtifactCandidate> candidates =
                new ArrayList<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            OSIVaultArtifact artifact =
                    session.requireLayerArtifact(layer);

            Map<String, Object> payload =
                    artifactCodec.requirePayload(
                            artifact
                    );

            String evidenceReference =
                    resolveEvidenceReference(
                            layer,
                            payload
                    );

            // Valid recovered artifact.

            candidates.add(
                    new ArtifactCandidate(
                            "",
                            layer,
                            artifact.id(),
                            artifact.type(),
                            artifact.checksum(),
                            evidenceReference,
                            true
                    )
            );

            // Synthetic distractor with mismatched checksum.

            candidates.add(
                    new ArtifactCandidate(
                            "",
                            layer,
                            artifact.id(),
                            artifact.type(),
                            artifactEngine.checksum(
                                    artifact.checksum()
                                            + "|UNVERIFIED"
                            ),
                            evidenceReference,
                            false
                    )
            );

            // Synthetic distractor with mismatched reference.

            candidates.add(
                    new ArtifactCandidate(
                            "",
                            layer,
                            artifact.id(),
                            artifact.type(),
                            artifact.checksum(),
                            evidenceReference
                                    + "-UNVERIFIED",
                            false
                    )
            );
        }

        Random random =
                deterministicRandom(
                        dataset,
                        session,
                        "FINAL-INTEGRITY-CANDIDATES-V1"
                );

        Collections.shuffle(
                candidates,
                random
        );

        List<ArtifactCandidate> identified =
                new ArrayList<>();

        for (int index = 0;
             index < candidates.size();
             index++) {

            ArtifactCandidate candidate =
                    candidates.get(index);

            identified.add(
                    new ArtifactCandidate(
                            "CORR-" + (index + 1),
                            candidate.layerNumber(),
                            candidate.artifactId(),
                            candidate.artifactType(),
                            candidate.checksum(),
                            candidate.evidenceReference(),
                            candidate.valid()
                    )
            );
        }

        return List.copyOf(identified);
    }

    // ==================================================
    // PUBLIC RECOVERED ARTIFACT REFERENCES
    // ==================================================

    private List<Map<String, Object>> buildReferenceArtifacts(
            OSIVaultSession session
    ) {

        List<Map<String, Object>> references =
                new ArrayList<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            OSIVaultArtifact artifact =
                    session.requireLayerArtifact(layer);

            Map<String, Object> payload =
                    artifactCodec.requirePayload(
                            artifact
                    );

            references.add(
                    Map.of(
                            "layerNumber", layer,
                            "artifactId", artifact.id(),
                            "artifactType", artifact.type(),
                            "checksum", artifact.checksum(),
                            "evidenceReference",
                            resolveEvidenceReference(
                                    layer,
                                    payload
                            )
                    )
            );
        }

        return List.copyOf(references);
    }

    // ==================================================
    // RESOLVE LAYER EVIDENCE REFERENCE
    // ==================================================

    private String resolveEvidenceReference(
            int layer,
            Map<String, Object> payload
    ) {

        return switch (layer) {

            case 1 ->
                    artifactCodec.requireString(
                            payload,
                            "signalId"
                    );

            case 2 ->
                    artifactCodec.requireString(
                            payload,
                            "archiveId"
                    );

            case 3 ->
                    artifactCodec.requireString(
                            payload,
                            "transmissionId"
                    );

            case 4 ->
                    artifactCodec.requireString(
                            payload,
                            "conversationId"
                    );

            case 5 ->
                    artifactCodec.requireString(
                            payload,
                            "sessionReference"
                    );

            case 6 ->
                    artifactCodec.requireString(
                            payload,
                            "decodedChecksum"
                    );

            case 7 ->
                    artifactCodec.requireString(
                            payload,
                            "messageId"
                    );

            default ->
                    throw new IllegalArgumentException(
                            "Invalid evidence layer."
                    );
        };
    }

    // ==================================================
    // VALIDATE PHASE I SUBMISSION
    // ==================================================

    public boolean matchesIntegritySubmission(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultMissionAnswer answer
    ) {

        Objects.requireNonNull(answer);

        requireAccessible(
                session,
                OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY
        );

        crossLayerIntegrityEngine.verifyChain(
                dataset,
                session
        );

        if (!answer.selectedIds().isEmpty()
                || !answer.fields().isEmpty()
                || !answer.text().isEmpty()) {

            return false;
        }

        List<String> submittedIds =
                answer.orderedIds();

        if (submittedIds.size() != TOTAL_LAYERS) {

            return false;
        }

        List<ArtifactCandidate> candidates =
                createIntegrityCandidates(
                        dataset,
                        session
                );

        Map<String, ArtifactCandidate> byId =
                new LinkedHashMap<>();

        for (ArtifactCandidate candidate : candidates) {

            byId.put(
                    candidate.id(),
                    candidate
            );
        }

        for (int index = 0;
             index < TOTAL_LAYERS;
             index++) {

            ArtifactCandidate candidate =
                    byId.get(
                            submittedIds.get(index)
                    );

            if (candidate == null
                    || !candidate.valid()
                    || candidate.layerNumber() != index + 1) {

                return false;
            }
        }

        return true;
    }

    // ==================================================
    // PHASE II - FINAL MESSAGE RECONSTRUCTION
    // ==================================================

    private OSIVaultFinalContent buildManifestContent(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        // Validate Phase I without exposing the expected
        // manifest or its reconstructed message.

        manifestEngine.buildVerifiedManifest(
                dataset,
                session
        );

        List<Map<String, Object>> records =
                List.of(

                        manifestField(
                                "originStation",
                                "Origin Station",
                                3,
                                "Identify the original station "
                                        + "from the recovered network evidence."
                        ),

                        manifestField(
                                "transmissionId",
                                "Transmission Identifier",
                                4,
                                "Identify the transmission associated "
                                        + "with the recovered data stream."
                        ),

                        manifestField(
                                "sessionReference",
                                "Session Reference",
                                5,
                                "Identify the restored session reference."
                        ),

                        manifestField(
                                "contentFormat",
                                "Content Format",
                                6,
                                "Identify the decoded message format."
                        ),

                        manifestField(
                                "messageId",
                                "Message Identifier",
                                7,
                                "Identify the verified application message."
                        ),

                        manifestField(
                                "messageIntegrity",
                                "Message Integrity",
                                7,
                                "Provide the verified SHA-256 "
                                        + "checksum of the original message."
                        )
                );

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put(
                "simulation",
                true
        );

        metadata.put(
                "requiredFields",
                OSIVaultFinalRecoveryManifestEngine
                        .REQUIRED_FIELDS
        );

        metadata.put(
                "requiredFieldCount",
                records.size()
        );

        metadata.put(
                "messageRequired",
                true
        );

        metadata.put(
                "messageField",
                "text"
        );

        metadata.put(
                "answerField",
                "fields"
        );

        metadata.put(
                "characterSet",
                "UTF-8"
        );

        metadata.put(
                "checksumAlgorithm",
                "SHA-256"
        );

        metadata.put(
                "preserveWhitespace",
                true
        );

        metadata.put(
                "normalizeWindowsLineEndings",
                true
        );

        return OSIVaultFinalContent.create(
                OSIVaultFinalPhase
                        .FINAL_MESSAGE_RECONSTRUCTION,

                """
                Reconstruct the final recovery manifest
                using your verified evidence from the
                Network, Transport, Session, Presentation
                and Application layers.

                Complete all six required fields and
                provide the recovered original message.
                Preserve the original message formatting.
                """.strip(),

                records,
                metadata
        );
    }

    // ==================================================
    // PUBLIC MANIFEST FIELD DEFINITION
    // ==================================================

    private Map<String, Object> manifestField(
            String field,
            String label,
            int sourceLayer,
            String description
    ) {

        return Map.of(
                "id", field,
                "field", field,
                "label", label,
                "sourceLayer", sourceLayer,
                "description", description,
                "required", true,
                "recordType",
                "FICTIONAL_MANIFEST_FIELD"
        );
    }

    // ==================================================
    // PHASE III - VAULT AUTHORIZATION
    // ==================================================

    private OSIVaultFinalContent buildAuthorizationContent(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        List<Map<String, Object>> records =
                authorizationEngine
                        .buildAuthorizationRecords(
                                dataset,
                                session
                        );

        Map<String, Object> metadata =
                new LinkedHashMap<>();

        metadata.put(
                "simulation",
                true
        );

        metadata.put(
                "requiredBindingCount",
                TOTAL_LAYERS
        );

        metadata.put(
                "uniqueKeysRequired",
                true
        );

        metadata.put(
                "answerField",
                "fields"
        );

        metadata.put(
                "answerKeyType",
                "AUTHORIZATION_RECORD_ID"
        );

        metadata.put(
                "answerValueType",
                "RECOVERED_LAYER_KEY"
        );

        metadata.put(
                "keySource",
                "RECOVERED_LAYER_KEYS"
        );

        return OSIVaultFinalContent.create(
                OSIVaultFinalPhase.VAULT_AUTHORIZATION,

                """
                Investigate the seven authorization records.
                Associate each recovery purpose with the
                corresponding recovered Layer Key.

                Every authorization record requires one
                unique Layer Key. All seven associations
                must be correct to authorize the vault.
                """.strip(),

                records,
                metadata
        );
    }

    // ==================================================
    // DETERMINISTIC CONTENT RANDOMIZATION
    // ==================================================

    private Random deterministicRandom(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            String namespace
    ) {

        StringBuilder material =
                new StringBuilder(namespace);

        material.append('|')
                .append(dataset.datasetId());

        for (OSIVaultArtifact artifact :
                session.orderedLayerArtifacts()) {

            material.append('|')
                    .append(artifact.id())
                    .append('|')
                    .append(artifact.checksum());
        }

        String checksum =
                artifactEngine.checksum(
                        material.toString()
                );

        long seed =
                Long.parseUnsignedLong(
                        checksum.substring(0, 16),
                        16
                );

        return new Random(seed);
    }

    // ==================================================
    // PHASE ACCESS VALIDATION
    // ==================================================

    private void requireAccessible(
            OSIVaultSession session,
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(session);
        Objects.requireNonNull(phase);

        session.requireFinalChallengeUnlocked();

        if (!session.isFinalPhaseAccessible(phase)) {

            throw new IllegalStateException(
                    "Final phase is not accessible: "
                            + phase.name()
            );
        }
    }
}
