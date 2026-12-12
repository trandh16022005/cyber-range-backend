package com.cyberrange.backend.arena.runtime;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record ArenaTelemetryRecord(
        UUID id,
        UUID sessionId,
        long matchId,
        ArenaTelemetryType type,
        ArenaTelemetrySeverity severity,
        String source,
        String message,
        Instant timestamp,
        boolean simulated,
        Map<String, Object> attributes
) {
    public ArenaTelemetryRecord {

        Objects.requireNonNull(id);
        Objects.requireNonNull(sessionId);
        Objects.requireNonNull(type);
        Objects.requireNonNull(severity);
        Objects.requireNonNull(source);
        Objects.requireNonNull(message);
        Objects.requireNonNull(timestamp);

        attributes = Map.copyOf(attributes);

        if (matchId <= 0
                || source.isBlank()
                || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid Arena telemetry record");
        }
    }
}
