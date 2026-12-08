package com.cyberrange.backend.practice.challenge.osivault.model;

public enum OSIVaultHintLevel {

    CONCEPT(1, 10, "Concept Hint"),
    DIRECTION(2, 20, "Direction Hint"),
    GUIDED(3, 30, "Guided Hint");

    private final int level;

    private final int penaltyPercent;

    private final String displayName;

    OSIVaultHintLevel(
            int level,
            int penaltyPercent,
            String displayName
    ) {
        this.level = level;
        this.penaltyPercent = penaltyPercent;
        this.displayName = displayName;
    }

    public int getLevel() {
        return level;
    }

    public int getPenaltyPercent() {
        return penaltyPercent;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static OSIVaultHintLevel fromLevel(int level) {

        for (OSIVaultHintLevel value : values()) {

            if (value.level == level) {
                return value;
            }
        }

        throw new IllegalArgumentException(
                "Invalid hint level: " + level
        );
    }
}
