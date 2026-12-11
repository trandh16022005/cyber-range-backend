package com.cyberrange.backend.competition.entity;

import jakarta.persistence.*;
import java.time.Instant;
import com.cyberrange.backend.competition.enums.CompetitionSide;
import com.cyberrange.backend.competition.enums.MatchOutcome;
import com.cyberrange.backend.match.enums.MatchFinishReason;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "match_score_ledger", schema = "public")
@Immutable
public class MatchScoreLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "match_id", nullable = false, updatable = false)
    private Long matchId;

    @Column(name = "match_rule_id", nullable = false, updatable = false)
    private Long matchRuleId;

    @Column(name = "sequence_number", nullable = false, updatable = false)
    private Long sequenceNumber;

    @Column(name = "idempotency_key", nullable = false, length = 200, updatable = false)
    private String idempotencyKey;

    @Column(name = "source_event_id", nullable = false, length = 200, updatable = false)
    private String sourceEventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "beneficiary_side", nullable = false, length = 10, updatable = false)
    private CompetitionSide beneficiarySide;

    @Column(name = "requested_points", nullable = false, updatable = false)
    private Integer requestedPoints;

    @Column(name = "transferred_points", nullable = false, updatable = false)
    private Integer transferredPoints;

    @Column(name = "red_score_before", nullable = false, updatable = false)
    private Integer redScoreBefore;

    @Column(name = "blue_score_before", nullable = false, updatable = false)
    private Integer blueScoreBefore;

    @Column(name = "red_score_after", nullable = false, updatable = false)
    private Integer redScoreAfter;

    @Column(name = "blue_score_after", nullable = false, updatable = false)
    private Integer blueScoreAfter;

    @Column(name = "match_elapsed_millis", nullable = false, updatable = false)
    private Long matchElapsedMillis;

    @Column(name = "reason", nullable = false, columnDefinition = "text", updatable = false)
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MatchScoreLedger() {
    }

    public Long getId() {
        return id;
    }

    public Long getMatchId() {
        return matchId;
    }

    public Long getMatchRuleId() {
        return matchRuleId;
    }

    public Long getSequenceNumber() {
        return sequenceNumber;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getSourceEventId() {
        return sourceEventId;
    }

    public CompetitionSide getBeneficiarySide() {
        return beneficiarySide;
    }

    public Integer getRequestedPoints() {
        return requestedPoints;
    }

    public Integer getTransferredPoints() {
        return transferredPoints;
    }

    public Integer getRedScoreBefore() {
        return redScoreBefore;
    }

    public Integer getBlueScoreBefore() {
        return blueScoreBefore;
    }

    public Integer getRedScoreAfter() {
        return redScoreAfter;
    }

    public Integer getBlueScoreAfter() {
        return blueScoreAfter;
    }

    public Long getMatchElapsedMillis() {
        return matchElapsedMillis;
    }

    public String getReason() {
        return reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }



    public MatchScoreLedger(
            MatchScoringRule rule,
            long sequenceNumber,
            String idempotencyKey,
            String sourceEventId,
            int transferredPoints,
            int redBefore,
            int blueBefore,
            int redAfter,
            int blueAfter,
            long elapsedMillis,
            String reason,
            Instant now
    ) {
        java.util.Objects.requireNonNull(rule);

        if (rule.getId() == null
                || rule.getMatchId() == null
                || sequenceNumber <= 0
                || elapsedMillis < 0) {
            throw new IllegalArgumentException("Invalid ledger metadata");
        }

        if (idempotencyKey == null
                || idempotencyKey.isBlank()
                || idempotencyKey.length() > 200
                || sourceEventId == null
                || sourceEventId.isBlank()
                || sourceEventId.length() > 200
                || reason == null
                || reason.isBlank()
                || reason.length() > 2000) {
            throw new IllegalArgumentException("Invalid ledger text");
        }

        int requested = rule.getPoints();

        if (requested < 1 || requested > 1000
                || transferredPoints < 0
                || transferredPoints > requested
                || redBefore < 0 || blueBefore < 0
                || redAfter < 0 || blueAfter < 0
                || redBefore + blueBefore != 1000
                || redAfter + blueAfter != 1000) {
            throw new IllegalArgumentException("Invalid ledger balance");
        }

        CompetitionSide side =
                java.util.Objects.requireNonNull(rule.getBeneficiarySide());

        int expected = Math.min(
                requested,
                side == CompetitionSide.RED ? blueBefore : redBefore
        );

        int expectedRed = redBefore
                + (side == CompetitionSide.RED ? expected : -expected);

        if (transferredPoints != expected
                || redAfter != expectedRed
                || blueAfter != 1000 - expectedRed) {
            throw new IllegalArgumentException("Invalid score transfer");
        }

        this.matchId = rule.getMatchId();
        this.matchRuleId = rule.getId();
        this.sequenceNumber = sequenceNumber;
        this.idempotencyKey = idempotencyKey;
        this.sourceEventId = sourceEventId;
        this.beneficiarySide = side;
        this.requestedPoints = requested;
        this.transferredPoints = transferredPoints;
        this.redScoreBefore = redBefore;
        this.blueScoreBefore = blueBefore;
        this.redScoreAfter = redAfter;
        this.blueScoreAfter = blueAfter;
        this.matchElapsedMillis = elapsedMillis;
        this.reason = reason;
        this.createdAt = java.util.Objects.requireNonNull(now);
    }

}
