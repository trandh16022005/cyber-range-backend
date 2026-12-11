package com.cyberrange.backend.competition.entity;

import jakarta.persistence.*;
import java.time.Instant;
import com.cyberrange.backend.competition.enums.CompetitionSide;
import com.cyberrange.backend.competition.enums.MatchOutcome;
import com.cyberrange.backend.match.enums.MatchFinishReason;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "match_scoring_rules", schema = "public")
@Immutable
public class MatchScoringRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "match_id", nullable = false, updatable = false)
    private Long matchId;

    @Column(name = "source_rule_id", nullable = false, updatable = false)
    private Long sourceRuleId;

    @Column(name = "source_rule_revision", nullable = false, updatable = false)
    private Long sourceRuleRevision;

    @Column(name = "rule_code", nullable = false, length = 100, updatable = false)
    private String ruleCode;

    @Column(name = "name", nullable = false, length = 150, updatable = false)
    private String name;

    @Column(name = "description", columnDefinition = "text", updatable = false)
    private String description;

    @Column(name = "event_type", nullable = false, length = 100, updatable = false)
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "beneficiary_side", nullable = false, length = 10, updatable = false)
    private CompetitionSide beneficiarySide;

    @Column(name = "points", nullable = false, updatable = false)
    private Integer points;

    @Column(name = "max_awards", updatable = false)
    private Integer maxAwards;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MatchScoringRule() {
    }

    public MatchScoringRule(
            Long matchId,
            CompetitionScoringRule source,
            Instant now
    ) {
        if (matchId == null || matchId <= 0) {
            throw new IllegalArgumentException("Invalid match ID");
        }

        java.util.Objects.requireNonNull(source);

        if (source.getId() == null
                || source.getRevision() == null
                || source.getRevision() < 0
                || !Boolean.TRUE.equals(source.getEnabled())) {
            throw new IllegalArgumentException(
                    "Invalid source scoring rule"
            );
        }

        this.matchId = matchId;
        this.sourceRuleId = source.getId();
        this.sourceRuleRevision = source.getRevision();
        this.ruleCode = source.getRuleCode();
        this.name = source.getName();
        this.description = source.getDescription();
        this.eventType = source.getEventType();
        this.beneficiarySide = source.getBeneficiarySide();
        this.points = source.getPoints();
        this.maxAwards = source.getMaxAwards();
        this.createdAt = java.util.Objects.requireNonNull(now);
    }


    public Long getId() {
        return id;
    }

    public Long getMatchId() {
        return matchId;
    }

    public Long getSourceRuleId() {
        return sourceRuleId;
    }

    public Long getSourceRuleRevision() {
        return sourceRuleRevision;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getEventType() {
        return eventType;
    }

    public CompetitionSide getBeneficiarySide() {
        return beneficiarySide;
    }

    public Integer getPoints() {
        return points;
    }

    public Integer getMaxAwards() {
        return maxAwards;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

}
