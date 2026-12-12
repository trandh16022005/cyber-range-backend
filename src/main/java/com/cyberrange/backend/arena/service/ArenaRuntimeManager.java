package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaType;
import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.health.ArenaObservationValidator;
import com.cyberrange.backend.arena.enums.ArenaStatus;
import com.cyberrange.backend.arena.health.ArenaRuntimeObservationRegistry;
import com.cyberrange.backend.arena.runtime.ArenaRuntimeProvider;

import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.time.Instant;

@Service
public class ArenaRuntimeManager {

    private final ArenaLifecycleService lifecycle;
    private final ArenaRuntimeCoordinator coordinator;
    private final ArenaRuntimeObservationRegistry observations;
    private final ArenaObservationValidator validator;

    private static final Set<ArenaComponent> RUNTIME_COMPONENTS =
            Set.of(
                    ArenaComponent.TARGET_SERVICE,
                    ArenaComponent.EVENT_COLLECTOR,
                    ArenaComponent.LOGGING
            );

    private final Map<ArenaType, ArenaRuntimeProvider>
            providers;

    public ArenaRuntimeManager(
            ArenaLifecycleService lifecycle,
            ArenaRuntimeCoordinator coordinator,
            ArenaRuntimeObservationRegistry observations,
            ArenaObservationValidator validator,
            List<ArenaRuntimeProvider> registered
    ) {
        this.lifecycle = lifecycle;
        this.coordinator = coordinator;
        this.observations = observations;
        this.validator = validator;

        var map = new EnumMap<
                ArenaType, ArenaRuntimeProvider>(
                ArenaType.class);

        for (var provider : registered) {

            if (map.putIfAbsent(
                    provider.type(), provider) != null) {

                throw new IllegalStateException(
                        "Duplicate Arena runtime provider");
            }
        }

        this.providers = Map.copyOf(map);
    }

    public synchronized void reconcile(
            ArenaSession session
    ) {
        var current = lifecycle.find(
                session.matchId()).orElse(null);

        if (current == null
                || !current.id().equals(session.id())
                || current.released()) {
            return;
        }

        var provider = providers.get(
                current.arenaType());

        if (provider == null) {

            if (current.desiredRunning()
                    && current.status() != ArenaStatus.ERROR) {

                coordinator.refreshHealth(
                        current.matchId());
            }

            return;
        }

        if (current.status() == ArenaStatus.RELEASING
                && !current.desiredRunning()) {

            release(current, provider);
            return;
        }

        if (!current.desiredRunning()
                || current.status() == ArenaStatus.ERROR) {
            return;
        }

        observations.clear(current.id());

        try {

            provider.prepare(current);

            var inspected = provider.inspect(current);

            if (!validator.isValid(
                    inspected,
                    RUNTIME_COMPONENTS,
                    Instant.now())) {

                throw new IllegalStateException(
                        "Invalid Arena runtime observations");
            }

            try {
                for (var observation : inspected) {
                    observations.record(
                            current, observation);
                }
            } catch (RuntimeException exception) {
                observations.clear(current.id());
                throw exception;
            }

        } finally {
            coordinator.refreshHealth(
                    current.matchId());
        }
    }

    private void release(
            ArenaSession session,
            ArenaRuntimeProvider provider
    ) {
        observations.clear(session.id());

        provider.release(session);

        if (!provider.isReleased(session)) {
            return;
        }

        var latest = lifecycle.find(
                session.matchId()).orElse(null);

        if (latest != null
                && latest.id().equals(session.id())
                && latest.status() == ArenaStatus.RELEASING
                && !latest.desiredRunning()) {

            lifecycle.confirmRelease(
                    latest.matchId(),
                    latest.revision()
            );
        }
    }
}
