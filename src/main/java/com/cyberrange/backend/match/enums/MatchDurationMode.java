package com.cyberrange.backend.match.enums;

public enum MatchDurationMode {

    FIXED,
    UNLIMITED;

    public boolean isFixed() {
        return this == FIXED;
    }
}
