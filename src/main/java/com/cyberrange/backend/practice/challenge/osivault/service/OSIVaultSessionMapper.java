package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;
import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse.*;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalResponses.FinalPhaseProgressView;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalResponses.FinalVaultStatusResponse;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class OSIVaultSessionMapper {

    private final OSIVaultScoringEngine scoringEngine;

    private final OSIVaultFinalQueryService finalQueryService;

    public OSIVaultSessionMapper(
            OSIVaultScoringEngine scoringEngine,
            OSIVaultFinalQueryService finalQueryService
    ) {

        this.scoringEngine =
                Objects.requireNonNull(scoringEngine);

        this.finalQueryService =
                Objects.requireNonNull(finalQueryService);
    }

    // ==================================================
    // BUILD SESSION RESPONSE
    // ==================================================

    public OSIVaultSessionResponse toResponse(
            PracticeLabAttempt attempt,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(
                session,
                "OSIVault session is required."
        );

        Long attemptId =
                attempt == null
                        ? null
                        : attempt.getId();

        List<MissionView> missions =
                buildMissionViews(session);

        List<LayerView> layers =
                buildLayerViews(session);

        // Build the authoritative public Final Vault state.

        FinalVaultStatusResponse finalVault =
                finalQueryService.buildStatus(
                        attemptId,
                        session
                );

        // Preserve the existing frontend response contract.

        List<FinalPhaseView> finalPhases =
                buildFinalPhaseViews(finalVault);

        String currentMissionId =
                resolveCurrentMissionId(session);

        return new OSIVaultSessionResponse(

                attemptId,

                attempt == null
                        ? "NOT_STARTED"
                        : attempt.getStatus(),

                session.revision(),

                session.totalScore(),

                OSIVaultData.MAX_SCORE,

                session.completedMissions(),

                OSIVaultData.TOTAL_MISSIONS,

                session.layerKeys().size(),

                OSIVaultData.TOTAL_LAYERS,

                currentMissionId,

                session.finalChallengeUnlocked(),

                session.completed(),

                attempt == null
                        ? null
                        : attempt.getStartedAt(),

                attempt == null
                        ? null
                        : attempt.getCompletedAt(),

                missions,

                layers,

                session.layerKeys(),

                finalPhases,

                finalVault
        );
    }

    // ==================================================
    // RESOLVE CURRENT MISSION
    // ==================================================

    private String resolveCurrentMissionId(
            OSIVaultSession session
    ) {

        if (session.completed()) {

            return null;
        }

        return OSIVaultMissionData.all()
                .stream()
                .filter(mission -> {

                    OSIVaultMissionProgress progress =
                            session.requireMission(
                                    mission.id()
                            );

                    return !progress.completed()
                            && progress.status()
                            != OSIVaultMissionStatus.LOCKED;
                })
                .map(OSIVaultMission::id)
                .findFirst()
                .orElse(null);
    }

    // ==================================================
    // BUILD MISSION PROGRESS VIEWS
    // ==================================================

    private List<MissionView> buildMissionViews(
            OSIVaultSession session
    ) {

        List<MissionView> result =
                new ArrayList<>();

        for (OSIVaultMission mission :
                OSIVaultMissionData.all()) {

            OSIVaultMissionProgress progress =
                    session.requireMission(
                            mission.id()
                    );

            result.add(
                    new MissionView(

                            mission.id(),

                            mission.layer().getNumber(),

                            mission.sequence(),

                            mission.title(),

                            mission.type().name(),

                            progress.status().name(),

                            progress.attempts(),

                            progress.hintsUsed(),

                            score(mission.maxScore()),

                            score(progress.hintPenalty()),

                            scoringEngine.calculateAwardedScore(
                                    mission.maxScore(),
                                    progress.hintsUsed()
                            ),

                            score(progress.awardedScore())
                    )
            );
        }

        return List.copyOf(result);
    }

    // ==================================================
    // BUILD LAYER PROGRESS VIEWS
    // ==================================================

    private List<LayerView> buildLayerViews(
            OSIVaultSession session
    ) {

        List<LayerView> result =
                new ArrayList<>();

        for (OSIVaultLayerProgress progress :
                session.layerProgress()) {

            OSIVaultLayer layer =
                    OSIVaultLayer.fromNumber(
                            progress.layerNumber()
                    );

            result.add(
                    new LayerView(

                            layer.getNumber(),

                            layer.getDisplayName(),

                            layer.getChapterName(),

                            progress.completedMissions(),

                            3,

                            score(progress.awardedScore()),

                            score(progress.maxScore()),

                            progress.keyRecovered(),

                            progress.completed()
                    )
            );
        }

        return List.copyOf(result);
    }

    // ==================================================
    // BUILD BACKWARD-COMPATIBLE FINAL PHASE VIEWS
    // ==================================================

    private List<FinalPhaseView> buildFinalPhaseViews(
            FinalVaultStatusResponse finalVault
    ) {

        List<FinalPhaseView> result =
                new ArrayList<>();

        for (FinalPhaseProgressView phase :
                finalVault.phases()) {

            result.add(
                    new FinalPhaseView(

                            phase.phase().name(),

                            phase.sequence(),

                            phase.title(),

                            phase.status(),

                            phase.attempts(),

                            phase.hintsUsed(),

                            phase.maxScore(),

                            phase.hintPenalty(),

                            phase.availableScore(),

                            phase.awardedScore()
                    )
            );
        }

        return List.copyOf(result);
    }

    // ==================================================
    // SCORE CONVERSION
    // ==================================================

    private BigDecimal score(int value) {

        return BigDecimal.valueOf(value)
                .setScale(2);
    }
}
