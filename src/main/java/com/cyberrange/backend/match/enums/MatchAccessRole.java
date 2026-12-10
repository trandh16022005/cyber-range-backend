package com.cyberrange.backend.match.enums;

public enum MatchAccessRole {

    ADMIN,
    INSTRUCTOR,
    RED,
    BLUE,
    WHITE_OBSERVER;

    public boolean canManage() {
        return this == ADMIN
                || this == INSTRUCTOR;
    }

    public boolean canDelete() {
        return this == ADMIN;
    }

    public boolean canObserve() {
        return canManage()
                || this == WHITE_OBSERVER;
    }
}
