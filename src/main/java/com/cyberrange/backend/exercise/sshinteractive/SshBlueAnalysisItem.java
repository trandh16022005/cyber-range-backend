package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;

public record SshBlueAnalysisItem(

        String label,

        long totalObservations,

        long accepted,

        long failed,

        long disconnected,

        long denied,

        long distinctRelatedIdentities,

        Instant firstObservedAt,

        Instant lastObservedAt

) {
}
