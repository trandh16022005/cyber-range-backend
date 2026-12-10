package com.cyberrange.backend.match.enums;

public enum MatchAction {

    CREATE,
    PREPARE,
    MARK_READY,
    START,
    PAUSE,
    RESUME,
    FINISH,
    TIME_EXPIRED,
    REVIEW,
    CANCEL,
    RELEASE_ARENA;

    public boolean allowsSystemActor() {
        return this == MARK_READY
                || this == TIME_EXPIRED
                || this == RELEASE_ARENA
                || this == PAUSE;
    }
}
