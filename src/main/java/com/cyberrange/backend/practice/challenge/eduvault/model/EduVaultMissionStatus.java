package com.cyberrange.backend.practice.challenge.eduvault.model;

public enum EduVaultMissionStatus {

    NOT_STARTED,

    INVESTIGATING,

    EVIDENCE_COLLECTED,

    REMEDIATION_REQUIRED,

    VALIDATED,

    COMPLETED;

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isValidated() {
        return this == VALIDATED
                || this == COMPLETED;
    }
}
