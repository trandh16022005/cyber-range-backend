package com.cyberrange.backend.competition.entity;

import jakarta.persistence.*;
import java.time.Instant;
import com.cyberrange.backend.competition.enums.CompetitionSide;
import com.cyberrange.backend.competition.enums.MatchOutcome;
import com.cyberrange.backend.match.enums.MatchFinishReason;

@Entity
@Table(name = "match_scores", schema = "public")
public class MatchScore {

    @Id
    @Column(name = "match_id", nullable = false, updatable = false)
    private Long matchId;

    @Column(name = "red_score", nullable = false)
    private Integer redScore;

    @Column(name = "blue_score", nullable = false)
    private Integer blueScore;

    @Version
    @Column(name = "revision", nullable = false)
    private Long revision;

    @Column(name = "initialized_at", nullable = false, updatable = false)
    private Instant initializedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "frozen_at")
    private Instant frozenAt;

    protected MatchScore() {
    }

    public MatchScore(Long matchId, Instant now) {
        if (matchId == null || matchId <= 0) {
            throw new IllegalArgumentException("Invalid match ID");
        }

        this.matchId = matchId;
        this.redScore = 500;
        this.blueScore = 500;
        this.initializedAt = java.util.Objects.requireNonNull(now);
        this.updatedAt = now;
        this.frozenAt = null;
    }


    public Long getMatchId() {
        return matchId;
    }

    public Integer getRedScore() {
        return redScore;
    }

    public Integer getBlueScore() {
        return blueScore;
    }

    public Long getRevision() {
        return revision;
    }

    public Instant getInitializedAt() {
        return initializedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getFrozenAt() {
        return frozenAt;
    }



    public int transfer(
            CompetitionSide beneficiary,
            int requestedPoints,
            Instant now
    ) {
        java.util.Objects.requireNonNull(beneficiary);
        java.util.Objects.requireNonNull(now);

        if (frozenAt != null) {
            throw new IllegalStateException("Score is frozen");
        }

        if (requestedPoints < 1 || requestedPoints > 1000) {
            throw new IllegalArgumentException("Invalid requested points");
        }

        if (now.isBefore(updatedAt)) {
            throw new IllegalArgumentException("Invalid timestamp");
        }

        validateBalance();

        int transferred;

        if (beneficiary == CompetitionSide.RED) {
            transferred = Math.min(requestedPoints, blueScore);
            redScore += transferred;
            blueScore -= transferred;
        } else {
            transferred = Math.min(requestedPoints, redScore);
            blueScore += transferred;
            redScore -= transferred;
        }

        updatedAt = now;

        validateBalance();

        return transferred;
    }

    public void freeze(Instant now) {
        java.util.Objects.requireNonNull(now);

        if (frozenAt != null) {
            return;
        }

        if (now.isBefore(updatedAt)) {
            throw new IllegalArgumentException("Invalid freeze timestamp");
        }

        validateBalance();

        frozenAt = now;
        updatedAt = now;
    }

    public boolean isFrozen() {
        return frozenAt != null;
    }

    private void validateBalance() {
        if (redScore == null
                || blueScore == null
                || redScore < 0
                || blueScore < 0
                || redScore > 1000
                || blueScore > 1000
                || redScore + blueScore != 1000) {
            throw new IllegalStateException("Invalid zero-sum balance");
        }
    }

}
