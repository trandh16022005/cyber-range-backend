package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.dto.EduVaultResponses.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.*;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultHintData;
import org.springframework.stereotype.Component;

@Component
public class EduVaultSessionMapper {

    public SessionResponse toResponse(
            EduVaultService.SessionSnapshot snapshot
    ) {

        EduVaultSession session = snapshot.session();

        return new SessionResponse(
                snapshot.attemptId(),
                snapshot.attemptStatus(),
                session.stage().name(),
                session.revision(),
                session.isStarted(),
                session.isActive(),
                session.isCompleted(),
                session.evidenceCount(),
                session.appliedRemediationCount(),
                session.validatedRemediationCount(),
                session.verifiedMissionCount(),
                session.revealedHintCount(),
                session.verifiedMissions(),
                session.revealedHints(),
                EduVaultHintData.revealedHints(
                        session.revealedHints()
                )
                        .stream()
                        .map(hint -> new HintResponse(
                                hint.hintNumber(),
                                hint.missionNumber(),
                                hint.title(),
                                hint.content()
                        ))
                        .toList(),
                session.evidence()
                        .stream()
                        .map(this::toEvidenceResponse)
                        .toList(),
                session.remediationStates()
                        .stream()
                        .map(this::toRemediationResponse)
                        .toList(),
                session.remediationAudit()
                        .stream()
                        .map(this::toAuditResponse)
                        .toList(),
                toScoreResponse(snapshot.score())
        );
    }

    public EvidenceResponse toEvidenceResponse(
            EduVaultEvidence evidence
    ) {

        return new EvidenceResponse(
                evidence.evidenceId(),
                evidence.missionNumber(),
                evidence.tableName(),
                evidence.recordId(),
                evidence.observation(),
                evidence.collectedAt()
        );
    }

    public RemediationStateResponse toRemediationResponse(
            EduVaultRemediationState state
    ) {

        return new RemediationStateResponse(
                state.actionCode(),
                state.missionNumber(),
                state.remediationType().name(),
                state.status().name(),
                state.appliedAt(),
                state.validatedAt()
        );
    }

    public AuditResponse toAuditResponse(
            EduVaultRemediationAudit audit
    ) {

        return new AuditResponse(
                audit.auditId(),
                audit.missionNumber(),
                audit.actionCode(),
                audit.operation(),
                audit.previousStatus().name(),
                audit.newStatus().name(),
                audit.occurredAt()
        );
    }

    public MissionScoreResponse toMissionScoreResponse(
            EduVaultMissionScore score
    ) {

        return new MissionScoreResponse(
                score.missionNumber(),
                score.missionTitle(),
                score.investigationScore(),
                score.remediationScore(),
                score.validationScore(),
                score.flagScore(),
                score.totalScore(),
                score.maxScore(),
                score.fullScore()
        );
    }

    public ScoreResponse toScoreResponse(
            EduVaultScoreResult score
    ) {

        return new ScoreResponse(
                score.totalScore(),
                score.maxScore(),
                score.progressPercentage(),
                score.fullScore(),
                score.missionScores()
                        .stream()
                        .map(this::toMissionScoreResponse)
                        .toList()
        );
    }

    public FlagSubmissionResponse toFlagResponse(
            EduVaultService.FlagSubmissionResult result
    ) {

        return new FlagSubmissionResponse(
                result.successful(),
                result.message(),
                toResponse(result.snapshot())
        );
    }
}