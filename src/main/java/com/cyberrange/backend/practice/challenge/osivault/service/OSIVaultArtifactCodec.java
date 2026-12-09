package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultArtifact;

import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultArtifactCodec {

    public static final String CONTENT_TYPE =
            "application/json";

    private final JsonMapper jsonMapper;

    public OSIVaultArtifactCodec(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public String encode(Map<String, Object> content) {

        Objects.requireNonNull(content);

        if (content.isEmpty()) {
            throw new IllegalArgumentException(
                    "Artifact content cannot be empty."
            );
        }

        try {
            return jsonMapper.writeValueAsString(content);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to encode artifact content.",
                    exception
            );
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> decode(String content) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "Artifact content is required."
            );
        }

        try {

            Map<String, Object> decoded =
                    jsonMapper.readValue(
                            content,
                            LinkedHashMap.class
                    );

            if (decoded == null || decoded.isEmpty()) {
                throw new IllegalArgumentException(
                        "Artifact content is empty."
                );
            }

            return decoded;

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Unable to decode artifact content.",
                    exception
            );
        }
    }

    public Map<String, Object> requirePayload(
            OSIVaultArtifact artifact
    ) {

        Objects.requireNonNull(artifact);

        Map<String, Object> envelope =
                decode(artifact.content());

        validateEnvelope(artifact, envelope);

        return requireObject(envelope, "payload");
    }

    public void validateEnvelope(
            OSIVaultArtifact artifact,
            Map<String, Object> envelope
    ) {

        if (requireInteger(envelope, "schemaVersion") != 1) {
            throw new IllegalStateException(
                    "Unsupported artifact schema."
            );
        }

        if (!artifact.missionId().equals(
                requireString(envelope, "missionId")
        )) {
            throw new IllegalStateException(
                    "Artifact mission mismatch."
            );
        }

        if (!artifact.type().equals(
                requireString(envelope, "artifactType")
        )) {
            throw new IllegalStateException(
                    "Artifact type mismatch."
            );
        }

        if (artifact.layerNumber() !=
                requireInteger(envelope, "layerNumber")) {
            throw new IllegalStateException(
                    "Artifact layer mismatch."
            );
        }

        if (!Objects.equals(
                artifact.parentArtifactId(),
                envelope.get("parentArtifactId")
        )) {
            throw new IllegalStateException(
                    "Artifact parent mismatch."
            );
        }

        requireObject(envelope, "payload");
    }

    public Map<String, Object> requireObject(
            Map<String, Object> content,
            String field
    ) {

        Object value = content.get(field);

        if (!(value instanceof Map<?, ?> source)) {
            throw new IllegalStateException(
                    "Invalid artifact object: " + field
            );
        }

        Map<String, Object> result =
                new LinkedHashMap<>();

        for (var entry : source.entrySet()) {

            if (!(entry.getKey() instanceof String key)
                    || key.isBlank()
                    || entry.getValue() == null) {

                throw new IllegalStateException(
                        "Invalid artifact object entry."
                );
            }

            result.put(key, entry.getValue());
        }

        return Collections.unmodifiableMap(result);
    }

    public String requireString(
            Map<String, Object> content,
            String field
    ) {

        Object value = content.get(field);

        if (!(value instanceof String text)
                || text.isBlank()) {

            throw new IllegalStateException(
                    "Missing artifact field: " + field
            );
        }

        return text;
    }

    public int requireInteger(
            Map<String, Object> content,
            String field
    ) {

        Object value = content.get(field);

        if (!(value instanceof Number number)) {
            throw new IllegalStateException(
                    "Invalid artifact number: " + field
            );
        }

        try {
            return new java.math.BigDecimal(
                    number.toString()
            ).intValueExact();

        } catch (ArithmeticException |
                 NumberFormatException exception) {

            throw new IllegalStateException(
                    "Invalid artifact integer: " + field,
                    exception
            );
        }
    }
}
