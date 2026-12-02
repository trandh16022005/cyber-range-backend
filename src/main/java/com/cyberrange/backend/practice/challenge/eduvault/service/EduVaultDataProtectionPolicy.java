package com.cyberrange.backend.practice.challenge.eduvault.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class EduVaultDataProtectionPolicy {

    public static final String REDACTED = "[REDACTED]";

    private static final Set<String> RESTRICTED_FIELDS =
            Set.of(
                    "phone_number",
                    "address",
                    "date_of_birth"
            );

    private static final Set<String> CONFIDENTIAL_FIELDS =
            Set.of(
                    "student_code",
                    "username",
                    "full_name",
                    "display_name",
                    "email",
                    "gender",
                    "midterm_score",
                    "final_score",
                    "total_score",
                    "letter_grade",
                    "previous_snapshot",
                    "new_snapshot",
                    "current_snapshot",
                    "proposed_snapshot",
                    "request_reason",
                    "review_comment",
                    "change_reason"
            );

    private static final Set<String> AUDIT_DETAIL_FIELDS =
            Set.of(
                    "scope",
                    "channel",
                    "classification",
                    "requestStatus",
                    "component",
                    "health"
            );

    private EduVaultDataProtectionPolicy() {
    }

    public static String classify(String column) {

        if (column == null || column.isBlank()) {
            throw new IllegalArgumentException(
                    "Column name is required."
            );
        }

        if (RESTRICTED_FIELDS.contains(column)) {
            return "RESTRICTED";
        }

        if (CONFIDENTIAL_FIELDS.contains(column)) {
            return "CONFIDENTIAL";
        }

        return "INTERNAL";
    }

    public static boolean isRestricted(String column) {
        return "RESTRICTED".equals(classify(column));
    }

    public static boolean isConfidential(String column) {
        return "CONFIDENTIAL".equals(classify(column));
    }

    public static boolean isSensitive(String column) {
        return isRestricted(column)
                || isConfidential(column);
    }

    public static Object protect(String column, Object value) {

        if (value == null) {
            return null;
        }

        if (isSensitive(column)) {
            return REDACTED;
        }

        return value;
    }

    public static Map<String, String> projectAuditDetails(
            Map<?, ?> details
    ) {

        if (details == null) {
            return Map.of();
        }

        Map<String, String> projected =
                new LinkedHashMap<>();

        for (String field : AUDIT_DETAIL_FIELDS) {

            Object value = details.get(field);

            if (value instanceof String text) {
                projected.put(field, text);
            }
        }

        return Collections.unmodifiableMap(projected);
    }

    public static Set<String> restrictedFields() {
        return RESTRICTED_FIELDS;
    }

    public static Set<String> confidentialFields() {
        return CONFIDENTIAL_FIELDS;
    }
}
