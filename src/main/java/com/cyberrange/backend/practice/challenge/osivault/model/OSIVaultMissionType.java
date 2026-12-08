package com.cyberrange.backend.practice.challenge.osivault.model;

public enum OSIVaultMissionType {

    INVESTIGATION(20),
    ANALYSIS(30),
    RECONSTRUCTION(50);

    private final int maxScore;

    OSIVaultMissionType(int maxScore) {
        this.maxScore = maxScore;
    }

    public int getMaxScore() {
        return maxScore;
    }
}
