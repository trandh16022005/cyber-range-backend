package com.cyberrange.backend.exercise.sshinteractive;

public enum SshInteractiveStatus {

    CREATED,
    READY,
    RUNNING,
    FINISHED,
    CANCELLED;

    public boolean isTerminal() {
        return this == FINISHED || this == CANCELLED;
    }
}
