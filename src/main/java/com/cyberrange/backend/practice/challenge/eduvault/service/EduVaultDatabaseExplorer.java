
package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultVirtualDatabase;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultTableSchema;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultTablePage;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class EduVaultDatabaseExplorer {

    private static final int MAX_PAGE_SIZE = 100;

    private static final int MAX_SEARCH_LENGTH = 200;

    private static final Map<String, String> PRIMARY_KEYS =
            Map.ofEntries(
                    Map.entry("faculties", "faculty_id"),
                    Map.entry("majors", "major_id"),
                    Map.entry("classes", "class_id"),
                    Map.entry("semesters", "semester_id"),
                    Map.entry("students", "student_id"),
                    Map.entry("lecturers", "lecturer_id"),
                    Map.entry("courses", "course_id"),
                    Map.entry("enrollments", "enrollment_id"),
                    Map.entry("grades", "grade_id"),
                    Map.entry("grade_history", "history_id"),
                    Map.entry("grade_change_requests", "request_id"),
                    Map.entry("accounts", "account_id"),
                    Map.entry("roles", "role_id"),
                    Map.entry("permissions", "permission_id"),
                    Map.entry("audit_logs", "log_id"),
                    Map.entry("security_alerts", "alert_id")
            );

    private static final Map<String, String> DESCRIPTIONS =
            Map.ofEntries(
                    Map.entry("faculties",
                            "University academic faculties."),

                    Map.entry("majors",
                            "Academic programs and specializations."),

                    Map.entry("classes",
                            "Academic classes and assigned advisors."),

                    Map.entry("semesters",
                            "Academic calendar and semester records."),

                    Map.entry("students",
                            "Synthetic student academic profiles."),

                    Map.entry("lecturers",
                            "Academic teaching staff records."),

                    Map.entry("courses",
                            "University course catalog."),

                    Map.entry("enrollments",
                            "Student course enrollment records."),

                    Map.entry("grades",
                            "Academic assessment results."),

                    Map.entry("grade_history",
                            "Historical academic result snapshots."),

                    Map.entry("grade_change_requests",
                            "Academic review and approval documents."),

                    Map.entry("accounts",
                            "Virtual academic system accounts."),

                    Map.entry("roles",
                            "Academic system responsibilities."),

                    Map.entry("permissions",
                            "Documented access control policies."),

                    Map.entry("audit_logs",
                            "Synthetic security audit events."),

                    Map.entry("security_alerts",
                            "Security monitoring and review alerts.")
            );

    // =========================================================
    // TABLE CATALOG
    // =========================================================

    public List<EduVaultTableSchema> schemas() {

        return EduVaultVirtualDatabase.tableNames()
                .stream()
                .map(this::schema)
                .toList();
    }

    public EduVaultTableSchema schema(String tableName) {

        requireKnownTable(tableName);

        List<?> records =
                EduVaultVirtualDatabase.table(tableName);

        String primaryKey =
                PRIMARY_KEYS.get(tableName);

        if (records.isEmpty()) {

            throw new IllegalStateException(
                    "Cannot resolve schema for empty table."
            );
        }

        RecordComponent[] components =
                records.getFirst()
                        .getClass()
                        .getRecordComponents();

        List<EduVaultTableSchema.Column> columns =
                java.util.Arrays.stream(components)
                        .map(component -> {

                            String name =
                                    toSnakeCase(
                                            component.getName()
                                    );

                            return new EduVaultTableSchema.Column(
                                    name,
                                    resolveDataType(
                                            component.getType()
                                    ),
                                    name.equals(primaryKey),
                                    classifyField(name)
                            );
                        })
                        .toList();

        return new EduVaultTableSchema(
                tableName,
                displayName(tableName),
                DESCRIPTIONS.get(tableName),
                primaryKey,
                records.size(),
                true,
                columns
        );
    }

    // =========================================================
    // PAGINATED TABLE ACCESS
    // =========================================================

    public EduVaultTablePage browse(
            String tableName,
            int page,
            int size,
            String search
    ) {

        requireKnownTable(tableName);

        if (page < 0) {

            throw new IllegalArgumentException(
                    "Page must not be negative."
            );
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {

            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100."
            );
        }

        String keyword = search == null
                ? ""
                : search.strip();

        if (keyword.length() > MAX_SEARCH_LENGTH) {

            throw new IllegalArgumentException(
                    "Search keyword is too long."
            );
        }

        String normalizedKeyword =
                keyword.toLowerCase(Locale.ROOT);

        // Apply data protection before searching or pagination.

        List<Map<String, Object>> filtered =
                EduVaultVirtualDatabase.table(tableName)
                        .stream()
                        .map(this::toVisibleRow)
                        .filter(row ->
                                matchesSearch(
                                        row,
                                        normalizedKeyword
                                )
                        )
                        .toList();

        long totalElements = filtered.size();

        int totalPages = (int) (
                (totalElements + size - 1) / size
        );

        long offset = (long) page * size;

        List<Map<String, Object>> result =
                filtered.stream()
                        .skip(offset)
                        .limit(size)
                        .toList();

        return new EduVaultTablePage(
                tableName,
                page,
                size,
                totalElements,
                totalPages,
                keyword,
                result
        );
    }

    // =========================================================
    // RECORD LOOKUP
    // =========================================================

    public Optional<Map<String, Object>> findRecord(
            String tableName,
            long recordId
    ) {

        requireKnownTable(tableName);

        if (recordId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid record ID."
            );
        }

        String primaryKey =
                PRIMARY_KEYS.get(tableName);

        return EduVaultVirtualDatabase.table(tableName)
                .stream()
                .map(this::toVisibleRow)
                .filter(row -> {

                    Object value = row.get(primaryKey);

                    return value instanceof Number number
                            && number.longValue() == recordId;
                })
                .findFirst();
    }


    // =========================================================
    // ACCOUNT-SCOPED TABLE ACCESS
    // =========================================================

    public List<EduVaultTableSchema> schemas(long accountId) {

        EduVaultAccessControlPolicy.requireActiveAccount(
                accountId
        );

        return EduVaultAccessControlPolicy
                .readableTables(accountId)
                .stream()
                .map(tableName ->
                        schema(accountId, tableName)
                )
                .toList();
    }

    public EduVaultTableSchema schema(
            long accountId,
            String tableName
    ) {

        requireKnownTable(tableName);

        var records =
                EduVaultRecordAccessPolicy.readableRecords(
                        accountId,
                        tableName
                );

        var original = schema(tableName);

        return new EduVaultTableSchema(
                original.tableName(),
                original.displayName(),
                original.description(),
                original.primaryKey(),
                records.size(),
                true,
                original.columns()
        );
    }

    public EduVaultTablePage browse(
            long accountId,
            String tableName,
            int page,
            int size,
            String search
    ) {

        requireKnownTable(tableName);

        if (page < 0) {

            throw new IllegalArgumentException(
                    "Page must not be negative."
            );
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {

            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100."
            );
        }

        String keyword = search == null
                ? ""
                : search.strip();

        if (keyword.length() > MAX_SEARCH_LENGTH) {

            throw new IllegalArgumentException(
                    "Search keyword is too long."
            );
        }

        String normalizedKeyword =
                keyword.toLowerCase(Locale.ROOT);

        List<Map<String, Object>> filtered =
                EduVaultRecordAccessPolicy
                        .readableRecords(accountId, tableName)
                        .stream()
                        .map(this::toVisibleRow)
                        .filter(row ->
                                matchesSearch(
                                        row,
                                        normalizedKeyword
                                )
                        )
                        .toList();

        long totalElements = filtered.size();

        int totalPages = (int) (
                (totalElements + size - 1) / size
        );

        long offset = (long) page * size;

        List<Map<String, Object>> result =
                filtered.stream()
                        .skip(offset)
                        .limit(size)
                        .toList();

        return new EduVaultTablePage(
                tableName,
                page,
                size,
                totalElements,
                totalPages,
                keyword,
                result
        );
    }

    public Optional<Map<String, Object>> findRecord(
            long accountId,
            String tableName,
            long recordId
    ) {

        requireKnownTable(tableName);

        if (recordId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid record ID."
            );
        }

        String primaryKey =
                PRIMARY_KEYS.get(tableName);

        return EduVaultRecordAccessPolicy
                .readableRecords(accountId, tableName)
                .stream()
                .map(this::toVisibleRow)
                .filter(row -> {

                    Object value = row.get(primaryKey);

                    return value instanceof Number number
                            && number.longValue() == recordId;
                })
                .findFirst();
    }

    // =========================================================
    // RECORD CONVERSION
    // =========================================================

    private Map<String, Object> toVisibleRow(Object record) {

        if (record == null || !record.getClass().isRecord()) {

            throw new IllegalArgumentException(
                    "Unsupported virtual record."
            );
        }

        Map<String, Object> row =
                new LinkedHashMap<>();

        for (RecordComponent component :
                record.getClass().getRecordComponents()) {

            String column =
                    toSnakeCase(component.getName());

            try {

                Object value =
                        component.getAccessor().invoke(record);

                row.put(
                        column,
                        visibleValue(column, value)
                );

            } catch (ReflectiveOperationException exception) {

                throw new IllegalStateException(
                        "Unable to read virtual record.",
                        exception
                );
            }
        }

        return Collections.unmodifiableMap(row);
    }

    // =========================================================
    // DATA PROTECTION
    // =========================================================

    private Object visibleValue(
            String column,
            Object value
    ) {

        if (value == null) {
            return null;
        }

        // Protect both RESTRICTED and CONFIDENTIAL fields.

        if (EduVaultDataProtectionPolicy.isSensitive(column)) {

            return EduVaultDataProtectionPolicy.REDACTED;
        }

        // Structured audit details remain hidden until
        // their safe projection is fully validated.

        if (value instanceof Map<?, ?>) {

            return "[STRUCTURED AUDIT DETAILS]";
        }

        // Recursively protect nested virtual records.

        if (value.getClass().isRecord()) {

            return toVisibleRow(value);
        }

        // Convert temporal values to a stable representation.

        if (value instanceof Instant
                || value instanceof LocalDate) {

            return value.toString();
        }

        // Return supported scalar values.

        if (value instanceof String
                || value instanceof Number
                || value instanceof Boolean) {

            return value;
        }

        return "[UNSUPPORTED VALUE]";
    }

    // =========================================================
    // SAFE SEARCH
    // =========================================================

    private boolean matchesSearch(
            Map<String, Object> row,
            String keyword
    ) {

        if (keyword.isEmpty()) {
            return true;
        }

        return row.values()
                .stream()
                .filter(value -> value != null)
                .filter(value ->
                        !EduVaultDataProtectionPolicy.REDACTED
                                .equals(value)
                )
                .filter(value ->
                        !"[STRUCTURED AUDIT DETAILS]"
                                .equals(value)
                )
                .filter(value ->
                        !"[UNSUPPORTED VALUE]"
                                .equals(value)
                )
                .anyMatch(value ->
                        value.toString()
                                .toLowerCase(Locale.ROOT)
                                .contains(keyword)
                );
    }

    // =========================================================
    // TABLE VALIDATION
    // =========================================================

    private void requireKnownTable(String tableName) {

        if (tableName == null
                || tableName.isBlank()
                || !PRIMARY_KEYS.containsKey(tableName)
                || !EduVaultVirtualDatabase.tableExists(tableName)) {

            throw new IllegalArgumentException(
                    "Unknown virtual table."
            );
        }
    }

    // =========================================================
    // SCHEMA HELPERS
    // =========================================================

    private String classifyField(String column) {

        return EduVaultDataProtectionPolicy.classify(column);
    }

    private String resolveDataType(Class<?> type) {

        if (type == long.class || type == Long.class) {
            return "BIGINT";
        }

        if (type == int.class || type == Integer.class) {
            return "INTEGER";
        }

        if (type == BigDecimal.class) {
            return "NUMERIC";
        }

        if (type == LocalDate.class) {
            return "DATE";
        }

        if (type == Instant.class) {
            return "TIMESTAMPTZ";
        }

        if (type == boolean.class || type == Boolean.class) {
            return "BOOLEAN";
        }

        if (Map.class.isAssignableFrom(type)
                || type.isRecord()) {

            return "JSONB";
        }

        return "VARCHAR";
    }

    private String toSnakeCase(String value) {

        return value.replaceAll(
                        "([a-z0-9])([A-Z])",
                        "$1_$2"
                )
                .toLowerCase(Locale.ROOT);
    }

    private String displayName(String tableName) {

        return java.util.Arrays.stream(
                        tableName.split("_")
                )
                .map(word ->
                        Character.toUpperCase(word.charAt(0))
                                + word.substring(1)
                )
                .collect(
                        java.util.stream.Collectors.joining(" ")
                );
    }
}
