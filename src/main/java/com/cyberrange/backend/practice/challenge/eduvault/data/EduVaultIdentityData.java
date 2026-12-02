package com.cyberrange.backend.practice.challenge.eduvault.data;

import com.cyberrange.backend.practice.challenge.eduvault.model.IdentityManagement.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class EduVaultIdentityData {

    private static final Instant CREATED_AT =
            Instant.parse("2024-09-01T01:00:00Z");

    private static final Instant LAST_LOGIN =
            Instant.parse("2026-11-27T08:00:00Z");

    private static final Instant GRANTED_AT =
            Instant.parse("2026-08-20T02:00:00Z");

    private static final List<Role> ROLES =
            createRoles();

    private static final List<Account> ACCOUNTS =
            createAccounts();

    private static final List<Permission> PERMISSIONS =
            createPermissions();

    private EduVaultIdentityData() {
    }

    // =========================================================
    // ROLES
    // =========================================================

    private static List<Role> createRoles() {

        return List.of(

                new Role(
                        1L,
                        "STUDENT",
                        "Student",
                        "Access personal academic information.",
                        "ACTIVE"
                ),

                new Role(
                        2L,
                        "LECTURER",
                        "Lecturer",
                        "Manage assigned academic activities.",
                        "ACTIVE"
                ),

                new Role(
                        3L,
                        "ACADEMIC_OFFICER",
                        "Academic Officer",
                        "Manage academic administration records.",
                        "ACTIVE"
                ),

                new Role(
                        4L,
                        "ACADEMIC_MANAGER",
                        "Academic Manager",
                        "Review and approve academic documentation.",
                        "ACTIVE"
                ),

                new Role(
                        5L,
                        "DATABASE_ADMIN",
                        "Database Administrator",
                        "Maintain database infrastructure.",
                        "ACTIVE"
                ),

                new Role(
                        6L,
                        "SECURITY_ANALYST",
                        "Security Analyst",
                        "Review security events and protective policies.",
                        "ACTIVE"
                )
        );
    }

    // =========================================================
    // ACCOUNTS
    // =========================================================

    private static List<Account> createAccounts() {

        List<Account> accounts = new ArrayList<>();

        EduVaultAcademicData.students().forEach(student -> {

            long id = student.studentId();

            accounts.add(
                    new Account(
                            id,
                            student.studentCode()
                                    .toLowerCase(Locale.ROOT),
                            student.fullName(),
                            1L,
                            student.studentId(),
                            null,
                            null,
                            "ACTIVE",
                            LAST_LOGIN.minus(
                                    id * 17,
                                    ChronoUnit.MINUTES
                            ),
                            CREATED_AT
                    )
            );
        });

        EduVaultAcademicData.lecturers().forEach(lecturer -> {

            long id = 40L + lecturer.lecturerId();

            accounts.add(
                    new Account(
                            id,
                            lecturer.lecturerCode()
                                    .toLowerCase(Locale.ROOT),
                            lecturer.fullName(),
                            2L,
                            null,
                            lecturer.lecturerId(),
                            lecturer.facultyId(),
                            "ACTIVE",
                            LAST_LOGIN.minus(
                                    id * 11,
                                    ChronoUnit.MINUTES
                            ),
                            CREATED_AT
                    )
            );
        });

        accounts.add(
                staffAccount(
                        51L,
                        "academic.officer01",
                        "Nguyen Thu Mai",
                        3L,
                        1L
                )
        );

        accounts.add(
                staffAccount(
                        52L,
                        "academic.officer02",
                        "Tran Minh Phuong",
                        3L,
                        2L
                )
        );

        accounts.add(
                staffAccount(
                        53L,
                        "academic.manager",
                        "Le Quoc Thanh",
                        4L,
                        null
                )
        );

        accounts.add(
                staffAccount(
                        54L,
                        "database.admin",
                        "Pham Duc Minh",
                        5L,
                        null
                )
        );

        accounts.add(
                staffAccount(
                        55L,
                        "security.analyst",
                        "Hoang Thanh An",
                        6L,
                        null
                )
        );

        if (accounts.size() != 55) {
            throw new IllegalStateException(
                    "Expected exactly 55 accounts."
            );
        }

        return List.copyOf(accounts);
    }

    private static Account staffAccount(
            long id,
            String username,
            String displayName,
            long roleId,
            Long facultyId
    ) {

        return new Account(
                id,
                username,
                displayName,
                roleId,
                null,
                null,
                facultyId,
                "ACTIVE",
                LAST_LOGIN.minus(
                        id,
                        ChronoUnit.MINUTES
                ),
                CREATED_AT
        );
    }

    // =========================================================
    // PERMISSIONS
    // =========================================================

    private static List<Permission> createPermissions() {

        List<Permission> permissions =
                new ArrayList<>();

        // STUDENT - 5 permissions

        add(permissions, 1L, "students",
                "READ", "SELF", "PERSONAL");

        add(permissions, 1L, "enrollments",
                "READ", "SELF", "ACADEMIC");

        add(permissions, 1L, "grades",
                "READ", "SELF", "PUBLISHED_ONLY");

        add(permissions, 1L, "courses",
                "READ", "CATALOG", "PUBLIC");

        add(permissions, 1L, "semesters",
                "READ", "CATALOG", "PUBLIC");

        // LECTURER - 7 permissions

        add(permissions, 2L, "students",
                "READ", "ASSIGNED", "ACADEMIC_ONLY");

        add(permissions, 2L, "enrollments",
                "READ", "ASSIGNED", "ACADEMIC");

        add(permissions, 2L, "courses",
                "READ", "ASSIGNED", "ACADEMIC");

        add(permissions, 2L, "grades",
                "READ", "ASSIGNED", "ACADEMIC");

        add(permissions, 2L, "grade_history",
                "READ", "ASSIGNED", "ACADEMIC");

        add(permissions, 2L, "grade_change_requests",
                "SUBMIT_REQUEST", "ASSIGNED", "ACADEMIC");

        add(permissions, 2L, "grade_change_requests",
                "READ", "SELF", "ACADEMIC");

        // ACADEMIC OFFICER - 7 permissions

        add(permissions, 3L, "students",
                "READ", "FACULTY", "MASKED");

        add(permissions, 3L, "classes",
                "READ", "FACULTY", "ACADEMIC");

        add(permissions, 3L, "majors",
                "READ", "FACULTY", "ACADEMIC");

        add(permissions, 3L, "enrollments",
                "READ", "FACULTY", "ACADEMIC");

        add(permissions, 3L, "courses",
                "READ", "FACULTY", "ACADEMIC");

        add(permissions, 3L, "grades",
                "READ", "FACULTY", "ACADEMIC");

        add(permissions, 3L, "grade_change_requests",
                "READ", "FACULTY", "ACADEMIC");

        // ACADEMIC MANAGER - 7 permissions

        add(permissions, 4L, "students",
                "READ", "INSTITUTION", "MASKED");

        add(permissions, 4L, "grades",
                "READ", "INSTITUTION", "ACADEMIC");

        add(permissions, 4L, "grade_history",
                "READ", "INSTITUTION", "ACADEMIC");

        add(permissions, 4L, "grade_change_requests",
                "READ", "INSTITUTION", "ACADEMIC");

        add(permissions, 4L, "grade_change_requests",
                "REVIEW_REQUEST", "INSTITUTION", "ACADEMIC");

        add(permissions, 4L, "enrollments",
                "READ", "INSTITUTION", "ACADEMIC");

        add(permissions, 4L, "faculties",
                "READ", "INSTITUTION", "PUBLIC");

        // DATABASE ADMIN - 6 permissions

        add(permissions, 5L, "database_metadata",
                "READ", "SYSTEM", "TECHNICAL");

        add(permissions, 5L, "database_health",
                "READ", "SYSTEM", "TECHNICAL");

        add(permissions, 5L, "backup_catalog",
                "READ", "SYSTEM", "TECHNICAL");

        add(permissions, 5L, "accounts",
                "READ", "SYSTEM", "MASKED");

        add(permissions, 5L, "roles",
                "READ", "SYSTEM", "TECHNICAL");

        add(permissions, 5L, "permissions",
                "READ", "SYSTEM", "TECHNICAL");

        // SECURITY ANALYST - 8 permissions

        add(permissions, 6L, "audit_logs",
                "READ", "INSTITUTION", "AUDIT");

        add(permissions, 6L, "security_alerts",
                "READ", "INSTITUTION", "AUDIT");

        add(permissions, 6L, "accounts",
                "READ", "INSTITUTION", "MASKED");

        add(permissions, 6L, "roles",
                "READ", "INSTITUTION", "AUDIT");

        add(permissions, 6L, "permissions",
                "READ", "INSTITUTION", "AUDIT");

        add(permissions, 6L, "grade_history",
                "READ", "INSTITUTION", "AUDIT");

        add(permissions, 6L, "grade_change_requests",
                "READ", "INSTITUTION", "AUDIT");

        add(permissions, 6L, "security_alerts",
                "REVIEW_ALERT", "INSTITUTION", "AUDIT");

        if (permissions.size() != 40) {
            throw new IllegalStateException(
                    "Expected exactly 40 permissions."
            );
        }

        return List.copyOf(permissions);
    }

    private static void add(
            List<Permission> permissions,
            long roleId,
            String resource,
            String action,
            String scope,
            String visibility
    ) {

        long id = permissions.size() + 1L;

        permissions.add(
                new Permission(
                        id,
                        roleId,
                        resource,
                        action,
                        scope,
                        visibility,
                        String.format(
                                Locale.ROOT,
                                "EV-POL-%03d",
                                id
                        ),
                        GRANTED_AT
                )
        );
    }

    // =========================================================
    // PUBLIC DATA ACCESS
    // =========================================================

    public static List<Role> roles() {
        return ROLES;
    }

    public static List<Account> accounts() {
        return ACCOUNTS;
    }

    public static List<Permission> permissions() {
        return PERMISSIONS;
    }
}
