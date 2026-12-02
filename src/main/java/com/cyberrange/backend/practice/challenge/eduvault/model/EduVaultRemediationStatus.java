package com.cyberrange.backend.practice.challenge.eduvault.model;

public enum EduVaultRemediationStatus {

    NOT_APPLIED,

    APPLIED,

    VALIDATED,

    VALIDATION_FAILED;

    public boolean isApplied() {
        return this != NOT_APPLIED;
    }

    public boolean isValidated() {
        return this == VALIDATED;
    }
}
