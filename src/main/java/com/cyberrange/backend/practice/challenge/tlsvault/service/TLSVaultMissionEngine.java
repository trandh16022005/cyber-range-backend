package com.cyberrange.backend.practice.challenge.tlsvault.service;

import java.util.ArrayList;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.Mission;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.MissionProgress;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.MissionStatus;

@Component
public class TLSVaultMissionEngine {

    public TLSVaultAttemptState submit(
            TLSVaultAttemptState state,
            Mission mission,
            boolean correct
    ) {
        MissionProgress current = requireActive(state, mission);

        var missions = new ArrayList<>(state.missions());

        missions.set(mission.ordinal(), new MissionProgress(
                mission,
                correct
                    ? MissionStatus.COMPLETED
                    : MissionStatus.IN_PROGRESS,
                Math.incrementExact(current.attempts()),
                current.hintMask()
        ));

        int next = mission.ordinal() + 1;

        if (correct && next < missions.size()) {
            missions.set(next, new MissionProgress(
                    Mission.values()[next],
                    MissionStatus.AVAILABLE,
                    0,
                    0
            ));
        }

        return new TLSVaultAttemptState(
                state.schemaVersion(),
                state.datasetId(),
                Math.incrementExact(state.revision()),
                missions
        );
    }

    public TLSVaultAttemptState useHint(
            TLSVaultAttemptState state,
            Mission mission,
            int level
    ) {
        if (level < 1 || level > 3) {
            throw new IllegalArgumentException("Invalid hint level.");
        }

        MissionProgress current = requireActive(state, mission);

        int bit = 1 << (level - 1);

        if ((current.hintMask() & bit) != 0) {
            return state;
        }

        int prerequisites = bit - 1;

        if ((current.hintMask() & prerequisites)
                != prerequisites) {
            throw new IllegalStateException(
                    "Unlock earlier hints first."
            );
        }

        var missions = new ArrayList<>(state.missions());

        missions.set(mission.ordinal(), new MissionProgress(
                mission,
                MissionStatus.IN_PROGRESS,
                current.attempts(),
                current.hintMask() | bit
        ));

        return new TLSVaultAttemptState(
                state.schemaVersion(),
                state.datasetId(),
                Math.incrementExact(state.revision()),
                missions
        );
    }

    private MissionProgress requireActive(
            TLSVaultAttemptState state,
            Mission mission
    ) {
        Objects.requireNonNull(state);
        Objects.requireNonNull(mission);

        MissionProgress progress =
                state.missions().get(mission.ordinal());

        if (progress.status() == MissionStatus.LOCKED
                || progress.status() == MissionStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Mission is not active."
            );
        }

        return progress;
    }
}
