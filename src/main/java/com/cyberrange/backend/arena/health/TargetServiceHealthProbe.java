package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;

import org.springframework.stereotype.Component;

@Component
public class TargetServiceHealthProbe
        implements ArenaHealthProbe {

    private final ArenaRuntimeObservationRegistry registry;

    public TargetServiceHealthProbe(
            ArenaRuntimeObservationRegistry registry
    ) {
        this.registry = registry;
    }

    @Override
    public ArenaComponent component() {
        return ArenaComponent.TARGET_SERVICE;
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
