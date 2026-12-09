package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.Objects;
import java.util.UUID;

public record OSIVaultFinalArtifact(
        String id,
        OSIVaultFinalPhase phase,
        String type,
        String contentType,
        String content,
        String checksum,
        String parentArtifactId
) {

    public static final String CONTENT_TYPE =
            "application/json";

    public static final int MAX_CONTENT_LENGTH =
            262_144;

    public OSIVaultFinalArtifact {

        Objects.requireNonNull(id, "Artifact ID is required.");
        Objects.requireNonNull(phase, "Final phase is required.");
        Objects.requireNonNull(type, "Artifact type is required.");
        Objects.requireNonNull(contentType);
        Objects.requireNonNull(content);
        Objects.requireNonNull(checksum);

        // ==============================================
        // ARTIFACT IDENTIFIER
        // ==============================================

        validateIdentifier(id);

        // ==============================================
        // FINAL ARTIFACT TYPE
        // ==============================================

        String expectedType =
                expectedType(phase);

        if (!expectedType.equals(type)) {

            throw new IllegalArgumentException(
                    "Final artifact type does not match phase."
            );
        }

        // ==============================================
        // CONTENT VALIDATION
        // ==============================================

        if (!CONTENT_TYPE.equals(contentType)) {

            throw new IllegalArgumentException(
                    "Unsupported final artifact content type."
            );
        }

        if (content.isBlank()
                || content.length() > MAX_CONTENT_LENGTH) {

            throw new IllegalArgumentException(
                    "Invalid final artifact content."
            );
        }

        // ==============================================
        // SHA-256 CHECKSUM FORMAT
        // ==============================================

        if (!checksum.matches("[0-9a-f]{64}")) {

            throw new IllegalArgumentException(
                    "Invalid final artifact checksum."
            );
        }

        // ==============================================
        // PARENT ARTIFACT DEPENDENCY
        // ==============================================

        if (phase == OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY) {

            if (parentArtifactId != null) {

                throw new IllegalArgumentException(
                        "First final artifact cannot have a final parent."
                );
            }

        } else {

            if (parentArtifactId == null
                    || parentArtifactId.isBlank()) {

                throw new IllegalArgumentException(
                        "Parent final artifact is required."
                );
            }

            validateIdentifier(parentArtifactId);

            if (id.equals(parentArtifactId)) {

                throw new IllegalArgumentException(
                        "Final artifact cannot reference itself."
                );
            }
        }
    }

    // ==================================================
    // EXPECTED ARTIFACT TYPE
    // ==================================================

    public static String expectedType(
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        return switch (phase) {

            case CROSS_LAYER_INTEGRITY ->
                    "VERIFIED_ARTIFACT_CHAIN";

            case FINAL_MESSAGE_RECONSTRUCTION ->
                    "FINAL_RECOVERY_MANIFEST";

            case VAULT_AUTHORIZATION ->
                    "VAULT_AUTHORIZATION";
        };
    }

    // ==================================================
    // PHASE SEQUENCE
    // ==================================================

    public int sequence() {

        return phase.getSequence();
    }

    // ==================================================
    // ROOT FINAL ARTIFACT
    // ==================================================

    public boolean rootArtifact() {

        return phase
                == OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY;
    }

    // ==================================================
    // IDENTIFIER VALIDATION
    // ==================================================

    private static void validateIdentifier(
            String identifier
    ) {

        try {

            UUID parsed =
                    UUID.fromString(identifier);

            if (!parsed.toString().equals(identifier)) {

                throw new IllegalArgumentException(
                        "Non-canonical final artifact identifier."
                );
            }

        } catch (IllegalArgumentException exception) {

            throw new IllegalArgumentException(
                    "Invalid final artifact identifier.",
                    exception
            );
        }
    }
}
