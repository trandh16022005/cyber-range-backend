package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.time.LocalDate;

public final class AcademicOrganization {

    private AcademicOrganization() {
    }

    public record Faculty(
            long facultyId,
            String facultyCode,
            String facultyName,
            String description,
            String status
    ) {
    }

    public record Major(
            long majorId,
            long facultyId,
            String majorCode,
            String majorName,
            int durationYears,
            String status
    ) {
    }

    public record AcademicClass(
            long classId,
            long majorId,
            String classCode,
            String className,
            int admissionYear,
            long advisorId,
            String status
    ) {
    }

    public record Semester(
            long semesterId,
            String semesterCode,
            String academicYear,
            int semesterNumber,
            LocalDate startDate,
            LocalDate endDate,
            String status
    ) {
    }
}
