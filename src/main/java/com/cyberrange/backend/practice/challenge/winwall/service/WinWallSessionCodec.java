package com.cyberrange.backend.practice.challenge.winwall.service;

import com.cyberrange.backend.practice.challenge.winwall.model.WinWallSession;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class WinWallSessionCodec {

    private final JsonMapper jsonMapper;

    public WinWallSessionCodec(JsonMapper jsonMapper) {

        this.jsonMapper = jsonMapper;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> encode(
            WinWallSession session
    ) {

        Objects.requireNonNull(session);

        Map<String, Object> data =
                jsonMapper.convertValue(
                        session,
                        LinkedHashMap.class
                );

        return new LinkedHashMap<>(data);
    }

    public WinWallSession decode(
            Map<String, Object> data
    ) {

        if (data == null || data.isEmpty()) {

            throw new IllegalStateException(
                    "WinWall session data is missing."
            );
        }

        Object version = data.get("schemaVersion");

        if (!(version instanceof Number number)
                || number.doubleValue()
                != WinWallSession.SCHEMA_VERSION) {

            throw new IllegalStateException(
                    "Unsupported WinWall session schema."
            );
        }

        return jsonMapper.convertValue(
                data,
                WinWallSession.class
        );
    }
}