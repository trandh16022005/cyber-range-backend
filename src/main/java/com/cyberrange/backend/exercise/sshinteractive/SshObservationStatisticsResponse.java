package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.UUID;

public record SshObservationStatisticsResponse(

        UUID sessionId,

        long totalObservations,

        long accepted,

        long failed,

        long disconnected,

        long denied,

        long distinctAccounts,

        long distinctSources,

        Instant firstObservationAt,

        Instant lastObservationAt,

        boolean simulated

) {
}
