package com.cyberrange.backend.exercise.sshinteractive;

public enum SshInteractiveAccessRole {

    MANAGER,
    WHITE,
    RED,
    BLUE;

    public boolean canManage() {
        return this == MANAGER;
    }

    public boolean canInvestigate() {
        return this == MANAGER
                || this == WHITE
                || this == BLUE;
    }

    public boolean canSubmitDefensiveReview() {
        return this == BLUE;
    }
}
