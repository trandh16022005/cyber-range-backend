package com.cyberrange.backend.practice.challenge.eduvault.model;

public record EduVaultMissionProgress(
        int missionNumber,
        String missionCode,
        String title,
        String status,
        int evidenceCount,
        int totalChecks,
        int passedChecks,
        int progressPercentage,
        boolean investigationCompleted
) {
}
