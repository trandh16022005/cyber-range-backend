package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record GradeSnapshot(
        BigDecimal midtermScore,
        BigDecimal finalScore,
        BigDecimal totalScore,
        String letterGrade,
        String gradeStatus
) {

    private static final BigDecimal MIN_SCORE =
            BigDecimal.ZERO;

    private static final BigDecimal MAX_SCORE =
            new BigDecimal("10.0");

    private static final BigDecimal MIDTERM_WEIGHT =
            new BigDecimal("0.4");

    private static final BigDecimal FINAL_WEIGHT =
            new BigDecimal("0.6");

    public GradeSnapshot {
        validateScore(midtermScore);
        validateScore(finalScore);
        validateScore(totalScore);

        Objects.requireNonNull(letterGrade, "letterGrade");
        Objects.requireNonNull(gradeStatus, "gradeStatus");
    }

    public static GradeSnapshot calculate(
            BigDecimal midtermScore,
            BigDecimal finalScore,
            String gradeStatus
    ) {
        validateScore(midtermScore);
        validateScore(finalScore);

        BigDecimal total = midtermScore
                .multiply(MIDTERM_WEIGHT)
                .add(finalScore.multiply(FINAL_WEIGHT))
                .setScale(1, RoundingMode.HALF_UP);

        return new GradeSnapshot(
                midtermScore,
                finalScore,
                total,
                resolveLetterGrade(total),
                gradeStatus
        );
    }

    public static String resolveLetterGrade(
            BigDecimal totalScore
    ) {
        validateScore(totalScore);

        if (totalScore.compareTo(new BigDecimal("8.5")) >= 0) {
            return "A";
        }

        if (totalScore.compareTo(new BigDecimal("7.0")) >= 0) {
            return "B";
        }

        if (totalScore.compareTo(new BigDecimal("5.5")) >= 0) {
            return "C";
        }

        if (totalScore.compareTo(new BigDecimal("4.0")) >= 0) {
            return "D";
        }

        return "F";
    }

    public boolean isAcademicallyConsistent() {

        GradeSnapshot expected = calculate(
                midtermScore,
                finalScore,
                gradeStatus
        );

        return totalScore.compareTo(expected.totalScore()) == 0
                && letterGrade.equals(expected.letterGrade());
    }

    private static void validateScore(BigDecimal score) {

        Objects.requireNonNull(score, "score");

        if (score.compareTo(MIN_SCORE) < 0
                || score.compareTo(MAX_SCORE) > 0) {

            throw new IllegalArgumentException(
                    "Academic score must be between 0 and 10."
            );
        }
    }
}
