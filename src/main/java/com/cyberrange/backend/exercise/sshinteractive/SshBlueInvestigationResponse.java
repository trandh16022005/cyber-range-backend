package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SshBlueInvestigationResponse(

        UUID id,

        UUID sessionId,

        long actorId,

        SshBlueClassification classification,

        List<UUID> evidenceKeys,

        String reasoning,

        Instant createdAt,

        boolean simulated

) {

    public SshBlueInvestigationResponse {

        evidenceKeys = List.copyOf(evidenceKeys);
    }
}
