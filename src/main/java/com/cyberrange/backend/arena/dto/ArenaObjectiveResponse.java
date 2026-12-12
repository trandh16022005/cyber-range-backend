package com.cyberrange.backend.arena.dto;

import com.cyberrange.backend.arena.enums.ArenaObjectiveStatus;

import java.time.Instant;
import java.util.UUID;

public record ArenaObjectiveResponse(
        UUID id,
        Long matchId,
        UUID sessionId,
        Long ruleId,
        Long evidenceId,
        Long submittedBy,
        String side,
        String report,
        ArenaObjectiveStatus status,
        Long reviewedBy,
        String reviewComment,
        Long scoreLedgerId,
        Instant createdAt,
        Instant reviewedAt
) {
}
