package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record SshAuthenticationObservation(

        UUID recordKey,

        UUID sessionId,

        Instant observedAt,

        String sourceLabel,

        String accountLabel,

        SshAuthenticationOutcome outcome

) {

    public SshAuthenticationObservation {

        Objects.requireNonNull(recordKey);
        Objects.requireNonNull(sessionId);
        Objects.requireNonNull(observedAt);
        Objects.requireNonNull(sourceLabel);
        Objects.requireNonNull(accountLabel);
        Objects.requireNonNull(outcome);

        if (sourceLabel.isBlank()
                || sourceLabel.length() > 100) {

            throw new IllegalArgumentException(
                    "Invalid source label"
            );
        }

        if (accountLabel.isBlank()
                || accountLabel.length() > 100) {

            throw new IllegalArgumentException(
                    "Invalid account label"
            );
        }
    }
}
