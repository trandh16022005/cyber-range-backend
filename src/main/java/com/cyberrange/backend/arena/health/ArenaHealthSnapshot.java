package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.enums.ArenaComponent;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record ArenaHealthSnapshot(
        long matchId,
        Instant checkedAt,
        List<ArenaComponentHealth> components
) {
    public ArenaHealthSnapshot {
        if (matchId <= 0) {
            throw new IllegalArgumentException(
                    "Match ID must be positive");
        }

        Objects.requireNonNull(checkedAt, "checkedAt");
        components = List.copyOf(components);

        var seen = EnumSet.noneOf(ArenaComponent.class);

        for (var component : components) {
            if (!seen.add(component.component())) {
                throw new IllegalArgumentException(
                        "Duplicate Arena component");
            }
        }
    }

    public boolean ready(
            Instant now,
            Duration maxAge,
            Set<ArenaComponent> requiredComponents
    ) {
        Objects.requireNonNull(now, "now");
        Objects.requireNonNull(maxAge, "maxAge");
        Objects.requireNonNull(requiredComponents, "requiredComponents");

        if (maxAge.isNegative()
                || maxAge.isZero()
                || requiredComponents.isEmpty()
                || checkedAt.isAfter(now)
                || checkedAt.isBefore(now.minus(maxAge))) {
            return false;
        }

        for (var required : requiredComponents) {
            boolean healthy = components.stream()
                    .anyMatch(component ->
                            component.component() == required && component.required()
                            && component.available()
                            && !component.checkedAt().isAfter(now)
                            && !component.checkedAt()
                                    .isBefore(now.minus(maxAge)));

            if (!healthy) {
                return false;
            }
        }

        return components.stream()
                .filter(ArenaComponentHealth::required)
                .allMatch(component ->
                        component.available()
                        && !component.checkedAt().isAfter(now)
                        && !component.checkedAt()
                                .isBefore(now.minus(maxAge)));
    }
}
