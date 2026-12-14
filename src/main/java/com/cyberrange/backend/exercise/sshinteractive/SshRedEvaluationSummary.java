package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SshRedEvaluationSummary(

        UUID sessionId,

        long actorId,

        String sessionStatus,

        int totalCases,

        int initializedCases,

        int notStartedCases,

        int inReviewCases,

        int submittedCases,

        int reviewedCases,

        int completedCases,

        int completionPercentage,

        boolean allSubmitted,

        boolean canContinue,

        boolean simulated,

        long remainingMillis,

        Instant serverTime,

        List<SshRedCaseProgressResponse> cases

) {

    public SshRedEvaluationSummary {

        cases = List.copyOf(cases);
    }
}
