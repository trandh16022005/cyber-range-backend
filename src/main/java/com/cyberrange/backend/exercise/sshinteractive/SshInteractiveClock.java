package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class SshInteractiveClock {

    private SshInteractiveClock() {
    }

    public static Instant deadline(Instant startedAt) {

        Objects.requireNonNull(startedAt, "startedAt");

        return startedAt.plus(
                SshInteractiveConstants.SESSION_DURATION
        );
    }

    public static long remainingMillis(
            Instant startedAt,
            Instant now
    ) {

        Objects.requireNonNull(startedAt, "startedAt");
        Objects.requireNonNull(now, "now");

        long remaining = Duration.between(
                now,
                deadline(startedAt)
        ).toMillis();

        return Math.max(
                0L,
                Math.min(
                        SshInteractiveConstants
                                .SESSION_DURATION.toMillis(),
                        remaining
                )
        );
    }

    public static boolean expired(
            Instant startedAt,
            Instant now
    ) {
        return !now.isBefore(deadline(startedAt));
    }
}
