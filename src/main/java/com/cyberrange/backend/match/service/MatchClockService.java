package com.cyberrange.backend.match.service;

import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class MatchClockService {

    private final Clock clock;

    public MatchClockService() {
        this(Clock.systemUTC());
    }

    MatchClockService(Clock clock) {
        this.clock = clock;
    }

    public Instant now() {
        return clock.instant()
                .truncatedTo(ChronoUnit.MILLIS);
    }

    public Instant nowFor(Match match) {
        Instant current = now();

        return current.isBefore(match.getUpdatedAt())
                ? match.getUpdatedAt()
                : current;
    }

    public long elapsedMillis(
            Match match,
            Instant now
    ) {
        long stored = match.getStoredElapsedMillis();
        long elapsed = stored;

        if (match.getStatus() == MatchStatus.RUNNING) {
            Instant since = match.getRunningSince();

            if (since == null) {
                throw new IllegalStateException(
                        "Running match has no clock anchor"
                );
            }

            long active = now.isBefore(since)
                    ? 0L
                    : Duration.between(since, now).toMillis();

            elapsed = active > Long.MAX_VALUE - stored
                    ? Long.MAX_VALUE
                    : stored + active;
        }

        Long limit = match.getDurationMillis();

        return limit == null
                ? elapsed
                : Math.min(elapsed, limit);
    }

    public Long remainingMillis(
            Match match,
            Instant now
    ) {
        Long limit = match.getDurationMillis();

        if (limit == null) {
            return null;
        }

        return Math.max(
                0L,
                limit - elapsedMillis(match, now)
        );
    }

    public boolean isExpired(
            Match match,
            Instant now
    ) {
        Long remaining = remainingMillis(match, now);

        return remaining != null
                && remaining == 0L;
    }

    public ClockSnapshot snapshot(Match match) {
        Instant now = nowFor(match);

        return new ClockSnapshot(
                elapsedMillis(match, now),
                remainingMillis(match, now),
                match.getStatus() == MatchStatus.RUNNING
                        && !isExpired(match, now),
                now
        );
    }

    public record ClockSnapshot(
            long elapsedMillis,
            Long remainingMillis,
            boolean running,
            Instant serverTime
    ) {
    }
}
