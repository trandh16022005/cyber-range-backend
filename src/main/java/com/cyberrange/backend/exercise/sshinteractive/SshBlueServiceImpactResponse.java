package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.UUID;

public record SshBlueServiceImpactResponse(

        UUID sessionId,

        String sessionStatus,

        long totalAcceptedObservations,

        long potentiallyAffectedObservations,

        long unaffectedObservations,

        double potentialImpactPercentage,

        SshBlueServiceImpactLevel impactLevel,

        boolean simulated,

        Instant evaluatedAt

) {
}
