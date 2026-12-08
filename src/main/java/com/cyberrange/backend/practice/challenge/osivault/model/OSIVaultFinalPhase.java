package com.cyberrange.backend.practice.challenge.osivault.model;

public enum OSIVaultFinalPhase {

    CROSS_LAYER_INTEGRITY(
            1,
            "Cross-Layer Integrity Verification",
            75
    ),

    FINAL_MESSAGE_RECONSTRUCTION(
            2,
            "Final Message Reconstruction",
            100
    ),

    VAULT_AUTHORIZATION(
            3,
            "Vault Authorization",
            125
    );

    private final int sequence;
    private final String displayName;
    private final int maxScore;

    OSIVaultFinalPhase(
            int sequence,
            String displayName,
            int maxScore
    ) {
        this.sequence = sequence;
        this.displayName = displayName;
        this.maxScore = maxScore;
    }

    public int getSequence() {
        return sequence;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMaxScore() {
        return maxScore;
    }
}
