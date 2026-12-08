package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultAttemptState;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultAttemptStateCodec {

    private final JsonMapper jsonMapper;

    public OSIVaultAttemptStateCodec(
            JsonMapper jsonMapper
    ) {
        this.jsonMapper = jsonMapper;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> encode(
            OSIVaultAttemptState state
    ) {

        Objects.requireNonNull(state);

        Map<String, Object> encoded =
                jsonMapper.convertValue(
                        state,
                        LinkedHashMap.class
                );

        return new LinkedHashMap<>(encoded);
    }

    public OSIVaultAttemptState decode(
            Map<String, Object> resultData
    ) {

        if (resultData == null || resultData.isEmpty()) {

            throw new IllegalStateException(
                    "OSIVault attempt state is unavailable."
            );
        }

        Object schemaVersion =
                resultData.get("schemaVersion");

        if (!(schemaVersion instanceof Number version)
                || version.doubleValue()
                != OSIVaultAttemptState.SCHEMA_VERSION) {

            throw new IllegalStateException(
                    "Unsupported OSIVault attempt schema."
            );
        }

        Map<String, Object> stateData =
                new LinkedHashMap<>();

        stateData.put(
                "schemaVersion",
                resultData.get("schemaVersion")
        );

        stateData.put(
                "dataset",
                resultData.get("dataset")
        );

        stateData.put(
                "session",
                resultData.get("session")
        );

        try {

            return jsonMapper.convertValue(
                    stateData,
                    OSIVaultAttemptState.class
            );

        } catch (RuntimeException exception) {

            throw new IllegalStateException(
                    "Unable to decode OSIVault attempt state.",
                    exception
            );
        }
    }
}
