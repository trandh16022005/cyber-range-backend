package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

@Component
public class OSIVaultVaultAuthorizationEngine {

    public static final int AUTHORIZATION_VERSION = 1;

    private static final int TOTAL_LAYERS = 7;

    private static final String CHECKSUM_ALGORITHM =
            "SHA-256";

    private final OSIVaultFinalRecoveryManifestEngine
            manifestEngine;

    private final OSIVaultFinalArtifactEngine
            finalArtifactEngine;

    private final OSIVaultArtifactEngine
            artifactEngine;

    private final OSIVaultArtifactCodec
            artifactCodec;

    private final OSIVaultLayerKeyEngine
            layerKeyEngine;

    public OSIVaultVaultAuthorizationEngine(
            OSIVaultFinalRecoveryManifestEngine manifestEngine,
            OSIVaultFinalArtifactEngine finalArtifactEngine,
            OSIVaultArtifactEngine artifactEngine,
            OSIVaultArtifactCodec artifactCodec,
            OSIVaultLayerKeyEngine layerKeyEngine
    ) {

        this.manifestEngine =
                Objects.requireNonNull(manifestEngine);

        this.finalArtifactEngine =
                Objects.requireNonNull(finalArtifactEngine);

        this.artifactEngine =
                Objects.requireNonNull(artifactEngine);

        this.artifactCodec =
                Objects.requireNonNull(artifactCodec);

        this.layerKeyEngine =
                Objects.requireNonNull(layerKeyEngine);
    }

    // ==================================================
    // INTERNAL AUTHORIZATION RECORD
    // ==================================================

    private record AuthorizationRecord(
            String id,
            int layerNumber,
            String purpose,
            String description,
            String artifactId,
            String artifactType,
            String artifactChecksum,
            String layerKey
    ) {
    }

    // ==================================================
    // BUILD STUDENT AUTHORIZATION RECORDS
    // ==================================================

    public List<Map<String, Object>> buildAuthorizationRecords(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        requireAccessible(session);

        manifestEngine.requireVerifiedManifest(
                dataset,
                session
        );

        List<AuthorizationRecord> records =
                createInternalRecords(
                        dataset,
                        session
                );

        List<Map<String, Object>> publicRecords =
                new ArrayList<>();

        for (AuthorizationRecord record : records) {

            Map<String, Object> view =
                    new LinkedHashMap<>();

            view.put(
                    "id",
                    record.id()
            );

            view.put(
                    "purpose",
                    record.purpose()
            );

            view.put(
                    "description",
                    record.description()
            );

            view.put(
                    "recordType",
                    "FICTIONAL_AUTHORIZATION_RECORD"
            );

            publicRecords.add(
                    Map.copyOf(view)
            );
        }

        return List.copyOf(publicRecords);
    }

    // ==================================================
    // VALIDATE STUDENT AUTHORIZATION SUBMISSION
    // ==================================================

    public boolean matchesSubmission(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultMissionAnswer answer
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);
        Objects.requireNonNull(answer);

        requireAccessible(session);

        manifestEngine.requireVerifiedManifest(
                dataset,
                session
        );

        if (!answer.selectedIds().isEmpty()
                || !answer.orderedIds().isEmpty()
                || !answer.text().isEmpty()) {

            return false;
        }

        List<AuthorizationRecord> records =
                createInternalRecords(
                        dataset,
                        session
                );

        Map<String, String> submittedFields =
                answer.fields();

        if (submittedFields.size() != TOTAL_LAYERS) {

            return false;
        }

        Set<String> submittedKeys =
                new HashSet<>();

        for (AuthorizationRecord record : records) {

            String submittedKey =
                    submittedFields.get(
                            record.id()
                    );

            if (submittedKey == null
                    || submittedKey.isBlank()) {

                return false;
            }

            if (!submittedKeys.add(submittedKey)) {

                return false;
            }

            if (!record.layerKey().equals(
                    submittedKey
            )) {

                return false;
            }

            OSIVaultLayer layer =
                    OSIVaultLayer.fromNumber(
                            record.layerNumber()
                    );

            OSIVaultArtifact artifact =
                    session.requireLayerArtifact(
                            record.layerNumber()
                    );

            if (!layerKeyEngine.verifyKey(
                    dataset,
                    layer,
                    artifact,
                    submittedKey
            )) {

                return false;
            }
        }

