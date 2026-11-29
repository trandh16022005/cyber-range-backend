package com.cyberrange.backend.lab.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.cyberrange.backend.lab.dto.WebLabRuntime.Session;

public final class WebPractice {
    private WebPractice() {}

    public record Connection(UUID request, Boolean success, OffsetDateTime checkedAt) {}

    public record Workspace(Item run, Session session, Connection connection, List<Task> tasks, List<Alert> alerts, Draft draft) {}

    public record Approval(@NotNull UUID sessionId, @Positive long redTeamId) {}

    public record Draft(@NotNull @Size(max=120) List<@NotNull @Positive Long> eventIds,
                        @NotNull @Size(max=80) String classification, @NotNull @Size(max=120) String application,
                        @NotNull @Size(max=8000) String findings, @NotNull @Size(max=180) String title,
                        @NotNull @Size(max=8000) String summary, @NotNull @Size(max=8000) String conclusion,
                        @NotNull @Size(max=8000) String recommendations) {}

    public record Assignment(long exerciseId, String exercise, String scenario, String role, String team,
                             String exerciseStatus, String labStatus, UUID runId, String runState, String waitingReason,
                             boolean canEnter) {}

    public record Item(UUID id, UUID sessionId, long assessmentId, String exercise, String blueTeam, String redTeam,
                       String role, String state, OffsetDateTime activatedAt, OffsetDateTime acknowledgedAt) {}

    public record Log(long id, OffsetDateTime timestamp, String type, String severity, String channel, String method,
                      String resource, int status, String source, String application, String origin, Long alertId) {}

    public record LogFilter(@Size(max=150) String search, @Size(max=12) String origin, @Size(max=12) String channel,
                            OffsetDateTime from, OffsetDateTime until) {}

    public record Alert(long id, String severity, String status, String reason, OffsetDateTime detectedAt, Long latencyMs) {}

    public record Task(String name, String description, BigDecimal maximum, String status) {}
}
