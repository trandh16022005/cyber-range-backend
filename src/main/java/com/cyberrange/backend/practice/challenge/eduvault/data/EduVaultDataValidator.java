package com.cyberrange.backend.practice.challenge.eduvault.data;

import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultDataset;
import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicOrganization.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.GradeManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.IdentityManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.SecurityAuditing.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;

public final class EduVaultDataValidator {

    private static final Map<String, Integer> EXPECTED_COUNTS =
            Map.ofEntries(
                    Map.entry("faculties", 3),
                    Map.entry("majors", 6),
                    Map.entry("classes", 8),
                    Map.entry("semesters", 2),
                    Map.entry("students", 40),
                    Map.entry("lecturers", 10),
                    Map.entry("courses", 15),
                    Map.entry("enrollments", 100),
                    Map.entry("grades", 100),
                    Map.entry("grade_history", 30),
                    Map.entry("grade_change_requests", 20),
                    Map.entry("accounts", 55),
                    Map.entry("roles", 6),
                    Map.entry("permissions", 40),
                    Map.entry("audit_logs", 100),
                    Map.entry("security_alerts", 8)
            );

    private EduVaultDataValidator() {
    }

    public static void validate(EduVaultDataset dataset) {

        Objects.requireNonNull(dataset, "dataset");

        validateCounts(dataset);
        validatePrimaryKeys(dataset);
        validateUniqueFields(dataset);
        validateAcademicRelationships(dataset);
        validateIdentityRelationships(dataset);
        validateGradeRelationships(dataset);
        validateAuditRelationships(dataset);
        validateAcademicConsistency(dataset);
    }

    // =========================================================
    // RECORD COUNTS
    // =========================================================

    private static void validateCounts(EduVaultDataset d) {

        require(
                d.totalTables() == EduVaultData.TOTAL_TABLES,
                "Unexpected total number of tables."
        );

        require(
                d.totalRecords() == EduVaultData.TOTAL_RECORDS,
                "Unexpected total number of records."
        );

        require(
                EXPECTED_COUNTS.equals(d.tableCounts()),
                "Dataset table counts do not match expected counts."
        );
    }

    // =========================================================
    // PRIMARY KEYS
    // =========================================================

    private static void validatePrimaryKeys(EduVaultDataset d) {

        validateIds(d.faculties(), Faculty::facultyId, "faculties");
        validateIds(d.majors(), Major::majorId, "majors");
        validateIds(d.classes(), AcademicClass::classId, "classes");
        validateIds(d.semesters(), Semester::semesterId, "semesters");

        validateIds(d.students(), Student::studentId, "students");
        validateIds(d.lecturers(), Lecturer::lecturerId, "lecturers");
        validateIds(d.courses(), Course::courseId, "courses");
        validateIds(d.enrollments(), Enrollment::enrollmentId, "enrollments");

        validateIds(d.grades(), Grade::gradeId, "grades");
        validateIds(d.gradeHistory(), GradeHistory::historyId, "grade_history");

        validateIds(
                d.gradeChangeRequests(),
                GradeChangeRequest::requestId,
                "grade_change_requests"
        );

        validateIds(d.accounts(), Account::accountId, "accounts");
        validateIds(d.roles(), Role::roleId, "roles");
        validateIds(d.permissions(), Permission::permissionId, "permissions");

        validateIds(d.auditLogs(), AuditLog::logId, "audit_logs");
        validateIds(d.securityAlerts(), SecurityAlert::alertId, "security_alerts");
    }

    private static <T> void validateIds(
            List<T> records,
            ToLongFunction<T> extractor,
            String table
    ) {

        Set<Long> ids = new HashSet<>();

        for (T record : records) {

            long id = extractor.applyAsLong(record);

            require(id > 0, "Invalid ID in " + table);

            require(
                    ids.add(id),
                    "Duplicate ID in " + table + ": " + id
            );
        }
    }

    // =========================================================
    // UNIQUE FIELDS
    // =========================================================

