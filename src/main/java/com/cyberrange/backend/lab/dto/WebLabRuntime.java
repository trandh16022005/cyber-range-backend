package com.cyberrange.backend.lab.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class WebLabRuntime {
    private WebLabRuntime() {}

    public record Health(boolean server, boolean application, boolean generator, boolean collector,
                         boolean http, boolean logging, boolean linked, @Size(max=200) String error) {
        public boolean passes() { return server && application && generator && collector && http && logging && linked; }
    }

    public record Heartbeat(@Pattern(regexp="STARTING|RUNNING|STOPPED|ERROR") @NotNull String status,
                            @Valid @NotNull Health health) {}

    public record Job(UUID id, boolean desiredRunning, UUID runId, OffsetDateTime activatedAt, UUID connectionRequest) {}

    public record ProbeResult(@NotNull Boolean success) {}

    public record Session(UUID id, long assessmentId, String status, boolean desiredRunning, boolean ready,
                          OffsetDateTime heartbeatAt, Health health) {
        public static boolean isReady(String status, boolean desiredRunning, boolean heartbeatFresh, Health health) {
            return "RUNNING".equals(status) && desiredRunning && heartbeatFresh && health != null && health.passes();
        }
    }
}
