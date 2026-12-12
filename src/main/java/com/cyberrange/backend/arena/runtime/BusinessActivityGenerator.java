package com.cyberrange.backend.arena.runtime;

import com.cyberrange.backend.arena.entity.ArenaSession;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
public class BusinessActivityGenerator {

    private final EnterpriseTelemetryFactory factory;

    public BusinessActivityGenerator(
            EnterpriseTelemetryFactory factory
    ) {
        this.factory = factory;
    }

    public List<ArenaTelemetryRecord> generate(
            ArenaSession session,
            long sequence,
            Instant timestamp
    ) {
        if (sequence < 0) {
            throw new IllegalArgumentException(
                    "Invalid activity sequence");
        }

        String key = "baseline:" + sequence;

        return List.of(

                factory.create(
                        session,
                        key + ":auth",
                        ArenaTelemetryType.AUTHENTICATION,
                        ArenaTelemetrySeverity.INFO,
                        "enterprise-auth-monitor",
                        "Authorized administration activity",
                        timestamp,
                        Map.of(
                                "account", "operations-user",
                                "result", "SUCCESS",
                                "service", "SSH"
                        )
                ),

                factory.create(
                        session,
                        key + ":business",
                        ArenaTelemetryType.BUSINESS_ACTIVITY,
                        ArenaTelemetrySeverity.INFO,
                        "enterprise-business-monitor",
                        "Scheduled business operation completed",
                        timestamp,
                        Map.of(
                                "operation", "scheduled-report",
                                "result", "SUCCESS"
                        )
                ),

                factory.create(
                        session,
                        key + ":service",
                        ArenaTelemetryType.SERVICE_HEALTH,
                        ArenaTelemetrySeverity.INFO,
                        "enterprise-service-monitor",
                        "Simulated normal service observation",
                        timestamp,
                        Map.of(
                                "service", "SSH",
                                "observedStatus", "AVAILABLE"
                        )
                )
        );
    }
}
