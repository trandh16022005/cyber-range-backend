package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.UUID;

public record SshBlueDefensiveDecisionResponse(

        UUID id,

        UUID sessionId,

        long actorId,

        SshBlueAnalysisDimension targetType,

        String targetLabel,

        SshBlueDefensiveDecisionType decision,

        UUID evidenceKey,

        String reasoning,

        Instant createdAt,

        boolean simulated

) {
}
