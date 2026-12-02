
package com.cyberrange.backend.practice.challenge.eduvault.data;

import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultDataset;

import java.util.List;
import java.util.Map;

public final class EduVaultVirtualDatabase {

    private static final EduVaultDataset DATASET =
            createDataset();

    private EduVaultVirtualDatabase() {
    }

    private static EduVaultDataset createDataset() {

        EduVaultDataset dataset = new EduVaultDataset(

                EduVaultAcademicData.faculties(),
                EduVaultAcademicData.majors(),
                EduVaultAcademicData.classes(),
                EduVaultAcademicData.semesters(),

                EduVaultAcademicData.students(),
                EduVaultAcademicData.lecturers(),
                EduVaultAcademicData.courses(),
                EduVaultAcademicData.enrollments(),

                EduVaultGradeData.grades(),
                EduVaultGradeData.gradeHistory(),
                EduVaultGradeData.gradeChangeRequests(),

                EduVaultIdentityData.accounts(),
                EduVaultIdentityData.roles(),
                EduVaultIdentityData.permissions(),

                EduVaultAuditData.auditLogs(),
                EduVaultAuditData.securityAlerts()
        );

        EduVaultDataValidator.validate(dataset);

        return dataset;
    }

    // =========================================================
    // DATASET ACCESS
    // =========================================================

    public static EduVaultDataset dataset() {
        return DATASET;
    }

    public static String databaseName() {
        return EduVaultData.DATABASE_NAME;
    }

    public static String databaseEngine() {
        return EduVaultData.DATABASE_ENGINE;
    }

    public static int totalTables() {
        return DATASET.totalTables();
    }

    public static int totalRecords() {
        return DATASET.totalRecords();
    }

    public static Map<String, Integer> tableCounts() {
        return DATASET.tableCounts();
    }

    public static List<String> tableNames() {

        return List.copyOf(
                DATASET.tableCounts().keySet()
        );
    }

    public static boolean tableExists(String tableName) {

        return tableName != null
                && DATASET.tableCounts()
                .containsKey(tableName);
    }

    public static int recordCount(String tableName) {

        requireTable(tableName);

        return DATASET.tableCounts().get(tableName);
    }

    // =========================================================
    // READ-ONLY TABLE ACCESS
    // =========================================================

    public static List<?> table(String tableName) {

        requireTable(tableName);

        return switch (tableName) {

            case "faculties" -> DATASET.faculties();

            case "majors" -> DATASET.majors();

            case "classes" -> DATASET.classes();

            case "semesters" -> DATASET.semesters();

            case "students" -> DATASET.students();

            case "lecturers" -> DATASET.lecturers();

            case "courses" -> DATASET.courses();

            case "enrollments" -> DATASET.enrollments();

            case "grades" -> DATASET.grades();

            case "grade_history" -> DATASET.gradeHistory();

            case "grade_change_requests" ->
                    DATASET.gradeChangeRequests();

            case "accounts" -> DATASET.accounts();

            case "roles" -> DATASET.roles();

            case "permissions" -> DATASET.permissions();

            case "audit_logs" -> DATASET.auditLogs();

            case "security_alerts" ->
                    DATASET.securityAlerts();

            default -> throw new IllegalArgumentException(
                    "Unknown virtual table: " + tableName
            );
        };
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    public static void validate() {

        EduVaultDataValidator.validate(DATASET);
    }

    private static void requireTable(String tableName) {

        if (!tableExists(tableName)) {

            throw new IllegalArgumentException(
                    "Unknown virtual table: " + tableName
            );
        }
    }
}