        return submittedKeys.size() == TOTAL_LAYERS;
    }

    // ==================================================
    // BUILD VERIFIED VAULT AUTHORIZATION
    // ==================================================

    public Map<String, Object> buildVerifiedAuthorization(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        session.requireFinalChallengeUnlocked();

        if (!session.finalProgress()
                .messageReconstructed()) {

            throw new IllegalStateException(
                    "Final recovery manifest is required."
            );
        }

        Map<String, Object> manifest =
                manifestEngine.requireVerifiedManifest(
                        dataset,
                        session
                );

        OSIVaultFinalArtifact parentArtifact =
                session.requireFinalArtifact(
                        OSIVaultFinalPhase
                                .FINAL_MESSAGE_RECONSTRUCTION
                );

        List<AuthorizationRecord> records =
                createInternalRecords(
                        dataset,
                        session
                );

        List<Map<String, Object>> verifiedBindings =
                new ArrayList<>();

        // Canonical layer order for persisted authorization.

        List<AuthorizationRecord> orderedRecords =
                records.stream()
                        .sorted(
                                java.util.Comparator.comparingInt(
                                        AuthorizationRecord::layerNumber
                                )
                        )
                        .toList();

        for (AuthorizationRecord record :
                orderedRecords) {

            Map<String, Object> binding =
                    new LinkedHashMap<>();

            binding.put(
                    "recordId",
                    record.id()
            );

            binding.put(
                    "layerNumber",
                    record.layerNumber()
            );

            binding.put(
                    "purpose",
                    record.purpose()
            );

            binding.put(
                    "artifactId",
                    record.artifactId()
            );

            binding.put(
                    "artifactType",
                    record.artifactType()
            );

            binding.put(
                    "artifactChecksum",
                    record.artifactChecksum()
            );

            binding.put(
                    "layerKeyFingerprint",
                    artifactEngine.checksum(
                            record.layerKey()
                    )
            );

            binding.put(
                    "verified",
                    true
            );

            verifiedBindings.add(
                    Map.copyOf(binding)
            );
        }

        String manifestChecksum =
                text(
                        manifest,
                        "manifestChecksum"
                );

        String chainChecksum =
                text(
                        manifest,
                        "chainChecksum"
                );

        String authorizationChecksum =
                calculateAuthorizationChecksum(
                        dataset,
                        parentArtifact,
                        manifestChecksum,
                        chainChecksum,
                        orderedRecords
                );

        Map<String, Object> authorization =
                new LinkedHashMap<>();

        authorization.put(
                "authorizationVersion",
                AUTHORIZATION_VERSION
        );

        authorization.put(
                "datasetId",
                dataset.datasetId()
        );

        authorization.put(
                "archiveId",
                dataset.requireResource("archive-id")
        );

        authorization.put(
                "recoveryReference",
                dataset.requireResource(
                        "recovery-reference"
                )
        );

        authorization.put(
                "parentFinalArtifactId",
                parentArtifact.id()
        );

        authorization.put(
                "parentFinalArtifactChecksum",
                parentArtifact.checksum()
        );

        authorization.put(
                "chainChecksum",
                chainChecksum
        );

        authorization.put(
                "manifestChecksum",
                manifestChecksum
        );

        authorization.put(
                "messageId",
                text(manifest, "messageId")
        );

        authorization.put(
                "messageIntegrity",
                text(manifest, "messageIntegrity")
        );

        authorization.put(
                "verifiedBindings",
                List.copyOf(verifiedBindings)
        );

        authorization.put(
                "verifiedLayerCount",
                TOTAL_LAYERS
        );

        authorization.put(
                "verifiedKeyCount",
                TOTAL_LAYERS
        );

        authorization.put(
                "verifiedBindingCount",
                verifiedBindings.size()
        );

        authorization.put(
                "authorizationChecksum",
                authorizationChecksum
        );

        authorization.put(
                "checksumAlgorithm",
                CHECKSUM_ALGORITHM
        );

        authorization.put(
                "manifestVerified",
                true
        );

        authorization.put(
                "vaultAuthorized",
                true
        );

        authorization.put(
                "authorizationStatus",
                "AUTHORIZED"
        );

        return Map.copyOf(authorization);
    }

    // ==================================================
    // REQUIRE PERSISTED VERIFIED AUTHORIZATION
    // ==================================================

    public Map<String, Object> requireVerifiedAuthorization(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        if (!session.finalProgress()
                .vaultAuthorized()) {

            throw new IllegalStateException(
                    "Vault authorization is unavailable."
            );
        }

        finalArtifactEngine.validateCompletedChain(
                dataset,
                session
        );

        Map<String, Object> storedAuthorization =
                finalArtifactEngine.requirePhasePayload(
                        dataset,
                        session,
                        OSIVaultFinalPhase
                                .VAULT_AUTHORIZATION
                );

        Map<String, Object> expectedAuthorization =
                buildVerifiedAuthorization(
                        dataset,
                        session
                );

        String storedChecksum =
                text(
                        storedAuthorization,
                        "authorizationChecksum"
                );

        String expectedChecksum =
                text(
                        expectedAuthorization,
                        "authorizationChecksum"
                );

        require(
                storedChecksum.equals(expectedChecksum),
                "Vault authorization checksum mismatch."
        );

        Map<String, Object> normalizedExpected =
                artifactCodec.decode(
                        artifactCodec.encode(
                                expectedAuthorization
                        )
                );

        require(
                normalizedExpected.equals(
                        storedAuthorization
                ),
                "Persisted vault authorization mismatch."
        );

        require(
                Boolean.TRUE.equals(
                        storedAuthorization.get(
                                "vaultAuthorized"
                        )
                ),
                "Vault authorization is incomplete."
        );

        return storedAuthorization;
    }

    // ==================================================
    // CREATE INTERNAL AUTHORIZATION RECORDS
    // ==================================================

    private List<AuthorizationRecord> createInternalRecords(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        session.requireFinalChallengeUnlocked();

        List<Integer> layerNumbers =
                new ArrayList<>();

        for (int layer = 1;
             layer <= TOTAL_LAYERS;
             layer++) {

            layerNumbers.add(layer);
        }

        OSIVaultFinalArtifact manifestArtifact =
                session.requireFinalArtifact(
                        OSIVaultFinalPhase
                                .FINAL_MESSAGE_RECONSTRUCTION
                );

        String seedMaterial =
                "OSIVAULT-AUTHORIZATION-ORDER-V1"
                        + "|" + dataset.datasetId()
                        + "|" + manifestArtifact.id()
                        + "|" + manifestArtifact.checksum();

        String seedChecksum =
                artifactEngine.checksum(
                        seedMaterial
                );

        long seed =
                Long.parseUnsignedLong(
                        seedChecksum.substring(0, 16),
                        16
                );

        Collections.shuffle(
                layerNumbers,
                new Random(seed)
        );

        List<AuthorizationRecord> records =
                new ArrayList<>();

        Set<String> uniqueKeys =
                new HashSet<>();

        for (int index = 0;
             index < layerNumbers.size();
             index++) {

            int layerNumber =
                    layerNumbers.get(index);

            OSIVaultLayer layer =
                    OSIVaultLayer.fromNumber(
                            layerNumber
                    );

            OSIVaultArtifact artifact =
                    session.requireLayerArtifact(
                            layerNumber
                    );

            String key =
                    session.requireLayerKey(
                            layerNumber
                    );

            require(
                    uniqueKeys.add(key),
                    "Duplicate recovered layer key."
            );

            require(
                    artifactEngine.verifyIntegrity(
                            artifact
                    ),
                    "Authorization artifact integrity failed."
            );

            require(
                    layerKeyEngine.verifyKey(
                            dataset,
                            layer,
                            artifact,
                            key
                    ),
                    "Authorization layer key verification failed."
            );

            String recordId =
                    "AUTH-" + (index + 1);

            records.add(
                    new AuthorizationRecord(
                            recordId,
                            layerNumber,
                            authorizationPurpose(
                                    layerNumber
                            ),
                            authorizationDescription(
                                    layerNumber
                            ),
                            artifact.id(),
                            artifact.type(),
                            artifact.checksum(),
                            key
                    )
            );
        }

        require(
                records.size() == TOTAL_LAYERS,
                "Incomplete authorization records."
        );

        return List.copyOf(records);
    }

    // ==================================================
    // AUTHORIZATION PURPOSE
    // ==================================================

    private String authorizationPurpose(
            int layerNumber
    ) {

        return switch (layerNumber) {

            case 1 ->
                    "Signal Recovery";

            case 2 ->
                    "Frame Integrity";

            case 3 ->
                    "Network Reconstruction";

            case 4 ->
                    "Stream Recovery";

            case 5 ->
                    "Session Recovery";

            case 6 ->
                    "Data Integrity";

            case 7 ->
                    "Message Verification";

            default ->
                    throw new IllegalArgumentException(
                            "Invalid authorization layer."
                    );
        };
    }

    // ==================================================
    // AUTHORIZATION DESCRIPTION
    // ==================================================

    private String authorizationDescription(
            int layerNumber
    ) {

        return switch (layerNumber) {

            case 1 ->
                    "Authorize the evidence that represents "
                            + "the recovered binary signal after "
                            + "noise filtering.";

            case 2 ->
                    "Authorize the evidence that represents "
                            + "validated frame payloads and "
                            + "their integrity checks.";

            case 3 ->
                    "Authorize the evidence that represents "
                            + "the reconstructed route and "
                            + "archive transmission context.";

            case 4 ->
                    "Authorize the evidence that represents "
                            + "the correctly ordered segments "
                            + "and recovered data stream.";

            case 5 ->
                    "Authorize the evidence that represents "
                            + "the restored conversation and "
                            + "verified recovery checkpoint.";

            case 6 ->
                    "Authorize the evidence that represents "
                            + "decoded message data, its format "
                            + "and integrity information.";

            case 7 ->
                    "Authorize the evidence that represents "
                            + "the reconstructed and verified "
                            + "original application message.";

            default ->
                    throw new IllegalArgumentException(
                            "Invalid authorization layer."
                    );
        };
    }

    // ==================================================
    // DETERMINISTIC AUTHORIZATION CHECKSUM
    // ==================================================

    private String calculateAuthorizationChecksum(
            OSIVaultDataset dataset,
            OSIVaultFinalArtifact parentArtifact,
            String manifestChecksum,
            String chainChecksum,
            List<AuthorizationRecord> records
    ) {

        StringBuilder material =
                new StringBuilder(
                        "OSIVAULT-VAULT-AUTHORIZATION-V1"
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
                manifestChecksum
        );

        appendValue(
                material,
                chainChecksum
        );

        for (AuthorizationRecord record : records) {

            appendValue(
                    material,
                    record.id()
            );

            appendValue(
                    material,
                    Integer.toString(
                            record.layerNumber()
                    )
            );

            appendValue(
                    material,
                    record.artifactId()
            );

            appendValue(
                    material,
                    record.artifactType()
            );

            appendValue(
                    material,
                    record.artifactChecksum()
            );

            appendValue(
                    material,
                    artifactEngine.checksum(
                            record.layerKey()
                    )
            );
        }

        return artifactEngine.checksum(
                material.toString()
        );
    }

    // ==================================================
    // LENGTH-PREFIXED CHECKSUM MATERIAL
    // ==================================================

    private void appendValue(
            StringBuilder material,
            String value
    ) {

        Objects.requireNonNull(value);

        int length =
                value.getBytes(
                        StandardCharsets.UTF_8
                ).length;

        material.append('\n')
                .append(length)
                .append(':')
                .append(value);
    }

    // ==================================================
    // PHASE ACCESS VALIDATION
    // ==================================================

    private void requireAccessible(
            OSIVaultSession session
    ) {

        Objects.requireNonNull(session);

        session.requireFinalChallengeUnlocked();

        if (!session.isFinalPhaseAccessible(
                OSIVaultFinalPhase.VAULT_AUTHORIZATION
        )) {

            throw new IllegalStateException(
                    "Vault authorization is not accessible."
            );
        }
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
