package com.cyberrange.backend.exercise.sshinteractive;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SshInteractiveResult(

        UUID id,

        UUID sessionId,

        long actorId,

        String participantRole,

        SshInteractiveResultStatus status,

        BigDecimal score,

        BigDecimal maxScore,

        int rubricVersion,

        long revision,

        Instant evaluatedAt,

        Instant finalizedAt,

        Long finalizedBy

) {
}
