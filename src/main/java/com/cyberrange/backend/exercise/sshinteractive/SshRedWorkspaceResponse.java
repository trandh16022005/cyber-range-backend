package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SshRedWorkspaceResponse(

        UUID sessionId,

        long exerciseId,

        String sessionStatus,

        String accessRole,

        int durationSeconds,

        long remainingMillis,

        Instant serverTime,

        Instant deadlineAt,

        long revision,

        int totalCases,

        boolean reviewAvailable,

        boolean simulated,

        List<SshRedCaseSummary> cases

) {

    public SshRedWorkspaceResponse {

        cases = List.copyOf(cases);
    }
}
