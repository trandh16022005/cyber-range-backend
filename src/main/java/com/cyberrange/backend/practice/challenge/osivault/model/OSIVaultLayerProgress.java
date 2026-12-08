package com.cyberrange.backend.practice.challenge.osivault.model;

public record OSIVaultLayerProgress(
        int layerNumber,
        int completedMissions,
        int awardedScore,
        boolean keyRecovered
) {

    public OSIVaultLayerProgress {

        if (layerNumber < 1 || layerNumber > 7
                || completedMissions < 0
                || completedMissions > 3
                || awardedScore < 0
                || awardedScore > 100) {

            throw new IllegalArgumentException(
                    "Invalid layer progress."
            );
        }

        if (keyRecovered && completedMissions != 3) {
            throw new IllegalArgumentException(
                    "Layer key requires all missions to be completed."
            );
        }
    }

    public boolean completed() {
        return completedMissions == 3;
    }

    public int maxScore() {
        return 100;
    }
}
