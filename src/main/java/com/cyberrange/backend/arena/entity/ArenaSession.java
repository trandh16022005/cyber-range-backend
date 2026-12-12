package com.cyberrange.backend.arena.entity;

import com.cyberrange.backend.arena.enums.ArenaStatus;
import com.cyberrange.backend.arena.enums.ArenaType;

import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ArenaSession(
        UUID id,
        long matchId,
        ArenaType arenaType,
        ArenaStatus status,
        boolean desiredRunning,
        JsonNode health,
        Instant heartbeatAt,
        long revision,
        Instant createdAt,
        Instant updatedAt,
        Instant releasedAt
) {
    public ArenaSession {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(arenaType, "arenaType");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");

        if (matchId <= 0) {
            throw new IllegalArgumentException(
                    "Match ID must be positive");
        }

        if (revision < 0) {
            throw new IllegalArgumentException(
                    "Revision must not be negative");
        }
    }

    public boolean released() {
        return status == ArenaStatus.RELEASED;
    }
}
