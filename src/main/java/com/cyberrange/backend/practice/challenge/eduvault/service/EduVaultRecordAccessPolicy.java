package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultVirtualDatabase;
import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicOrganization.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.GradeManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.IdentityManagement.*;

import java.util.List;
import java.util.Objects;

public final class EduVaultRecordAccessPolicy {

    private EduVaultRecordAccessPolicy() {
    }

    // =========================================================
    // PUBLIC ACCESS CONTROL
    // =========================================================

    public static List<?> readableRecords(
            long accountId,
            String tableName
    ) {

        EduVaultAccessControlPolicy.requireActiveAccount(
                accountId
        );

        EduVaultAccessControlPolicy.requirePermission(
                accountId,
                tableName,
                "READ"
        );

        return EduVaultVirtualDatabase.table(tableName)
                .stream()
                .filter(record ->
                        canReadRecord(
                                accountId,
                                tableName,
                                record
                        )
                )
                .toList();
    }

    public static boolean canReadRecord(
            long accountId,
            String tableName,
            Object record
    ) {

        if (tableName == null || record == null) {
            return false;
        }

        if (!EduVaultVirtualDatabase.tableExists(tableName)) {
            return false;
        }

        var account = EduVaultAccessControlPolicy
                .findActiveAccount(accountId);

        var permission = EduVaultAccessControlPolicy
                .findPermission(
                        accountId,
                        tableName,
                        "READ"
                );

        if (account.isEmpty() || permission.isEmpty()) {
            return false;
        }

        // Only evaluate records belonging to the
        // immutable virtual database.

        if (!EduVaultVirtualDatabase.table(tableName)
                .contains(record)) {

            return false;
        }

        return evaluateScope(
                account.get(),
                permission.get(),
                record
        );
    }

    // =========================================================
    // ACCESS SCOPE
    // =========================================================

    private static boolean evaluateScope(
            Account account,
            Permission permission,
            Object record
    ) {

        boolean allowed = switch (permission.accessScope()) {

            case "SELF" ->
                    evaluateSelf(account, record);

            case "ASSIGNED" ->
                    evaluateAssigned(account, record);

            case "FACULTY" ->
                    evaluateFaculty(account, record);

            case "CATALOG" ->
                    record instanceof Course
                            || record instanceof Semester;

            case "INSTITUTION" ->
                    true;

            case "SYSTEM" ->
                    record instanceof Account
                            || record instanceof Role
                            || record instanceof Permission;

            default ->
                    false;
        };

        if (!allowed) {
            return false;
        }

        if ("PUBLISHED_ONLY".equals(
                permission.dataVisibility()
        )) {

            return record instanceof Grade grade
                    && "PUBLISHED".equals(
                    grade.gradeStatus()
            );
        }

        return true;
    }

    // =========================================================
    // SELF SCOPE
    // =========================================================

    private static boolean evaluateSelf(
            Account account,
            Object record
    ) {

        if (record instanceof Student student) {

            return Objects.equals(
                    account.studentId(),
                    student.studentId()
            );
        }

        if (record instanceof Enrollment enrollment) {

            return Objects.equals(
                    account.studentId(),
                    enrollment.studentId()
            );
        }

        if (record instanceof Grade grade) {

            return enrollmentForGrade(grade.gradeId())
                    .stream()
                    .anyMatch(enrollment ->
                            Objects.equals(
                                    account.studentId(),
                                    enrollment.studentId()
                            )
                    );
        }

        if (record instanceof GradeChangeRequest request) {

            return request.requestedBy()
                    == account.accountId();
        }

        return false;
    }

    // =========================================================
    // ASSIGNED SCOPE
    // =========================================================

