package com.cyberrange.backend.practice.challenge.eduvault.model;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultData;
import com.cyberrange.backend.practice.challenge.eduvault.service.EduVaultRemediationEngine;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public record EduVaultSession(

        int schemaVersion,

        EduVaultSessionStage stage,

        List<EduVaultEvidence> evidence,

        List<EduVaultRemediationState> remediationStates,

        List<EduVaultRemediationAudit> remediationAudit,

        List<Integer> verifiedMissions,

        List<Integer> revealedHints,

        long revision

) {

    public static final int SCHEMA_VERSION = 1;

    public static final int MAX_EVIDENCE_ENTRIES = 300;

    public static final int MAX_AUDIT_ENTRIES = 10000;

    public EduVaultSession {

        Objects.requireNonNull(
                stage,
                "Session stage is required."
        );

        if (schemaVersion != SCHEMA_VERSION) {

            throw new IllegalArgumentException(
                    "Unsupported EduVault session version."
            );
        }

        if (revision < 0) {

            throw new IllegalArgumentException(
                    "Invalid session revision."
            );
        }

        evidence = List.copyOf(evidence);

        remediationStates =
                List.copyOf(remediationStates);

        remediationAudit =
                List.copyOf(remediationAudit);

        verifiedMissions =
                List.copyOf(verifiedMissions);

        revealedHints =
                List.copyOf(revealedHints);

        if (evidence.size() > MAX_EVIDENCE_ENTRIES) {

            throw new IllegalArgumentException(
                    "Session evidence limit exceeded."
            );
        }

        if (remediationAudit.size() > MAX_AUDIT_ENTRIES) {

            throw new IllegalArgumentException(
                    "Session audit limit exceeded."
            );
        }

        new EduVaultRemediationEngine()
                .validateStates(remediationStates);

        validateNumbers(
                verifiedMissions,
                EduVaultData.TOTAL_MISSIONS,
                "mission"
        );

        validateNumbers(
                revealedHints,
                EduVaultData.TOTAL_HINTS,
                "hint"
        );

        validateEvidenceReferences(evidence);

        validateAuditReferences(remediationAudit);

        if (stage == EduVaultSessionStage.NOT_STARTED) {

            if (revision != 0
                    || !evidence.isEmpty()
                    || !remediationAudit.isEmpty()
                    || !verifiedMissions.isEmpty()
                    || !revealedHints.isEmpty()
                    || remediationStates.stream()
                    .anyMatch(EduVaultRemediationState::isApplied)) {

                throw new IllegalArgumentException(
                        "Invalid initial session state."
                );
            }
        }

        if (stage == EduVaultSessionStage.COMPLETED
                && verifiedMissions.size()
                != EduVaultData.TOTAL_MISSIONS) {

            throw new IllegalArgumentException(
                    "Completed session requires all verified missions."
            );
        }
    }

    // =========================================================
    // INITIAL SESSION
    // =========================================================

    public static EduVaultSession initial() {

        return new EduVaultSession(

                SCHEMA_VERSION,

                EduVaultSessionStage.NOT_STARTED,

                List.of(),

                new EduVaultRemediationEngine()
                        .initialize(),

                List.of(),

                List.of(),

                List.of(),

                0
        );
    }

    // =========================================================
    // START SESSION
    // =========================================================

    public static EduVaultSession started() {

        return new EduVaultSession(

                SCHEMA_VERSION,

                EduVaultSessionStage.IN_PROGRESS,

                List.of(),

                new EduVaultRemediationEngine()
                        .initialize(),

                List.of(),

                List.of(),

                List.of(),

                0
        );
    }

    // =========================================================
    // SESSION STATUS
    // =========================================================

    public boolean isStarted() {

        return stage.isStarted();
    }

    public boolean isActive() {

        return stage.isActive();
    }

    public boolean isCompleted() {

        return stage.isCompleted();
    }

    // =========================================================
    // MISSION STATUS
    // =========================================================

    public boolean isMissionVerified(
            int missionNumber
    ) {

        requireMissionNumber(missionNumber);

        return verifiedMissions.contains(
                missionNumber
        );
    }

    public int verifiedMissionCount() {

        return verifiedMissions.size();
    }

    public boolean allMissionsVerified() {

        return verifiedMissionCount()
                == EduVaultData.TOTAL_MISSIONS;
    }

    // =========================================================
    // HINT STATUS
    // =========================================================

    public boolean isHintRevealed(
            int hintNumber
    ) {

        if (hintNumber < 1
                || hintNumber > EduVaultData.TOTAL_HINTS) {

            throw new IllegalArgumentException(
                    "Invalid hint number."
            );
        }

        return revealedHints.contains(
                hintNumber
        );
    }

    public int revealedHintCount() {

        return revealedHints.size();
    }

    // =========================================================
    // SESSION STATISTICS
    // =========================================================

    public int evidenceCount() {

        return evidence.size();
    }

    public long evidenceCount(
            int missionNumber
    ) {

        requireMissionNumber(missionNumber);

        return evidence.stream()
                .filter(item ->
                        item.missionNumber()
                                == missionNumber
                )
                .count();
    }

    public int auditCount() {

        return remediationAudit.size();
    }

    public long auditCount(
            int missionNumber
    ) {

        requireMissionNumber(missionNumber);

        return remediationAudit.stream()
                .filter(item ->
                        item.missionNumber()
                                == missionNumber
                )
                .count();
    }

    public long appliedRemediationCount() {

        return remediationStates.stream()
                .filter(EduVaultRemediationState::isApplied)
                .count();
    }

    public long validatedRemediationCount() {

        return remediationStates.stream()
                .filter(EduVaultRemediationState::isValidated)
                .count();
    }

    // =========================================================
    // INTERNAL VALIDATION
    // =========================================================

    private static void requireMissionNumber(
            int missionNumber
    ) {

        if (missionNumber < 1
                || missionNumber > EduVaultData.TOTAL_MISSIONS) {

            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }
    }

    private static void validateNumbers(
            List<Integer> numbers,
            int maximum,
            String type
    ) {

        if (numbers.size() > maximum) {

            throw new IllegalArgumentException(
                    "Invalid " + type + " count."
            );
        }

        var uniqueNumbers =
                new HashSet<Integer>();

        for (Integer number : numbers) {

            if (number == null
                    || number < 1
                    || number > maximum) {

                throw new IllegalArgumentException(
                        "Invalid " + type + " number."
                );
            }

            if (!uniqueNumbers.add(number)) {

                throw new IllegalArgumentException(
                        "Duplicate " + type + " number."
                );
            }
        }
    }

    private static void validateEvidenceReferences(
            List<EduVaultEvidence> evidence
    ) {

        var references =
                new HashSet<String>();

        for (EduVaultEvidence item : evidence) {

            requireMissionNumber(
                    item.missionNumber()
            );

            String expectedId =
                    "EV-EVIDENCE-"
                            + item.missionNumber()
                            + "-"
                            + item.tableName()
                            + "-"
                            + item.recordId();

            if (!expectedId.equals(
                    item.evidenceId()
            )) {

                throw new IllegalArgumentException(
                        "Invalid session evidence reference."
                );
            }

            if (!references.add(
                    item.evidenceId()
            )) {

                throw new IllegalArgumentException(
                        "Duplicate session evidence."
                );
            }
        }

        for (int missionNumber = 1;
             missionNumber <= EduVaultData.TOTAL_MISSIONS;
             missionNumber++) {

            final int currentMission =
                    missionNumber;

            long count = evidence.stream()
                    .filter(item ->
                            item.missionNumber()
                                    == currentMission
                    )
                    .count();

            if (count > 100) {

                throw new IllegalArgumentException(
                        "Mission evidence limit exceeded."
                );
            }
        }
    }

    private static void validateAuditReferences(
            List<EduVaultRemediationAudit> entries
    ) {

        var references =
                new HashSet<String>();

        for (EduVaultRemediationAudit entry : entries) {

            requireMissionNumber(
                    entry.missionNumber()
            );

            if (!references.add(
                    entry.auditId()
            )) {

                throw new IllegalArgumentException(
                        "Duplicate remediation audit reference."
                );
            }
        }
    }
}
