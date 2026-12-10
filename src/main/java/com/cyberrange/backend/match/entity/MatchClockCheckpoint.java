package com.cyberrange.backend.match.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "match_clock_checkpoints")
public class MatchClockCheckpoint {

    @Id
    @Column(name = "match_id")
    private Long matchId;

    @Column(name = "match_revision", nullable = false)
    private long matchRevision;

    @Column(name = "running_since", nullable = false)
    private Instant runningSince;

    @Column(name = "elapsed_millis", nullable = false)
    private long elapsedMillis;

    @Column(name = "checkpoint_at", nullable = false)
    private Instant checkpointAt;

    protected MatchClockCheckpoint() {
    }

    public MatchClockCheckpoint(
            Long matchId,
            long matchRevision,
            Instant runningSince,
            long elapsedMillis,
            Instant checkpointAt
    ) {
        this.matchId = Objects.requireNonNull(matchId);

        update(
                matchRevision,
                runningSince,
                elapsedMillis,
                checkpointAt
        );
    }

    public void update(
            long matchRevision,
            Instant runningSince,
            long elapsedMillis,
            Instant checkpointAt
    ) {
        Objects.requireNonNull(runningSince);
        Objects.requireNonNull(checkpointAt);

        if (matchRevision < 0 || elapsedMillis < 0) {
            throw new IllegalArgumentException(
                    "Invalid checkpoint values"
            );
        }

        if (checkpointAt.isBefore(runningSince)) {
            throw new IllegalArgumentException(
                    "Checkpoint precedes running segment"
            );
        }

        this.matchRevision = matchRevision;
        this.runningSince = runningSince;
        this.elapsedMillis = elapsedMillis;
        this.checkpointAt = checkpointAt;
    }

    public Long getMatchId() {
        return matchId;
    }

    public long getMatchRevision() {
        return matchRevision;
    }

    public Instant getRunningSince() {
        return runningSince;
    }

    public long getElapsedMillis() {
        return elapsedMillis;
    }

    public Instant getCheckpointAt() {
        return checkpointAt;
    }
}
