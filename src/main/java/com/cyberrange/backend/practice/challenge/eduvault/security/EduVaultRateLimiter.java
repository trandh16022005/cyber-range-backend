package com.cyberrange.backend.practice.challenge.eduvault.security;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class EduVaultRateLimiter {

    public static final int READ_LIMIT = 120;
    public static final int WRITE_LIMIT = 30;
    public static final long WINDOW_MILLIS = 60_000L;

    private static final int MAX_TRACKED_USERS = 10_000;

    private final Clock clock;

    private final Map<String, Window> windows = new HashMap<>();

    private long nextCleanup;

    public EduVaultRateLimiter() {
        this(Clock.systemUTC());
    }

    public EduVaultRateLimiter(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    public synchronized Decision acquire(
            String userId,
            boolean write
    ) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID is required."
            );
        }

        long now = clock.millis();

        if (now >= nextCleanup) {
            cleanup(now);
            nextCleanup = now + WINDOW_MILLIS;
        }

        Window window = windows.get(userId);

        if (window == null) {

            if (windows.size() >= MAX_TRACKED_USERS) {
                cleanup(now);
            }

            if (windows.size() >= MAX_TRACKED_USERS) {
                return new Decision(false, 60);
            }

            window = new Window(now);
            windows.put(userId, window);
        }

        if (now - window.startedAt >= WINDOW_MILLIS) {
            window = new Window(now);
            windows.put(userId, window);
        }

        int limit = write ? WRITE_LIMIT : READ_LIMIT;
        int count = write ? window.writes : window.reads;

        if (count >= limit) {

            long remaining = WINDOW_MILLIS
                    - (now - window.startedAt);

            long retryAfter = Math.max(
                    1L,
                    (remaining + 999L) / 1000L
            );

            return new Decision(false, retryAfter);
        }

        if (write) {
            window.writes++;
        } else {
            window.reads++;
        }

        return new Decision(true, 0);
    }

    private void cleanup(long now) {

        windows.entrySet().removeIf(entry ->
                now - entry.getValue().startedAt
                        >= WINDOW_MILLIS
        );
    }

    public synchronized int trackedUserCount() {
        return windows.size();
    }

    public record Decision(
            boolean allowed,
            long retryAfterSeconds
    ) {
    }

    private static final class Window {

        private final long startedAt;

        private int reads;
        private int writes;

        private Window(long startedAt) {
            this.startedAt = startedAt;
        }
    }
}
