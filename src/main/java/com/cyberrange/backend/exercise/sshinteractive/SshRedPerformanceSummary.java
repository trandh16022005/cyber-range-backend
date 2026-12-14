package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

record SshRedPerformanceSummary(

        UUID sessionId,

        long actorId,

        int totalCases,

        int submittedCases,

        int notSubmittedCases,

        int pendingReviewCases,

        int completionPoints,

        int maxCompletionPoints,

        int pendingManualPoints,

        int maxPoints,

        double provisionalScore,

        boolean finalScoreAvailable,

        int rubricVersion,

        Instant evaluatedAt,

        List<SshRedCaseAssessment> cases

) {

    SshRedPerformanceSummary {

        cases = List.copyOf(cases);
    }
}
