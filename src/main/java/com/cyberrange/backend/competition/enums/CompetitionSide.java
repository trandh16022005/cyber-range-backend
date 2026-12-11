package com.cyberrange.backend.competition.enums;

public enum CompetitionSide {

    RED,
    BLUE;

    public CompetitionSide opposite() {
        return this == RED ? BLUE : RED;
    }
}
