package com.cyberrange.backend.exercise.sshinteractive;

public record SshBlueWorkspaceCapabilities(

        boolean canViewObservations,

        boolean canInvestigate,

        boolean canSubmitReview,

        boolean canViewStatistics,

        boolean defensiveControlsAvailable

) {
}
