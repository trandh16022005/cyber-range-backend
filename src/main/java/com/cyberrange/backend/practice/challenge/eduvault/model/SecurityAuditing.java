package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

public final class SecurityAuditing {

    private SecurityAuditing() {
    }

    public record AuditLog(
            long logId,
            String eventCode,
            long accountId,
            String eventType,
            String resourceName,
            Long resourceId,
            String actionType,
            String eventStatus,
            int affectedRecords,
            Map<String, String> eventDetails,
            String correlationId,
            Instant eventTimestamp
    ) {

        public AuditLog {

            if (affectedRecords < 0) {
                throw new IllegalArgumentException(
                        "Affected records cannot be negative."
                );
            }

            eventDetails = Map.copyOf(
                    Objects.requireNonNull(eventDetails)
            );
        }
    }

    public record SecurityAlert(
            long alertId,
            String alertCode,
            String alertType,
            String title,
            String description,
            String severity,
            Long sourceLogId,
            String alertStatus,
            Instant detectedAt
    ) {
    }
}
