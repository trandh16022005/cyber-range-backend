package com.cyberrange.backend.exercise.sshinteractive;

public enum SshRedAssessmentCriterion {

    REPORT_COMPLETION(20, true),

    FINDINGS_QUALITY(30, false),

    RISK_ANALYSIS(25, false),

    DEFENSIVE_RECOMMENDATION(25, false);

    private final int maxPoints;

    private final boolean automated;

    SshRedAssessmentCriterion(
            int maxPoints,
            boolean automated
    ) {

        this.maxPoints = maxPoints;
        this.automated = automated;
    }

    public int maxPoints() {

        return maxPoints;
    }

    public boolean automated() {

        return automated;
    }
}
