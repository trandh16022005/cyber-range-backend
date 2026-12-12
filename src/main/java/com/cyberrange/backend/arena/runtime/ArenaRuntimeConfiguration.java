package com.cyberrange.backend.arena.runtime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

@Component
public class ArenaRuntimeConfiguration {

    private final boolean enabled;
    private final Duration observationMaxAge;

    public ArenaRuntimeConfiguration(
            JsonMapper mapper,
            @Value("${cyberrange.arena.ssh-exercise-id:0}")
            long exerciseId,
            @Value("${cyberrange.arena.ssh-config:cyber-range-arena/ssh/runtime.json}")
            String configPath
    ) {
        this.enabled = exerciseId > 0;

        if (!enabled) {
            this.observationMaxAge =
                    Duration.ofSeconds(20);
            return;
        }

        try {
            Path path = Path.of(configPath)
                    .toAbsolutePath()
                    .normalize();

            if (!Files.isRegularFile(path)
                    || Files.size(path) > 65536) {

                throw new IllegalStateException(
                        "Invalid Arena configuration file");
            }

            JsonNode root = mapper.readTree(
                    Files.readString(path));

            require(root.path("version").asInt(-1) == 1,
                    "Unsupported configuration version");

            require("SSH".equals(
                    root.path("arenaType").asText()),
                    "Invalid arena type");

            require("DEFENSIVE_SIMULATION".equals(
                    root.path("mode").asText()),
                    "Invalid runtime mode");

            JsonNode isolation = root.path("isolation");

            requireBoolean(isolation, "sessionScoped", true);
            requireBoolean(isolation, "externalAccess", false);
            requireBoolean(isolation, "publishedPorts", false);

            JsonNode health = root.path("health");

            requireBoolean(health, "failClosed", true);
            requireBoolean(health,
                    "requireServiceVerification", true);
            requireBoolean(health,
                    "requireCollectorVerification", true);

            int seconds = health
                    .path("observationMaxAgeSeconds")
                    .asInt(-1);

            require(seconds >= 5 && seconds <= 20,
                    "Invalid observation maximum age");

            JsonNode telemetry = root.path("telemetry");

            requireBoolean(telemetry,
                    "simulatedIncidents", true);
            requireBoolean(telemetry,
                    "sessionCorrelationRequired", true);
            requireBoolean(telemetry,
                    "evidenceVerificationRequired", true);

            JsonNode cleanup = root.path("cleanup");

            requireBoolean(cleanup,
                    "requireOwnershipValidation", true);
            requireBoolean(cleanup,
                    "requireResourceAbsence", true);

            this.observationMaxAge =
                    Duration.ofSeconds(seconds);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Arena runtime configuration validation failed",
                    exception
            );
        }
    }

    public boolean enabled() {
        return enabled;
    }

    public Duration observationMaxAge() {
        return observationMaxAge;
    }

    private static void requireBoolean(
            JsonNode parent,
            String field,
            boolean expected
    ) {
        JsonNode value = parent.path(field);

        require(
                value.isBoolean()
                        && value.asBoolean() == expected,
                "Invalid runtime configuration: " + field
        );
    }

    private static void require(
            boolean condition,
            String message
    ) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}