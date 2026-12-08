package com.cyberrange.backend.practice.challenge.osivault.service;

import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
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
}
