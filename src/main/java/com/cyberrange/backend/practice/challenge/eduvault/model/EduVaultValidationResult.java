package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record EduVaultValidationResult(

        int missionNumber,

        String missionCode,

        String missionTitle,

        boolean investigationCompleted,

        List<EduVaultValidationCheck> checks,

        Instant evaluatedAt

) {

    public EduVaultValidationResult {

        if (missionNumber < 1 || missionNumber > 3) {

            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }

        Objects.requireNonNull(missionCode);
        Objects.requireNonNull(missionTitle);
        Objects.requireNonNull(evaluatedAt);

        checks = List.copyOf(checks);
    }

    public int totalChecks() {
        return checks.size();
    }

    public int passedChecks() {

        return (int) checks.stream()
                .filter(EduVaultValidationCheck::passed)
                .count();
    }

    public int failedChecks() {

        return totalChecks() - passedChecks();
    }

    public int progressPercentage() {

        return totalChecks() == 0
                ? 0
                : passedChecks() * 100 / totalChecks();
    }

    public boolean validated() {

        return investigationCompleted
                && !checks.isEmpty()
                && failedChecks() == 0;
    }
}
