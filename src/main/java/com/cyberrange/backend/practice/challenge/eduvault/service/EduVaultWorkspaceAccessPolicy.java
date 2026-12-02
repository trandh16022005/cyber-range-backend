package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Map;

public final class EduVaultWorkspaceAccessPolicy {

    private EduVaultWorkspaceAccessPolicy() {
    }

    private static final Map<String, Long> REVIEW_SCOPES =
            Map.ofEntries(
                    Map.entry("faculties", 53L),
                    Map.entry("majors", 51L),
                    Map.entry("classes", 51L),
                    Map.entry("semesters", 1L),
                    Map.entry("students", 53L),
                    Map.entry("courses", 1L),
                    Map.entry("enrollments", 53L),
                    Map.entry("grades", 53L),
                    Map.entry("grade_history", 55L),
                    Map.entry("grade_change_requests", 55L),
                    Map.entry("accounts", 55L),
                    Map.entry("roles", 55L),
                    Map.entry("permissions", 55L),
                    Map.entry("audit_logs", 55L),
                    Map.entry("security_alerts", 55L)
            );

    public static long requireScope(String tableName) {

        if (tableName == null || tableName.isBlank()) {
            throw new BusinessException(
                    "Invalid table name."
            );
        }

        Long accountId = REVIEW_SCOPES.get(tableName);

        if (accountId == null
                || !EduVaultAccessControlPolicy.hasReadPermission(
                        accountId,
                        tableName
                )) {

            throw new BusinessException(
                    "Table is unavailable in the review scope."
            );
        }

        return accountId;
    }

    public static List<String> readableTables() {

        return REVIEW_SCOPES.entrySet()
                .stream()
                .filter(entry ->
                        EduVaultAccessControlPolicy.hasReadPermission(
                                entry.getValue(),
                                entry.getKey()
                        )
                )
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    public static Map<String, Object> requireReadableRecord(
            EduVaultDatabaseExplorer explorer,
            String tableName,
            long recordId
    ) {

        if (recordId <= 0) {
            throw new BusinessException(
                    "Invalid record identifier."
            );
        }

        return explorer.findRecord(
                        requireScope(tableName),
                        tableName,
                        recordId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Record is unavailable in the review scope."
                        )
                );
    }
}