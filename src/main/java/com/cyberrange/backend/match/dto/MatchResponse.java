package com.cyberrange.backend.match.dto;

import com.cyberrange.backend.match.enums.MatchAccessRole;
import com.cyberrange.backend.match.enums.MatchDurationMode;
import com.cyberrange.backend.match.enums.MatchFinishReason;
import com.cyberrange.backend.match.enums.MatchStatus;

import java.time.Instant;

public record MatchResponse(

        Long id,
        Long exerciseId,
        String exerciseName,

        MatchStatus status,
        MatchAccessRole accessRole,

        MatchDurationMode durationMode,
        Long durationSeconds,

        long elapsedMillis,
        Long remainingMillis,

        boolean clockRunning,
        boolean arenaReserved,

        Instant startedAt,
        Instant finishedAt,
        Instant reviewedAt,

        MatchFinishReason finishReason,

        long revision,

        Instant createdAt,
        Instant updatedAt,
        Instant serverTime,

        boolean archived,
        Instant archivedAt,
        Long archivedBy,
        String archiveReason

) {
}
