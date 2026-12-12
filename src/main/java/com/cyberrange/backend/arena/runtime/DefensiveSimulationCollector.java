package com.cyberrange.backend.arena.runtime;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Component
public class DefensiveSimulationCollector {

    public boolean verify(
            UUID expectedSessionId,
            SimulatedServiceHeartbeat heartbeat,
            Instant sessionCreatedAt,
            Instant now,
            Duration maxAge
    ) {
        if (expectedSessionId == null
                || heartbeat == null
                || sessionCreatedAt == null
                || now == null
                || maxAge == null
                || maxAge.isNegative()
                || maxAge.isZero()) {
            return false;
        }

        return expectedSessionId.equals(heartbeat.sessionId())
                && "SIMULATED_OPERATIONAL".equals(heartbeat.state())
                && !heartbeat.timestamp().isAfter(now)
                && !heartbeat.timestamp().isBefore(sessionCreatedAt)
                && !heartbeat.timestamp().isBefore(now.minus(maxAge));
    }
}