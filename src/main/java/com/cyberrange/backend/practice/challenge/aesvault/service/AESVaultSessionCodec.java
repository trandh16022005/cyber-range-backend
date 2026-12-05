package com.cyberrange.backend.practice.challenge.aesvault.service;

import com.cyberrange.backend.practice.challenge.aesvault.model.AESVaultSession;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class AESVaultSessionCodec {

    private final JsonMapper jsonMapper;

    public AESVaultSessionCodec(
            JsonMapper jsonMapper
    ) {

        this.jsonMapper = jsonMapper;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> encode(
            AESVaultSession session
    ) {

        Objects.requireNonNull(session);

        Map<String, Object> data =
                jsonMapper.convertValue(
                        session,
                        LinkedHashMap.class
                );

        return new LinkedHashMap<>(data);
    }

    public AESVaultSession decode(
            Map<String, Object> data
    ) {

        if (data == null || data.isEmpty()) {

            throw new IllegalStateException(
                    "AESVault session data is missing."
            );
        }

        Object version = data.get("schemaVersion");

        if (!(version instanceof Number number)
                || number.doubleValue()
                != AESVaultSession.SCHEMA_VERSION) {

            throw new IllegalStateException(
                    "Unsupported AESVault session schema."
            );
        }

        Map<String, Object> sessionData =
                new LinkedHashMap<>();

        sessionData.put(
                "schemaVersion",
                data.get("schemaVersion")
        );

        sessionData.put(
                "revision",
                data.get("revision")
        );

        sessionData.put(
                "hintRevealed",
                data.get("hintRevealed")
        );

        sessionData.put(
                "messageRecovered",
                data.get("messageRecovered")
        );

        sessionData.put(
                "decryptionAttempts",
                data.get("decryptionAttempts")
        );

        sessionData.put(
                "flagAttempts",
                data.get("flagAttempts")
        );

        return jsonMapper.convertValue(
                sessionData,
                AESVaultSession.class
        );
    }
}