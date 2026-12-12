package com.cyberrange.backend.arena.runtime;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Component
public class DefensiveSimulationService {

    public SimulatedServiceHeartbeat heartbeat(UUID sessionId) {
        Objects.requireNonNull(sessionId);

        return new SimulatedServiceHeartbeat(
                sessionId,
                UUID.randomUUID(),
                Instant.now(),
                "SIMULATED_OPERATIONAL"
        );
    }
}