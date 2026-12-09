package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
public class OSIVaultFinalValidationService {

    private final OSIVaultFinalContentService
            finalContentService;

    private final OSIVaultCrossLayerIntegrityEngine
            crossLayerIntegrityEngine;

    private final OSIVaultFinalRecoveryManifestEngine
            manifestEngine;

    private final OSIVaultVaultAuthorizationEngine
            authorizationEngine;

    public OSIVaultFinalValidationService(
            OSIVaultFinalContentService finalContentService,

            OSIVaultCrossLayerIntegrityEngine
                    crossLayerIntegrityEngine,

            OSIVaultFinalRecoveryManifestEngine
                    manifestEngine,

            OSIVaultVaultAuthorizationEngine
                    authorizationEngine
    ) {

        this.finalContentService =
                Objects.requireNonNull(
                        finalContentService
                );

        this.crossLayerIntegrityEngine =
                Objects.requireNonNull(
                        crossLayerIntegrityEngine
                );

        this.manifestEngine =
                Objects.requireNonNull(
                        manifestEngine
                );

        this.authorizationEngine =
                Objects.requireNonNull(
                        authorizationEngine
                );
    }

    // ==================================================
    // VALIDATE FINAL PHASE SUBMISSION
    // ==================================================

    public OSIVaultFinalValidationResult validate(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultFinalPhase phase,
            OSIVaultMissionAnswer answer
    ) {

        Objects.requireNonNull(
                dataset,
                "OSIVault dataset is required."
        );

        Objects.requireNonNull(
                session,
                "OSIVault session is required."
        );

        Objects.requireNonNull(
                phase,
                "Final phase is required."
        );

        Objects.requireNonNull(
                answer,
                "Final phase answer is required."
        );

        requireAccessible(
                session,
                phase
        );

        OSIVaultFinalValidationResult result =
                switch (phase) {

                    case CROSS_LAYER_INTEGRITY ->
                            validateIntegrity(
                                    dataset,
                                    session,
                                    answer
                            );

                    case FINAL_MESSAGE_RECONSTRUCTION ->
                            validateManifest(
                                    dataset,
                                    session,
                                    answer
                            );

                    case VAULT_AUTHORIZATION ->
                            validateAuthorization(
                                    dataset,
                                    session,
                                    answer
                            );
                };

        result.requirePhase(phase);

        return result;
    }

    // ==================================================
    // PHASE I - CROSS-LAYER INTEGRITY
    // ==================================================

    private OSIVaultFinalValidationResult validateIntegrity(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultMissionAnswer answer
    ) {

        OSIVaultFinalPhase phase =
                OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY;

        boolean correct =
                finalContentService
                        .matchesIntegritySubmission(
                                dataset,
                                session,
                                answer
                        );

        if (!correct) {

            return OSIVaultFinalValidationResult.failure(
                    phase,
                    """
                    Artifact correlation is incorrect.
                    Review the recovered evidence and
                    the artifact chain ordering.
                    """.strip()
            );
        }

        Map<String, Object> verifiedPayload =
                crossLayerIntegrityEngine.verifyChain(
                        dataset,
                        session
                );

        return OSIVaultFinalValidationResult.success(
                phase,
                """
                Cross-layer integrity verified successfully.
                The recovered artifact chain is consistent.
                """.strip(),
                verifiedPayload
        );
    }

    // ==================================================
    // PHASE II - FINAL MESSAGE RECONSTRUCTION
    // ==================================================

    private OSIVaultFinalValidationResult validateManifest(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultMissionAnswer answer
    ) {

        OSIVaultFinalPhase phase =
                OSIVaultFinalPhase
                        .FINAL_MESSAGE_RECONSTRUCTION;

        boolean correct =
                manifestEngine.matchesSubmission(
                        dataset,
                        session,
                        answer
                );

        if (!correct) {

            return OSIVaultFinalValidationResult.failure(
                    phase,
                    """
                    Recovery manifest verification failed.
                    Review the manifest fields and the
                    reconstructed message.
                    """.strip()
            );
        }

        Map<String, Object> verifiedPayload =
                manifestEngine.buildVerifiedManifest(
                        dataset,
                        session
                );

        return OSIVaultFinalValidationResult.success(
                phase,
                """
                Final recovery manifest verified successfully.
                The original message has been reconstructed.
                """.strip(),
                verifiedPayload
        );
    }

    // ==================================================
    // PHASE III - VAULT AUTHORIZATION
    // ==================================================

    private OSIVaultFinalValidationResult validateAuthorization(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            OSIVaultMissionAnswer answer
    ) {

        OSIVaultFinalPhase phase =
                OSIVaultFinalPhase.VAULT_AUTHORIZATION;

        boolean correct =
                authorizationEngine.matchesSubmission(
                        dataset,
                        session,
                        answer
                );

        if (!correct) {

            return OSIVaultFinalValidationResult.failure(
                    phase,
                    """
                    Vault authorization failed.
                    Review the associations between
                    authorization records and recovered keys.
                    """.strip()
            );
        }

        Map<String, Object> verifiedPayload =
                authorizationEngine
                        .buildVerifiedAuthorization(
                                dataset,
                                session
                        );

        return OSIVaultFinalValidationResult.success(
                phase,
                """
                Vault authorization verified successfully.
                All seven recovery associations are valid.
                """.strip(),
                verifiedPayload
        );
    }

    // ==================================================
    // FINAL PHASE ACCESS VALIDATION
    // ==================================================

    private void requireAccessible(
            OSIVaultSession session,
            OSIVaultFinalPhase phase
    ) {

        session.requireFinalChallengeUnlocked();

        if (session.completed()) {

            throw new IllegalStateException(
                    "OSIVault session is already completed."
            );
        }

        OSIVaultFinalProgress finalProgress =
                session.finalProgress();

        OSIVaultFinalPhaseProgress phaseProgress =
                finalProgress.requirePhase(
                        phase
                );

        if (phaseProgress.completed()) {

            throw new IllegalStateException(
                    "Final phase is already completed."
            );
        }

        if (!session.isFinalPhaseAccessible(
                phase
        )) {

            throw new IllegalStateException(
                    "Final phase is not accessible."
            );
        }

        switch (phase) {

            case CROSS_LAYER_INTEGRITY -> {

                if (finalProgress.integrityVerified()) {

                    throw new IllegalStateException(
                            "Cross-layer integrity is already verified."
                    );
                }
            }

            case FINAL_MESSAGE_RECONSTRUCTION -> {

                if (!finalProgress.integrityVerified()) {

                    throw new IllegalStateException(
                            "Cross-layer integrity verification is required."
                    );
                }

                if (finalProgress.messageReconstructed()) {

                    throw new IllegalStateException(
                            "Final message is already reconstructed."
                    );
                }
            }

            case VAULT_AUTHORIZATION -> {

                if (!finalProgress.integrityVerified()
                        || !finalProgress.messageReconstructed()) {

                    throw new IllegalStateException(
                            "Verified artifact chain and recovery "
                                    + "manifest are required."
                    );
                }

                if (finalProgress.vaultAuthorized()) {

                    throw new IllegalStateException(
                            "Vault is already authorized."
                    );
                }
            }
        }
    }
}
