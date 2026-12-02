package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.util.List;

public record EduVaultInvestigationResult(
        int missionNumber,
        String missionCode,
        String missionTitle,
        int totalChecks,
        int passedChecks,
        int evidenceCount,
        boolean investigationCompleted,
        List<EduVaultFinding> findings
) {

    public EduVaultInvestigationResult {
        findings = List.copyOf(findings);
    }

    public int progressPercentage() {

        if (totalChecks == 0) {
            return 0;
        }

        return passedChecks * 100 / totalChecks;
    }
}
