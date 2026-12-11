package com.cyberrange.backend.competition.dto;

import com.cyberrange.backend.competition.entity.MatchScore;
import java.time.Instant;

public record MatchScoreResponse(
        Long matchId,
        Integer redScore,
        Integer blueScore,
        Integer totalScore,
        Long revision,
        boolean frozen,
        Instant initializedAt,
        Instant updatedAt,
        Instant frozenAt
) {
    public static MatchScoreResponse from(MatchScore score) {
        return new MatchScoreResponse(
                score.getMatchId(),
                score.getRedScore(),
                score.getBlueScore(),
                score.getRedScore() + score.getBlueScore(),
                score.getRevision(),
                score.isFrozen(),
                score.getInitializedAt(),
                score.getUpdatedAt(),
                score.getFrozenAt()
        );
    }
}