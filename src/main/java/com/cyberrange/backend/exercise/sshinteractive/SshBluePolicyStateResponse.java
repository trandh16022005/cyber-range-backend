package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.UUID;

public record SshBluePolicyStateResponse(

        UUID sessionId,

        long restrictedAccounts,

        long restrictedSources,

        long totalDecisions,

        Instant evaluatedAt,

        boolean simulated

) {
}
