package com.cyberrange.backend.practice.entity;

import com.cyberrange.backend.user.entity.User;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "practice_lab_attempts")
public class PracticeLabAttempt {

    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String COMPLETED = "COMPLETED";
    public static final String FAILED = "FAILED";
    public static final String ABANDONED = "ABANDONED";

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
            name = "max_score",
            nullable = false,
            precision = 8,
            scale = 2
    )
    private BigDecimal maxScore;

    @Column(precision = 8, scale = 2)
    private BigDecimal score;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
            name = "result_data",
            nullable = false,
            columnDefinition = "jsonb"
    )
    private Map<String, Object> resultData;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected PracticeLabAttempt() {
        // Required by JPA
    }

    public PracticeLabAttempt(
            PracticeLab lab,
            User user,
            BigDecimal maxScore,
            Map<String, Object> resultData
    ) {

        this.lab = Objects.requireNonNull(lab);
        this.user = Objects.requireNonNull(user);
        this.maxScore = Objects.requireNonNull(maxScore);

        if (maxScore.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Maximum score must be positive."
            );
        }

        this.status = IN_PROGRESS;
        this.score = null;

        this.resultData = new LinkedHashMap<>(
                Objects.requireNonNull(resultData)
        );

        this.startedAt = Instant.now();
    }

    public void updateResultData(
            Map<String, Object> resultData
    ) {

        requireActive();

        this.resultData = new LinkedHashMap<>(
                Objects.requireNonNull(resultData)
        );
    }

    public void complete(
            BigDecimal score,
            Map<String, Object> resultData
    ) {

        finish(COMPLETED, score, resultData);
    }

    public void fail(
            BigDecimal score,
            Map<String, Object> resultData
    ) {

        finish(FAILED, score, resultData);
    }

    public void abandon() {

        requireActive();

        this.status = ABANDONED;
        this.completedAt = completionTime();
    }

    private void finish(
            String finalStatus,
            BigDecimal score,
            Map<String, Object> resultData
    ) {

        requireActive();

        Objects.requireNonNull(score);

        if (score.signum() < 0
                || score.compareTo(maxScore) > 0) {

            throw new IllegalArgumentException(
                    "Score is outside the allowed range."
            );
        }

        Map<String, Object> finalData =
                new LinkedHashMap<>(
                        Objects.requireNonNull(resultData)
                );

        this.score = score;
        this.resultData = finalData;
        this.status = finalStatus;
        this.completedAt = completionTime();
    }

    private Instant completionTime() {

        Instant now = Instant.now();

        return now.isBefore(startedAt)
                ? startedAt
                : now;
    }

    private void requireActive() {

        if (!isActive()) {

            throw new IllegalStateException(
                    "Practice lab attempt is not active."
            );
        }
    }

    public boolean isActive() {
        return IN_PROGRESS.equals(status);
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

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public BigDecimal getScore() {
        return score;
    }

    public Map<String, Object> getResultData() {

        return new LinkedHashMap<>(resultData);
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}