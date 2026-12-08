package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;
import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse.*;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class OSIVaultSessionMapper {

    private final OSIVaultScoringEngine scoringEngine;

    public OSIVaultSessionMapper(
            OSIVaultScoringEngine scoringEngine
    ) {
        this.scoringEngine = scoringEngine;
    }

    public OSIVaultSessionResponse toResponse(
            PracticeLabAttempt attempt,
            OSIVaultSession session
    ) {

        List<MissionView> missions =
                buildMissionViews(session);

        List<LayerView> layers =
                buildLayerViews(session);

        List<FinalPhaseView> finalPhases =
                buildFinalPhaseViews(session);

        String currentMissionId =
                OSIVaultMissionData.all()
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

        return new OSIVaultSessionResponse(

                attempt == null
                        ? null
                        : attempt.getId(),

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
                finalPhases
        );
    }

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

    private List<FinalPhaseView> buildFinalPhaseViews(
            OSIVaultSession session
    ) {

        List<FinalPhaseView> result =
                new ArrayList<>();

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            OSIVaultFinalPhaseProgress progress =
                    finalProgress.requirePhase(phase);

            String status;

            if (!session.finalChallengeUnlocked()) {

                status = "LOCKED";

            } else if (progress.completed()) {

                status = "COMPLETED";

            } else if (finalProgress.isAccessible(phase)) {

                status = progress.attempts() > 0
                        || progress.hintsUsed() > 0
                        ? "IN_PROGRESS"
                        : "AVAILABLE";

            } else {

                status = "LOCKED";
            }

            result.add(
                    new FinalPhaseView(

                            phase.name(),

                            phase.getSequence(),

                            phase.getDisplayName(),

                            status,

                            progress.attempts(),

                            progress.hintsUsed(),

                            score(phase.getMaxScore()),

                            progress.hintPenalty(),

                            progress.availableScore(),

                            progress.awardedScore()
                    )
            );
        }

        return List.copyOf(result);
    }

    private BigDecimal score(int value) {

        return BigDecimal.valueOf(value)
                .setScale(2);
    }
}
