package com.cyberrange.backend.practice.challenge.rootquest.model;

public enum RootQuestStage {

    NOT_STARTED,
    IN_PROGRESS,
    ROOT_ACCESS,
    FLAG_DISCOVERED,
    COMPLETED;

    public boolean hasVirtualRootAccess() {
        return this == ROOT_ACCESS
                || this == FLAG_DISCOVERED
                || this == COMPLETED;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }
}