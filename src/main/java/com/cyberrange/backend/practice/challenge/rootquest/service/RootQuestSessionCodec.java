package com.cyberrange.backend.practice.challenge.rootquest.service;

import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestSession;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class RootQuestSessionCodec {

    private final JsonMapper jsonMapper;

    public RootQuestSessionCodec(
            JsonMapper jsonMapper
    ) {
        this.jsonMapper = jsonMapper;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> encode(
            RootQuestSession session
    ) {

        Map<String, Object> data =
                jsonMapper.convertValue(
                        session,
                        LinkedHashMap.class
                );

        return new LinkedHashMap<>(data);
    }

    public RootQuestSession decode(
            Map<String, Object> data
    ) {

        if (data == null || data.isEmpty()) {

            throw new IllegalStateException(
                    "RootQuest session data is missing."
            );
        }

        return jsonMapper.convertValue(
                data,
                RootQuestSession.class
        );
    }
}