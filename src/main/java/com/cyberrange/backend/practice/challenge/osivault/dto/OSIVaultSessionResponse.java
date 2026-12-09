package com.cyberrange.backend.practice.challenge.osivault.dto;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalResponses.FinalVaultStatusResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record OSIVaultSessionResponse(

        Long attemptId,
        String status,
        long revision,

        BigDecimal totalScore,
        BigDecimal maxScore,

        int completedMissions,
        int totalMissions,

        int recoveredLayerKeys,
        int totalLayers,

        String currentMissionId,

        boolean finalChallengeUnlocked,
        boolean completed,

        Instant startedAt,
        Instant completedAt,

        List<MissionView> missions,
        List<LayerView> layers,
        Map<Integer, String> layerKeys,
        List<FinalPhaseView> finalPhases,

        FinalVaultStatusResponse finalVault

) {

    // ==================================================
    // MISSION PROGRESS
    // ==================================================

    public record MissionView(

            String missionId,
            int layerNumber,
            int sequence,
            String title,
            String type,
            String status,

            int attempts,
            int hintsUsed,

            BigDecimal maxScore,
            BigDecimal hintPenalty,
            BigDecimal availableScore,
            BigDecimal awardedScore

    ) {
    }

    // ==================================================
    // LAYER PROGRESS
    // ==================================================

    public record LayerView(

            int layerNumber,
            String layerName,
            String chapterName,

            int completedMissions,
            int totalMissions,

            BigDecimal awardedScore,
            BigDecimal maxScore,

            boolean keyRecovered,
            boolean completed

    ) {
    }

    // ==================================================
    // LEGACY FINAL PHASE PROGRESS
    // ==================================================

    public record FinalPhaseView(

            String phaseId,
            int sequence,
            String title,

            String status,

            int attempts,
            int hintsUsed,

            BigDecimal maxScore,
            BigDecimal hintPenalty,
            BigDecimal availableScore,
            BigDecimal awardedScore

    ) {
    }
}
