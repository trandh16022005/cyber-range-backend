package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaComponentStatus;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.Duration;
import java.util.UUID;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ArenaRuntimeObservationRegistry {

    private final Duration MAX_AGE;

    public ArenaRuntimeObservationRegistry(
            com.cyberrange.backend.arena.runtime.ArenaRuntimeConfiguration configuration
    ) {
        this.MAX_AGE = configuration.observationMaxAge();
    }

    private static final Set<ArenaComponent> SUPPORTED =
            Set.of(
                    ArenaComponent.TARGET_SERVICE,
                    ArenaComponent.EVENT_COLLECTOR,
                    ArenaComponent.LOGGING
            );

    private record Key(
            UUID sessionId,
            ArenaComponent component
    ) {}

    private final ConcurrentHashMap<Key, ArenaComponentHealth>
            observations = new ConcurrentHashMap<>();

    public void record(
            ArenaSession session,
            ArenaComponentHealth observation
    ) {
        Instant now = Instant.now();

        if (!session.desiredRunning()
                || session.released()
                || !observation.required()
                || !SUPPORTED.contains(observation.component())
                || observation.checkedAt().isAfter(now)
                || observation.checkedAt().isBefore(
                        session.createdAt())
                || observation.checkedAt().isBefore(
                        now.minus(MAX_AGE))) {

            throw new IllegalArgumentException(
                    "Invalid runtime observation");
        }

        purgeExpired();

        var key = new Key(
                session.id(),
                observation.component());

        observations.compute(key, (ignored, previous) ->
                previous == null
                || observation.checkedAt().isAfter(
                        previous.checkedAt())
                        ? observation
                        : previous
        );
    }

    public ArenaComponentHealth inspect(
            ArenaSession session,
            ArenaComponent component
    ) {
        purgeExpired();

        var observation = observations.get(
                new Key(session.id(), component));

        if (observation == null
                || !session.desiredRunning()
                || session.released()) {

            return new ArenaComponentHealth(
                    component,
                    ArenaComponentStatus.UNKNOWN,
                    true,
                    Instant.now(),
                    "No fresh runtime observation"
            );
        }

        return new ArenaComponentHealth(
                component,
                observation.status(),
                true,
                observation.checkedAt(),
                observation.message()
        );
    }

    public void clear(UUID sessionId) {
        observations.keySet().removeIf(
                key -> key.sessionId().equals(sessionId));
    }

    private void purgeExpired() {

        Instant cutoff = Instant.now().minus(MAX_AGE);

        observations.entrySet().removeIf(entry ->
                entry.getValue().checkedAt().isBefore(cutoff));
    }
}
