package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultInvestigationRules;
import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultMissionData;
import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultVirtualDatabase;

import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultEvidence;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultFinding;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultInvestigationResult;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultMissionProgress;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultMission;

import com.cyberrange.backend.practice.challenge.eduvault.model.SecurityAuditing.AuditLog;
import com.cyberrange.backend.practice.challenge.eduvault.model.SecurityAuditing.SecurityAlert;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public final class EduVaultInvestigationEngine {

    private static final int MAX_EVIDENCE_PER_MISSION = 100;

    private final EduVaultDatabaseExplorer explorer =
            new EduVaultDatabaseExplorer();

    // =========================================================
    // INVESTIGATE MISSION
    // =========================================================

    public EduVaultInvestigationResult investigate(
            int missionNumber,
            List<EduVaultEvidence> evidence
    ) {

        Objects.requireNonNull(
                evidence,
                "Evidence is required."
        );

        EduVaultMission mission =
                EduVaultMissionData.findByNumber(missionNumber)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Unknown mission."
                                )
                        );

        var rule = EduVaultInvestigationRules
                .requireRule(missionNumber);

        List<EduVaultEvidence> missionEvidence =
                evidence.stream()
                        .map(item ->
                                Objects.requireNonNull(
                                        item,
                                        "Evidence item is required."
                                )
                        )
                        .filter(item ->
                                item.missionNumber() == missionNumber
                        )
                        .toList();

        validateEvidence(mission, missionEvidence);

        var dataset = EduVaultVirtualDatabase.dataset();

        // =====================================================
        // MATCH SECURITY ALERTS
        // =====================================================

        List<SecurityAlert> matchingAlerts =
                dataset.securityAlerts()
                        .stream()
                        .filter(alert ->
                                dataset.auditLogs()
                                        .stream()
                                        .anyMatch(log ->
                                                EduVaultEvidenceCorrelationPolicy
                                                        .matchesReview(
                                                                missionNumber,
                                                                alert,
                                                                log
                                                        )
                                        )
                        )
                        .toList();

        // =====================================================
        // COLLECTED ALERT EVIDENCE
        // =====================================================

        List<EduVaultEvidence> alertEvidence =
                missionEvidence.stream()
                        .filter(item ->
                                "security_alerts"
                                        .equals(item.tableName())
                        )
                        .filter(item ->
                                matchingAlerts.stream()
                                        .anyMatch(alert ->
                                                alert.alertId()
                                                        == item.recordId()
                                        )
                        )
                        .toList();

        Set<Long> collectedAlertIds =
                new HashSet<>();

        alertEvidence.forEach(item ->
                collectedAlertIds.add(item.recordId())
        );

        // =====================================================
        // CORRELATED AUDIT LOGS
        // =====================================================

        List<AuditLog> matchingLogs =
                dataset.auditLogs()
                        .stream()
                        .filter(log ->
                                matchingAlerts.stream()
                                        .filter(alert ->
                                                collectedAlertIds.contains(
                                                        alert.alertId()
                                                )
                                        )
                                        .anyMatch(alert ->
                                                EduVaultEvidenceCorrelationPolicy
                                                        .matchesReview(
                                                                missionNumber,
                                                                alert,
                                                                log
                                                        )
                                        )
                        )
                        .toList();

        // =====================================================
        // COLLECTED AUDIT EVIDENCE
        // =====================================================

        List<EduVaultEvidence> auditEvidence =
                missionEvidence.stream()
                        .filter(item ->
                                "audit_logs"
                                        .equals(item.tableName())
                        )
                        .filter(item ->
                                matchingLogs.stream()
                                        .anyMatch(log ->
                                                log.logId()
                                                        == item.recordId()
                                        )
                        )
                        .toList();

        // =====================================================
        // BUILD INVESTIGATION FINDINGS
        // =====================================================

        List<EduVaultFinding> findings =
                new ArrayList<>();

        findings.add(
                createFinding(
                        "EV-CHECK-ALERT",
                        "Security Alert Review",
                        "Collect the relevant security review alert.",
                        alertEvidence
                )
        );

        findings.add(
                createFinding(
                        "EV-CHECK-AUDIT",
                        "Audit Source Review",
                        "Collect the audit event correlated with "
                                + "the selected security alert.",
                        auditEvidence
                )
        );

        // =====================================================
        // SUPPORTING EVIDENCE CORRELATION
        // =====================================================

        for (String tableName : rule.supportingTables()) {

            List<EduVaultEvidence> supportingEvidence =
                    missionEvidence.stream()
                            .filter(item ->
                                    tableName.equals(
                                            item.tableName()
                                    )
                            )
                            .filter(item ->
                                    EduVaultEvidenceCorrelationPolicy
                                            .isRelevant(
                                                    missionNumber,
                                                    item
                                            )
                            )
                            .toList();

            findings.add(
                    createFinding(
                            "EV-CHECK-" + tableName.toUpperCase(
                                    Locale.ROOT
                            ),
                            "Supporting Document Review",
                            "Collect relevant review material from "
                                    + tableName + ".",
                            supportingEvidence
                    )
            );
        }

        // =====================================================
        // CALCULATE INVESTIGATION RESULT
        // =====================================================

        int passedChecks = (int) findings.stream()
                .filter(EduVaultFinding::satisfied)
                .count();

        boolean completed =
                !findings.isEmpty()
                        && passedChecks == findings.size();

        return new EduVaultInvestigationResult(
                missionNumber,
                mission.missionCode(),
                mission.title(),
                findings.size(),
                passedChecks,
                missionEvidence.size(),
                completed,
                findings
        );
    }

    // =========================================================
    // ALL MISSIONS
    // =========================================================

    public List<EduVaultInvestigationResult> investigateAll(
            List<EduVaultEvidence> evidence
    ) {

        Objects.requireNonNull(
                evidence,
                "Evidence is required."
        );

        return EduVaultMissionData.missions()
                .stream()
                .map(mission ->
                        investigate(
                                mission.missionNumber(),
                                evidence
                        )
                )
                .toList();
    }

    // =========================================================
    // MISSION PROGRESS
    // =========================================================

    public List<EduVaultMissionProgress> missionProgress(
            List<EduVaultEvidence> evidence
    ) {

        return investigateAll(evidence)
                .stream()
                .map(result -> {

                    String status;

                    if (result.investigationCompleted()) {

                        status = "INVESTIGATION_COMPLETED";

                    } else if (result.evidenceCount() > 0) {

                        status = "IN_PROGRESS";

                    } else {

                        status = "NOT_STARTED";
                    }

                    return new EduVaultMissionProgress(
                            result.missionNumber(),
                            result.missionCode(),
                            result.missionTitle(),
                            status,
                            result.evidenceCount(),
                            result.totalChecks(),
                            result.passedChecks(),
                            result.progressPercentage(),
                            result.investigationCompleted()
                    );
                })
                .toList();
    }

    // =========================================================
    // OVERALL INVESTIGATION PROGRESS
    // =========================================================

    public int overallProgress(
            List<EduVaultEvidence> evidence
    ) {

        var results = investigateAll(evidence);

        int totalChecks = results.stream()
                .mapToInt(
                        EduVaultInvestigationResult::totalChecks
                )
                .sum();

        int passedChecks = results.stream()
                .mapToInt(
                        EduVaultInvestigationResult::passedChecks
                )
                .sum();

        return totalChecks == 0
                ? 0
                : passedChecks * 100 / totalChecks;
    }

    // =========================================================
    // ALL INVESTIGATIONS COMPLETED
    // =========================================================

    public boolean allInvestigationsCompleted(
            List<EduVaultEvidence> evidence
    ) {

        var results = investigateAll(evidence);

        return !results.isEmpty()
                && results.stream()
                .allMatch(
                        EduVaultInvestigationResult
                                ::investigationCompleted
                );
    }

    // =========================================================
    // VALIDATE EVIDENCE
    // =========================================================

    private void validateEvidence(
            EduVaultMission mission,
            List<EduVaultEvidence> evidence
    ) {

        if (evidence.size() > MAX_EVIDENCE_PER_MISSION) {

            throw new IllegalArgumentException(
                    "Mission evidence limit exceeded."
            );
        }

        Set<String> references = new HashSet<>();

        for (EduVaultEvidence item : evidence) {

            Objects.requireNonNull(
                    item,
                    "Evidence item is required."
            );

            // -------------------------------------------------
            // MISSION OWNERSHIP
            // -------------------------------------------------

            if (item.missionNumber()
                    != mission.missionNumber()) {

                throw new IllegalArgumentException(
                        "Evidence belongs to another mission."
                );
            }

            // -------------------------------------------------
            // RELATED TABLE VALIDATION
            // -------------------------------------------------

            if (!mission.relatedTables()
                    .contains(item.tableName())) {

                throw new IllegalArgumentException(
                        "Evidence table is unrelated to mission."
                );
            }

            // -------------------------------------------------
            // RECORD ID VALIDATION
            // -------------------------------------------------

            if (item.recordId() <= 0) {

                throw new IllegalArgumentException(
                        "Invalid evidence record ID."
                );
            }

            // -------------------------------------------------
            // DETERMINISTIC EVIDENCE REFERENCE
            // -------------------------------------------------

            String expectedId =
                    "EV-EVIDENCE-"
                            + mission.missionNumber()
                            + "-"
                            + item.tableName()
                            + "-"
                            + item.recordId();

            if (!expectedId.equals(item.evidenceId())) {

                throw new IllegalArgumentException(
                        "Invalid evidence reference."
                );
            }

            // -------------------------------------------------
            // DUPLICATE EVIDENCE VALIDATION
            // -------------------------------------------------

            if (!references.add(expectedId)) {

                throw new IllegalArgumentException(
                        "Duplicate evidence reference."
                );
            }

            // -------------------------------------------------
            // RECORD EXISTENCE VALIDATION
            // -------------------------------------------------

            explorer.findRecord(
                            item.tableName(),
                            item.recordId()
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Evidence record does not exist."
                            )
                    );
        }
    }

    // =========================================================
    // CREATE INVESTIGATION FINDING
    // =========================================================

    private EduVaultFinding createFinding(
            String code,
            String title,
            String description,
            List<EduVaultEvidence> evidence
    ) {

        return new EduVaultFinding(
                code,
                title,
                description,
                !evidence.isEmpty(),
                evidence.stream()
                        .map(EduVaultEvidence::evidenceId)
                        .toList()
        );
    }
}
