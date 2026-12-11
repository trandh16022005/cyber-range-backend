package com.cyberrange.backend.competition.dto;

import com.cyberrange.backend.competition.entity.MatchScoreLedger;
import com.cyberrange.backend.competition.enums.CompetitionSide;

import java.time.Instant;

public record ScoreTransactionResponse(
        Long id,
        Long matchId,
        Long matchRuleId,
        Long sequenceNumber,
        String sourceEventId,
        String idempotencyKey,
        CompetitionSide beneficiarySide,
        Integer requestedPoints,
        Integer transferredPoints,
        Integer redScoreBefore,
        Integer blueScoreBefore,
        Integer redScoreAfter,
        Integer blueScoreAfter,
        Long matchElapsedMillis,
        String reason,
        Instant createdAt,
        boolean replayed
) {
    public static ScoreTransactionResponse from(
            MatchScoreLedger ledger,
            boolean replayed
    ) {
        return new ScoreTransactionResponse(
                ledger.getId(),
                ledger.getMatchId(),
                ledger.getMatchRuleId(),
                ledger.getSequenceNumber(),
                ledger.getSourceEventId(),
                ledger.getIdempotencyKey(),
                ledger.getBeneficiarySide(),
                ledger.getRequestedPoints(),
                ledger.getTransferredPoints(),
                ledger.getRedScoreBefore(),
                ledger.getBlueScoreBefore(),
                ledger.getRedScoreAfter(),
                ledger.getBlueScoreAfter(),
                ledger.getMatchElapsedMillis(),
                ledger.getReason(),
                ledger.getCreatedAt(),
                replayed
        );
    }
}