    private static void validateUniqueFields(EduVaultDataset d) {

        validateUnique(d.faculties(), Faculty::facultyCode, "facultyCode");
        validateUnique(d.majors(), Major::majorCode, "majorCode");
        validateUnique(d.classes(), AcademicClass::classCode, "classCode");
        validateUnique(d.semesters(), Semester::semesterCode, "semesterCode");

        validateUnique(d.students(), Student::studentCode, "studentCode");
        validateUnique(d.students(), Student::email, "studentEmail");

        validateUnique(d.lecturers(), Lecturer::lecturerCode, "lecturerCode");
        validateUnique(d.lecturers(), Lecturer::email, "lecturerEmail");

        validateUnique(d.courses(), Course::courseCode, "courseCode");

        validateUnique(d.accounts(), Account::username, "username");
        validateUnique(d.roles(), Role::roleCode, "roleCode");

        validateUnique(
                d.permissions(),
                Permission::policyReference,
                "policyReference"
        );

        validateUnique(
                d.gradeChangeRequests(),
                GradeChangeRequest::requestCode,
                "requestCode"
        );

        validateUnique(d.auditLogs(), AuditLog::eventCode, "eventCode");
        validateUnique(d.securityAlerts(), SecurityAlert::alertCode, "alertCode");

        validateUnique(d.grades(), Grade::enrollmentId, "gradeEnrollmentId");

        validateUnique(
                d.enrollments(),
                e -> e.studentId()
                        + ":" + e.courseId()
                        + ":" + e.semesterId(),
                "student-course-semester"
        );

        validateUnique(
                d.permissions(),
                p -> p.roleId()
                        + ":" + p.resourceName()
                        + ":" + p.actionType()
                        + ":" + p.accessScope()
                        + ":" + p.dataVisibility(),
                "permissionDefinition"
        );
    }

    private static <T, K> void validateUnique(
            List<T> records,
            Function<T, K> extractor,
            String field
    ) {

        Set<K> values = new HashSet<>();

        for (T record : records) {

            K value = extractor.apply(record);

            require(value != null, "Null value in " + field);

            if (value instanceof String text) {
                require(!text.isBlank(), "Blank value in " + field);
            }

            require(
                    values.add(value),
                    "Duplicate value in " + field + ": " + value
            );
        }
    }

    // =========================================================
    // ACADEMIC RELATIONSHIPS
    // =========================================================

    private static void validateAcademicRelationships(
            EduVaultDataset d
    ) {

        var faculties = index(d.faculties(), Faculty::facultyId);
        var majors = index(d.majors(), Major::majorId);
        var classes = index(d.classes(), AcademicClass::classId);
        var semesters = index(d.semesters(), Semester::semesterId);
        var students = index(d.students(), Student::studentId);
        var lecturers = index(d.lecturers(), Lecturer::lecturerId);
        var courses = index(d.courses(), Course::courseId);

        for (Major major : d.majors()) {

            require(
                    faculties.containsKey(major.facultyId()),
                    "Major references unknown faculty: " + major.majorId()
            );
        }

        for (Lecturer lecturer : d.lecturers()) {

            require(
                    faculties.containsKey(lecturer.facultyId()),
                    "Lecturer references unknown faculty."
            );
        }

        for (AcademicClass academicClass : d.classes()) {

            Major major = reference(
                    majors,
                    academicClass.majorId(),
                    "class.major"
            );

            Lecturer advisor = reference(
                    lecturers,
                    academicClass.advisorId(),
                    "class.advisor"
            );

            require(
                    major.facultyId() == advisor.facultyId(),
                    "Class advisor belongs to another faculty."
            );
        }

        for (Student student : d.students()) {

            AcademicClass academicClass = reference(
                    classes,
                    student.classId(),
                    "student.class"
            );

            require(
                    student.admissionYear()
                            == academicClass.admissionYear(),
                    "Student admission year mismatch."
            );
        }

        for (Course course : d.courses()) {

            require(
                    faculties.containsKey(course.facultyId()),
                    "Course references unknown faculty."
            );

            require(course.credits() > 0, "Invalid course credits.");
        }

        for (Semester semester : d.semesters()) {

            require(
                    semester.startDate().isBefore(semester.endDate()),
                    "Invalid semester date range."
            );
        }

        for (Enrollment enrollment : d.enrollments()) {

            Student student = reference(
                    students,
                    enrollment.studentId(),
                    "enrollment.student"
            );

            Course course = reference(
                    courses,
                    enrollment.courseId(),
                    "enrollment.course"
            );

            Lecturer lecturer = reference(
                    lecturers,
                    enrollment.lecturerId(),
                    "enrollment.lecturer"
            );

            reference(
                    semesters,
                    enrollment.semesterId(),
                    "enrollment.semester"
            );

            AcademicClass academicClass =
                    classes.get(student.classId());

            Major major = majors.get(academicClass.majorId());

            require(
                    course.facultyId() == major.facultyId(),
                    "Enrollment course faculty mismatch."
            );

            require(
                    course.facultyId() == lecturer.facultyId(),
                    "Enrollment lecturer faculty mismatch."
            );
        }
    }

    // =========================================================
    // IDENTITY RELATIONSHIPS
    // =========================================================

