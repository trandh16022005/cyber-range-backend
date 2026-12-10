package com.cyberrange.backend.runtime;

import java.time.Instant;

public record RuntimeStatusResponse(
        boolean managed,
        RuntimeStatus runtimeStatus,
        TrainingEnvironmentStatus trainingEnvironmentStatus,
        Instant trainingEnvironmentCheckedAt,
        String trainingEnvironmentMessage,
        long monitoringIntervalSeconds,
        boolean manualRefreshAvailable
) {
}