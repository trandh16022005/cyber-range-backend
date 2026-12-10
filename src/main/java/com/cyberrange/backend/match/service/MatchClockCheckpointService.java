package com.cyberrange.backend.match.service;

import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.entity.MatchClockCheckpoint;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchClockCheckpointRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

@Service
public class MatchClockCheckpointService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MatchClockCheckpointService.class
            );

    private final MatchClockCheckpointRepository checkpoints;
    private final MatchClockService clock;

    public MatchClockCheckpointService(
            MatchClockCheckpointRepository checkpoints,
            MatchClockService clock
    ) {
        this.checkpoints = checkpoints;
        this.clock = clock;
    }

    /*
     * All callers must already hold the parent Exercise
     * and Match write locks, in that order.
     */

    @Transactional(propagation = Propagation.MANDATORY)
    public void initialize(
            Match match,
            Instant now
    ) {
        requireRunning(match);

        save(
                match,
                match.getStoredElapsedMillis(),
                now
        );
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void persist(
            Match match,
            Instant now
    ) {
        requireRunning(match);

        long elapsed = clock.elapsedMillis(match, now);

        Optional<MatchClockCheckpoint> existing =
                checkpoints.findById(match.getId());

        if (existing.isPresent()) {

            MatchClockCheckpoint previous = existing.get();

            if (belongsToCurrentSegment(match, previous)) {

                if (now.isBefore(previous.getCheckpointAt())) {
                    return;
                }

                elapsed = Math.max(
                        elapsed,
                        previous.getElapsedMillis()
                );
            }
        }

        Long limit = match.getDurationMillis();

        if (limit != null) {
            elapsed = Math.min(elapsed, limit);
        }

        save(match, elapsed, now);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public long recoverElapsed(Match match) {

        requireRunning(match);

        long stored = match.getStoredElapsedMillis();

        Optional<MatchClockCheckpoint> result =
                checkpoints.findById(match.getId());

        if (result.isEmpty()) {
            log.warn(
                    "Missing clock checkpoint for match {}",
                    match.getId()
            );

            return stored;
        }

        MatchClockCheckpoint checkpoint = result.get();

        if (!belongsToCurrentSegment(match, checkpoint)) {

            log.warn(
                    "Stale clock checkpoint for match {}",
                    match.getId()
            );

            return stored;
        }

        long elapsed = checkpoint.getElapsedMillis();

        Long limit = match.getDurationMillis();

        if (elapsed < stored
                || (limit != null && elapsed > limit)
                || checkpoint.getCheckpointAt()
                        .isBefore(match.getRunningSince())
                || elapsed != clock.elapsedMillis(
                        match,
                        checkpoint.getCheckpointAt()
                )) {

            log.warn(
                    "Invalid clock checkpoint for match {}",
                    match.getId()
            );

            return stored;
        }

        return elapsed;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void clear(Match match) {

        checkpoints.findById(match.getId())
                .ifPresent(checkpoints::delete);
    }

    private void save(
            Match match,
            long elapsed,
            Instant now
    ) {
        MatchClockCheckpoint checkpoint =
                checkpoints.findById(match.getId())
                        .orElseGet(() ->
                                new MatchClockCheckpoint(
                                        match.getId(),
                                        match.getRevision(),
                                        match.getRunningSince(),
                                        elapsed,
                                        now
                                )
                        );

        checkpoint.update(
                match.getRevision(),
                match.getRunningSince(),
                elapsed,
                now
        );

        checkpoints.saveAndFlush(checkpoint);
    }

    private boolean belongsToCurrentSegment(
            Match match,
            MatchClockCheckpoint checkpoint
    ) {
        return checkpoint.getMatchRevision()
                        == match.getRevision()
                && Objects.equals(
                        checkpoint.getRunningSince(),
                        match.getRunningSince()
                );
    }

    private void requireRunning(Match match) {

        if (match.getStatus() != MatchStatus.RUNNING
                || match.getRunningSince() == null
                || match.isArchived()) {

            throw new IllegalStateException(
                    "Checkpoint requires a running match"
            );
        }
    }
}
