package com.cyberrange.backend.match.dto;

import com.cyberrange.backend.match.enums.MatchStatus;

import java.time.Instant;

public record MatchClockResponse(

        Long matchId,
        MatchStatus status,
        long revision,

        long elapsedMillis,
        Long remainingMillis,

        boolean running,
        Instant serverTime

) {
}
