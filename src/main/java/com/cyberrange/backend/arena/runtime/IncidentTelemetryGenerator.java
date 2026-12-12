package com.cyberrange.backend.arena.runtime;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.scenario.ArenaScenarioService;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
public class IncidentTelemetryGenerator {

    private final ArenaScenarioService scenarios;
    private final EnterpriseTelemetryFactory factory;

    public IncidentTelemetryGenerator(
            ArenaScenarioService scenarios,
            EnterpriseTelemetryFactory factory
    ) {
        this.scenarios = scenarios;
        this.factory = factory;
    }

    public List<ArenaTelemetryRecord> generate(
            ArenaSession session,
            String scenarioCode,
            long sequence,
            Instant timestamp
    ) {
        if (sequence < 0) {
            throw new IllegalArgumentException(
                    "Invalid incident sequence");
        }

        var scenario = scenarios.require(
                session.arenaType(),
                scenarioCode
        );

        String key = "incident:"
                + scenario.code()
                + ":" + sequence;

        return switch (scenario.category()) {

            case BASELINE -> List.of();

            case AUTHENTICATION_MONITORING -> List.of(
                    record(
                            session, key,
                            ArenaTelemetryType.AUTHENTICATION,
                            ArenaTelemetrySeverity.MEDIUM,
                            "Authentication anomaly observed",
                            timestamp
                    )
            );

            case IDENTITY_INVESTIGATION -> List.of(
                    record(
                            session, key,
                            ArenaTelemetryType.ACCOUNT_ACTIVITY,
                            ArenaTelemetrySeverity.HIGH,
                            "Account activity requires review",
                            timestamp
                    )
            );

            case CONFIGURATION_INTEGRITY -> List.of(
                    record(
                            session, key,
                            ArenaTelemetryType.CONFIGURATION_AUDIT,
                            ArenaTelemetrySeverity.HIGH,
                            "Configuration integrity discrepancy",
                            timestamp
                    )
            );

            case SERVICE_CONTINUITY -> List.of(
                    record(
                            session, key,
                            ArenaTelemetryType.SERVICE_HEALTH,
                            ArenaTelemetrySeverity.HIGH,
                            "Service continuity alert",
                            timestamp
                    )
            );

            case INCIDENT_RESPONSE -> List.of(
                    record(
                            session, key + ":auth",
                            ArenaTelemetryType.AUTHENTICATION,
                            ArenaTelemetrySeverity.MEDIUM,
                            "Unusual authentication observation",
                            timestamp
                    ),
                    record(
                            session, key + ":config",
                            ArenaTelemetryType.CONFIGURATION_AUDIT,
                            ArenaTelemetrySeverity.HIGH,
                            "Configuration review required",
                            timestamp
                    ),
                    record(
                            session, key + ":service",
                            ArenaTelemetryType.SERVICE_HEALTH,
                            ArenaTelemetrySeverity.HIGH,
                            "Service availability warning",
                            timestamp
                    )
            );
        };
    }

    private ArenaTelemetryRecord record(
            ArenaSession session,
            String key,
            ArenaTelemetryType type,
            ArenaTelemetrySeverity severity,
            String message,
            Instant timestamp
    ) {
        return factory.create(
                session,
                key,
                type,
                severity,
                "enterprise-security-monitor",
                message,
                timestamp,
                Map.of(
                        "environment", "TRAINING",
                        "service", "SSH",
                        "requiresInvestigation", true
                )
        );
    }
}
