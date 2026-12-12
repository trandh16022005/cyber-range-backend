package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;

import org.springframework.stereotype.Component;

@Component
public class EventCollectorHealthProbe
        implements ArenaHealthProbe {

    private final ArenaRuntimeObservationRegistry registry;

    public EventCollectorHealthProbe(
            ArenaRuntimeObservationRegistry registry
    ) {
        this.registry = registry;
    }

    @Override
    public ArenaComponent component() {
        return ArenaComponent.EVENT_COLLECTOR;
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
