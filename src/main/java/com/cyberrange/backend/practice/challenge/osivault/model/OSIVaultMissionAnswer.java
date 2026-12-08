package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

public record OSIVaultMissionAnswer(
        List<String> selectedIds,
        List<String> orderedIds,
        String text,
        Map<String, String> fields
) {

    public OSIVaultMissionAnswer {

        selectedIds = normalizeIds(selectedIds);
        orderedIds = normalizeIds(orderedIds);

        text = text == null ? "" : text;

        fields = fields == null
                ? Map.of()
                : Map.copyOf(fields);

        if (text.length() > 16384) {
            throw new IllegalArgumentException(
                    "Answer text is too long."
            );
        }

        if (fields.size() > 64) {
            throw new IllegalArgumentException(
                    "Too many answer fields."
            );
        }
    }

    private static List<String> normalizeIds(
            List<String> values
    ) {

        if (values == null) {
            return List.of();
        }

        if (values.size() > 256) {
            throw new IllegalArgumentException(
                    "Too many answer records."
            );
        }

        for (String value : values) {

            if (value == null
                    || value.isBlank()
                    || value.length() > 128) {

                throw new IllegalArgumentException(
                        "Invalid answer record identifier."
                );
            }
        }

        if (new HashSet<>(values).size()
                != values.size()) {

            throw new IllegalArgumentException(
                    "Duplicate answer identifiers."
            );
        }

        return List.copyOf(values);
    }
}
