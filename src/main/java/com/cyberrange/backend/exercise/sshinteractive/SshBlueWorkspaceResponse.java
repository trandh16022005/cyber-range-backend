package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.UUID;

public record SshBlueWorkspaceResponse(

        UUID sessionId,

        long exerciseId,

        String sessionStatus,

        String accessRole,

        int durationSeconds,

        long remainingMillis,

        Instant serverTime,

        Instant startedAt,

        Instant deadlineAt,

        long revision,

        boolean simulated,

        SshBlueWorkspaceCapabilities capabilities,

        SshObservationStatisticsResponse statistics

) {
}
