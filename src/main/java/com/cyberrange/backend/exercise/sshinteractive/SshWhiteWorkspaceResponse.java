package com.cyberrange.backend.exercise.sshinteractive;

import java.util.Objects;

public record SshWhiteWorkspaceResponse(

        SshInteractiveSessionResponse session,

        SshObservationStatisticsResponse statistics,

        boolean readOnly,

        boolean simulated

) {

    public SshWhiteWorkspaceResponse {

        Objects.requireNonNull(
                session,
                "session"
        );

        Objects.requireNonNull(
                statistics,
                "statistics"
        );

        if (!"WHITE".equals(session.accessRole())) {

            throw new IllegalArgumentException(
                    "WHITE workspace role required"
            );
        }

        if ("CANCELLED".equals(session.status())) {

            throw new IllegalArgumentException(
                    "Cancelled workspace is unavailable"
            );
        }

        if (!session.sessionId().equals(
                statistics.sessionId()
        )) {

            throw new IllegalArgumentException(
                    "Observation statistics scope mismatch"
            );
        }

        if (!readOnly
                || !simulated
                || !session.simulated()
                || !statistics.simulated()) {

            throw new IllegalArgumentException(
                    "Expected a read-only simulated workspace"
            );
        }
    }
}
