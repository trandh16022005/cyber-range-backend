package com.cyberrange.backend.practice.challenge.eduvault.model;

public enum EduVaultSessionStage {

    NOT_STARTED,

    IN_PROGRESS,

    COMPLETED;

    public boolean isStarted() {
        return this != NOT_STARTED;
    }

    public boolean isActive() {
        return this == IN_PROGRESS;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}
