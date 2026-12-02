package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultMissionData;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultEvidence;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultMission;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class EduVaultEvidenceService {

    private static final int MAX_EVIDENCE_PER_MISSION = 100;

    private final EduVaultDatabaseExplorer explorer;

    public EduVaultEvidenceService() {

        this(new EduVaultDatabaseExplorer());
    }

    public EduVaultEvidenceService(
            EduVaultDatabaseExplorer explorer
    ) {

        this.explorer = Objects.requireNonNull(explorer);
    }

    // =========================================================
    // COLLECT EVIDENCE
    // =========================================================

    public List<EduVaultEvidence> collect(
            List<EduVaultEvidence> existingEvidence,
            int missionNumber,
            String tableName,
            long recordId,
            String observation
    ) {

        Objects.requireNonNull(
                existingEvidence,
                "existingEvidence"
        );

        EduVaultMission mission =
                requireMission(missionNumber);

        if (!mission.relatedTables().contains(tableName)) {

            throw new IllegalArgumentException(
                    "Table is not related to this mission."
            );
        }

        if (observation == null
                || observation.isBlank()
                || observation.strip().length() > 2000) {

            throw new IllegalArgumentException(
                    "Observation must contain 1-2000 characters."
            );
        }

        explorer.findRecord(tableName, recordId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Virtual record not found."
                        )
                );

        String evidenceId = createEvidenceId(
                missionNumber,
                tableName,
                recordId
        );

        boolean duplicate = existingEvidence.stream()
                .anyMatch(evidence ->
                        evidence.evidenceId()
                                .equals(evidenceId)
                );

        if (duplicate) {

            throw new IllegalStateException(
                    "Evidence has already been collected."
            );
        }

        long missionEvidenceCount = existingEvidence.stream()
                .filter(evidence ->
                        evidence.missionNumber()
                                == missionNumber
                )
                .count();

        if (missionEvidenceCount
                >= MAX_EVIDENCE_PER_MISSION) {

            throw new IllegalStateException(
                    "Mission evidence limit reached."
            );
        }

        EduVaultEvidence evidence =
                new EduVaultEvidence(
                        evidenceId,
                        missionNumber,
                        tableName,
                        recordId,
                        observation.strip(),
                        Instant.now()
                );

        List<EduVaultEvidence> updated =
                new ArrayList<>(existingEvidence);

        updated.add(evidence);

        return List.copyOf(updated);
    }

    // =========================================================
    // REMOVE EVIDENCE
    // =========================================================

    public List<EduVaultEvidence> remove(
            List<EduVaultEvidence> existingEvidence,
            String evidenceId
    ) {

        Objects.requireNonNull(existingEvidence);

        if (evidenceId == null || evidenceId.isBlank()) {

            throw new IllegalArgumentException(
                    "Evidence ID is required."
            );
        }

        boolean exists = existingEvidence.stream()
                .anyMatch(evidence ->
                        evidence.evidenceId()
                                .equals(evidenceId)
                );

        if (!exists) {

            throw new IllegalArgumentException(
                    "Evidence not found."
            );
        }

        return existingEvidence.stream()
                .filter(evidence ->
                        !evidence.evidenceId()
                                .equals(evidenceId)
                )
                .toList();
    }

    // =========================================================
    // EVIDENCE QUERIES
    // =========================================================

    public List<EduVaultEvidence> findByMission(
            List<EduVaultEvidence> evidence,
            int missionNumber
    ) {

        requireMission(missionNumber);

        return evidence.stream()
                .filter(item ->
                        item.missionNumber()
                                == missionNumber
                )
                .toList();
    }

    public long countByMission(
            List<EduVaultEvidence> evidence,
            int missionNumber
    ) {

        return findByMission(
                evidence,
                missionNumber
        ).size();
    }

    public boolean containsReference(
            List<EduVaultEvidence> evidence,
            int missionNumber,
            String tableName,
            long recordId
    ) {

        String evidenceId = createEvidenceId(
                missionNumber,
                tableName,
                recordId
        );

        return evidence.stream()
                .anyMatch(item ->
                        item.evidenceId().equals(evidenceId)
                );
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private EduVaultMission requireMission(
            int missionNumber
    ) {

        return EduVaultMissionData
                .findByNumber(missionNumber)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown mission."
                        )
                );
    }

    private String createEvidenceId(
            int missionNumber,
            String tableName,
            long recordId
    ) {

        return "EV-EVIDENCE-"
                + missionNumber
                + "-"
                + tableName
                + "-"
                + recordId;
    }
}
