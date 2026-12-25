package com.cyberrange.backend.practice.challenge.tlsvault.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultSession;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.MissionStatus;

@Component
public class TLSVaultSessionMapper {

    private final TLSVaultHintEngine hints;
    private final TLSVaultMissionKeyEngine keys;

    public TLSVaultSessionMapper(
            TLSVaultHintEngine hints,
            TLSVaultMissionKeyEngine keys
    ) {
        this.hints = hints;
        this.keys = keys;
    }

    public Map<String, Object> toResponse(
            PracticeLabAttempt attempt,
            TLSVaultSession session
    ) {
        var state = session.state();
        var dataset = session.dataset();

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("attemptId", attempt.getId());
        response.put("status", attempt.getStatus());
        response.put("revision", state.revision());
        response.put("incidentId", dataset.incidentId());
        response.put("totalScore", state.totalScore());
        response.put("maxScore", 100);
        response.put("totalMissions", 3);
        response.put("completedMissions", state.completedMissions());
        response.put("completed", state.completed());
        response.put("simulated", true);
        response.put("theme", "LIGHT");
        response.put("startedAt", attempt.getStartedAt());
        response.put("completedAt", attempt.getCompletedAt());

        List<Map<String, Object>> missions =
                new ArrayList<>();

        for (var progress : state.missions()) {

            var mission = progress.mission();

            Map<String, Object> item =
                    new LinkedHashMap<>();

            item.put("mission", mission.name());
            item.put("status", progress.status().name());
            item.put("maxScore", mission.maxScore());
            item.put("awardedScore", progress.awardedScore());
            item.put("attempts", progress.attempts());
            item.put("hintPenalty", progress.hintPenalty());
            item.put("hintsUsed", progress.hintsUsed());

            List<Map<String, Object>> revealedHints =
                    new ArrayList<>();

            for (int level = 1; level <= 3; level++) {
                if ((progress.hintMask()
                        & (1 << (level - 1))) != 0) {

                    revealedHints.add(Map.of(
                            "level", level,
                            "penalty", hints.penalty(level),
                            "text", hints.getHint(mission, level)
                    ));
                }
            }

            item.put("revealedHints", revealedHints);

            boolean completed =
                    progress.status() == MissionStatus.COMPLETED;

            item.put(
                    "missionKey",
                    completed
                        ? keys.missionKey(state, mission)
                        : null
            );

            if (progress.status() != MissionStatus.LOCKED) {

                Map<String, Object> content =
                        new LinkedHashMap<>();

                switch (mission) {

                    case HTTPS_ANALYSIS -> {
                        content.put(
                                "connections",
                                dataset.connections()
                        );
                    }

                    case CRYPTOGRAPHIC_RECOVERY -> {
                        content.put("rsa", dataset.rsa());
                        content.put("envelope", dataset.envelope());
                        content.put(
                                "trustedDigest",
                                dataset.trustedDigest()
                        );
                    }

                    case SECURE_COMMUNICATION -> {
                        content.put(
                                "certificates",
                                dataset.certificates()
                        );
                    }
                }

                item.put("content", content);

            } else {
                item.put("content", null);
            }

            missions.add(item);
        }

        response.put("missions", missions);

        response.put(
                "recoveredMissionKeys",
                state.completedMissions()
        );

        response.put(
                "finalFlag",
                state.completed()
                    ? keys.finalFlag(state)
                    : null
        );

        return response;
    }
}
