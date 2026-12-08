package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultSession;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultSessionCodec {

    private final JsonMapper jsonMapper;

    public OSIVaultSessionCodec(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> encode(
            OSIVaultSession session
    ) {

        Objects.requireNonNull(session);

        Map<String, Object> data =
                jsonMapper.convertValue(
                        session,
                        LinkedHashMap.class
                );

        return new LinkedHashMap<>(data);
    }

    public OSIVaultSession decode(
            Map<String, Object> data
    ) {

        if (data == null || data.isEmpty()) {

            throw new IllegalStateException(
                    "OSIVault session data is missing."
            );
        }

        Object version = data.get("schemaVersion");

        if (!(version instanceof Number number)
                || number.doubleValue()
                != OSIVaultSession.SCHEMA_VERSION) {

            throw new IllegalStateException(
                    "Unsupported OSIVault session schema."
            );
        }

        Map<String, Object> sessionData =
                new LinkedHashMap<>();

        for (String field : new String[]{
                "schemaVersion",
                "revision",
                "missions",
                "artifacts",
                "layerKeys",
                "finalProgress"
        }) {

            if (!data.containsKey(field)
                    || data.get(field) == null) {

                throw new IllegalStateException(
                        "Missing OSIVault session field: " + field
                );
            }

            sessionData.put(field, data.get(field));
        }

        return jsonMapper.convertValue(
                sessionData,
                OSIVaultSession.class
        );
    }
}
