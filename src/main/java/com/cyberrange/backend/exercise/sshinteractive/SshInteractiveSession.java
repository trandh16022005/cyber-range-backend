package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record SshInteractiveSession(

        UUID id,

        long exerciseId,

        long createdBy,

        SshInteractiveStatus status,

        Instant startedAt,

        Instant deadlineAt,

        Instant finishedAt,

        long revision,

        Instant createdAt

) {

    public SshInteractiveSession {

        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(createdAt, "createdAt");

        if (exerciseId <= 0 || createdBy <= 0) {
            throw new IllegalArgumentException(
                    "Invalid exercise or creator"
            );
        }

        if (revision < 0) {
            throw new IllegalArgumentException(
                    "Invalid revision"
            );
        }

        if ((startedAt == null) != (deadlineAt == null)) {
            throw new IllegalArgumentException(
                    "Inconsistent session timestamps"
            );
        }

        if (startedAt != null) {

            if (startedAt.isBefore(createdAt)) {
                throw new IllegalArgumentException(
                        "Invalid start timestamp"
                );
            }

            if (!deadlineAt.equals(
                    SshInteractiveClock.deadline(startedAt)
            )) {
                throw new IllegalArgumentException(
                        "Invalid session deadline"
                );
            }
        }

        if (status == SshInteractiveStatus.RUNNING
                || status == SshInteractiveStatus.FINISHED) {

            Objects.requireNonNull(
                    startedAt,
                    "startedAt"
            );
        }

        if (status == SshInteractiveStatus.CREATED
                || status == SshInteractiveStatus.READY) {

            if (startedAt != null) {
                throw new IllegalArgumentException(
                        "Session has not started"
                );
            }
        }

        if (status.isTerminal() != (finishedAt != null)) {
            throw new IllegalArgumentException(
                    "Invalid terminal state"
            );
        }

        if (finishedAt != null) {

            if (finishedAt.isBefore(createdAt)) {
                throw new IllegalArgumentException(
                        "Invalid finish timestamp"
                );
            }

            if (startedAt != null
                    && finishedAt.isBefore(startedAt)) {

                throw new IllegalArgumentException(
                        "Finish precedes start"
                );
            }
        }
    }

    public long remainingMillis(Instant now) {

        Objects.requireNonNull(now, "now");

        if (status.isTerminal()) {
            return 0L;
        }

        if (startedAt == null) {
            return SshInteractiveConstants
                    .SESSION_DURATION.toMillis();
        }

        return SshInteractiveClock.remainingMillis(
                startedAt,
                now
        );
    }

    public boolean acceptsActions(Instant now) {

        return status == SshInteractiveStatus.RUNNING
                && !SshInteractiveClock.expired(
                        startedAt,
                        now
                );
    }
}
