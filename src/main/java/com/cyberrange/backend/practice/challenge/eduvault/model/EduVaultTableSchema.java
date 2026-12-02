package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.util.List;

public record EduVaultTableSchema(

        String tableName,

        String displayName,

        String description,

        String primaryKey,

        int recordCount,

        boolean readOnly,

        List<Column> columns

) {

    public EduVaultTableSchema {
        columns = List.copyOf(columns);
    }

    public record Column(

            String name,

            String dataType,

            boolean primaryKey,

            String classification

    ) {
    }
}