    private static void validateIdentityRelationships(
            EduVaultDataset d
    ) {

        var roles = index(d.roles(), Role::roleId);
        var students = index(d.students(), Student::studentId);
        var lecturers = index(d.lecturers(), Lecturer::lecturerId);
        var faculties = index(d.faculties(), Faculty::facultyId);

        Set<Long> studentAccounts = new HashSet<>();
        Set<Long> lecturerAccounts = new HashSet<>();

        for (Account account : d.accounts()) {

            Role role = reference(
                    roles,
                    account.roleId(),
                    "account.role"
            );

            if (account.facultyId() != null) {

                reference(
                        faculties,
                        account.facultyId(),
                        "account.faculty"
                );
            }

            switch (role.roleCode()) {

                case "STUDENT" -> {

                    require(
                            account.studentId() != null
                                    && account.lecturerId() == null,
                            "Invalid student account relationship."
                    );

                    reference(
                            students,
                            account.studentId(),
                            "account.student"
                    );

                    require(
                            studentAccounts.add(account.studentId()),
                            "Duplicate student account."
                    );
                }

                case "LECTURER" -> {

                    require(
                            account.lecturerId() != null
                                    && account.studentId() == null,
                            "Invalid lecturer account relationship."
                    );

                    Lecturer lecturer = reference(
                            lecturers,
                            account.lecturerId(),
                            "account.lecturer"
                    );

                    require(
                            Objects.equals(
                                    account.facultyId(),
                                    lecturer.facultyId()
                            ),
                            "Lecturer account faculty mismatch."
                    );

                    require(
                            lecturerAccounts.add(account.lecturerId()),
                            "Duplicate lecturer account."
                    );
                }

                default -> require(
                        account.studentId() == null
                                && account.lecturerId() == null,
                        "Invalid staff account relationship."
                );
            }
        }

        require(
                studentAccounts.size() == d.students().size(),
                "Missing student accounts."
        );

        require(
                lecturerAccounts.size() == d.lecturers().size(),
                "Missing lecturer accounts."
        );

        Set<String> resources =
                new HashSet<>(d.tableCounts().keySet());

        resources.addAll(
                Set.of(
                        "database_metadata",
                        "database_health",
                        "backup_catalog"
                )
        );

        for (Permission permission : d.permissions()) {

            reference(
                    roles,
                    permission.roleId(),
                    "permission.role"
            );

            require(
                    resources.contains(permission.resourceName()),
                    "Unknown permission resource."
            );
        }
    }

    // =========================================================
    // GRADE RELATIONSHIPS
    // =========================================================

    private static void validateGradeRelationships(
            EduVaultDataset d
    ) {

        var enrollments = index(
                d.enrollments(),
                Enrollment::enrollmentId
        );

        var grades = index(d.grades(), Grade::gradeId);
        var accounts = index(d.accounts(), Account::accountId);

        var requests = index(
                d.gradeChangeRequests(),
                GradeChangeRequest::requestId
        );

        for (Grade grade : d.grades()) {

            reference(
                    enrollments,
                    grade.enrollmentId(),
                    "grade.enrollment"
            );

            require(grade.version() >= 1, "Invalid grade version.");

            require(
                    !grade.updatedAt().isBefore(grade.createdAt()),
                    "Invalid grade timestamps."
            );
        }

        for (GradeHistory history : d.gradeHistory()) {

            Grade grade = reference(
                    grades,
                    history.gradeId(),
                    "history.grade"
            );

            reference(
                    accounts,
                    history.changedBy(),
                    "history.account"
            );

            if (history.requestId() != null) {

                GradeChangeRequest request = reference(
                        requests,
                        history.requestId(),
                        "history.request"
                );

                require(
                        request.gradeId() == grade.gradeId(),
                        "History request grade mismatch."
                );
            }

            require(
                    history.newVersion()
                            == history.previousVersion() + 1,
                    "Invalid grade history version sequence."
            );

            require(
                    history.newVersion() <= grade.version(),
                    "History version exceeds current grade version."
            );
        }

        for (GradeChangeRequest request :
                d.gradeChangeRequests()) {

            Grade grade = reference(
                    grades,
                    request.gradeId(),
                    "request.grade"
            );

            Enrollment enrollment =
                    enrollments.get(grade.enrollmentId());

            Account requester = reference(
                    accounts,
                    request.requestedBy(),
                    "request.requester"
            );

            require(
                    Objects.equals(
                            requester.lecturerId(),
                            enrollment.lecturerId()
                    ),
                    "Request lecturer assignment mismatch."
            );

            boolean reviewed = Set.of(
                    "APPROVED",
                    "REJECTED"
            ).contains(request.requestStatus());

            if (reviewed) {

                require(
                        request.reviewedBy() != null
                                && request.reviewedAt() != null,
                        "Reviewed request lacks review information."
                );

                reference(
                        accounts,
                        request.reviewedBy(),
                        "request.reviewer"
                );

                require(
                        !request.reviewedAt()
                                .isBefore(request.requestedAt()),
                        "Invalid request review timestamp."
                );

                require(
                        request.requestedBy()
                                != request.reviewedBy(),
                        "Requester and reviewer must be different."
                );

            } else {

                require(
                        request.reviewedBy() == null
                                && request.reviewedAt() == null,
                        "Unreviewed request contains review information."
                );
            }
        }
    }

