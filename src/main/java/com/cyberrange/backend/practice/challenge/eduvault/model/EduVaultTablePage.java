package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record EduVaultTablePage(

        String tableName,

        int page,

        int size,

        long totalElements,

        int totalPages,

        String search,

        List<Map<String, Object>> records

) {

    public EduVaultTablePage {

        records = records.stream()
                .map(record ->
                        Collections.unmodifiableMap(
                                new LinkedHashMap<>(record)
                        )
                )
                .toList();
    }

    public boolean hasNext() {
        return page + 1 < totalPages;
    }

    public boolean hasPrevious() {
        return page > 0;
    }
}
