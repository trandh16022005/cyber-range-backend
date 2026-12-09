package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public record OSIVaultFinalContent(

        OSIVaultFinalPhase phase,

        String title,

        String instruction,

        String toolId,

        String interactionType,

        List<Map<String, Object>> records,

        Map<String, Object> metadata

) {

    public static final int MAX_RECORDS = 128;

    public static final int MAX_METADATA_FIELDS = 64;

    public static final int MAX_TEXT_LENGTH = 16384;

    public static final int MAX_IDENTIFIER_LENGTH = 128;

    public static final String INTEGRITY_TOOL =
            "artifact-correlation-workspace";

    public static final String MANIFEST_TOOL =
            "recovery-manifest-workspace";

    public static final String AUTHORIZATION_TOOL =
            "vault-authorization-workspace";

    public static final String INTEGRITY_INTERACTION =
            "ARTIFACT_CORRELATION";

    public static final String MANIFEST_INTERACTION =
            "MANIFEST_RECONSTRUCTION";

    public static final String AUTHORIZATION_INTERACTION =
            "KEY_ASSOCIATION";

    // ==================================================
    // CANONICAL CONSTRUCTOR
    // ==================================================

    public OSIVaultFinalContent {

        Objects.requireNonNull(
                phase,
                "Final phase is required."
        );

        validateText(
                title,
                "Final content title",
                200
        );

        validateText(
                instruction,
                "Final content instruction",
                MAX_TEXT_LENGTH
        );

        validateText(
                toolId,
                "Final content tool identifier",
                MAX_IDENTIFIER_LENGTH
        );

        validateText(
                interactionType,
                "Final content interaction type",
                MAX_IDENTIFIER_LENGTH
        );

        if (!expectedToolId(phase).equals(toolId)) {

            throw new IllegalArgumentException(
                    "Unexpected final phase tool."
            );
        }

        if (!expectedInteractionType(phase)
                .equals(interactionType)) {

            throw new IllegalArgumentException(
                    "Unexpected final interaction type."
            );
        }

        records = validateRecords(records);

        metadata = validateMetadata(metadata);
    }

    // ==================================================
    // FACTORY METHOD
    // ==================================================

    public static OSIVaultFinalContent create(
            OSIVaultFinalPhase phase,
            String instruction,
            List<Map<String, Object>> records,
            Map<String, Object> metadata
    ) {

        Objects.requireNonNull(phase);

        return new OSIVaultFinalContent(
                phase,
                phase.getDisplayName(),
                instruction,
                expectedToolId(phase),
                expectedInteractionType(phase),
                records,
                metadata
        );
    }

    // ==================================================
    // EXPECTED TOOL
    // ==================================================

    public static String expectedToolId(
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        return switch (phase) {

            case CROSS_LAYER_INTEGRITY ->
                    INTEGRITY_TOOL;

            case FINAL_MESSAGE_RECONSTRUCTION ->
                    MANIFEST_TOOL;

            case VAULT_AUTHORIZATION ->
                    AUTHORIZATION_TOOL;
        };
    }

    // ==================================================
    // EXPECTED INTERACTION
    // ==================================================

    public static String expectedInteractionType(
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        return switch (phase) {

            case CROSS_LAYER_INTEGRITY ->
                    INTEGRITY_INTERACTION;

            case FINAL_MESSAGE_RECONSTRUCTION ->
                    MANIFEST_INTERACTION;

            case VAULT_AUTHORIZATION ->
                    AUTHORIZATION_INTERACTION;
        };
    }

    // ==================================================
    // PHASE INFORMATION
    // ==================================================

    public int sequence() {

        return phase.getSequence();
    }

    public int recordCount() {

        return records.size();
    }

    public boolean requiresArtifactCorrelation() {

        return phase
                == OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY;
    }

    public boolean requiresManifestReconstruction() {

        return phase
                == OSIVaultFinalPhase.FINAL_MESSAGE_RECONSTRUCTION;
    }

    public boolean requiresKeyAssociation() {

        return phase
                == OSIVaultFinalPhase.VAULT_AUTHORIZATION;
    }

    // ==================================================
    // VALIDATE PUBLIC RECORDS
    // ==================================================

    private static List<Map<String, Object>> validateRecords(
            List<Map<String, Object>> records
    ) {

        Objects.requireNonNull(
                records,
                "Final content records are required."
        );

        if (records.isEmpty()) {

            throw new IllegalArgumentException(
                    "Final content records cannot be empty."
            );
        }

        if (records.size() > MAX_RECORDS) {

            throw new IllegalArgumentException(
                    "Too many final content records."
            );
        }

        Set<String> recordIds =
                new HashSet<>();

        List<Map<String, Object>> validated =
                new ArrayList<>();

        for (Map<String, Object> record : records) {

            Objects.requireNonNull(
                    record,
                    "Final content record is required."
            );

            Object rawId =
                    record.get("id");

            if (!(rawId instanceof String id)) {

                throw new IllegalArgumentException(
                        "Final content record identifier is required."
                );
            }

            validateText(
                    id,
                    "Final content record identifier",
                    MAX_IDENTIFIER_LENGTH
            );

            if (!recordIds.add(id)) {

                throw new IllegalArgumentException(
                        "Duplicate final content record identifier."
                );
            }

            validated.add(
                    immutableObject(record, 0)
            );
        }

        return List.copyOf(validated);
    }

    // ==================================================
    // VALIDATE PUBLIC METADATA
    // ==================================================

    private static Map<String, Object> validateMetadata(
            Map<String, Object> metadata
    ) {

        Objects.requireNonNull(
                metadata,
                "Final content metadata is required."
        );

        if (metadata.size() > MAX_METADATA_FIELDS) {

            throw new IllegalArgumentException(
                    "Too many final metadata fields."
            );
        }

        return immutableObject(
                metadata,
                0
        );
    }

    // ==================================================
    // RECURSIVE IMMUTABLE JSON OBJECT
    // ==================================================

    private static Map<String, Object> immutableObject(
            Map<?, ?> source,
            int depth
    ) {

        requireValidDepth(depth);

        if (source.size() > 256) {

            throw new IllegalArgumentException(
                    "Final content object is too large."
            );
        }

        Map<String, Object> result =
                new LinkedHashMap<>();

        for (var entry : source.entrySet()) {

            if (!(entry.getKey() instanceof String key)) {

                throw new IllegalArgumentException(
                        "Invalid final content field name."
                );
            }

            validateText(
                    key,
                    "Final content field name",
                    MAX_IDENTIFIER_LENGTH
            );

            result.put(
                    key,
                    immutableValue(
                            entry.getValue(),
                            depth + 1
                    )
            );
        }

        return java.util.Collections.unmodifiableMap(
                result
        );
    }

    // ==================================================
    // RECURSIVE IMMUTABLE JSON VALUE
    // ==================================================

    private static Object immutableValue(
            Object value,
            int depth
    ) {

        requireValidDepth(depth);

        Objects.requireNonNull(
                value,
                "Final content value cannot be null."
        );

        if (value instanceof String text) {

            if (text.length() > MAX_TEXT_LENGTH) {

                throw new IllegalArgumentException(
                        "Final content text is too long."
                );
            }

            return text;
        }

        if (value instanceof Boolean
                || value instanceof Integer
                || value instanceof Long
                || value instanceof Short
                || value instanceof Byte
                || value instanceof java.math.BigDecimal
                || value instanceof java.math.BigInteger) {

            return value;
        }

        if (value instanceof Double number) {

            if (!Double.isFinite(number)) {

                throw new IllegalArgumentException(
                        "Invalid final content number."
                );
            }

            return number;
        }

        if (value instanceof Float number) {

            if (!Float.isFinite(number)) {

                throw new IllegalArgumentException(
                        "Invalid final content number."
                );
            }

            return number;
        }

        if (value instanceof Map<?, ?> object) {

            return immutableObject(
                    object,
                    depth
            );
        }

        if (value instanceof List<?> list) {

            if (list.size() > 256) {

                throw new IllegalArgumentException(
                        "Final content array is too large."
                );
            }

            List<Object> result =
                    new ArrayList<>();

            for (Object item : list) {

                result.add(
                        immutableValue(
                                item,
                                depth + 1
                        )
                );
            }

            return List.copyOf(result);
        }

        throw new IllegalArgumentException(
                "Unsupported final content value type."
        );
    }

    // ==================================================
    // VALIDATE NESTING DEPTH
    // ==================================================

    private static void requireValidDepth(
            int depth
    ) {

        if (depth > 12) {

            throw new IllegalArgumentException(
                    "Final content nesting is too deep."
            );
        }
    }

    // ==================================================
    // VALIDATE TEXT
    // ==================================================

    private static void validateText(
            String value,
            String field,
            int maxLength
    ) {

        if (value == null
                || value.isBlank()) {

            throw new IllegalArgumentException(
                    field + " is required."
            );
        }

        if (value.length() > maxLength) {

            throw new IllegalArgumentException(
                    field + " is too long."
            );
        }
    }
}
