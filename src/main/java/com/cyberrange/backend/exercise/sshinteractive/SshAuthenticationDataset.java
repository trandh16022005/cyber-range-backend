package com.cyberrange.backend.exercise.sshinteractive;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record SshAuthenticationDataset(

        UUID sessionId,

        List<String> accounts,

        List<String> sources,

        List<SshAuthenticationObservation> observations

) {

    public SshAuthenticationDataset {

        Objects.requireNonNull(sessionId);

        accounts = List.copyOf(accounts);

        sources = List.copyOf(sources);

        observations = List.copyOf(observations);

        if (observations.stream().anyMatch(
                item -> !sessionId.equals(item.sessionId())
        )) {

            throw new IllegalArgumentException(
                    "Dataset session mismatch"
            );
        }
    }
}
