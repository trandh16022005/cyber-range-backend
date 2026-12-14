package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class SshInteractiveLifecycle {

    private SshInteractiveLifecycle() {
    }

    public static SshInteractiveSession create(

            long exerciseId,

            long actorId,

            Instant now

    ) {

        return new SshInteractiveSession(
                UUID.randomUUID(),
                exerciseId,
                actorId,
                SshInteractiveStatus.CREATED,
                null,
                null,
                null,
                0L,
                now
        );
    }

    public static SshInteractiveSession transition(

            SshInteractiveSession session,

            SshInteractiveAction action,

            Instant now

    ) {

        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(now, "now");

        if (now.isBefore(session.createdAt())) {
            throw new IllegalArgumentException(
                    "Invalid transition timestamp"
            );
        }

        if (session.status().isTerminal()) {
            throw new IllegalStateException(
                    "Session already finalized"
            );
        }

        return switch (action) {

            case MARK_READY -> {

                requireStatus(
                        session,
                        SshInteractiveStatus.CREATED
                );

                yield update(
                        session,
                        SshInteractiveStatus.READY,
                        null,
                        null,
                        null
                );
            }

            case START -> {

                requireStatus(
                        session,
                        SshInteractiveStatus.READY
                );

                yield update(
                        session,
                        SshInteractiveStatus.RUNNING,
                        now,
                        SshInteractiveClock.deadline(now),
                        null
                );
            }

            case FINISH -> {

                requireStatus(
                        session,
                        SshInteractiveStatus.RUNNING
                );

                if (!session.acceptsActions(now)) {
                    throw new IllegalStateException(
                            "Session deadline reached"
                    );
                }

                yield update(
                        session,
                        SshInteractiveStatus.FINISHED,
                        session.startedAt(),
                        session.deadlineAt(),
                        now
                );
            }

            case TIME_EXPIRED -> {

                requireStatus(
                        session,
                        SshInteractiveStatus.RUNNING
                );

                if (now.isBefore(session.deadlineAt())) {
                    throw new IllegalStateException(
                            "Session has not expired"
                    );
                }

                yield update(
                        session,
                        SshInteractiveStatus.FINISHED,
                        session.startedAt(),
                        session.deadlineAt(),
                        session.deadlineAt()
                );
            }

            case CANCEL -> {

                if (session.status()
                        != SshInteractiveStatus.CREATED
                        && session.status()
                        != SshInteractiveStatus.READY) {

                    throw new IllegalStateException(
                            "Cannot cancel a running session"
                    );
                }

                yield update(
                        session,
                        SshInteractiveStatus.CANCELLED,
                        null,
                        null,
                        now
                );
            }
        };
    }

    public static SshInteractiveSession reconcile(

            SshInteractiveSession session,

            Instant now

    ) {

        if (session.status()
                == SshInteractiveStatus.RUNNING

                && !now.isBefore(session.deadlineAt())) {

            return transition(
                    session,
                    SshInteractiveAction.TIME_EXPIRED,
                    now
            );
        }

        return session;
    }

    private static void requireStatus(

            SshInteractiveSession session,

            SshInteractiveStatus expected

    ) {

        if (session.status() != expected) {
            throw new IllegalStateException(
                    "Expected status " + expected
                            + ", actual " + session.status()
            );
        }
    }

    private static SshInteractiveSession update(

            SshInteractiveSession previous,

            SshInteractiveStatus status,

            Instant startedAt,

            Instant deadlineAt,

            Instant finishedAt

    ) {

        return new SshInteractiveSession(
                previous.id(),
                previous.exerciseId(),
                previous.createdBy(),
                status,
                startedAt,
                deadlineAt,
                finishedAt,
                Math.addExact(previous.revision(), 1L),
                previous.createdAt()
        );
    }
}
