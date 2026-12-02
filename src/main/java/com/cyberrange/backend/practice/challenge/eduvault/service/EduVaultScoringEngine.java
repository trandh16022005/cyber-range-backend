
package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultData;
import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultMissionData;
import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultRemediationData;
import com.cyberrange.backend.practice.challenge.eduvault.model.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class EduVaultScoringEngine {

    private static final BigDecimal TEN =
            new BigDecimal("10.00");

    private static final BigDecimal FIVE =
            new BigDecimal("5.00");

    private static final BigDecimal ZERO =
            new BigDecimal("0.00");

    private final EduVaultInvestigationEngine investigationEngine =
            new EduVaultInvestigationEngine();

    private final EduVaultValidationEngine validationEngine =
            new EduVaultValidationEngine();

    private final EduVaultRemediationEngine remediationEngine =
            new EduVaultRemediationEngine();

    // =========================================================
    // CALCULATE LAB SCORE
    // =========================================================

    public EduVaultScoreResult calculate(
            EduVaultSession session
    ) {

        Objects.requireNonNull(
                session,
                "Session is required."
        );

        remediationEngine.validateStates(
                session.remediationStates()
        );

        List<EduVaultMissionScore> scores =
                EduVaultMissionData.missions()
                        .stream()
                        .map(mission ->
                                calculateMission(
                                        session,
                                        mission.missionNumber()
                                )
                        )
                        .toList();

        EduVaultScoreResult result =
                new EduVaultScoreResult(scores);

        if (result.totalScore().signum() < 0
                || result.totalScore().compareTo(
                EduVaultData.MAX_SCORE
        ) > 0) {

            throw new IllegalStateException(
                    "Calculated lab score is outside "
                            + "the allowed range."
            );
        }

        return result;
    }

    // =========================================================
    // CALCULATE MISSION SCORE
    // =========================================================

    public EduVaultMissionScore calculateMission(
            EduVaultSession session,
            int missionNumber
    ) {

        Objects.requireNonNull(session);

        var mission =
                EduVaultMissionData.findByNumber(
                        missionNumber
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown mission."
                        )
                );

        remediationEngine.validateStates(
                session.remediationStates()
        );

        EduVaultInvestigationResult investigation =
                investigationEngine.investigate(
                        missionNumber,
                        session.evidence()
                );

        List<EduVaultRemediationState> states =
                missionStates(
                        session,
                        missionNumber
                );

        EduVaultValidationResult validation =
                validationEngine.validateMission(
                        missionNumber,
                        session.evidence(),
                        session.remediationStates()
                );

        BigDecimal validationMaximum =
                missionNumber == 3
                        ? FIVE
                        : TEN;

        // =====================================================
        // INVESTIGATION SCORE
        // =====================================================

        BigDecimal investigationScore =
                proportionalScore(
                        TEN,
                        investigation.passedChecks(),
                        investigation.totalChecks()
                );

        // =====================================================
        // REMEDIATION SCORE
        // =====================================================

        long appliedCount = states.stream()
                .filter(
                        EduVaultRemediationState::isApplied
                )
                .count();

        BigDecimal remediationScore =
                investigation.investigationCompleted()
                        ? proportionalScore(
                        TEN,
                        appliedCount,
                        states.size()
                )
                        : ZERO;

        // =====================================================
        // VALIDATION SCORE
        // =====================================================

        long validatedCount =
                countConfirmedValidationControls(
                        states,
                        validation
                );

        BigDecimal validationScore =
                investigation.investigationCompleted()
                        ? proportionalScore(
                        validationMaximum,
                        validatedCount,
                        states.size()
                )
                        : ZERO;

        // =====================================================
        // FLAG SCORE
        // =====================================================

        boolean eligibleForFlag =
                meetsMissionRequirements(
                        investigation,
                        states,
                        validation
                );

        BigDecimal flagScore =
                eligibleForFlag
                        && session.isMissionVerified(
                        missionNumber
                )
                        ? FIVE
                        : ZERO;

        // =====================================================
        // MAXIMUM MISSION SCORE
        // =====================================================

        BigDecimal maximum =
                TEN.add(TEN)
                        .add(validationMaximum)
                        .add(FIVE);

        return new EduVaultMissionScore(

                missionNumber,

                mission.title(),

                investigationScore,

                remediationScore,

                validationScore,

                flagScore,

                maximum
        );
    }

    // =========================================================
    // MISSION ELIGIBILITY
    // =========================================================

    public boolean isMissionEligible(
            EduVaultSession session,
            int missionNumber
    ) {

        Objects.requireNonNull(session);

        requireMissionNumber(missionNumber);

        if (!session.isStarted()) {

            return false;
        }

        remediationEngine.validateStates(
                session.remediationStates()
        );

        EduVaultInvestigationResult investigation =
                investigationEngine.investigate(
                        missionNumber,
                        session.evidence()
                );

        List<EduVaultRemediationState> states =
                missionStates(
                        session,
                        missionNumber
                );

        EduVaultValidationResult validation =
                validationEngine.validateMission(
                        missionNumber,
                        session.evidence(),
                        session.remediationStates()
                );

        return meetsMissionRequirements(
                investigation,
                states,
                validation
        );
    }

    // =========================================================
    // MISSION REQUIREMENTS
    // =========================================================

    private boolean meetsMissionRequirements(
            EduVaultInvestigationResult investigation,
            List<EduVaultRemediationState> states,
            EduVaultValidationResult validation
    ) {

        if (!investigation.investigationCompleted()) {

            return false;
        }

        if (!validation.validated()) {

            return false;
        }

        if (states.isEmpty()) {

            return false;
        }

        if (investigation.missionNumber()
                != validation.missionNumber()) {

            return false;
        }

        boolean allApplied =
                states.stream()
                        .allMatch(
                                EduVaultRemediationState::isApplied
                        );

        if (!allApplied) {

            return false;
        }

        boolean allValidated =
                states.stream()
                        .allMatch(
                                EduVaultRemediationState::isValidated
                        );

        if (!allValidated) {

            return false;
        }

        long confirmedControls =
                countConfirmedValidationControls(
                        states,
                        validation
                );

        return confirmedControls == states.size();
    }

    // =========================================================
    // CONFIRMED VALIDATION CONTROLS
    // =========================================================

    private long countConfirmedValidationControls(
            List<EduVaultRemediationState> states,
            EduVaultValidationResult validation
    ) {

        Objects.requireNonNull(states);
        Objects.requireNonNull(validation);

        Set<String> expectedActionCodes =
                new HashSet<>();

        for (EduVaultRemediationState state : states) {

            if (state.missionNumber()
                    != validation.missionNumber()) {

                throw new IllegalStateException(
                        "Remediation mission mismatch."
                );
            }

            if (!expectedActionCodes.add(
                    state.actionCode()
            )) {

                throw new IllegalStateException(
                        "Duplicate remediation action."
                );
            }
        }

        Set<String> checkedActionCodes =
                new HashSet<>();

        Set<String> passedActionCodes =
                new HashSet<>();

        for (EduVaultValidationCheck check
                : validation.checks()) {

            String actionCode =
                    check.actionCode();

            if (!expectedActionCodes.contains(
                    actionCode
            )) {

                throw new IllegalStateException(
                        "Unexpected validation action: "
                                + actionCode
                );
            }

            if (!checkedActionCodes.add(
                    actionCode
            )) {

                throw new IllegalStateException(
                        "Duplicate validation action: "
                                + actionCode
                );
            }

            if (check.passed()) {

                passedActionCodes.add(
                        actionCode
                );
            }
        }

        if (!checkedActionCodes.equals(
                expectedActionCodes
        )) {

            throw new IllegalStateException(
                    "Validation controls do not match "
                            + "mission remediation controls."
            );
        }

        return states.stream()

                .filter(
                        EduVaultRemediationState::isValidated
                )

                .filter(state ->
                        passedActionCodes.contains(
                                state.actionCode()
                        )
                )

                .count();
    }

    // =========================================================
    // MISSION REMEDIATION STATES
    // =========================================================

    private List<EduVaultRemediationState> missionStates(
            EduVaultSession session,
            int missionNumber
    ) {

        requireMissionNumber(missionNumber);

        List<EduVaultRemediationState> states =
                session.remediationStates()
                        .stream()
                        .filter(state ->
                                state.missionNumber()
                                        == missionNumber
                        )
                        .toList();

        int expectedCount =
                EduVaultRemediationData
                        .actionsForMission(missionNumber)
                        .size();

        if (expectedCount <= 0
                || states.size() != expectedCount) {

            throw new IllegalStateException(
                    "Invalid mission remediation state count."
            );
        }

        return states;
    }

    // =========================================================
    // LAB COMPLETION ELIGIBILITY
    // =========================================================

    public boolean isLabEligibleForCompletion(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        if (!session.isStarted()) {

            return false;
        }

        if (!session.allMissionsVerified()) {

            return false;
        }

        boolean allMissionsEligible =
                EduVaultMissionData.missions()
                        .stream()
                        .allMatch(mission ->
                                isMissionEligible(
                                        session,
                                        mission.missionNumber()
                                )
                        );

        if (!allMissionsEligible) {

            return false;
        }

        EduVaultScoreResult result =
                calculate(session);

        return result.fullScore()
                && result.totalScore().compareTo(
                EduVaultData.MAX_SCORE
        ) == 0;
    }

    // =========================================================
    // GET VERIFIED MISSION COUNT
    // =========================================================

    public long verifiedMissionCount(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        return EduVaultMissionData.missions()
                .stream()
                .filter(mission ->
                        session.isMissionVerified(
                                mission.missionNumber()
                        )
                )
                .filter(mission ->
                        isMissionEligible(
                                session,
                                mission.missionNumber()
                        )
                )
                .count();
    }

    // =========================================================
    // PROPORTIONAL SCORING
    // =========================================================

    private BigDecimal proportionalScore(
            BigDecimal maximum,
            long passed,
            long total
    ) {

        Objects.requireNonNull(maximum);

        if (maximum.signum() < 0) {

            throw new IllegalArgumentException(
                    "Maximum score cannot be negative."
            );
        }

        if (total < 0
                || passed < 0
                || passed > total) {

            throw new IllegalArgumentException(
                    "Invalid scoring counters."
            );
        }

        if (total == 0) {

            return ZERO;
        }

        return maximum
                .multiply(
                        BigDecimal.valueOf(passed)
                )
                .divide(
                        BigDecimal.valueOf(total),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    // =========================================================
    // MISSION NUMBER VALIDATION
    // =========================================================

    private void requireMissionNumber(
            int missionNumber
    ) {

        if (missionNumber < 1
                || missionNumber
                > EduVaultData.TOTAL_MISSIONS) {

            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }
    }
}
