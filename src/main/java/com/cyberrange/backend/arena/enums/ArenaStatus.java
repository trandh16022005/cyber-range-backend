package com.cyberrange.backend.arena.enums;

public enum ArenaStatus {
    NOT_PREPARED,
    PREPARING,
    READY,
    DEGRADED,
    RELEASING,
    RELEASED,
    ERROR;

    public boolean isReady() {
        return this == READY;
    }

    public boolean isReleased() {
        return this == RELEASED;
    }
}
