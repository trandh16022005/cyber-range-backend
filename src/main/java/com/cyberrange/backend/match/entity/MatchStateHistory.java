package com.cyberrange.backend.match.entity;

import com.cyberrange.backend.match.enums.MatchAction;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.user.entity.User;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "match_state_history",
        schema = "public",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_match_history_revision",
                columnNames = {
                        "match_id",
                        "match_revision"
                }
        )
)
public class MatchStateHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30)
    private MatchStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "new_status",
            nullable = false,
            length = 30
    )
    private MatchStatus newStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 30)
    private MatchAction action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;

    @Column(name = "reason", columnDefinition = "text")
    private String reason;

    @Column(name = "match_revision", nullable = false)
    private long matchRevision;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    protected MatchStateHistory() {
    }

    public MatchStateHistory(
            Match match,
            MatchStatus previousStatus,
            MatchStatus newStatus,
            MatchAction action,
            User performedBy,
            String reason,
            long matchRevision,
            Instant createdAt
    ) {
        this.match = Objects.requireNonNull(match);
        this.previousStatus = previousStatus;
        this.newStatus = Objects.requireNonNull(newStatus);
        this.action = Objects.requireNonNull(action);

        if (performedBy == null && !action.allowsSystemActor()) {
            throw new IllegalArgumentException(
                    "This match action requires an actor"
            );
        }

        if (matchRevision < 0) {
            throw new IllegalArgumentException(
                    "Match revision cannot be negative"
            );
        }

        this.performedBy = performedBy;
        this.reason = reason;
        this.matchRevision = matchRevision;
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public Long getId() {
        return id;
    }

    public Match getMatch() {
        return match;
    }

    public MatchStatus getPreviousStatus() {
        return previousStatus;
    }

    public MatchStatus getNewStatus() {
        return newStatus;
    }

    public MatchAction getAction() {
        return action;
    }

    public User getPerformedBy() {
        return performedBy;
    }

    public String getReason() {
        return reason;
    }

    public long getMatchRevision() {
        return matchRevision;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
