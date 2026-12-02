
package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultData;
import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultRemediationData;
import com.cyberrange.backend.practice.challenge.eduvault.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class EduVaultSessionEngine {

    private final EduVaultEvidenceService evidenceService =
            new EduVaultEvidenceService();

    private final EduVaultInvestigationEngine investigationEngine =
            new EduVaultInvestigationEngine();

    private final EduVaultRemediationEngine remediationEngine =
            new EduVaultRemediationEngine();

    private final EduVaultValidationEngine validationEngine =
            new EduVaultValidationEngine();

    private final EduVaultRemediationAuditService auditService =
            new EduVaultRemediationAuditService();

    private final EduVaultScoringEngine scoringEngine =
            new EduVaultScoringEngine();

    // =========================================================
    // INITIALIZE
    // =========================================================

    public EduVaultSession initialize() {

        return EduVaultSession.initial();
    }

    // =========================================================
    // START SESSION
    // =========================================================

    public EduVaultSession start(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        if (session.isStarted()) {
            return session;
        }

        return EduVaultSession.started();
    }

    // =========================================================
    // COLLECT EVIDENCE
    // =========================================================

    public EduVaultSession collectEvidence(
            EduVaultSession session,
            int missionNumber,
            String tableName,
            long recordId,
            String observation
    ) {

        requireActive(session);

        requireMissionNumber(missionNumber);

        List<EduVaultEvidence> evidence =
                evidenceService.collect(
                        session.evidence(),
                        missionNumber,
                        tableName,
                        recordId,
                        observation
                );

        return updateEvidence(
                session,
                missionNumber,
                evidence
        );
    }

    // =========================================================
    // REMOVE EVIDENCE
    // =========================================================

    public EduVaultSession removeEvidence(
            EduVaultSession session,
            String evidenceId
    ) {

        requireActive(session);

        EduVaultEvidence target =
                session.evidence()
                        .stream()
                        .filter(item ->
                                item.evidenceId()
                                        .equals(evidenceId)
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Evidence not found."
                                )
                        );

        List<EduVaultEvidence> evidence =
                evidenceService.remove(
                        session.evidence(),
                        evidenceId
                );

        return updateEvidence(
                session,
                target.missionNumber(),
                evidence
        );
    }

    // =========================================================
    // EVIDENCE CHANGE INVALIDATION
    // =========================================================

    private EduVaultSession updateEvidence(
            EduVaultSession session,
            int missionNumber,
            List<EduVaultEvidence> evidence
    ) {

        investigationEngine.investigate(
                missionNumber,
                evidence
        );

        List<EduVaultRemediationState> states =
                remediationEngine.resetMission(
                        session.remediationStates(),
                        missionNumber
                );

        List<EduVaultRemediationAudit> audit =
                auditService.recordChanges(
                        session.remediationAudit(),
                        session.remediationStates(),
                        states,
                        "RESET"
                );

        return replace(
                session,
                evidence,
                states,
                audit,
                invalidateMission(
                        session.verifiedMissions(),
                        missionNumber
                ),
                session.revealedHints()
        );
    }

    // =========================================================
    // INVESTIGATE MISSION
    // =========================================================

    public EduVaultInvestigationResult investigate(
            EduVaultSession session,
            int missionNumber
    ) {

        Objects.requireNonNull(session);

        requireMissionNumber(missionNumber);

        return investigationEngine.investigate(
                missionNumber,
                session.evidence()
        );
    }

    // =========================================================
    // INVESTIGATE ALL MISSIONS
    // =========================================================

    public List<EduVaultInvestigationResult> investigateAll(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        return investigationEngine.investigateAll(
                session.evidence()
        );
    }

    // =========================================================
    // APPLY REMEDIATION
    // =========================================================

    public EduVaultSession applyRemediation(
            EduVaultSession session,
            String actionCode
    ) {

        requireActive(session);

        var action =
                EduVaultRemediationData.requireAction(
                        actionCode
                );

        List<EduVaultRemediationState> states =
                remediationEngine.apply(
                        session.remediationStates(),
                        session.evidence(),
                        actionCode
                );

        List<EduVaultRemediationAudit> audit =
                auditService.recordChanges(
                        session.remediationAudit(),
                        session.remediationStates(),
                        states,
                        "APPLY"
                );

        return replace(
                session,
                session.evidence(),
                states,
                audit,
                invalidateMission(
                        session.verifiedMissions(),
                        action.missionNumber()
                ),
                session.revealedHints()
        );
    }

    // =========================================================
    // REVERT REMEDIATION
    // =========================================================

    public EduVaultSession revertRemediation(
            EduVaultSession session,
            String actionCode
    ) {

        requireActive(session);

        var action =
                EduVaultRemediationData.requireAction(
                        actionCode
                );

        List<EduVaultRemediationState> states =
                remediationEngine.revert(
                        session.remediationStates(),
                        actionCode
                );

        List<EduVaultRemediationAudit> audit =
                auditService.recordChanges(
                        session.remediationAudit(),
                        session.remediationStates(),
                        states,
                        "REVERT"
                );

        return replace(
                session,
                session.evidence(),
                states,
                audit,
                invalidateMission(
                        session.verifiedMissions(),
                        action.missionNumber()
                ),
                session.revealedHints()
        );
    }

    // =========================================================
    // VALIDATE MISSION
    // =========================================================

    public EduVaultSession validateMission(
            EduVaultSession session,
            int missionNumber
    ) {

        requireActive(session);

        requireMissionNumber(missionNumber);

        EduVaultInvestigationResult investigation =
                investigate(
                        session,
                        missionNumber
                );

        if (!investigation.investigationCompleted()) {

            throw new IllegalStateException(
                    "Mission investigation is incomplete."
            );
        }

        if (!remediationEngine.allApplied(
                session.remediationStates(),
                missionNumber
        )) {

            throw new IllegalStateException(
                    "All mission remediation controls "
                            + "must be applied."
            );
        }

        // Avoid unnecessary changes when the mission
        // has already passed all validation controls.

        if (scoringEngine.isMissionEligible(
                session,
                missionNumber
        )) {

            return session;
        }

        List<EduVaultRemediationState> states =
                validationEngine.validateAndUpdate(
                        missionNumber,
                        session.evidence(),
                        session.remediationStates()
                );

        List<EduVaultRemediationAudit> audit =
                auditService.recordChanges(
                        session.remediationAudit(),
                        session.remediationStates(),
                        states,
                        "VALIDATE"
                );

        return replace(
                session,
                session.evidence(),
                states,
                audit,
                invalidateMission(
                        session.verifiedMissions(),
                        missionNumber
                ),
                session.revealedHints()
        );
    }

    // =========================================================
    // GET MISSION VALIDATION RESULT
    // =========================================================

    public EduVaultValidationResult getValidationResult(
            EduVaultSession session,
            int missionNumber
    ) {

        Objects.requireNonNull(session);

        requireMissionNumber(missionNumber);

        return validationEngine.validateMission(
                missionNumber,
                session.evidence(),
                session.remediationStates()
        );
    }

    // =========================================================
    // GET ALL VALIDATION RESULTS
    // =========================================================

    public List<EduVaultValidationResult> getValidationResults(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        return validationEngine.validateAll(
                session.evidence(),
                session.remediationStates()
        );
    }

    // =========================================================
    // MISSION VERIFICATION ELIGIBILITY
    // =========================================================

    public boolean isMissionEligible(
            EduVaultSession session,
            int missionNumber
    ) {

        Objects.requireNonNull(session);

        requireMissionNumber(missionNumber);

        return session.isActive()
                && scoringEngine.isMissionEligible(
                session,
                missionNumber
        );
    }

    // =========================================================
    // CONFIRM VERIFIED MISSION
    // INTERNAL USE ONLY
    // =========================================================

    EduVaultSession confirmVerifiedMission(
            EduVaultSession session,
            int missionNumber
    ) {

        requireActive(session);

        requireMissionNumber(missionNumber);

        if (!isMissionEligible(
                session,
                missionNumber
        )) {

            throw new IllegalStateException(
                    "Mission verification requirements "
                            + "are not satisfied."
            );
        }

        if (session.isMissionVerified(
                missionNumber
        )) {

            return session;
        }

        List<Integer> verifiedMissions =
                new ArrayList<>(
                        session.verifiedMissions()
                );

        verifiedMissions.add(missionNumber);

        verifiedMissions.sort(
                Integer::compareTo
        );

        return replace(
                session,
                session.evidence(),
                session.remediationStates(),
                session.remediationAudit(),
                verifiedMissions,
                session.revealedHints()
        );
    }

    // =========================================================
    // REVEAL HINT
    // =========================================================

    public EduVaultSession revealHint(
            EduVaultSession session,
            int hintNumber
    ) {

        requireActive(session);

        if (hintNumber < 1
                || hintNumber > EduVaultData.TOTAL_HINTS) {

            throw new IllegalArgumentException(
                    "Invalid hint number."
            );
        }

        if (session.isHintRevealed(hintNumber)) {

            return session;
        }

        if (hintNumber
                != session.revealedHintCount() + 1) {

            throw new IllegalStateException(
                    "Hints must be revealed in order."
            );
        }

        List<Integer> hints =
                new ArrayList<>(
                        session.revealedHints()
                );

        hints.add(hintNumber);

        return replace(
                session,
                session.evidence(),
                session.remediationStates(),
                session.remediationAudit(),
                session.verifiedMissions(),
                hints
        );
    }

    // =========================================================
    // RESET MISSION
    // =========================================================

    public EduVaultSession resetMission(
            EduVaultSession session,
            int missionNumber
    ) {

        requireActive(session);

        requireMissionNumber(missionNumber);

        List<EduVaultEvidence> evidence =
                session.evidence()
                        .stream()
                        .filter(item ->
                                item.missionNumber()
                                        != missionNumber
                        )
                        .toList();

        List<EduVaultRemediationState> states =
                remediationEngine.resetMission(
                        session.remediationStates(),
                        missionNumber
                );

        List<EduVaultRemediationAudit> audit =
                auditService.recordChanges(
                        session.remediationAudit(),
                        session.remediationStates(),
                        states,
                        "RESET"
                );

        return replace(
                session,
                evidence,
                states,
                audit,
                invalidateMission(
                        session.verifiedMissions(),
                        missionNumber
                ),
                session.revealedHints()
        );
    }

    // =========================================================
    // CALCULATE SCORE
    // =========================================================

    public EduVaultScoreResult calculateScore(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        return scoringEngine.calculate(session);
    }

    // =========================================================
    // INVESTIGATION PROGRESS
    // =========================================================

    public int investigationProgress(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        return investigationEngine.overallProgress(
                session.evidence()
        );
    }

    // =========================================================
    // REMEDIATION PROGRESS
    // =========================================================

    public int remediationProgress(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        int total =
                session.remediationStates().size();

        if (total == 0) {

            return 0;
        }

        return (int) (
                session.appliedRemediationCount()
                        * 100 / total
        );
    }

    // =========================================================
    // VALIDATION PROGRESS
    // =========================================================

    public int validationProgress(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        int total =
                session.remediationStates().size();

        if (total == 0) {

            return 0;
        }

        long confirmedControls = 0;

        for (EduVaultValidationResult result
                : getValidationResults(session)) {

            for (EduVaultValidationCheck check
                    : result.checks()) {

                if (!check.passed()) {
                    continue;
                }

                boolean confirmed =
                        session.remediationStates()
                                .stream()
                                .anyMatch(state ->
                                        state.missionNumber()
                                                == result.missionNumber()
                                                && state.actionCode()
                                                .equals(check.actionCode())
                                                && state.isValidated()
                                );

                if (confirmed) {

                    confirmedControls++;
                }
            }
        }

        return (int) (
                confirmedControls * 100 / total
        );
    }

    // =========================================================
    // VERIFIED MISSION PROGRESS
    // =========================================================

    public int verifiedMissionProgress(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        return (int) (
                scoringEngine.verifiedMissionCount(session)
                        * 100
                        / EduVaultData.TOTAL_MISSIONS
        );
    }

    // =========================================================
    // LAB COMPLETION ELIGIBILITY
    // =========================================================

    public boolean isCompletionEligible(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        return session.isActive()
                && scoringEngine.isLabEligibleForCompletion(
                session
        );
    }

    // =========================================================
    // COMPLETE SESSION
    // =========================================================

    public EduVaultSession complete(
            EduVaultSession session
    ) {

        requireActive(session);

        if (!isCompletionEligible(session)) {

            throw new IllegalStateException(
                    "EduVault completion requirements "
                            + "are not satisfied."
            );
        }

        return new EduVaultSession(

                session.schemaVersion(),

                EduVaultSessionStage.COMPLETED,

                session.evidence(),

                session.remediationStates(),

                session.remediationAudit(),

                session.verifiedMissions(),

                session.revealedHints(),

                Math.incrementExact(
                        session.revision()
                )
        );
    }

    // =========================================================
    // SESSION INTEGRITY VALIDATION
    // =========================================================

    public void validateIntegrity(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        remediationEngine.validateStates(
                session.remediationStates()
        );

        investigationEngine.investigateAll(
                session.evidence()
        );

        for (Integer missionNumber
                : session.verifiedMissions()) {

            if (!scoringEngine.isMissionEligible(
                    session,
                    missionNumber
            )) {

                throw new IllegalStateException(
                        "Verified mission is no longer valid: "
                                + missionNumber
                );
            }
        }

        for (EduVaultRemediationAudit entry
                : session.remediationAudit()) {

            var action =
                    EduVaultRemediationData.requireAction(
                            entry.actionCode()
                    );

            if (action.missionNumber()
                    != entry.missionNumber()) {

                throw new IllegalStateException(
                        "Remediation audit mission mismatch."
                );
            }
        }

        EduVaultScoreResult score =
                scoringEngine.calculate(session);

        if (score.totalScore().signum() < 0
                || score.totalScore().compareTo(
                EduVaultData.MAX_SCORE
        ) > 0) {

            throw new IllegalStateException(
                    "Invalid session score."
            );
        }

        if (session.isCompleted()
                && !scoringEngine.isLabEligibleForCompletion(
                session
        )) {

            throw new IllegalStateException(
                    "Completed session has invalid mission state."
            );
        }
    }

    // =========================================================
    // REVISION CONTROL
    // =========================================================

    public void requireRevision(
            EduVaultSession session,
            long revision
    ) {

        Objects.requireNonNull(session);

        if (revision < 0
                || session.revision() != revision) {

            throw new IllegalStateException(
                    "Session has changed. "
                            + "Refresh and try again."
            );
        }
    }

    // =========================================================
    // INVALIDATE VERIFIED MISSION
    // =========================================================

    private List<Integer> invalidateMission(
            List<Integer> verifiedMissions,
            int missionNumber
    ) {

        return verifiedMissions.stream()
                .filter(number ->
                        number != missionNumber
                )
                .toList();
    }

    // =========================================================
    // REPLACE SESSION
    // =========================================================

    private EduVaultSession replace(
            EduVaultSession session,
            List<EduVaultEvidence> evidence,
            List<EduVaultRemediationState> states,
            List<EduVaultRemediationAudit> audit,
            List<Integer> verifiedMissions,
            List<Integer> revealedHints
    ) {

        EduVaultSession updatedSession =
                new EduVaultSession(

                        session.schemaVersion(),

                        session.stage(),

                        evidence,

                        states,

                        audit,

                        verifiedMissions,

                        revealedHints,

                        Math.incrementExact(
                                session.revision()
                        )
                );

        validateIntegrity(updatedSession);

        return updatedSession;
    }

    // =========================================================
    // REQUIRE ACTIVE SESSION
    // =========================================================

    private void requireActive(
            EduVaultSession session
    ) {

        Objects.requireNonNull(session);

        if (!session.isActive()) {

            throw new IllegalStateException(
                    "EduVault session is not active."
            );
        }
    }

    // =========================================================
    // REQUIRE MISSION NUMBER
    // =========================================================

    private void requireMissionNumber(
            int missionNumber
    ) {

        if (missionNumber < 1
                || missionNumber > EduVaultData.TOTAL_MISSIONS) {

            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }
    }
}
