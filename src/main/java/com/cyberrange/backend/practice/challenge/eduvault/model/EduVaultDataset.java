package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.Map;

import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicOrganization.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.GradeManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.IdentityManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.SecurityAuditing.*;

public record EduVaultDataset(

        List<Faculty> faculties,
        List<Major> majors,
        List<AcademicClass> classes,
        List<Semester> semesters,

        List<Student> students,
        List<Lecturer> lecturers,
        List<Course> courses,
        List<Enrollment> enrollments,

        List<Grade> grades,
        List<GradeHistory> gradeHistory,
        List<GradeChangeRequest> gradeChangeRequests,

        List<Account> accounts,
        List<Role> roles,
        List<Permission> permissions,

        List<AuditLog> auditLogs,
        List<SecurityAlert> securityAlerts

) {

    public EduVaultDataset {

        faculties = List.copyOf(faculties);
        majors = List.copyOf(majors);
        classes = List.copyOf(classes);
        semesters = List.copyOf(semesters);

        students = List.copyOf(students);
        lecturers = List.copyOf(lecturers);
        courses = List.copyOf(courses);
        enrollments = List.copyOf(enrollments);

        grades = List.copyOf(grades);
        gradeHistory = List.copyOf(gradeHistory);
        gradeChangeRequests = List.copyOf(gradeChangeRequests);

        accounts = List.copyOf(accounts);
        roles = List.copyOf(roles);
        permissions = List.copyOf(permissions);

        auditLogs = List.copyOf(auditLogs);
        securityAlerts = List.copyOf(securityAlerts);
    }

    public Map<String, Integer> tableCounts() {

        Map<String, Integer> counts = new LinkedHashMap<>();

        counts.put("faculties", faculties.size());
        counts.put("majors", majors.size());
        counts.put("classes", classes.size());
        counts.put("semesters", semesters.size());

        counts.put("students", students.size());
        counts.put("lecturers", lecturers.size());
        counts.put("courses", courses.size());
        counts.put("enrollments", enrollments.size());

        counts.put("grades", grades.size());
        counts.put("grade_history", gradeHistory.size());
        counts.put(
                "grade_change_requests",
                gradeChangeRequests.size()
        );

        counts.put("accounts", accounts.size());
        counts.put("roles", roles.size());
        counts.put("permissions", permissions.size());

        counts.put("audit_logs", auditLogs.size());
        counts.put("security_alerts", securityAlerts.size());

        return Collections.unmodifiableMap(counts);
    }

    public int totalTables() {
        return tableCounts().size();
    }

    public int totalRecords() {
        return tableCounts()
                .values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();
    }
}