    private static boolean evaluateAssigned(
            Account account,
            Object record
    ) {

        if (account.lecturerId() == null) {
            return false;
        }

        long lecturerId = account.lecturerId();

        var dataset = EduVaultVirtualDatabase.dataset();

        if (record instanceof Student student) {

            return dataset.enrollments()
                    .stream()
                    .anyMatch(enrollment ->
                            enrollment.studentId()
                                    == student.studentId()
                                    && enrollment.lecturerId()
                                    == lecturerId
                    );
        }

        if (record instanceof Enrollment enrollment) {

            return enrollment.lecturerId()
                    == lecturerId;
        }

        if (record instanceof Course course) {

            return dataset.enrollments()
                    .stream()
                    .anyMatch(enrollment ->
                            enrollment.courseId()
                                    == course.courseId()
                                    && enrollment.lecturerId()
                                    == lecturerId
                    );
        }

        if (record instanceof Grade grade) {

            return assignedGrade(
                    lecturerId,
                    grade.gradeId()
            );
        }

        if (record instanceof GradeHistory history) {

            return assignedGrade(
                    lecturerId,
                    history.gradeId()
            );
        }

        if (record instanceof GradeChangeRequest request) {

            return assignedGrade(
                    lecturerId,
                    request.gradeId()
            );
        }

        return false;
    }

    private static boolean assignedGrade(
            long lecturerId,
            long gradeId
    ) {

        return enrollmentForGrade(gradeId)
                .stream()
                .anyMatch(enrollment ->
                        enrollment.lecturerId()
                                == lecturerId
                );
    }

    // =========================================================
    // FACULTY SCOPE
    // =========================================================

    private static boolean evaluateFaculty(
            Account account,
            Object record
    ) {

        if (account.facultyId() == null) {
            return false;
        }

        long facultyId = account.facultyId();

        if (record instanceof Student student) {

            return studentBelongsToFaculty(
                    student.studentId(),
                    facultyId
            );
        }

        if (record instanceof AcademicClass academicClass) {

            return majorBelongsToFaculty(
                    academicClass.majorId(),
                    facultyId
            );
        }

        if (record instanceof Major major) {

            return major.facultyId() == facultyId;
        }

        if (record instanceof Course course) {

            return course.facultyId() == facultyId;
        }

        if (record instanceof Enrollment enrollment) {

            return studentBelongsToFaculty(
                    enrollment.studentId(),
                    facultyId
            );
        }

        if (record instanceof Grade grade) {

            return gradeBelongsToFaculty(
                    grade.gradeId(),
                    facultyId
            );
        }

        if (record instanceof GradeChangeRequest request) {

            return gradeBelongsToFaculty(
                    request.gradeId(),
                    facultyId
            );
        }

        return false;
    }

    private static boolean gradeBelongsToFaculty(
            long gradeId,
            long facultyId
    ) {

        return enrollmentForGrade(gradeId)
                .stream()
                .anyMatch(enrollment ->
                        studentBelongsToFaculty(
                                enrollment.studentId(),
                                facultyId
                        )
                );
    }

    // =========================================================
    // RELATIONSHIP RESOLUTION
    // =========================================================

    private static boolean studentBelongsToFaculty(
            long studentId,
            long facultyId
    ) {

        var dataset = EduVaultVirtualDatabase.dataset();

        return dataset.students()
                .stream()
                .filter(student ->
                        student.studentId() == studentId
                )
                .anyMatch(student ->
                        dataset.classes()
                                .stream()
                                .filter(academicClass ->
                                        academicClass.classId()
                                                == student.classId()
                                )
                                .anyMatch(academicClass ->
                                        majorBelongsToFaculty(
                                                academicClass.majorId(),
                                                facultyId
                                        )
                                )
                );
    }

    private static boolean majorBelongsToFaculty(
            long majorId,
            long facultyId
    ) {

        return EduVaultVirtualDatabase.dataset()
                .majors()
                .stream()
                .anyMatch(major ->
                        major.majorId() == majorId
                                && major.facultyId() == facultyId
                );
    }

    private static List<Enrollment> enrollmentForGrade(
            long gradeId
    ) {

        var dataset = EduVaultVirtualDatabase.dataset();

        return dataset.grades()
                .stream()
                .filter(grade ->
                        grade.gradeId() == gradeId
                )
                .flatMap(grade ->
                        dataset.enrollments()
                                .stream()
                                .filter(enrollment ->
                                        enrollment.enrollmentId()
                                                == grade.enrollmentId()
                                )
                )
                .toList();
    }
}
