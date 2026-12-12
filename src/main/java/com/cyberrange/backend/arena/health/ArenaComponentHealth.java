package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaComponentStatus;

import java.time.Instant;
import java.util.Objects;

public record ArenaComponentHealth(
        ArenaComponent component,
        ArenaComponentStatus status,
        boolean required,
        Instant checkedAt,
        String message
) {
    public ArenaComponentHealth {
        Objects.requireNonNull(component, "component");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(checkedAt, "checkedAt");
    }

    public boolean available() {
        return status == ArenaComponentStatus.AVAILABLE;
    }
}
