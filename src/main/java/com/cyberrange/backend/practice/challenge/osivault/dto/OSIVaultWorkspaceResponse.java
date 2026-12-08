package com.cyberrange.backend.practice.challenge.osivault.dto;

import java.math.BigDecimal;
import java.util.List;

public record OSIVaultWorkspaceResponse(

        String labSlug,
        String workspaceType,
        int workspaceVersion,

        String title,
        String subtitle,

        String category,
        String difficulty,
        String labType,

        String operation,
        String organization,
        String station,
        int year,

        String briefing,
        List<String> objectives,

        int totalLayers,
        int totalMissions,
        int totalFinalPhases,

        BigDecimal maxScore,

        int estimatedMinutes,
        boolean timeLimitEnabled,
        boolean resetSupported,

        List<LayerDefinition> layers,

        List<HintDefinition> hints,

        FinalVaultDefinition finalVault

) {

    public record LayerDefinition(

            int layerNumber,
            String layerName,
            String chapterName,

            int totalMissions,
            BigDecimal maxScore,

            List<MissionDefinition> missions

    ) {
    }

    public record MissionDefinition(

            String missionId,
            int sequence,

            String title,
            String description,
            String type,
            String toolId,

            BigDecimal maxScore

    ) {
    }

    public record HintDefinition(

            int level,
            String title,

            int penaltyPercent,
            int cumulativePenaltyPercent

    ) {
    }

    public record FinalVaultDefinition(

            String title,

            int requiredCompletedMissions,
            int requiredLayerKeys,

            BigDecimal maxScore,

            List<FinalPhaseDefinition> phases

    ) {
    }

    public record FinalPhaseDefinition(

            String phaseId,
            int sequence,

            String title,

            BigDecimal maxScore

    ) {
    }
}
