package com.cyberrange.backend.practice.entity;

import com.cyberrange.backend.user.entity.User;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "practice_lab_progress",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"user_id", "lab_id"}
        )
)
public class PracticeLabProgress {

    public static final String NOT_STARTED = "NOT_STARTED";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String COMPLETED = "COMPLETED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_id", nullable = false)
    private PracticeLab lab;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(
            name = "best_score",
            nullable = false,
            precision = 8,
            scale = 2
    )
    private BigDecimal bestScore;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "first_started_at")
    private Instant firstStartedAt;

    @Column(name = "last_attempt_at")
    private Instant lastAttemptAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected PracticeLabProgress() {
        // Required by JPA
    }

    public PracticeLabProgress(
            PracticeLab lab,
            User user
    ) {

        this.lab = Objects.requireNonNull(lab);
        this.user = Objects.requireNonNull(user);

        this.status = NOT_STARTED;
        this.bestScore = BigDecimal.ZERO.setScale(2);
        this.attemptCount = 0;
    }

    public void registerAttempt(Instant startedAt) {

        Objects.requireNonNull(startedAt);

        if (lastAttemptAt != null
                && startedAt.isBefore(lastAttemptAt)) {

            throw new IllegalArgumentException(
                    "Attempt timestamp is invalid."
            );
        }

        if (firstStartedAt == null) {
            firstStartedAt = startedAt;
        }

        lastAttemptAt = startedAt;

        attemptCount = Math.incrementExact(attemptCount);

        if (!isCompleted()) {
            status = IN_PROGRESS;
        }
    }

    public void registerCompletion(
            BigDecimal score,
            Instant completionTime
    ) {

        Objects.requireNonNull(score);
        Objects.requireNonNull(completionTime);

        if (score.signum() < 0) {

            throw new IllegalArgumentException(
                    "Score cannot be negative."
            );
        }

        if (firstStartedAt == null
                || lastAttemptAt == null
                || completionTime.isBefore(lastAttemptAt)) {

            throw new IllegalStateException(
                    "Invalid practice completion timestamp."
            );
        }

        if (score.compareTo(bestScore) > 0) {
            bestScore = score;
        }

        if (!isCompleted()) {

            status = COMPLETED;
            completedAt = completionTime;
        }
    }

    public boolean isCompleted() {
        return COMPLETED.equals(status);
    }

    public Long getId() {
        return id;
    }

    public PracticeLab getLab() {
        return lab;
    }

    public User getUser() {
        return user;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getBestScore() {
        return bestScore;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public Instant getFirstStartedAt() {
        return firstStartedAt;
    }

    public Instant getLastAttemptAt() {
        return lastAttemptAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}