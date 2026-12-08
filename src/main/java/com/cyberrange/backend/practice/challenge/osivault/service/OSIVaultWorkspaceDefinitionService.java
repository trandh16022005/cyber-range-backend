package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;
import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultWorkspaceResponse;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultWorkspaceResponse.*;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class OSIVaultWorkspaceDefinitionService {

    private final OSIVaultAttemptService attemptService;

    public OSIVaultWorkspaceDefinitionService(
            OSIVaultAttemptService attemptService
    ) {
        this.attemptService = attemptService;
    }

    public OSIVaultWorkspaceResponse getWorkspace(
            Long userId
    ) {

        // Validate student and published lab.
        attemptService.getCurrentAttempt(userId);

        return new OSIVaultWorkspaceResponse(

                OSIVaultData.LAB_SLUG,
                OSIVaultData.WORKSPACE_TYPE,
                OSIVaultData.WORKSPACE_VERSION,

                OSIVaultData.CHALLENGE_NAME,
                OSIVaultData.SUBTITLE,

                "Security Fundamentals",
                "ADVANCED",
                "SIMULATION",

                OSIVaultData.OPERATION,
                OSIVaultData.ORGANIZATION,
                OSIVaultData.STATION,
                OSIVaultData.YEAR,

                OSIVaultData.BRIEFING,
                OSIVaultData.OBJECTIVES,

                OSIVaultData.TOTAL_LAYERS,
                OSIVaultData.TOTAL_MISSIONS,
                OSIVaultData.TOTAL_FINAL_PHASES,

                OSIVaultData.MAX_SCORE,

                OSIVaultData.ESTIMATED_MINUTES,
                false,
                true,

                buildLayers(),
                buildHints(),
                buildFinalVault()
        );
    }

    private List<LayerDefinition> buildLayers() {

        return Arrays.stream(
                OSIVaultLayer.values()
        ).map(layer -> {

            List<MissionDefinition> missions =
                    OSIVaultMissionData.byLayer(layer)
                            .stream()
                            .map(this::toMissionDefinition)
                            .toList();

            int maxScore =
                    OSIVaultMissionData.byLayer(layer)
                            .stream()
                            .mapToInt(OSIVaultMission::maxScore)
                            .sum();

            return new LayerDefinition(

                    layer.getNumber(),

                    layer.getDisplayName(),

                    layer.getChapterName(),

                    missions.size(),

                    score(maxScore),

                    missions
            );

        }).toList();
    }

    private MissionDefinition toMissionDefinition(
            OSIVaultMission mission
    ) {

        return new MissionDefinition(

                mission.id(),

                mission.sequence(),

                mission.title(),

                mission.description(),

                mission.type().name(),

                mission.toolId(),

                score(mission.maxScore())
        );
    }

    private List<HintDefinition> buildHints() {

        return Arrays.stream(
                OSIVaultHintLevel.values()
        ).map(level ->
                new HintDefinition(

                        level.getLevel(),

                        level.getDisplayName(),

                        level.getPenaltyPercent(),

                        OSIVaultData
                                .cumulativeHintPenaltyPercent(
                                        level.getLevel()
                                )
                )
        ).toList();
    }

    private FinalVaultDefinition buildFinalVault() {

        List<FinalPhaseDefinition> phases =
                Arrays.stream(
                        OSIVaultFinalPhase.values()
                ).map(phase ->
                        new FinalPhaseDefinition(

                                phase.name(),

                                phase.getSequence(),

                                phase.getDisplayName(),

                                score(phase.getMaxScore())
                        )
                ).toList();

        BigDecimal maxScore =
                phases.stream()
                        .map(FinalPhaseDefinition::maxScore)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        return new FinalVaultDefinition(

                OSIVaultData.SUBTITLE,

                OSIVaultData.TOTAL_MISSIONS,

                OSIVaultData.TOTAL_LAYERS,

                maxScore,

                phases
        );
    }

    private BigDecimal score(int value) {

        return BigDecimal.valueOf(value)
                .setScale(2);
    }
}
