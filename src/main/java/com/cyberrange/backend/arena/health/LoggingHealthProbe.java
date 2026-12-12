package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;

import org.springframework.stereotype.Component;

@Component
public class LoggingHealthProbe
        implements ArenaHealthProbe {

    private final ArenaRuntimeObservationRegistry registry;

    public LoggingHealthProbe(
            ArenaRuntimeObservationRegistry registry
    ) {
        this.registry = registry;
    }

    @Override
    public ArenaComponent component() {
        return ArenaComponent.LOGGING;
    }

    @Override
    public ArenaComponentHealth check(
            ArenaSession session
    ) {
        return registry.inspect(
                session,
                component()
        );
    }
}
