package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultRemediationData;
import com.cyberrange.backend.practice.challenge.eduvault.model.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class EduVaultRemediationEngine {

    private final EduVaultInvestigationEngine investigationEngine =
            new EduVaultInvestigationEngine();

    // =========================================================
    // INITIAL STATE
    // =========================================================

    public List<EduVaultRemediationState> initialize() {

        return EduVaultRemediationData.actions()
                .stream()
                .map(this::initialState)
                .toList();
    }

    private EduVaultRemediationState initialState(
            EduVaultRemediationAction action
    ) {

        return new EduVaultRemediationState(
                action.actionCode(),
                action.missionNumber(),
                action.remediationType(),
                EduVaultRemediationStatus.NOT_APPLIED,
                null,
                null
        );
    }

    // =========================================================
    // APPLY REMEDIATION
    // =========================================================

    public List<EduVaultRemediationState> apply(
            List<EduVaultRemediationState> states,
            List<EduVaultEvidence> evidence,
            String actionCode
    ) {

        validateStates(states);

        var action = EduVaultRemediationData
                .requireAction(actionCode);

        var investigation = investigationEngine.investigate(
                action.missionNumber(),
                evidence
        );

        if (!investigation.investigationCompleted()) {

            throw new IllegalStateException(
                    "Investigation must be completed before remediation."
            );
        }

        var current = requireState(states, actionCode);

        if (current.isApplied()) {

            throw new IllegalStateException(
                    "Remediation has already been applied."
            );
        }

        var updated = new EduVaultRemediationState(
                action.actionCode(),
                action.missionNumber(),
                action.remediationType(),
                EduVaultRemediationStatus.APPLIED,
                Instant.now(),
                null
        );

        return replace(states, updated);
    }

    // =========================================================
    // REVERT REMEDIATION
    // =========================================================

    public List<EduVaultRemediationState> revert(
            List<EduVaultRemediationState> states,
            String actionCode
    ) {

        validateStates(states);

        var action = EduVaultRemediationData
                .requireAction(actionCode);

        var current = requireState(states, actionCode);

        if (!current.isApplied()) {

            throw new IllegalStateException(
                    "Remediation has not been applied."
            );
        }

        return replace(
                states,
                initialState(action)
        );
    }

    // =========================================================
    // RESET
    // =========================================================

    public List<EduVaultRemediationState> resetMission(
            List<EduVaultRemediationState> states,
            int missionNumber
    ) {

        validateStates(states);

        EduVaultRemediationData.actionsForMission(
                missionNumber
        );

        return states.stream()
                .map(state -> {

                    if (state.missionNumber() != missionNumber) {
                        return state;
                    }

                    return initialState(
                            EduVaultRemediationData.requireAction(
                                    state.actionCode()
                            )
                    );
                })
                .toList();
    }

    public List<EduVaultRemediationState> resetAll() {

        return initialize();
    }

    // =========================================================
    // QUERIES
    // =========================================================

    public List<EduVaultRemediationState> findByMission(
            List<EduVaultRemediationState> states,
            int missionNumber
    ) {

        validateStates(states);

        EduVaultRemediationData.actionsForMission(
                missionNumber
        );

        return states.stream()
                .filter(state ->
                        state.missionNumber() == missionNumber
                )
                .toList();
    }

    public EduVaultRemediationState requireState(
            List<EduVaultRemediationState> states,
            String actionCode
    ) {

        EduVaultRemediationData.requireAction(actionCode);

        return states.stream()
                .filter(state ->
                        state.actionCode().equals(actionCode)
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Remediation state not found."
                        )
                );
    }

    public long appliedCount(
            List<EduVaultRemediationState> states,
            int missionNumber
    ) {

        return findByMission(states, missionNumber)
                .stream()
                .filter(EduVaultRemediationState::isApplied)
                .count();
    }

    public boolean allApplied(
            List<EduVaultRemediationState> states,
            int missionNumber
    ) {

        return appliedCount(states, missionNumber) == 4;
    }

    public int progressPercentage(
            List<EduVaultRemediationState> states,
            int missionNumber
    ) {

        return (int) (
                appliedCount(states, missionNumber) * 100 / 4
        );
    }

    // =========================================================
    // STATE VALIDATION
    // =========================================================

    public void validateStates(
            List<EduVaultRemediationState> states
    ) {

        Objects.requireNonNull(states);

        if (states.size()
                != EduVaultRemediationData.totalActions()) {

            throw new IllegalArgumentException(
                    "Invalid remediation state count."
            );
        }

        Set<String> codes = new HashSet<>();

        for (var state : states) {

            Objects.requireNonNull(state);

            var action = EduVaultRemediationData
                    .requireAction(state.actionCode());

            if (!codes.add(state.actionCode())) {

                throw new IllegalArgumentException(
                        "Duplicate remediation state."
                );
            }

            if (state.missionNumber()
                    != action.missionNumber()) {

                throw new IllegalArgumentException(
                        "Remediation mission mismatch."
                );
            }

            if (state.remediationType()
                    != action.remediationType()) {

                throw new IllegalArgumentException(
                        "Remediation type mismatch."
                );
            }
        }
    }

    private List<EduVaultRemediationState> replace(
            List<EduVaultRemediationState> states,
            EduVaultRemediationState updated
    ) {

        return states.stream()
                .map(state ->
                        state.actionCode()
                                .equals(updated.actionCode())
                                ? updated
                                : state
                )
                .toList();
    }
}
