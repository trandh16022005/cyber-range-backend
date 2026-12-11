package com.cyberrange.backend.competition.dto;

import com.cyberrange.backend.competition.entity.MatchResult;
import com.cyberrange.backend.competition.enums.MatchOutcome;
import com.cyberrange.backend.match.enums.MatchFinishReason;

import java.time.Instant;

public record MatchResultResponse(
        Long matchId,
        Integer redFinalScore,
        Integer blueFinalScore,
        MatchOutcome outcome,
        MatchFinishReason finishReason,
        Long totalTransactions,
        Long matchElapsedMillis,
        Instant finalizedAt
) {
    public static MatchResultResponse from(MatchResult result) {
        return new MatchResultResponse(
                result.getMatchId(),
                result.getRedFinalScore(),
                result.getBlueFinalScore(),
                result.getOutcome(),
                result.getFinishReason(),
                result.getTotalTransactions(),
                result.getMatchElapsedMillis(),
                result.getFinalizedAt()
        );
    }
}