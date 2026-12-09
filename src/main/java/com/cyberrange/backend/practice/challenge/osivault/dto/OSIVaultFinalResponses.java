package com.cyberrange.backend.practice.challenge.osivault.dto;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultFinalPhase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class OSIVaultFinalResponses {

    private OSIVaultFinalResponses() {
    }

    // ==================================================
    // FINAL CONTENT RESPONSE
    // ==================================================

    public record FinalContentResponse(

            Long attemptId,

            long revision,

            OSIVaultFinalPhase phase,

            int sequence,

            String title,

            String instruction,

            String toolId,

            String interactionType,

            List<Map<String, Object>> records,

            Map<String, Object> metadata

    ) {

        public FinalContentResponse {

            Objects.requireNonNull(attemptId);
            Objects.requireNonNull(phase);
            Objects.requireNonNull(title);
            Objects.requireNonNull(instruction);
            Objects.requireNonNull(toolId);
            Objects.requireNonNull(interactionType);

            records = List.copyOf(records);

            metadata = Map.copyOf(metadata);
        }
    }

    // ==================================================
    // FINAL PHASE PROGRESS VIEW
    // ==================================================

    public record FinalPhaseProgressView(

            OSIVaultFinalPhase phase,

            int sequence,

            String title,

            String status,

            String toolId,

            String interactionType,

            boolean accessible,

            boolean completed,

            int attempts,

            int hintsUsed,

            int maxHints,

            BigDecimal hintPenalty,

            BigDecimal availableScore,

            BigDecimal awardedScore,

            BigDecimal maxScore,

            boolean artifactRecovered,

            String artifactId

    ) {
    }

    // ==================================================
    // FINAL ARTIFACT VIEW
    // ==================================================

    public record FinalArtifactView(

            String artifactId,

            OSIVaultFinalPhase phase,

            int phaseSequence,

            String artifactType,

            String name,

            String contentType,

            String checksum,

            String parentArtifactId,

            boolean verified

    ) {
    }

    // ==================================================
    // FINAL ARTIFACT COLLECTION
    // ==================================================

    public record FinalArtifactCollectionResponse(

            Long attemptId,

            long revision,

            int recoveredArtifacts,

            int totalArtifacts,

            boolean chainComplete,

            boolean chainVerified,

            List<FinalArtifactView> artifacts

    ) {

        public FinalArtifactCollectionResponse {

            artifacts = List.copyOf(artifacts);
        }
    }

    // ==================================================
    // FINAL VAULT STATUS RESPONSE
    // ==================================================

    public record FinalVaultStatusResponse(

            Long attemptId,

            long revision,

            String status,

            boolean unlocked,

            boolean started,

            boolean integrityVerified,

            boolean messageReconstructed,

            boolean vaultAuthorized,

            boolean finalFlagIssued,

            boolean finalFlagVerified,

            boolean completed,

            OSIVaultFinalPhase currentPhase,

            int completedPhases,

            int totalPhases,

            int recoveredArtifacts,

            int totalArtifacts,

            int attempts,

            int hintsUsed,

            int maxHints,

            BigDecimal hintPenalty,

            BigDecimal awardedScore,

            BigDecimal maxScore,

            BigDecimal totalScore,

            BigDecimal challengeMaxScore,

            List<FinalPhaseProgressView> phases

    ) {

        public FinalVaultStatusResponse {

            phases = List.copyOf(phases);
        }
    }
}
