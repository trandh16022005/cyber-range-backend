package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.time.Instant;
import java.time.LocalDate;

public final class AcademicManagement {

    private AcademicManagement() {
    }

    public record Student(
            long studentId,
            String studentCode,
            String fullName,
            LocalDate dateOfBirth,
            String gender,
            String email,
            String phoneNumber,
            String address,
            long classId,
            int admissionYear,
            String enrollmentStatus,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record Lecturer(
            long lecturerId,
            String lecturerCode,
            String fullName,
            long facultyId,
            String academicTitle,
            String specialization,
            String email,
            String employmentStatus
    ) {
    }

    public record Course(
            long courseId,
            String courseCode,
            String courseName,
            long facultyId,
            int credits,
            String description,
            String status
    ) {
    }

    public record Enrollment(
            long enrollmentId,
            long studentId,
            long courseId,
            long semesterId,
            long lecturerId,
            String sectionCode,
            Instant enrolledAt,
            String status
    ) {
    }
}
