package com.cyberrange.backend.practice.challenge.eduvault.data;

import java.util.List;
import java.util.Optional;

public final class EduVaultHintData {

    private EduVaultHintData() {
    }

    public record Hint(
            int hintNumber,
            int missionNumber,
            String title,
            String content
    ) {
    }

    private static final List<Hint> HINTS = List.of(

            new Hint(
                    1,
                    1,
                    "Student Data Privacy",
                    "Review the classification of personal data. "
                    + "Compare security alerts with audit records "
                    + "and evaluate whether access permissions "
                    + "respect student data privacy."
            ),

            new Hint(
                    2,
                    2,
                    "Academic Grade Integrity",
                    "Examine grade calculation consistency, "
                    + "historical grade changes and approval records. "
                    + "Identify the defensive controls needed "
                    + "to preserve academic integrity."
            ),

            new Hint(
                    3,
                    3,
                    "Database Access Control",
                    "Review account roles and permission scopes. "
                    + "Consider least privilege, separation of duties "
                    + "and the completeness of security auditing."
            )
    );

    public static List<Hint> hints() {
        return HINTS;
    }

    public static Optional<Hint> findByNumber(int number) {

        return HINTS.stream()
                .filter(hint -> hint.hintNumber() == number)
                .findFirst();
    }

    public static List<Hint> revealedHints(
            List<Integer> revealedNumbers
    ) {

        return HINTS.stream()
                .filter(hint ->
                        revealedNumbers.contains(hint.hintNumber())
                )
                .toList();
    }
}