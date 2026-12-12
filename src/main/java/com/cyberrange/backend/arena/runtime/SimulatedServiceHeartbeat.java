package com.cyberrange.backend.arena.runtime;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record SimulatedServiceHeartbeat(
        UUID sessionId,
        UUID cycleId,
        Instant timestamp,
        String state
) {
    public SimulatedServiceHeartbeat {
        Objects.requireNonNull(sessionId);
        Objects.requireNonNull(cycleId);
        Objects.requireNonNull(timestamp);
        Objects.requireNonNull(state);
    }
}