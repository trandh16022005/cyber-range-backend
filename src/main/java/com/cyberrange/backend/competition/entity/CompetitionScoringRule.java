package com.cyberrange.backend.competition.entity;

import jakarta.persistence.*;
import java.time.Instant;
import com.cyberrange.backend.competition.enums.CompetitionSide;
import com.cyberrange.backend.competition.enums.MatchOutcome;
import com.cyberrange.backend.match.enums.MatchFinishReason;

@Entity
@Table(name = "competition_scoring_rules", schema = "public")
public class CompetitionScoringRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "scenario_id")
    private Long scenarioId;

    @Column(name = "rule_code", nullable = false, length = 100)
    private String ruleCode;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "beneficiary_side", nullable = false, length = 10)
    private CompetitionSide beneficiarySide;

    @Column(name = "points", nullable = false)
    private Integer points;

    @Column(name = "max_awards")
    private Integer maxAwards;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled;

    @Version
    @Column(name = "revision", nullable = false)
    private Long revision;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected CompetitionScoringRule() {
    }

    public Long getId() {
        return id;
    }

    public Long getScenarioId() {
        return scenarioId;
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

    public Boolean getEnabled() {
        return enabled;
    }

    public Long getRevision() {
        return revision;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

}
