package com.cyberrange.backend.practice.challenge.eduvault.data;

import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicOrganization.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicManagement.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class EduVaultAcademicData {

    private static final Instant CREATED_AT =
            Instant.parse("2024-09-01T01:00:00Z");

    private static final Instant UPDATED_AT =
            Instant.parse("2026-11-20T08:00:00Z");

    private static final List<Faculty> FACULTIES =
            createFaculties();

    private static final List<Major> MAJORS =
            createMajors();

    private static final List<Lecturer> LECTURERS =
            createLecturers();

    private static final List<AcademicClass> CLASSES =
            createClasses();

    private static final List<Semester> SEMESTERS =
            createSemesters();

    private static final List<Student> STUDENTS =
            createStudents();

    private static final List<Course> COURSES =
            createCourses();

    private static final List<Enrollment> ENROLLMENTS =
            createEnrollments();

    private EduVaultAcademicData() {
    }

    // =========================================================
    // FACULTIES
    // =========================================================

    private static List<Faculty> createFaculties() {

        return List.of(

                new Faculty(
                        1L,
                        "FIT",
                        "Faculty of Information Technology",
                        "Computing, software engineering and information security.",
                        "ACTIVE"
                ),

                new Faculty(
                        2L,
                        "FEC",
                        "Faculty of Economics",
                        "Business administration, economics and accounting.",
                        "ACTIVE"
                ),

                new Faculty(
                        3L,
                        "FEN",
                        "Faculty of Engineering",
                        "Electrical engineering and automation systems.",
                        "ACTIVE"
                )
        );
    }

    // =========================================================
    // MAJORS
    // =========================================================

    private static List<Major> createMajors() {

        return List.of(

                new Major(
                        1L, 1L,
                        "SE",
                        "Software Engineering",
                        4, "ACTIVE"
                ),

                new Major(
                        2L, 1L,
                        "IS",
                        "Information Security",
                        4, "ACTIVE"
                ),

                new Major(
                        3L, 2L,
                        "BA",
                        "Business Administration",
                        4, "ACTIVE"
                ),

                new Major(
                        4L, 2L,
                        "AC",
                        "Accounting",
                        4, "ACTIVE"
                ),

                new Major(
                        5L, 3L,
                        "EE",
                        "Electrical Engineering",
                        4, "ACTIVE"
                ),

                new Major(
                        6L, 3L,
                        "AE",
                        "Automation Engineering",
                        4, "ACTIVE"
                )
        );
    }

    // =========================================================
    // LECTURERS
    // =========================================================

    private static List<Lecturer> createLecturers() {

        return List.of(

                lecturer(
                        1L,
                        "Nguyen Van Minh",
                        1L,
                        "PhD",
                        "Database Systems"
                ),

                lecturer(
                        2L,
                        "Tran Thi Lan",
                        1L,
                        "MSc",
                        "Computer Networks"
                ),

                lecturer(
                        3L,
                        "Le Quang Huy",
                        1L,
                        "PhD",
                        "Information Security"
                ),

                lecturer(
                        4L,
                        "Pham Thu Trang",
                        1L,
                        "MSc",
                        "Software Engineering"
                ),

                lecturer(
                        5L,
                        "Vo Duc Thanh",
                        2L,
                        "PhD",
                        "Economics"
                ),

                lecturer(
                        6L,
                        "Hoang Ngoc Mai",
                        2L,
                        "MSc",
                        "Business Administration"
                ),

                lecturer(
                        7L,
                        "Dang Minh Chau",
                        2L,
                        "MSc",
                        "Financial Accounting"
                ),

                lecturer(
                        8L,
                        "Bui Quoc An",
                        3L,
                        "PhD",
                        "Electrical Engineering"
                ),

                lecturer(
                        9L,
                        "Do Thanh Tung",
                        3L,
                        "MSc",
                        "Automation Systems"
                ),

                lecturer(
                        10L,
                        "Ngo Phuong Linh",
                        3L,
                        "PhD",
                        "Engineering Mathematics"
                )
        );
    }

    private static Lecturer lecturer(
            long id,
            String name,
            long facultyId,
            String title,
            String specialization
    ) {

        String code = String.format(
                Locale.ROOT,
                "GV%04d",
                id
        );

        return new Lecturer(
                id,
                code,
                name,
                facultyId,
                title,
                specialization,
                code.toLowerCase(Locale.ROOT)
                        + "@eduvault.example",
                "ACTIVE"
        );
    }

    // =========================================================
    // CLASSES
    // =========================================================

    private static List<AcademicClass> createClasses() {

        return List.of(

                new AcademicClass(
                        1L, 1L,
                        "SE24A",
                        "Software Engineering 2024 A",
                        2024, 1L, "ACTIVE"
                ),

                new AcademicClass(
                        2L, 1L,
                        "SE24B",
                        "Software Engineering 2024 B",
                        2024, 4L, "ACTIVE"
                ),

                new AcademicClass(
                        3L, 2L,
                        "IS24A",
                        "Information Security 2024 A",
                        2024, 3L, "ACTIVE"
                ),

                new AcademicClass(
                        4L, 3L,
                        "BA24A",
                        "Business Administration 2024 A",
                        2024, 6L, "ACTIVE"
                ),

                new AcademicClass(
                        5L, 4L,
                        "AC24A",
                        "Accounting 2024 A",
                        2024, 7L, "ACTIVE"
                ),

                new AcademicClass(
                        6L, 5L,
                        "EE24A",
                        "Electrical Engineering 2024 A",
                        2024, 8L, "ACTIVE"
                ),

                new AcademicClass(
                        7L, 6L,
                        "AE24A",
                        "Automation Engineering 2024 A",
                        2024, 9L, "ACTIVE"
                ),

                new AcademicClass(
                        8L, 2L,
                        "IS24B",
                        "Information Security 2024 B",
                        2024, 2L, "ACTIVE"
                )
        );
    }

    // =========================================================
    // SEMESTERS
    // =========================================================

    private static List<Semester> createSemesters() {

        return List.of(

                new Semester(
                        1L,
                        "2025-2026-S2",
                        "2025-2026",
                        2,
                        LocalDate.of(2026, 1, 12),
                        LocalDate.of(2026, 6, 20),
                        "COMPLETED"
                ),

                new Semester(
                        2L,
                        "2026-2027-S1",
                        "2026-2027",
                        1,
                        LocalDate.of(2026, 8, 24),
                        LocalDate.of(2026, 12, 20),
                        "GRADING"
                )
        );
    }

    // =========================================================
    // STUDENTS
    // =========================================================

    private static List<Student> createStudents() {

        String[] names = {

                "Nguyen Minh Anh",
                "Tran Hoang Nam",
                "Le Thanh Ha",
                "Pham Gia Huy",
                "Vo Ngoc Linh",

                "Hoang Duc Anh",
                "Dang Bao Chau",
                "Bui Minh Khang",
                "Do Thu Huyen",
                "Ngo Quoc Bao",

                "Nguyen Thanh Phong",
                "Tran Mai Phuong",
                "Le Duc Long",
                "Pham Khanh Vy",
                "Vo Tuan Kiet",

                "Hoang Nhat Minh",
                "Dang Thao Nguyen",
                "Bui Gia Bao",
                "Do Ngoc Anh",
                "Ngo Minh Quan",

                "Nguyen Quynh Anh",
                "Tran Duc Hieu",
                "Le Bao Ngoc",
                "Pham Thanh Dat",
                "Vo Minh Tam",

                "Hoang Gia Linh",
                "Dang Quoc Huy",
                "Bui Thanh Truc",
                "Do Anh Khoa",
                "Ngo Thuy Duong",

                "Nguyen Hoai Nam",
                "Tran Phuong Thao",
                "Le Minh Duc",
                "Pham Ngoc Han",
                "Vo Thanh Son",

                "Hoang Bao Tram",
                "Dang Gia Phuc",
                "Bui Thu Ha",
                "Do Quang Vinh",
                "Ngo Khanh Linh"
        };

        List<Student> students = new ArrayList<>();

        for (int i = 0; i < names.length; i++) {

            long id = i + 1L;

            String code = String.format(
                    Locale.ROOT,
                    "SV24%04d",
                    id
            );

            long classId = (i % CLASSES.size()) + 1L;

            LocalDate birthDate = LocalDate.of(
                    2006,
                    (i % 12) + 1,
                    ((i * 7) % 28) + 1
            );

            String email =
                    code.toLowerCase(Locale.ROOT)
                            + "@eduvault.example";

            String phone = String.format(
                    Locale.ROOT,
                    "DEMO-PHONE-%04d",
                    id
            );

            String address = String.format(
                    Locale.ROOT,
                    "Synthetic Residence %02d, EduVault Campus",
                    id
            );

            students.add(
                    new Student(
                            id,
                            code,
                            names[i],
                            birthDate,
                            "NOT_SPECIFIED",
                            email,
                            phone,
                            address,
                            classId,
                            2024,
                            "ACTIVE",
                            CREATED_AT,
                            UPDATED_AT
                    )
            );
        }

        return List.copyOf(students);
    }

    // =========================================================
    // COURSES
    // =========================================================

    private static List<Course> createCourses() {

        return List.of(

                course(
                        1L, "CS101",
                        "Database Systems", 1L,
                        "Relational databases and data management."
                ),

                course(
                        2L, "CS102",
                        "Computer Networks", 1L,
                        "Network architecture and communication."
                ),

                course(
                        3L, "CS103",
                        "Information Security", 1L,
                        "Security principles and protective controls."
                ),

                course(
                        4L, "CS104",
                        "Software Engineering", 1L,
                        "Software development and quality assurance."
                ),

                course(
                        5L, "CS105",
                        "Operating Systems", 1L,
                        "Operating system concepts and management."
                ),

                course(
                        6L, "CS106",
                        "Web Application Development", 1L,
                        "Design and development of web applications."
                ),

                course(
                        7L, "CS107",
                        "Data Structures and Algorithms", 1L,
                        "Data organization and algorithm design."
                ),

                course(
                        8L, "EC101",
                        "Microeconomics", 2L,
                        "Economic behavior and market fundamentals."
                ),

                course(
                        9L, "EC102",
                        "Business Management", 2L,
                        "Business operations and management principles."
                ),

                course(
                        10L, "EC103",
                        "Financial Accounting", 2L,
                        "Financial records and accounting principles."
                ),

                course(
                        11L, "EC104",
                        "Business Statistics", 2L,
                        "Statistical analysis for business decisions."
                ),

                course(
                        12L, "EN101",
                        "Digital Electronics", 3L,
                        "Digital circuits and electronic systems."
                ),

                course(
                        13L, "EN102",
                        "Electrical Circuits", 3L,
                        "Electrical circuit analysis and design."
                ),

                course(
                        14L, "EN103",
                        "Automation Systems", 3L,
                        "Industrial automation and control systems."
                ),

                course(
                        15L, "EN104",
                        "Engineering Mathematics", 3L,
                        "Mathematical methods for engineering."
                )
        );
    }

    private static Course course(
            long id,
            String code,
            String name,
            long facultyId,
            String description
    ) {

        return new Course(
                id,
                code,
                name,
                facultyId,
                3,
                description,
                "ACTIVE"
        );
    }

    // =========================================================
    // ENROLLMENTS
    // =========================================================

    private static List<Enrollment> createEnrollments() {

        List<Enrollment> enrollments = new ArrayList<>();

        long enrollmentId = 1L;

        for (Student student : STUDENTS) {

            long facultyId = resolveStudentFaculty(student);

            List<Course> facultyCourses = COURSES
                    .stream()
                    .filter(course ->
                            course.facultyId() == facultyId
                    )
                    .toList();

            int offset = (int) (
                    (student.studentId() - 1)
                            % facultyCourses.size()
            );

            // Historical enrollment

            Course historicalCourse =
                    facultyCourses.get(offset);

            enrollments.add(
                    enrollment(
                            enrollmentId++,
                            student,
                            historicalCourse,
                            1L
                    )
            );

            // Current semester enrollment

            Course currentCourse =
                    facultyCourses.get(
                            (offset + 1)
                                    % facultyCourses.size()
                    );

            enrollments.add(
                    enrollment(
                            enrollmentId++,
                            student,
                            currentCourse,
                            2L
                    )
            );

            // Additional current semester enrollment
            // for the first twenty synthetic students.

            if (student.studentId() <= 20L) {

                Course additionalCourse =
                        facultyCourses.get(
                                (offset + 2)
                                        % facultyCourses.size()
                        );

                enrollments.add(
                        enrollment(
                                enrollmentId++,
                                student,
                                additionalCourse,
                                2L
                        )
                );
            }
        }

        if (enrollments.size() != 100) {

            throw new IllegalStateException(
                    "Expected exactly 100 enrollments."
            );
        }

        return List.copyOf(enrollments);
    }

    private static Enrollment enrollment(
            long enrollmentId,
            Student student,
            Course course,
            long semesterId
    ) {

        long lecturerId = resolveCourseLecturer(
                course.courseId()
        );

        String sectionCode =
                course.courseCode()
                        + "-S"
                        + semesterId
                        + "-01";

        Instant enrolledAt = semesterId == 1L

                ? Instant.parse("2026-01-12T02:00:00Z")

                : Instant.parse("2026-08-24T02:00:00Z");

        return new Enrollment(
                enrollmentId,
                student.studentId(),
                course.courseId(),
                semesterId,
                lecturerId,
                sectionCode,
                enrolledAt,
                semesterId == 1L
                        ? "COMPLETED"
                        : "ENROLLED"
        );
    }

    // =========================================================
    // RELATIONSHIP HELPERS
    // =========================================================

    private static long resolveStudentFaculty(
            Student student
    ) {

        AcademicClass academicClass = CLASSES
                .stream()
                .filter(item ->
                        item.classId() == student.classId()
                )
                .findFirst()
                .orElseThrow();

        Major major = MAJORS
                .stream()
                .filter(item ->
                        item.majorId() == academicClass.majorId()
                )
                .findFirst()
                .orElseThrow();

        return major.facultyId();
    }

    private static long resolveCourseLecturer(
            long courseId
    ) {

        return switch ((int) courseId) {

            case 1 -> 1L;
            case 2 -> 2L;
            case 3 -> 3L;
            case 4 -> 4L;
            case 5 -> 2L;
            case 6 -> 4L;
            case 7 -> 1L;

            case 8 -> 5L;
            case 9 -> 6L;
            case 10 -> 7L;
            case 11 -> 5L;

            case 12 -> 8L;
            case 13 -> 8L;
            case 14 -> 9L;
            case 15 -> 10L;

            default -> throw new IllegalArgumentException(
                    "Unknown course ID: " + courseId
            );
        };
    }

    // =========================================================
    // PUBLIC DATA ACCESS
    // =========================================================

    public static List<Faculty> faculties() {
        return FACULTIES;
    }

    public static List<Major> majors() {
        return MAJORS;
    }

    public static List<AcademicClass> classes() {
        return CLASSES;
    }

    public static List<Semester> semesters() {
        return SEMESTERS;
    }

    public static List<Student> students() {
        return STUDENTS;
    }

    public static List<Lecturer> lecturers() {
        return LECTURERS;
    }

    public static List<Course> courses() {
        return COURSES;
    }

    public static List<Enrollment> enrollments() {
        return ENROLLMENTS;
    }
}
