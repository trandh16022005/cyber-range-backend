package com.cyberrange.backend.practice.challenge.tlsvault.service;

import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState;

import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class TLSVaultAttemptStateCodec {

    private final JsonMapper jsonMapper;

    public TLSVaultAttemptStateCodec(JsonMapper jsonMapper) {
        this.jsonMapper = Objects.requireNonNull(jsonMapper);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> encode(TLSVaultAttemptState state) {
        Objects.requireNonNull(state);

        Map<String, Object> data = jsonMapper.convertValue(
                state,
                LinkedHashMap.class
        );

        return new LinkedHashMap<>(data);
    }

    public TLSVaultAttemptState decode(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalStateException(
                    "TLSVault attempt state is missing."
            );
        }

        Object version = data.get("schemaVersion");

        if (!(version instanceof Number number)
                || number.doubleValue()
                != TLSVaultAttemptState.SCHEMA_VERSION) {
            throw new IllegalStateException(
                    "Unsupported TLSVault state schema."
            );
        }

        Map<String, Object> stateData = new LinkedHashMap<>();

        stateData.put("schemaVersion", data.get("schemaVersion"));
        stateData.put("datasetId", data.get("datasetId"));
        stateData.put("revision", data.get("revision"));
        stateData.put("missions", data.get("missions"));

        return jsonMapper.convertValue(
                stateData,
                TLSVaultAttemptState.class
        );
    }
}