package com.cyberrange.backend.arena.dto;

import com.cyberrange.backend.arena.enums.ArenaStatus;
import com.cyberrange.backend.arena.enums.ArenaType;
import com.cyberrange.backend.arena.health.ArenaComponentHealth;

import java.time.Instant;
import java.util.List;

public record ArenaStatusResponse(
        Long matchId,
        Long exerciseId,
        ArenaType arenaType,
        ArenaStatus status,
        boolean reserved,
        boolean ready,
        Instant checkedAt,
        List<ArenaComponentHealth> components,
        String message
) {
    public ArenaStatusResponse {
        components = List.copyOf(components);
    }
}
