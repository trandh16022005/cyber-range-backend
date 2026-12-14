package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.UUID;

public record SshInteractiveSessionResponse(

        UUID sessionId,

        long exerciseId,

        String status,

        String accessRole,

        int durationSeconds,

        long remainingMillis,

        Instant serverTime,

        Instant startedAt,

        Instant deadlineAt,

        Instant finishedAt,

        long revision,

        boolean simulated

) {

    public static SshInteractiveSessionResponse from(

            SshInteractiveSession session,

            SshInteractiveAccessRole accessRole,

            Instant now

    ) {

        return new SshInteractiveSessionResponse(
                session.id(),
                session.exerciseId(),
                session.status().name(),
                accessRole.name(),
                SshInteractiveConstants.DURATION_SECONDS,
                session.remainingMillis(now),
                now,
                session.startedAt(),
                session.deadlineAt(),
                session.finishedAt(),
                session.revision(),
                true
        );
    }
}
