package com.cyberrange.backend.exercise.sshinteractive;

import java.util.Objects;

public record SshSyntheticIdentity(

        String accountLabel,

        String sourceLabel

) {

    public SshSyntheticIdentity {

        Objects.requireNonNull(accountLabel);
        Objects.requireNonNull(sourceLabel);

        if (accountLabel.isBlank()
                || sourceLabel.isBlank()) {

            throw new IllegalArgumentException(
                    "Identity labels must not be blank"
            );
        }
    }
}
