package com.cyberrange.backend.practice.challenge.osivault.model;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record OSIVaultFinalValidationResult(

        OSIVaultFinalPhase phase,

        boolean correct,

        String message,

        Map<String, Object> verifiedPayload

) {

    public static final int MAX_MESSAGE_LENGTH = 2048;

    private static final int MAX_PAYLOAD_DEPTH = 12;

    private static final int MAX_OBJECT_FIELDS = 256;

    private static final int MAX_ARRAY_ITEMS = 256;

    private static final int MAX_STRING_LENGTH = 16384;

    // ==================================================
    // CANONICAL CONSTRUCTOR
    // ==================================================

    public OSIVaultFinalValidationResult {

        Objects.requireNonNull(
                phase,
                "Final validation phase is required."
        );

        validateMessage(message);

        if (correct) {

            Objects.requireNonNull(
                    verifiedPayload,
                    "Successful validation requires a payload."
            );

            if (verifiedPayload.isEmpty()) {

                throw new IllegalArgumentException(
                        "Verified payload cannot be empty."
                );
            }

            verifiedPayload =
                    immutableObject(
                            verifiedPayload,
                            0
                    );

            validateSuccessfulPayload(
                    phase,
                    verifiedPayload
            );

        } else {

            if (verifiedPayload != null
                    && !verifiedPayload.isEmpty()) {

                throw new IllegalArgumentException(
                        "Failed validation cannot contain "
                                + "a verified payload."
                );
            }

            verifiedPayload = Map.of();
        }
    }

    // ==================================================
    // SUCCESS FACTORY
    // ==================================================

    public static OSIVaultFinalValidationResult success(
            OSIVaultFinalPhase phase,
            String message,
            Map<String, Object> verifiedPayload
    ) {

        return new OSIVaultFinalValidationResult(
                phase,
                true,
                message,
                verifiedPayload
        );
    }

    // ==================================================
    // FAILURE FACTORY
    // ==================================================

    public static OSIVaultFinalValidationResult failure(
            OSIVaultFinalPhase phase,
            String message
    ) {

        return new OSIVaultFinalValidationResult(
                phase,
                false,
                message,
                Map.of()
        );
    }

    // ==================================================
    // RESULT INFORMATION
    // ==================================================

    public boolean successful() {

        return correct;
    }

    public boolean failed() {

        return !correct;
    }

    public boolean hasVerifiedPayload() {

        return correct
                && !verifiedPayload.isEmpty();
    }

    public int phaseSequence() {

        return phase.getSequence();
    }

    public String expectedArtifactType() {

        return OSIVaultFinalArtifact.expectedType(
                phase
        );
    }

    // ==================================================
    // REQUIRE VERIFIED PAYLOAD
    // ==================================================

    public Map<String, Object> requireVerifiedPayload() {

        if (!hasVerifiedPayload()) {

            throw new IllegalStateException(
                    "Verified final payload is unavailable."
            );
        }

        return verifiedPayload;
    }

    // ==================================================
    // REQUIRE EXPECTED PHASE
    // ==================================================

    public void requirePhase(
            OSIVaultFinalPhase expectedPhase
    ) {

        Objects.requireNonNull(expectedPhase);

        if (phase != expectedPhase) {

            throw new IllegalStateException(
                    "Final validation phase mismatch."
            );
        }
    }

    // ==================================================
    // VALIDATE SUCCESSFUL PAYLOAD
    // ==================================================

    private static void validateSuccessfulPayload(
            OSIVaultFinalPhase phase,
            Map<String, Object> payload
    ) {

        requireNonBlankString(
                payload,
                "datasetId"
        );

        requireNonBlankString(
                payload,
                "archiveId"
        );

        requireChecksum(
                payload,
                "chainChecksum"
        );

        requireStringValue(
                payload,
                "checksumAlgorithm",
                "SHA-256"
        );

        switch (phase) {

            case CROSS_LAYER_INTEGRITY ->
                    validateIntegrityPayload(
                            payload
                    );

            case FINAL_MESSAGE_RECONSTRUCTION ->
                    validateManifestPayload(
                            payload
                    );

            case VAULT_AUTHORIZATION ->
                    validateAuthorizationPayload(
                            payload
                    );
        }
    }

    // ==================================================
    // PHASE I PAYLOAD VALIDATION
    // ==================================================

    private static void validateIntegrityPayload(
            Map<String, Object> payload
    ) {

        requireTrue(
                payload,
                "integrityVerified"
        );

        requireStringValue(
                payload,
                "verificationStatus",
                "VERIFIED"
        );

        requireIntegerValue(
                payload,
                "verifiedLayerCount",
                7
        );

        requireIntegerValue(
                payload,
                "verifiedMissionCount",
                21
        );

        requireIntegerValue(
                payload,
                "verifiedKeyCount",
                7
        );

        requireIntegerValue(
                payload,
                "verifiedDependencyCount",
                6
        );

        requireListSize(
                payload,
                "verifiedArtifacts",
                7
        );

        requireListSize(
                payload,
                "verifiedDependencies",
                6
        );

        requireChecksum(
                payload,
                "messageIntegrity"
        );
    }

    // ==================================================
    // PHASE II PAYLOAD VALIDATION
    // ==================================================

    private static void validateManifestPayload(
            Map<String, Object> payload
    ) {

        requireTrue(
                payload,
                "manifestVerified"
        );

        requireTrue(
                payload,
                "messageVerified"
        );

        requireStringValue(
                payload,
                "verificationStatus",
                "VERIFIED"
        );

        requireIntegerValue(
                payload,
                "manifestVersion",
                1
        );

        requireIntegerValue(
                payload,
                "requiredFieldCount",
                6
        );

        requireObjectSize(
                payload,
                "fields",
                6
        );

        requireObjectSize(
                payload,
                "sourceReferences",
                7
        );

        requireNonBlankString(
                payload,
                "recoveredMessage"
        );

        requireNonBlankString(
                payload,
                "parentFinalArtifactId"
        );

        requireChecksum(
                payload,
                "parentFinalArtifactChecksum"
        );

        requireChecksum(
                payload,
                "manifestChecksum"
        );

        requireChecksum(
                payload,
                "recoveredChecksum"
        );

        requireChecksum(
                payload,
                "messageIntegrity"
        );

        if (!payload.get("recoveredChecksum")
                .equals(
                        payload.get("messageIntegrity")
                )) {

            throw new IllegalArgumentException(
                    "Recovered message integrity mismatch."
            );
        }
    }

    // ==================================================
    // PHASE III PAYLOAD VALIDATION
    // ==================================================

    private static void validateAuthorizationPayload(
            Map<String, Object> payload
    ) {

        requireTrue(
                payload,
                "manifestVerified"
        );

        requireTrue(
                payload,
                "vaultAuthorized"
        );

        requireStringValue(
                payload,
                "authorizationStatus",
                "AUTHORIZED"
        );

        requireIntegerValue(
                payload,
                "authorizationVersion",
                1
        );

        requireIntegerValue(
                payload,
                "verifiedLayerCount",
                7
        );

        requireIntegerValue(
                payload,
                "verifiedKeyCount",
                7
        );

        requireIntegerValue(
                payload,
                "verifiedBindingCount",
                7
        );

        requireListSize(
                payload,
                "verifiedBindings",
                7
        );

        requireNonBlankString(
                payload,
                "parentFinalArtifactId"
        );

        requireNonBlankString(
                payload,
                "recoveryReference"
        );

        requireChecksum(
                payload,
                "parentFinalArtifactChecksum"
        );

        requireChecksum(
                payload,
                "manifestChecksum"
        );

        requireChecksum(
                payload,
                "authorizationChecksum"
        );

        requireChecksum(
                payload,
                "messageIntegrity"
        );
    }

    // ==================================================
    // IMMUTABLE JSON OBJECT
    // ==================================================

    private static Map<String, Object> immutableObject(
            Map<?, ?> source,
            int depth
    ) {

        requireValidDepth(depth);

        if (source.size() > MAX_OBJECT_FIELDS) {

            throw new IllegalArgumentException(
                    "Verified payload object is too large."
            );
        }

        Map<String, Object> result =
                new LinkedHashMap<>();

        for (var entry : source.entrySet()) {

            if (!(entry.getKey() instanceof String key)
                    || key.isBlank()
                    || key.length() > 128) {

                throw new IllegalArgumentException(
                        "Invalid verified payload field."
                );
            }

            result.put(
                    key,
                    immutableValue(
                            entry.getValue(),
                            depth + 1
                    )
            );
        }

        return Collections.unmodifiableMap(
                result
        );
    }

    // ==================================================
    // IMMUTABLE JSON VALUE
    // ==================================================

    private static Object immutableValue(
            Object value,
            int depth
    ) {

        requireValidDepth(depth);

        Objects.requireNonNull(
                value,
                "Verified payload value cannot be null."
        );

        if (value instanceof String text) {

            if (text.length() > MAX_STRING_LENGTH) {

                throw new IllegalArgumentException(
                        "Verified payload text is too long."
                );
            }

            return text;
        }

        if (value instanceof Boolean
                || value instanceof Integer
                || value instanceof Long
                || value instanceof Short
                || value instanceof Byte
                || value instanceof BigDecimal
                || value instanceof BigInteger) {

            return value;
        }

        if (value instanceof Double number) {

            if (!Double.isFinite(number)) {

                throw new IllegalArgumentException(
                        "Invalid verified payload number."
                );
            }

            return number;
        }

        if (value instanceof Float number) {

            if (!Float.isFinite(number)) {

                throw new IllegalArgumentException(
                        "Invalid verified payload number."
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

            if (list.size() > MAX_ARRAY_ITEMS) {

                throw new IllegalArgumentException(
                        "Verified payload array is too large."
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
                "Unsupported verified payload value type."
        );
    }

    // ==================================================
    // VALIDATION HELPERS
    // ==================================================

    private static void validateMessage(
            String message
    ) {

        if (message == null
                || message.isBlank()) {

            throw new IllegalArgumentException(
                    "Final validation message is required."
            );
        }

        if (message.length() > MAX_MESSAGE_LENGTH) {

            throw new IllegalArgumentException(
                    "Final validation message is too long."
            );
        }
    }

    private static void requireValidDepth(
            int depth
    ) {

        if (depth > MAX_PAYLOAD_DEPTH) {

            throw new IllegalArgumentException(
                    "Verified payload nesting is too deep."
            );
        }
    }

    private static void requireTrue(
            Map<String, Object> payload,
            String field
    ) {

        if (!Boolean.TRUE.equals(
                payload.get(field)
        )) {

            throw new IllegalArgumentException(
                    "Invalid verification state: " + field
            );
        }
    }

    private static void requireNonBlankString(
            Map<String, Object> payload,
            String field
    ) {

        Object value =
                payload.get(field);

        if (!(value instanceof String text)
                || text.isBlank()) {

            throw new IllegalArgumentException(
                    "Missing verified payload field: "
                            + field
            );
        }
    }

    private static void requireStringValue(
            Map<String, Object> payload,
            String field,
            String expected
    ) {

        if (!expected.equals(
                payload.get(field)
        )) {

            throw new IllegalArgumentException(
                    "Unexpected verified payload field: "
                            + field
            );
        }
    }

    private static void requireChecksum(
            Map<String, Object> payload,
            String field
    ) {

        Object value =
                payload.get(field);

        if (!(value instanceof String checksum)
                || !checksum.matches("[0-9a-f]{64}")) {

            throw new IllegalArgumentException(
                    "Invalid verified payload checksum: "
                            + field
            );
        }
    }

    private static void requireIntegerValue(
            Map<String, Object> payload,
            String field,
            int expected
    ) {

        Object value =
                payload.get(field);

        if (!(value instanceof Number number)) {

            throw new IllegalArgumentException(
                    "Invalid verified payload number: "
                            + field
            );
        }

        int actual;

        try {

            actual = new BigDecimal(
                    number.toString()
            ).intValueExact();

        } catch (ArithmeticException |
                 NumberFormatException exception) {

            throw new IllegalArgumentException(
                    "Invalid verified payload integer: "
                            + field,
                    exception
            );
        }

        if (actual != expected) {

            throw new IllegalArgumentException(
                    "Unexpected verified payload number: "
                            + field
            );
        }
    }

    private static void requireListSize(
            Map<String, Object> payload,
            String field,
            int expected
    ) {

        Object value =
                payload.get(field);

        if (!(value instanceof List<?> list)
                || list.size() != expected) {

            throw new IllegalArgumentException(
                    "Invalid verified payload list: "
                            + field
            );
        }
    }

    private static void requireObjectSize(
            Map<String, Object> payload,
            String field,
            int expected
    ) {

        Object value =
                payload.get(field);

        if (!(value instanceof Map<?, ?> object)
                || object.size() != expected) {

            throw new IllegalArgumentException(
                    "Invalid verified payload object: "
                            + field
            );
        }
    }
}
