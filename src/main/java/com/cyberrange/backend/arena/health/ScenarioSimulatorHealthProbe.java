package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaComponentStatus;
import com.cyberrange.backend.arena.runtime.IncidentTelemetryGenerator;
import com.cyberrange.backend.arena.scenario.ArenaScenarioService;

import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ScenarioSimulatorHealthProbe
        implements ArenaHealthProbe {

    private final ArenaScenarioService scenarios;
    private final IncidentTelemetryGenerator generator;

    public ScenarioSimulatorHealthProbe(
            ArenaScenarioService scenarios,
            IncidentTelemetryGenerator generator
    ) {
        this.scenarios = scenarios;
        this.generator = generator;
    }

    @Override
    public ArenaComponent component() {
        return ArenaComponent.SCENARIO_SIMULATOR;
    }

    @Override
    public ArenaComponentHealth check(
            ArenaSession session
    ) {
        var definitions = scenarios.list(
                session.arenaType());

        boolean available = !definitions.isEmpty();

        int generated = 0;

        for (var definition : definitions) {

            var records = generator.generate(
                    session,
                    definition.code(),
                    0L,
                    Instant.now()
            );

            generated += records.size();

            if (!records.stream().allMatch(record ->
                    record.simulated()
                    && record.matchId() == session.matchId()
                    && session.id().equals(record.sessionId()))) {

                available = false;
                break;
            }
        }

        available = available && generated > 0;

        return new ArenaComponentHealth(
                component(),
                available
                        ? ArenaComponentStatus.AVAILABLE
                        : ArenaComponentStatus.UNAVAILABLE,
                true,
                Instant.now(),
                available
                        ? "Synthetic scenario generators validated"
                        : "Scenario generator validation failed"
        );
    }
}
