package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.common.exception.BusinessException;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalResponses.*;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class OSIVaultFinalQueryService {

    private final OSIVaultAttemptService attemptService;

    private final OSIVaultAttemptStateService stateService;

    private final OSIVaultFinalContentService contentService;

    private final OSIVaultFinalArtifactEngine finalArtifactEngine;

    private final OSIVaultArtifactEngine artifactEngine;

    private final OSIVaultArtifactCodec artifactCodec;

    public OSIVaultFinalQueryService(
            OSIVaultAttemptService attemptService,
            OSIVaultAttemptStateService stateService,
            OSIVaultFinalContentService contentService,
            OSIVaultFinalArtifactEngine finalArtifactEngine,
            OSIVaultArtifactEngine artifactEngine,
            OSIVaultArtifactCodec artifactCodec
    ) {

        this.attemptService =
                Objects.requireNonNull(attemptService);

        this.stateService =
                Objects.requireNonNull(stateService);

        this.contentService =
                Objects.requireNonNull(contentService);

        this.finalArtifactEngine =
                Objects.requireNonNull(finalArtifactEngine);

        this.artifactEngine =
                Objects.requireNonNull(artifactEngine);

        this.artifactCodec =
                Objects.requireNonNull(artifactCodec);
    }

    // ==================================================
    // GET FINAL PHASE CONTENT
    // ==================================================

    public FinalContentResponse getFinalContent(
            Long userId,
            Long attemptId,
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        QueryContext context =
                requireQueryContext(
                        userId,
                        attemptId
                );

        OSIVaultSession session =
                context.session();

        requireContentAccess(
                context,
                phase
        );

        finalArtifactEngine.validateExistingChain(
                context.dataset(),
                session
        );

        OSIVaultFinalContent content =
                contentService.getContent(
                        context.dataset(),
                        session,
                        phase
                );

        if (content.phase() != phase) {

            throw new IllegalStateException(
                    "Final content phase mismatch."
            );
        }

        Map<String, Object> metadata =
                new LinkedHashMap<>(
                        content.metadata()
                );

        // Expose only previously recovered fictional
        // evidence required for the reconstruction task.

        if (phase ==
                OSIVaultFinalPhase.FINAL_MESSAGE_RECONSTRUCTION) {

            metadata.put(
                    "recoveredEvidence",
                    buildRecoveryEvidence(session)
            );
        }

        return new FinalContentResponse(

                context.attempt().getId(),

                session.revision(),

                phase,

                phase.getSequence(),

                content.title(),

                content.instruction(),

                content.toolId(),

                content.interactionType(),

                content.records(),

                metadata
        );
    }

    // ==================================================
    // GET FINAL ARTIFACT COLLECTION
    // ==================================================

    public FinalArtifactCollectionResponse getFinalArtifacts(
            Long userId,
            Long attemptId
    ) {

        QueryContext context =
                requireQueryContext(
                        userId,
                        attemptId
                );

        OSIVaultSession session =
                context.session();

        if (!session.finalChallengeUnlocked()) {

            return new FinalArtifactCollectionResponse(

                    context.attempt().getId(),

                    session.revision(),

                    0,

                    OSIVaultFinalPhase.values().length,

                    false,

                    false,

                    List.of()
            );
        }

        finalArtifactEngine.validateExistingChain(
                context.dataset(),
                session
        );

        List<FinalArtifactView> artifacts =
                new ArrayList<>();

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            if (!session.finalProgress()
                    .hasArtifact(phase)) {

                continue;
            }

            OSIVaultFinalArtifact artifact =
                    session.requireFinalArtifact(
                            phase
                    );

            if (!finalArtifactEngine.verifyIntegrity(
                    artifact
            )) {

                throw new IllegalStateException(
                        "Final artifact integrity verification failed."
                );
            }

            artifacts.add(
                    toArtifactView(artifact)
            );
        }

        boolean chainComplete =
                artifacts.size()
                        == OSIVaultFinalPhase.values().length;

        if (chainComplete) {

            finalArtifactEngine.validateCompletedChain(
                    context.dataset(),
                    session
            );
        }

        return new FinalArtifactCollectionResponse(

                context.attempt().getId(),

                session.revision(),

                artifacts.size(),

                OSIVaultFinalPhase.values().length,

                chainComplete,

                !artifacts.isEmpty(),

                artifacts
        );
    }

    // ==================================================
    // GET FINAL VAULT STATUS
    // ==================================================

    public FinalVaultStatusResponse getFinalStatus(
            Long userId,
            Long attemptId
    ) {

        QueryContext context =
                requireQueryContext(
                        userId,
                        attemptId
                );

        return buildStatus(
                context.attempt().getId(),
                context.session()
        );
    }

    // ==================================================
    // BUILD FINAL VAULT STATUS
    // ==================================================

    public FinalVaultStatusResponse buildStatus(
            Long attemptId,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(session);

        OSIVaultFinalProgress progress =
                session.finalProgress();

        List<FinalPhaseProgressView> phases =
                new ArrayList<>();

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            phases.add(
                    toPhaseProgressView(
                            session,
                            phase
                    )
            );
        }

        boolean unlocked =
                session.finalChallengeUnlocked();

        return new FinalVaultStatusResponse(

                attemptId,

                session.revision(),

                resolveVaultStatus(session),

                unlocked,

                session.finalChallengeStarted(),

                progress.integrityVerified(),

                progress.messageReconstructed(),

                progress.vaultAuthorized(),

                session.finalFlagIssued(),

                session.finalFlagVerified(),

                session.completed(),

                unlocked
                        ? session.currentFinalPhase()
                        : null,

                session.completedFinalPhases(),

                OSIVaultFinalPhase.values().length,

                session.finalArtifactCount(),

                OSIVaultFinalPhase.values().length,

                session.finalAttempts(),

                session.finalHintsUsed(),

                OSIVaultFinalPhase.values().length
                        * OSIVaultFinalPhaseProgress.MAX_HINTS,

                session.finalHintPenalty(),

                session.finalScore(),

                progress.maximumScore(),

                session.totalScore(),

                session.maximumScore(),

                phases
        );
    }

    // ==================================================
    // MAP FINAL PHASE PROGRESS
    // ==================================================

    private FinalPhaseProgressView toPhaseProgressView(
            OSIVaultSession session,
            OSIVaultFinalPhase phase
    ) {

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        OSIVaultFinalPhaseProgress progress =
                finalProgress.requirePhase(phase);

        boolean accessible =
                session.finalChallengeUnlocked()
                        && !session.completed()
                        && !progress.completed()
                        && session.isFinalPhaseAccessible(phase);

        boolean artifactRecovered =
                finalProgress.hasArtifact(phase);

        String artifactId =
                artifactRecovered
                        ? finalProgress.requireArtifact(phase).id()
                        : null;

        return new FinalPhaseProgressView(

                phase,

                phase.getSequence(),

                phase.getDisplayName(),

                resolvePhaseStatus(
                        progress,
                        accessible
                ),

                OSIVaultFinalContent.expectedToolId(
                        phase
                ),

                OSIVaultFinalContent.expectedInteractionType(
                        phase
                ),

                accessible,

                progress.completed(),

                progress.attempts(),

                progress.hintsUsed(),

                OSIVaultFinalPhaseProgress.MAX_HINTS,

                progress.hintPenalty(),

                progress.availableScore(),

                progress.awardedScore(),

                BigDecimal.valueOf(
                        phase.getMaxScore()
                ).setScale(2),

                artifactRecovered,

                artifactId
        );
    }

    // ==================================================
    // MAP FINAL ARTIFACT
    // ==================================================

    private FinalArtifactView toArtifactView(
            OSIVaultFinalArtifact artifact
    ) {

        return new FinalArtifactView(

                artifact.id(),

                artifact.phase(),

                artifact.phase().getSequence(),

                artifact.type(),

                resolveArtifactName(
                        artifact.phase()
                ),

                artifact.contentType(),

                artifact.checksum(),

                artifact.parentArtifactId(),

                true
        );
    }

    // ==================================================
    // RECOVERED EVIDENCE FOR PHASE II
    // ==================================================

    private List<Map<String, Object>> buildRecoveryEvidence(
            OSIVaultSession session
    ) {

        List<Map<String, Object>> evidence =
                new ArrayList<>();

        evidence.add(
                buildEvidenceRecord(
                        session,
                        OSIVaultLayer.NETWORK,
                        List.of(
                                "archiveId",
                                "originStation",
                                "destinationStation",
                                "channelId"
                        )
                )
        );

        evidence.add(
                buildEvidenceRecord(
                        session,
                        OSIVaultLayer.TRANSPORT,
                        List.of(
                                "transmissionId",
                                "conversationId",
                                "segmentCount"
                        )
                )
        );

        evidence.add(
                buildEvidenceRecord(
                        session,
                        OSIVaultLayer.SESSION,
                        List.of(
                                "sessionReference",
                                "checkpointReference",
                                "recoveryState"
                        )
                )
        );

        evidence.add(
                buildEvidenceRecord(
                        session,
                        OSIVaultLayer.PRESENTATION,
                        List.of(
                                "contentFormat",
                                "characterSet",
                                "encoding",
                                "decodedByteCount"
                        )
                )
        );

        evidence.add(
                buildEvidenceRecord(
                        session,
                        OSIVaultLayer.APPLICATION,
                        List.of(
                                "messageId",
                                "messageIntegrity",
                                "recoveredMessage",
                                "recoveredByteCount"
                        )
                )
        );

        return List.copyOf(evidence);
    }

    // ==================================================
    // BUILD PUBLIC EVIDENCE RECORD
    // ==================================================

    private Map<String, Object> buildEvidenceRecord(
            OSIVaultSession session,
            OSIVaultLayer layer,
            List<String> allowedFields
    ) {

        OSIVaultArtifact artifact =
                session.requireLayerArtifact(layer.getNumber());

        if (!artifactEngine.verifyIntegrity(artifact)) {

            throw new IllegalStateException(
                    "Recovered evidence integrity verification failed."
            );
        }

        Map<String, Object> payload =
                artifactCodec.requirePayload(
                        artifact
                );

        Map<String, Object> publicFields =
                new LinkedHashMap<>();

        for (String field : allowedFields) {

            Object value =
                    payload.get(field);

            if (value == null) {

                throw new IllegalStateException(
                        "Required recovered evidence is missing: "
                                + field
                );
            }

            if (!(value instanceof String)
                    && !(value instanceof Number)
                    && !(value instanceof Boolean)) {

                throw new IllegalStateException(
                        "Unsupported public evidence field."
                );
            }

            publicFields.put(
                    field,
                    value
            );
        }

        Map<String, Object> record =
                new LinkedHashMap<>();

        record.put(
                "layerNumber",
                layer.getNumber()
        );

        record.put(
                "layerName",
                layer.getDisplayName()
        );

        record.put(
                "artifactId",
                artifact.id()
        );

        record.put(
                "artifactType",
                artifact.type()
        );

        record.put(
                "checksum",
                artifact.checksum()
        );

        record.put(
                "recordType",
                "RECOVERED_FICTIONAL_EVIDENCE"
        );

        record.put(
                "fields",
                Map.copyOf(publicFields)
        );

        return Map.copyOf(record);
    }

    // ==================================================
    // RESOLVE FINAL VAULT STATUS
    // ==================================================

    private String resolveVaultStatus(
            OSIVaultSession session
    ) {

        OSIVaultFinalProgress progress =
                session.finalProgress();

        if (!session.finalChallengeUnlocked()) {

            return "LOCKED";
        }

        if (session.completed()) {

            return "COMPLETED";
        }

        if (progress.vaultAuthorized()) {

            return "VAULT_AUTHORIZED";
        }

        if (progress.messageReconstructed()) {

            return "MANIFEST_VERIFIED";
        }

        if (progress.integrityVerified()) {

            return "ARTIFACT_CHAIN_VERIFIED";
        }

        if (session.finalChallengeStarted()) {

            return "IN_PROGRESS";
        }

        return "AVAILABLE";
    }

    // ==================================================
    // RESOLVE FINAL PHASE STATUS
    // ==================================================

    private String resolvePhaseStatus(
            OSIVaultFinalPhaseProgress progress,
            boolean accessible
    ) {

        if (progress.completed()) {

            return "COMPLETED";
        }

        if (!accessible) {

            return "LOCKED";
        }

        if (progress.attempts() > 0
                || progress.hintsUsed() > 0) {

            return "IN_PROGRESS";
        }

        return "AVAILABLE";
    }

    // ==================================================
    // RESOLVE FINAL ARTIFACT NAME
    // ==================================================

    private String resolveArtifactName(
            OSIVaultFinalPhase phase
    ) {

        return switch (phase) {

            case CROSS_LAYER_INTEGRITY ->
                    "Verified Artifact Chain";

            case FINAL_MESSAGE_RECONSTRUCTION ->
                    "Final Recovery Manifest";

            case VAULT_AUTHORIZATION ->
                    "Vault Authorization";
        };
    }

    // ==================================================
    // VALIDATE FINAL CONTENT ACCESS
    // ==================================================

    private void requireContentAccess(
            QueryContext context,
            OSIVaultFinalPhase phase
    ) {

        OSIVaultSession session =
                context.session();

        if (!context.attempt().isActive()) {

            throw new BusinessException(
                    "OSIVault attempt is not active."
            );
        }

        if (!session.finalChallengeUnlocked()) {

            throw new BusinessException(
                    "Final Vault is locked."
            );
        }

        if (session.completed()) {

            throw new BusinessException(
                    "OSIVault is already completed."
            );
        }

        if (!session.isFinalPhaseAccessible(phase)) {

            throw new BusinessException(
                    "Final phase is not accessible."
            );
        }

        if (session.finalProgress()
                .requirePhase(phase)
                .completed()) {

            throw new BusinessException(
                    "Final phase is already completed."
            );
        }
    }

    // ==================================================
    // LOAD OWNED CURRENT ATTEMPT
    // ==================================================

    private QueryContext requireQueryContext(
            Long userId,
            Long attemptId
    ) {

        if (userId == null || userId <= 0) {

            throw new BusinessException(
                    "Invalid user identifier."
            );
        }

        if (attemptId == null || attemptId <= 0) {

            throw new BusinessException(
                    "Invalid attempt identifier."
            );
        }

        PracticeLabAttempt attempt =
                attemptService.getCurrentAttempt(userId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "OSIVault attempt is unavailable."
                                )
                        );

        if (!Objects.equals(
                attempt.getId(),
                attemptId
        )) {

            throw new BusinessException(
                    "OSIVault attempt is no longer current."
            );
        }

        if (!attempt.isActive()
                && !attempt.isCompleted()) {

            throw new BusinessException(
                    "OSIVault attempt is unavailable."
            );
        }

        OSIVaultAttemptState state =
                stateService.readState(
                        attempt
                );

        if (attempt.isCompleted()
                != state.session().completed()) {

            throw new IllegalStateException(
                    "Attempt and session completion states differ."
            );
        }

        return new QueryContext(
                attempt,
                state.dataset(),
                state.session()
        );
    }

    // ==================================================
    // INTERNAL QUERY CONTEXT
    // ==================================================

    private record QueryContext(

            PracticeLabAttempt attempt,

            OSIVaultDataset dataset,

            OSIVaultSession session

    ) {
    }
}
