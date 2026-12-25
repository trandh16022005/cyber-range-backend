package com.cyberrange.backend.practice.challenge.tlsvault.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import com.cyberrange.backend.practice.challenge.tlsvault.dataset.TLSVaultDataset;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultSession;

@Component
public class TLSVaultSessionCodec {

    private static final String WORKSPACE_TYPE = "TLSVAULT";
    private static final int VERSION = 1;

    private final JsonMapper jsonMapper;
    private final TLSVaultAttemptStateCodec stateCodec;

    public TLSVaultSessionCodec(
            JsonMapper jsonMapper,
            TLSVaultAttemptStateCodec stateCodec
    ) {
        this.jsonMapper = Objects.requireNonNull(jsonMapper);
        this.stateCodec = Objects.requireNonNull(stateCodec);
    }

    public Map<String, Object> encode(
            TLSVaultSession session
    ) {
        Objects.requireNonNull(session);

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("workspaceType", WORKSPACE_TYPE);
        result.put("version", VERSION);

        result.put(
                "dataset",
                jsonMapper.convertValue(
                        session.dataset(),
                        LinkedHashMap.class
                )
        );

        result.put(
                "state",
                stateCodec.encode(session.state())
        );

        return result;
    }

    public TLSVaultSession decode(
            Map<String, Object> resultData
    ) {
        if (resultData == null
                || !WORKSPACE_TYPE.equals(
                        resultData.get("workspaceType")
                )) {
            throw new IllegalStateException(
                    "Invalid TLSVault workspace data."
            );
        }

        Object version = resultData.get("version");

        if (!(version instanceof Number number)
                || number.doubleValue() != VERSION) {
            throw new IllegalStateException(
                    "Unsupported TLSVault session version."
            );
        }

        Map<String, Object> datasetData =
                requireObject(
                        resultData.get("dataset"),
                        "dataset"
                );

        Map<String, Object> stateData =
                requireObject(
                        resultData.get("state"),
                        "state"
                );

        TLSVaultDataset dataset =
                jsonMapper.convertValue(
                        datasetData,
                        TLSVaultDataset.class
                );

        return new TLSVaultSession(
                dataset,
                stateCodec.decode(stateData)
        );
    }

    private Map<String, Object> requireObject(
            Object value,
            String name
    ) {
        if (!(value instanceof Map<?, ?> source)) {
            throw new IllegalStateException(
                    "Missing TLSVault " + name + "."
            );
        }

        Map<String, Object> result =
                new LinkedHashMap<>();

        for (var entry : source.entrySet()) {
            if (!(entry.getKey() instanceof String key)) {
                throw new IllegalStateException(
                        "Invalid TLSVault object key."
                );
            }

            result.put(key, entry.getValue());
        }

        return result;
    }
}
