package com.cyberrange.backend.competition.entity;

import jakarta.persistence.*;
import java.time.Instant;
import com.cyberrange.backend.competition.enums.CompetitionSide;
import com.cyberrange.backend.competition.enums.MatchOutcome;
import com.cyberrange.backend.match.enums.MatchFinishReason;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "match_results", schema = "public")
@Immutable
public class MatchResult {

    @Id
    @Column(name = "match_id", nullable = false, updatable = false)
    private Long matchId;

    @Column(name = "red_final_score", nullable = false, updatable = false)
    private Integer redFinalScore;

    @Column(name = "blue_final_score", nullable = false, updatable = false)
    private Integer blueFinalScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "outcome", nullable = false, length = 20, updatable = false)
    private MatchOutcome outcome;

    @Enumerated(EnumType.STRING)
    @Column(name = "finish_reason", nullable = false, length = 30, updatable = false)
    private MatchFinishReason finishReason;

    @Column(name = "total_transactions", nullable = false, updatable = false)
    private Long totalTransactions;

    @Column(name = "match_elapsed_millis", nullable = false, updatable = false)
    private Long matchElapsedMillis;

    @Column(name = "finalized_at", nullable = false, updatable = false)
    private Instant finalizedAt;

    protected MatchResult() {
    }

    public Long getMatchId() {
        return matchId;
    }

    public Integer getRedFinalScore() {
        return redFinalScore;
    }

    public Integer getBlueFinalScore() {
        return blueFinalScore;
    }

    public MatchOutcome getOutcome() {
        return outcome;
    }

    public MatchFinishReason getFinishReason() {
        return finishReason;
    }

    public Long getTotalTransactions() {
        return totalTransactions;
    }

    public Long getMatchElapsedMillis() {
        return matchElapsedMillis;
    }

    public Instant getFinalizedAt() {
        return finalizedAt;
    }



    public MatchResult(
            MatchScore score,
            MatchFinishReason finishReason,
            long totalTransactions,
            long elapsedMillis,
            Instant now
    ) {
        java.util.Objects.requireNonNull(score);
        java.util.Objects.requireNonNull(finishReason);
        java.util.Objects.requireNonNull(now);

        if (!score.isFrozen()
                || totalTransactions < 0
                || elapsedMillis < 0
                || now.isBefore(score.getFrozenAt())) {
            throw new IllegalArgumentException("Invalid final result");
        }

        int red = score.getRedScore();
        int blue = score.getBlueScore();

        if (red < 0 || blue < 0 || red + blue != 1000) {
            throw new IllegalArgumentException("Invalid final balance");
        }

        this.matchId = score.getMatchId();
        this.redFinalScore = red;
        this.blueFinalScore = blue;
        this.finishReason = finishReason;
        this.totalTransactions = totalTransactions;
        this.matchElapsedMillis = elapsedMillis;
        this.finalizedAt = now;

        if (finishReason == MatchFinishReason.CANCELLED) {
            if (red != 500
                    || blue != 500
                    || totalTransactions != 0
                    || elapsedMillis != 0) {
                throw new IllegalArgumentException(
                        "Invalid cancelled match result"
                );
            }

            this.outcome = MatchOutcome.CANCELLED;
        } else if (red > blue) {
            this.outcome = MatchOutcome.RED_WIN;
        } else if (blue > red) {
            this.outcome = MatchOutcome.BLUE_WIN;
        } else {
            this.outcome = MatchOutcome.DRAW;
        }
    }

}
