package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.math.BigDecimal;
import java.time.Instant;

public final class GradeManagement {

    private GradeManagement() {
    }

    public record Grade(
            long gradeId,
            long enrollmentId,
            BigDecimal midtermScore,
            BigDecimal finalScore,
            BigDecimal totalScore,
            String letterGrade,
            String gradeStatus,
            int version,
            Instant createdAt,
            Instant updatedAt
    ) {

        public GradeSnapshot snapshot() {
            return new GradeSnapshot(
                    midtermScore,
                    finalScore,
                    totalScore,
                    letterGrade,
                    gradeStatus
            );
        }
    }

    public record GradeHistory(
            long historyId,
            long gradeId,
            Long requestId,
            GradeSnapshot previousSnapshot,
            GradeSnapshot newSnapshot,
            int previousVersion,
            int newVersion,
            long changedBy,
            String changeReason,
            Instant changedAt
    ) {
    }

    public record GradeChangeRequest(
            long requestId,
            String requestCode,
            long gradeId,
            long requestedBy,
            GradeSnapshot currentSnapshot,
            GradeSnapshot proposedSnapshot,
            String requestReason,
            String requestStatus,
            Long reviewedBy,
            String reviewComment,
            Instant requestedAt,
            Instant reviewedAt
    ) {
    }
}
