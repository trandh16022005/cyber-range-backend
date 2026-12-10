package com.cyberrange.backend.match.entity;

import com.cyberrange.backend.exercise.entity.Exercise;
import com.cyberrange.backend.match.enums.MatchDurationMode;
import com.cyberrange.backend.match.enums.MatchFinishReason;
import com.cyberrange.backend.match.enums.MatchStatus;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "matches", schema = "public")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "exercise_id",
            nullable = false,
            unique = true
    )
    private Exercise exercise;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private MatchStatus status;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "duration_mode",
            nullable = false,
            length = 20
    )
    private MatchDurationMode durationMode;

    @Column(name = "duration_seconds")
    private Long durationSeconds;

    @Column(name = "elapsed_seconds", nullable = false)
    private long elapsedSeconds;

    @Column(
            name = "elapsed_millis_remainder",
            nullable = false
    )
    private short elapsedMillisRemainder;

    @Column(name = "running_since")
    private Instant runningSince;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "finish_reason", length = 30)
    private MatchFinishReason finishReason;

    @Column(name = "arena_reserved", nullable = false)
    private boolean arenaReserved;

    @Version
    @Column(name = "revision", nullable = false)
    private long revision;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    @Column(name = "archived_by")
    private Long archivedBy;

    @Column(name = "archive_reason", columnDefinition = "text")
    private String archiveReason;

    protected Match() {
    }

    public Match(
            Exercise exercise,
            MatchDurationMode durationMode,
            Long durationSeconds,
            Instant now
    ) {
        this.exercise = Objects.requireNonNull(exercise);
        this.durationMode = Objects.requireNonNull(durationMode);

        validateDuration(durationMode, durationSeconds);

        this.durationSeconds = durationSeconds;
        this.status = MatchStatus.CREATED;
        this.elapsedSeconds = 0;
        this.elapsedMillisRemainder = 0;
        this.arenaReserved = false;
        this.createdAt = Objects.requireNonNull(now);
        this.updatedAt = now;
    }

    private static void validateDuration(
            MatchDurationMode mode,
            Long seconds
    ) {
        if (mode == MatchDurationMode.FIXED) {
            if (seconds == null
                    || seconds <= 0
                    || seconds > Long.MAX_VALUE / 1000L) {
                throw new IllegalArgumentException(
                        "Invalid fixed match duration"
                );
            }
        } else if (seconds != null) {
            throw new IllegalArgumentException(
                    "Unlimited match cannot have a fixed duration"
            );
        }
    }

    public long getStoredElapsedMillis() {
        return Math.addExact(
                Math.multiplyExact(elapsedSeconds, 1000L),
                elapsedMillisRemainder
        );
    }

    public Long getDurationMillis() {
        return durationSeconds == null
                ? null
                : Math.multiplyExact(durationSeconds, 1000L);
    }

    public void updateLifecycle(
            MatchStatus status,
            long elapsedMillis,
            Instant runningSince,
            Instant startedAt,
            Instant finishedAt,
            Instant reviewedAt,
            MatchFinishReason finishReason,
            boolean arenaReserved,
            Instant updatedAt
    ) {
        if (isArchived()) {
            throw new IllegalStateException(
                    "Restore archived match before changing lifecycle"
            );
        }

        Objects.requireNonNull(status);
        Objects.requireNonNull(updatedAt);

        if (elapsedMillis < 0) {
            throw new IllegalArgumentException(
                    "Elapsed time cannot be negative"
            );
        }

        Long limit = getDurationMillis();

        if (limit != null && elapsedMillis > limit) {
            throw new IllegalArgumentException(
                    "Elapsed time exceeds match duration"
            );
        }

        this.status = status;
        this.elapsedSeconds = elapsedMillis / 1000L;
        this.elapsedMillisRemainder =
                (short) (elapsedMillis % 1000L);

        this.runningSince = runningSince;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
        this.reviewedAt = reviewedAt;
        this.finishReason = finishReason;
        this.arenaReserved = arenaReserved;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Exercise getExercise() {
        return exercise;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public MatchDurationMode getDurationMode() {
        return durationMode;
    }

    public Long getDurationSeconds() {
        return durationSeconds;
    }

    public long getElapsedSeconds() {
        return elapsedSeconds;
    }

    public short getElapsedMillisRemainder() {
        return elapsedMillisRemainder;
    }

    public Instant getRunningSince() {
        return runningSince;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public MatchFinishReason getFinishReason() {
        return finishReason;
    }

    public boolean isArenaReserved() {
        return arenaReserved;
    }

    public long getRevision() {
        return revision;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public Instant getArchivedAt() {
        return archivedAt;
    }

    public Long getArchivedBy() {
        return archivedBy;
    }

    public String getArchiveReason() {
        return archiveReason;
    }

    public void archive(
            Long actorId,
            String reason,
            Instant now
    ) {
        Objects.requireNonNull(actorId);
        Objects.requireNonNull(now);

        if (isArchived()) {
            throw new IllegalStateException(
                    "Match is already archived"
            );
        }

        if (status != MatchStatus.FINISHED
                && status != MatchStatus.REVIEWED
                && status != MatchStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Match status does not allow archiving"
            );
        }

        if (arenaReserved || finishedAt == null) {
            throw new IllegalStateException(
                    "Match arena must be released"
            );
        }

        if (actorId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid archive actor"
            );
        }

        if (reason == null
                || reason.isBlank()
                || reason.strip().length() > 1000) {
            throw new IllegalArgumentException(
                    "Invalid archive reason"
            );
        }

        validateManagementTime(now);

        this.archivedAt = now;
        this.archivedBy = actorId;
        this.archiveReason = reason.strip();
        this.updatedAt = now;
    }

    public void restore(Instant now) {
        Objects.requireNonNull(now);

        if (!isArchived()) {
            throw new IllegalStateException(
                    "Match is not archived"
            );
        }

        validateManagementTime(now);

        this.archivedAt = null;
        this.archivedBy = null;
        this.archiveReason = null;
        this.updatedAt = now;
    }

    private void validateManagementTime(Instant now) {
        if (now.isBefore(updatedAt)
                || now.isBefore(createdAt)
                || (finishedAt != null
                    && now.isBefore(finishedAt))
                || (reviewedAt != null
                    && now.isBefore(reviewedAt))) {
            throw new IllegalArgumentException(
                    "Invalid match management timestamp"
            );
        }
    }

}
