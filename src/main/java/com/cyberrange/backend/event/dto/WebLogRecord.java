package com.cyberrange.backend.event.dto;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.UUID;

public record WebLogRecord(
        @NotNull @Pattern(regexp="[A-Za-z0-9-]{1,80}") String recordKey,
        @NotNull @Pattern(regexp="ACCESS|APPLICATION") String channel,
        @NotNull OffsetDateTime occurredAt,
        @NotNull @Pattern(regexp="/health|/catalog|/training/reports") String resource,
        @NotNull @Pattern(regexp="GET") String httpMethod, @Min(100) @Max(599) int httpStatus,
        @NotNull @Pattern(regexp="OBSERVED|SYNTHETIC") String origin,
        @NotNull @Pattern(regexp="(?:[0-9]{1,3}\\.){3}[0-9]{1,3}") String sourceAddress,
        @NotNull @Pattern(regexp="Training Portal") String application, UUID runId) {}
