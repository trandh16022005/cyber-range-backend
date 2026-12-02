package com.cyberrange.backend.practice.challenge.eduvault.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class EduVaultResponses {

    private EduVaultResponses() {
    }

    public record WorkspaceResponse(
            String labSlug,
            String categorySlug,
            String workspaceType,
            int workspaceVersion,
            String challengeName,
            String universityName,
            String systemName,
            String databaseName,
            String databaseEngine,
            String academicYear,
            String currentSemester,
            String difficulty,
            int estimatedMinutes,
            int totalMissions,
            int totalHints,
            int totalTables,
            int totalRecords,
            BigDecimal maxScore,
            boolean simulated
    ) {
    }

    public record MissionResponse(
            int missionNumber,
            String missionType,
            String missionCode,
            String title,
            String description,
            String objective,
            String severity,
            List<String> relatedTables,
            List<String> investigationObjectives,
            List<String> validationObjectives
    ) {
    }

    public record EvidenceResponse(
            String evidenceId,
            int missionNumber,
            String tableName,
            long recordId,
            String observation,
            Instant collectedAt
    ) {
    }

    public record RemediationStateResponse(
            String actionCode,
            int missionNumber,
            String remediationType,
            String status,
            Instant appliedAt,
            Instant validatedAt
    ) {
    }

    public record AuditResponse(
            String auditId,
            int missionNumber,
            String actionCode,
            String operation,
            String previousStatus,
            String newStatus,
            Instant occurredAt
    ) {
    }

    public record MissionScoreResponse(
            int missionNumber,
            String missionTitle,
            BigDecimal investigationScore,
            BigDecimal remediationScore,
            BigDecimal validationScore,
            BigDecimal flagScore,
            BigDecimal totalScore,
            BigDecimal maxScore,
            boolean fullScore
    ) {
    }

    public record ScoreResponse(
            BigDecimal totalScore,
            BigDecimal maxScore,
            int progressPercentage,
            boolean fullScore,
            List<MissionScoreResponse> missionScores
    ) {
    }

    public record HintResponse(
            int hintNumber,
            int missionNumber,
            String title,
            String content
    ) {
    }

    public record SessionResponse(
            Long attemptId,
            String attemptStatus,
            String stage,
            long revision,
            boolean started,
            boolean active,
            boolean completed,
            int evidenceCount,
            long appliedRemediationCount,
            long validatedRemediationCount,
            int verifiedMissionCount,
            int revealedHintCount,
            List<Integer> verifiedMissions,
            List<Integer> revealedHints,
            List<HintResponse> unlockedHints,
            List<EvidenceResponse> evidence,
            List<RemediationStateResponse> remediationStates,
            List<AuditResponse> remediationAudit,
            ScoreResponse score
    ) {
    }

    public record FlagIssueResponse(
            int missionNumber,
            String flag
    ) {
    }

    public record FlagSubmissionResponse(
            boolean successful,
            String message,
            SessionResponse session
    ) {
    }
}