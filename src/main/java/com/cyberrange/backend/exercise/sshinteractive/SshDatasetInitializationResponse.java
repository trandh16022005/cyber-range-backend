package com.cyberrange.backend.exercise.sshinteractive;

import java.util.UUID;

public record SshDatasetInitializationResponse(

        UUID sessionId,

        String sessionStatus,

        long observationCount,

        int expectedObservationCount,

        boolean initialized,

        boolean alreadyInitialized,

        boolean simulated,

        long revision

) {
}
