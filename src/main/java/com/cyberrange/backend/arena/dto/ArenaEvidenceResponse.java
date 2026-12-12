package com.cyberrange.backend.arena.dto;

import java.time.Instant;

public record ArenaEvidenceResponse(
        Long evidenceId,
        Long eventId,
        String eventType,
        String severity,
        String verificationStatus,
        Instant eventTimestamp
) {
}
