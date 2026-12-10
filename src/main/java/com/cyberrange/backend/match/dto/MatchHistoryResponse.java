package com.cyberrange.backend.match.dto;

import com.cyberrange.backend.match.enums.MatchAction;
import com.cyberrange.backend.match.enums.MatchStatus;

import java.time.Instant;

public record MatchHistoryResponse(

        Long id,
        Long matchId,

        MatchStatus previousStatus,
        MatchStatus newStatus,

        MatchAction action,

        Long performedBy,
        String reason,

        long matchRevision,

        Instant createdAt

) {
}
