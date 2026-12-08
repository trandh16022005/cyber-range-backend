package com.cyberrange.backend.practice.challenge.osivault.data;

import java.math.BigDecimal;
import java.util.List;

public final class OSIVaultData {

    private OSIVaultData() {
    }

    public static final String LAB_SLUG = "osivault";

    public static final String WORKSPACE_TYPE = "OSIVAULT";

    public static final int WORKSPACE_VERSION = 1;

    public static final int DATASET_VERSION = 1;

    public static final String CHALLENGE_NAME =
            "OSIVault - The Last Signal";

    public static final String SUBTITLE =
            "Beyond the Seven Layers";

    public static final String OPERATION =
            "Operation Last Signal";

    public static final String ORGANIZATION =
            "AETHER Research Corporation";

    public static final String STATION = "NEXUS-07";

    public static final int YEAR = 2048;

    public static final int TOTAL_LAYERS = 7;

    public static final int TOTAL_MISSIONS = 21;

    public static final int TOTAL_FINAL_PHASES = 3;

    public static final int MAX_HINTS = 3;

    public static final int ESTIMATED_MINUTES = 135;

    public static final BigDecimal MAX_SCORE =
            new BigDecimal("1000.00");

    public static final List<Integer> HINT_PENALTIES =
            List.of(10, 20, 30);

    public static final String BRIEFING = """
            YEAR 2048 — NEXUS-07 RESEARCH STATION

            AETHER Research Corporation has lost contact
            with its remote research station.

            A fragmented transmission remains inside
            the station's archived communication system.

            Your assignment as a Network Recovery Specialist
            is to reconstruct the transmission by investigating
            seven interconnected communication layers.

            Every recovered artifact becomes the foundation
            of the next investigation.

            Recover seven Layer Keys, verify the integrity
            of the transmission and unlock OSIVault.

            All resources are fictional educational datasets.
            No external network access is required.
            """;

    public static final List<String> OBJECTIVES = List.of(
            "Understand the responsibilities of all seven OSI layers.",
            "Analyze synthetic communication artifacts.",
            "Distinguish signals, frames, packets and segments.",
            "Reconstruct a fictional communication session.",
            "Identify data representation and encoding formats.",
            "Recover and verify an application message.",
            "Understand cross-layer dependencies.",
            "Complete the final integrity verification challenge."
    );

    public static int hintPenaltyPercent(int hintLevel) {

        if (hintLevel < 1 || hintLevel > MAX_HINTS) {
            throw new IllegalArgumentException(
                    "Invalid hint level."
            );
        }

        return HINT_PENALTIES.get(hintLevel - 1);
    }

    public static int cumulativeHintPenaltyPercent(
            int hintsUsed
    ) {

        if (hintsUsed < 0 || hintsUsed > MAX_HINTS) {
            throw new IllegalArgumentException(
                    "Invalid hint count."
            );
        }

        return HINT_PENALTIES.stream()
                .limit(hintsUsed)
                .mapToInt(Integer::intValue)
                .sum();
    }
}