    // =========================================================
    // AUDIT RELATIONSHIPS
    // =========================================================

    private static void validateAuditRelationships(
            EduVaultDataset d
    ) {

        var accounts = index(d.accounts(), Account::accountId);
        var logs = index(d.auditLogs(), AuditLog::logId);

        var students = index(d.students(), Student::studentId);
        var grades = index(d.grades(), Grade::gradeId);

        var requests = index(
                d.gradeChangeRequests(),
                GradeChangeRequest::requestId
        );

        Set<String> resources =
                new HashSet<>(d.tableCounts().keySet());

        resources.addAll(
                Set.of(
                        "database_metadata",
                        "database_health",
                        "backup_catalog"
                )
        );

        for (AuditLog log : d.auditLogs()) {

            reference(
                    accounts,
                    log.accountId(),
                    "audit.account"
            );

            require(
                    resources.contains(log.resourceName()),
                    "Unknown audit resource."
            );

            if (log.resourceId() != null) {

                switch (log.resourceName()) {

                    case "students" -> reference(
                            students,
                            log.resourceId(),
                            "audit.student"
                    );

                    case "grades" -> reference(
                            grades,
                            log.resourceId(),
                            "audit.grade"
                    );

                    case "grade_change_requests" -> reference(
                            requests,
                            log.resourceId(),
                            "audit.request"
                    );

                    default -> throw new IllegalStateException(
                            "Unsupported audit resource reference: "
                                    + log.resourceName()
                    );
                }
            }

            require(
                    log.affectedRecords() >= 0,
                    "Invalid affected record count."
            );
        }

        for (SecurityAlert alert : d.securityAlerts()) {

            require(
                    Set.of("HIGH", "MEDIUM", "LOW")
                            .contains(alert.severity()),
                    "Invalid alert severity."
            );

            if (alert.sourceLogId() != null) {

                AuditLog source = reference(
                        logs,
                        alert.sourceLogId(),
                        "alert.source"
                );

                require(
                        !alert.detectedAt()
                                .isBefore(source.eventTimestamp()),
                        "Alert predates its source event."
                );
            }
        }
    }

    // =========================================================
    // ACADEMIC CONSISTENCY
    // =========================================================

    private static void validateAcademicConsistency(
            EduVaultDataset d
    ) {

        for (Grade grade : d.grades()) {

            require(
                    grade.snapshot().isAcademicallyConsistent(),
                    "Inconsistent baseline grade: " + grade.gradeId()
            );
        }

        for (GradeHistory history : d.gradeHistory()) {

            require(
                    history.previousSnapshot()
                            .isAcademicallyConsistent(),
                    "Inconsistent previous grade snapshot."
            );

            require(
                    history.newSnapshot()
                            .isAcademicallyConsistent(),
                    "Inconsistent new grade snapshot."
            );
        }

        for (GradeChangeRequest request :
                d.gradeChangeRequests()) {

            require(
                    request.currentSnapshot()
                            .isAcademicallyConsistent(),
                    "Inconsistent current request snapshot."
            );

            require(
                    request.proposedSnapshot()
                            .isAcademicallyConsistent(),
                    "Inconsistent proposed request snapshot."
            );
        }
    }

    // =========================================================
    // SHARED VALIDATION HELPERS
    // =========================================================

    private static <T> Map<Long, T> index(
            List<T> records,
            ToLongFunction<T> extractor
    ) {

        return records.stream().collect(
                Collectors.toUnmodifiableMap(
                        item -> extractor.applyAsLong(item),
                        Function.identity()
                )
        );
    }

    private static <T> T reference(
            Map<Long, T> records,
            long id,
            String relationship
    ) {

        T record = records.get(id);

        require(
                record != null,
                "Invalid reference "
                        + relationship
                        + ": "
                        + id
        );

        return record;
    }

    private static void require(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new IllegalStateException(
                    "EduVault dataset validation failed: "
                            + message
            );
        }
    }
}
