package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaComponentStatus;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ArenaHealthService {

    private final Map<ArenaComponent, ArenaHealthProbe> probes;

    public ArenaHealthService(
            List<ArenaHealthProbe> registered
    ) {
        var map = new EnumMap<
                ArenaComponent, ArenaHealthProbe>(
                ArenaComponent.class);

        for (var probe : registered) {
            if (map.putIfAbsent(
                    probe.component(), probe) != null) {
                throw new IllegalStateException(
                        "Duplicate Arena health probe");
            }
        }

        this.probes = Map.copyOf(map);
    }

    public ArenaHealthSnapshot inspect(
            ArenaSession session
    ) {
        var components =
                new ArrayList<ArenaComponentHealth>();

        for (var component : ArenaComponent.values()) {

            var probe = probes.get(component);

            if (probe == null) {
                components.add(new ArenaComponentHealth(
                        component,
                        ArenaComponentStatus.UNKNOWN,
                        true,
                        Instant.now(),
                        "Health probe is not registered"
                ));

                continue;
            }

            try {
                var result = probe.check(session);

                if (result == null
                        || result.component() != component) {
                    throw new IllegalStateException(
                            "Invalid health probe result");
                }

                components.add(result);

            } catch (RuntimeException exception) {
                components.add(new ArenaComponentHealth(
                        component,
                        ArenaComponentStatus.UNAVAILABLE,
                        true,
                        Instant.now(),
                        "Component health check failed"
                ));
            }
        }

        return new ArenaHealthSnapshot(
                session.matchId(),
                Instant.now(),
                components
        );
    }
}
