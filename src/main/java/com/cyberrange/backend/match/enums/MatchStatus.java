package com.cyberrange.backend.match.enums;

public enum MatchStatus {

    CREATED,
    PREPARING,
    READY,
    RUNNING,
    PAUSED,
    FINISHED,
    REVIEWED,
    CANCELLED;

    public boolean isTerminal() {
        return this == REVIEWED || this == CANCELLED;
    }

    public boolean isCompetitionEnded() {
        return this == FINISHED
                || this == REVIEWED
                || this == CANCELLED;
    }

    public boolean requiresArenaReservation() {
        return this == PREPARING
                || this == READY
                || this == RUNNING
                || this == PAUSED;
    }

    public boolean allowsParticipantChanges() {
        return this == CREATED;
    }

    public String toExerciseStatus() {
        return switch (this) {
            case CREATED, PREPARING -> "CREATED";
            case READY -> "READY";
            case RUNNING -> "RUNNING";
            case PAUSED -> "PAUSED";
            case FINISHED -> "STOPPED";
            case REVIEWED -> "COMPLETED";
            case CANCELLED -> "CANCELLED";
        };
    }
}
