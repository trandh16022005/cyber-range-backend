package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaComponentStatus;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
public class ArenaObservationValidator {

    private final Duration MAX_AGE;

    public ArenaObservationValidator(
            com.cyberrange.backend.arena.runtime.ArenaRuntimeConfiguration configuration
    ) {
        this.MAX_AGE = configuration.observationMaxAge();
    }

    public boolean isValid(
            List<ArenaComponentHealth> observations,
            Set<ArenaComponent> expected,
            Instant now
    ) {
        if (observations == null
                || expected == null
                || expected.isEmpty()
                || now == null) {
            return false;
        }

        Set<ArenaComponent> seen =
                EnumSet.noneOf(ArenaComponent.class);

        for (ArenaComponentHealth observation : observations) {

            if (observation == null
                    || observation.component() == null
                    || !observation.required() || observation.status() == null
                    || observation.checkedAt() == null) {
                return false;
            }

            if (!expected.contains(observation.component())
                    || !seen.add(observation.component())) {
                return false;
            }

            if (observation.checkedAt().isAfter(now)
                    || observation.checkedAt().isBefore(
                            now.minus(MAX_AGE))) {
                return false;
            }
        }

        return seen.equals(expected);
    }

    public boolean allAvailable(
            List<ArenaComponentHealth> observations,
            Set<ArenaComponent> expected,
            Instant now
    ) {
        return isValid(observations, expected, now)
                && observations.stream()
                        .filter(Objects::nonNull)
                        .allMatch(observation ->
                                observation.required()
                                && observation.status()
                                == ArenaComponentStatus.AVAILABLE);
    }
}