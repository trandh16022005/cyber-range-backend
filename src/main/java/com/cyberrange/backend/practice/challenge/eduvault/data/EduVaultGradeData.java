package com.cyberrange.backend.practice.challenge.eduvault.data;

import com.cyberrange.backend.practice.challenge.eduvault.model.GradeSnapshot;
import com.cyberrange.backend.practice.challenge.eduvault.model.GradeManagement.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.AcademicManagement.Enrollment;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class EduVaultGradeData {

    private static final Instant HISTORICAL_GRADING_DATE =
            Instant.parse("2026-06-10T02:00:00Z");

    private static final Instant CURRENT_GRADING_DATE =
            Instant.parse("2026-11-23T02:00:00Z");

    private static final Instant REQUEST_DATE =
            Instant.parse("2026-11-25T02:00:00Z");

    private static final long ACADEMIC_MANAGER_ACCOUNT_ID = 53L;

    private static final List<Grade> GRADES =
            createGrades();

    private static final List<GradeChangeRequest> GRADE_CHANGE_REQUESTS =
            createGradeChangeRequests();

    private static final List<GradeHistory> GRADE_HISTORY =
            createGradeHistory();

    private EduVaultGradeData() {
    }

    // =========================================================
    // GRADES
    // =========================================================

    private static List<Grade> createGrades() {

        List<Grade> grades = new ArrayList<>();

        for (Enrollment enrollment :
                EduVaultAcademicData.enrollments()) {

            long id = enrollment.enrollmentId();

            BigDecimal midterm = BigDecimal.valueOf(
                    40 + ((id * 7) % 61),
                    1
            );

            BigDecimal finalScore = BigDecimal.valueOf(
                    40 + ((id * 11) % 61),
                    1
            );

            String status = enrollment.semesterId() == 1L
                    ? "PUBLISHED"
                    : "UNDER_REVIEW";

            GradeSnapshot snapshot = GradeSnapshot.calculate(
                    midterm,
                    finalScore,
                    status
            );

            Instant gradingDate =
                    enrollment.semesterId() == 1L
                            ? HISTORICAL_GRADING_DATE
                            : CURRENT_GRADING_DATE;

            grades.add(
                    new Grade(
                            id,
                            enrollment.enrollmentId(),
                            snapshot.midtermScore(),
                            snapshot.finalScore(),
                            snapshot.totalScore(),
                            snapshot.letterGrade(),
                            snapshot.gradeStatus(),
                            1,
                            gradingDate,
                            gradingDate
                    )
            );
        }

        if (grades.size() != 100) {

            throw new IllegalStateException(
                    "Expected exactly 100 academic grades."
            );
        }

        return List.copyOf(grades);
    }

    // =========================================================
    // GRADE CHANGE REQUESTS
    // =========================================================

    private static List<GradeChangeRequest>
    createGradeChangeRequests() {

        List<GradeChangeRequest> requests =
                new ArrayList<>();

        List<Grade> currentGrades = GRADES
                .stream()
                .filter(grade ->
                        findEnrollment(
                                grade.enrollmentId()
                        ).semesterId() == 2L
                )
                .toList();

        for (int i = 0; i < 20; i++) {

            long requestId = i + 1L;

            Grade grade = currentGrades.get(i);

            Enrollment enrollment =
                    findEnrollment(grade.enrollmentId());

            long lecturerAccountId =
                    40L + enrollment.lecturerId();

            Instant requestedAt = REQUEST_DATE.plus(
                    i * 30L,
                    ChronoUnit.MINUTES
            );

            GradeSnapshot currentSnapshot =
                    grade.snapshot();

            // Synthetic review documents for defensive
            // auditing exercises. These are not applied
            // directly to the academic records.

            GradeSnapshot proposedSnapshot =
                    GradeSnapshot.calculate(
                            currentSnapshot.midtermScore(),
                            currentSnapshot.finalScore(),
                            currentSnapshot.gradeStatus()
                    );

            String requestStatus =
                    resolveRequestStatus(i);

            boolean reviewed =
                    "APPROVED".equals(requestStatus)
                            || "REJECTED".equals(requestStatus);

            Long reviewedBy = reviewed
                    ? ACADEMIC_MANAGER_ACCOUNT_ID
                    : null;

            Instant reviewedAt = reviewed
                    ? requestedAt.plus(2, ChronoUnit.HOURS)
                    : null;

            requests.add(
                    new GradeChangeRequest(
                            requestId,
                            String.format(
                                    Locale.ROOT,
                                    "GCR-%04d",
                                    requestId
                            ),
                            grade.gradeId(),
                            lecturerAccountId,
                            currentSnapshot,
                            proposedSnapshot,
                            resolveRequestReason(i),
                            requestStatus,
                            reviewedBy,
                            resolveReviewComment(requestStatus),
                            requestedAt,
                            reviewedAt
                    )
            );
        }

        return List.copyOf(requests);
    }

    private static String resolveRequestStatus(int index) {

        if (index < 8) {
            return "APPROVED";
        }

        if (index < 12) {
            return "REJECTED";
        }

        if (index < 16) {
            return "UNDER_REVIEW";
        }

        return "SUBMITTED";
    }

    private static String resolveRequestReason(int index) {

        String[] reasons = {
                "Scheduled academic result verification.",
                "Review of examination documentation.",
                "Student appeal documentation review.",
                "Reconciliation with approved academic records.",
                "Verification of assessment completeness.",
                "Departmental grading quality review.",
                "Review of course assessment documentation.",
                "Academic record consistency verification."
        };

        return reasons[index % reasons.length];
    }

    private static String resolveReviewComment(
            String status
    ) {

        return switch (status) {

            case "APPROVED" ->
                    "Academic documentation reviewed. "
                            + "Recorded result confirmed.";

            case "REJECTED" ->
                    "Supporting documentation is insufficient.";

            default -> null;
        };
    }

    // =========================================================
    // GRADE HISTORY
    // =========================================================

    private static List<GradeHistory> createGradeHistory() {

        List<GradeHistory> history =
                new ArrayList<>();

        List<Grade> historicalGrades = GRADES
                .stream()
                .filter(grade ->
                        findEnrollment(
                                grade.enrollmentId()
                        ).semesterId() == 1L
                )
                .toList();

        for (int i = 0; i < 30; i++) {

            Grade grade = historicalGrades.get(i);

            Enrollment enrollment =
                    findEnrollment(grade.enrollmentId());

            long lecturerAccountId =
                    40L + enrollment.lecturerId();

            GradeSnapshot publishedSnapshot =
                    grade.snapshot();

            GradeSnapshot previousSnapshot =
                    GradeSnapshot.calculate(
                            grade.midtermScore(),
                            grade.finalScore(),
                            "UNDER_REVIEW"
                    );

            history.add(
                    new GradeHistory(
                            i + 1L,
                            grade.gradeId(),
                            null,
                            previousSnapshot,
                            publishedSnapshot,
                            0,
                            1,
                            lecturerAccountId,
                            "Initial academic result publication.",
                            grade.updatedAt()
                    )
            );
        }

        return List.copyOf(history);
    }

    // =========================================================
    // RELATIONSHIP HELPERS
    // =========================================================

    private static Enrollment findEnrollment(
            long enrollmentId
    ) {

        return EduVaultAcademicData.enrollments()
                .stream()
                .filter(enrollment ->
                        enrollment.enrollmentId()
                                == enrollmentId
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Enrollment not found: "
                                        + enrollmentId
                        )
                );
    }

    // =========================================================
    // PUBLIC DATA ACCESS
    // =========================================================

    public static List<Grade> grades() {
        return GRADES;
    }

    public static List<GradeHistory> gradeHistory() {
        return GRADE_HISTORY;
    }

    public static List<GradeChangeRequest>
    gradeChangeRequests() {

        return GRADE_CHANGE_REQUESTS;
    }
}
