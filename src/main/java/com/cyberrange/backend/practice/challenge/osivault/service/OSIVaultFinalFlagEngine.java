package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

@Component
public class OSIVaultFinalFlagEngine {

    public static final String FLAG_PREFIX =
            "OSIVAULT";

    private static final int FLAG_RANDOM_BYTES = 32;

    private static final Pattern FLAG_PATTERN =
            Pattern.compile(
                    "OSIVAULT\\{[0-9a-f]{64}\\}"
            );

    private final SecureRandom secureRandom =
            new SecureRandom();

    private final OSIVaultFinalArtifactEngine
            finalArtifactEngine;

    private final OSIVaultVaultAuthorizationEngine
            authorizationEngine;

    private final OSIVaultArtifactCodec
            artifactCodec;

    public OSIVaultFinalFlagEngine(
            OSIVaultFinalArtifactEngine finalArtifactEngine,
            OSIVaultVaultAuthorizationEngine authorizationEngine,
            OSIVaultArtifactCodec artifactCodec
    ) {

        this.finalArtifactEngine =
                Objects.requireNonNull(
                        finalArtifactEngine
                );

        this.authorizationEngine =
                Objects.requireNonNull(
                        authorizationEngine
                );

        this.artifactCodec =
                Objects.requireNonNull(
                        artifactCodec
                );
    }

    // ==================================================
    // ISSUE FINAL FLAG
    // ==================================================

    public OSIVaultFinalProgress issueFlag(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        validateFlagEligibility(
                dataset,
                session
        );

        OSIVaultFinalProgress progress =
                session.finalProgress();

        // Preserve the previously issued flag.

        if (progress.flagIssued()) {

            requireValidFlagFormat(
                    progress.requireFinalFlag()
            );

            return progress;
        }

        String generatedFlag =
                generateFlag();

        return progress.issueFlag(
                generatedFlag
        );
    }

    // ==================================================
    // GENERATE RANDOM CHALLENGE FLAG
    // ==================================================

    private String generateFlag() {

        byte[] randomBytes =
                new byte[FLAG_RANDOM_BYTES];

        secureRandom.nextBytes(
                randomBytes
        );

        String flagBody =
                HexFormat.of()
                        .formatHex(randomBytes);

        String flag =
                FLAG_PREFIX
                        + "{"
                        + flagBody
                        + "}";

        requireValidFlagFormat(flag);

        return flag;
    }

    // ==================================================
    // READ PREVIOUSLY ISSUED FLAG
    // ==================================================

    public String requireIssuedFlag(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        validateFlagEligibility(
                dataset,
                session
        );

        String flag =
                session.finalProgress()
                        .requireFinalFlag();

        requireValidFlagFormat(flag);

        return flag;
    }

    // ==================================================
    // CHECK FLAG ISSUANCE STATUS
    // ==================================================

    public boolean isFlagIssued(
            OSIVaultSession session
    ) {

        Objects.requireNonNull(session);

        return session.finalChallengeUnlocked()

                && session.finalProgress()
                .vaultAuthorized()

                && session.finalProgress()
                .flagIssued();
    }

    // ==================================================
    // CHECK FLAG SUBMISSION ACCESS
    // ==================================================

    public boolean canSubmitFlag(
            OSIVaultSession session
    ) {

        Objects.requireNonNull(session);

        return isFlagIssued(session)

                && !session.finalProgress()
                .flagVerified()

                && !session.completed();
    }

    // ==================================================
    // VALIDATE SUBMITTED FLAG
    // ==================================================

    public boolean matchesSubmission(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            String submittedFlag
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        validateFlagEligibility(
                dataset,
                session
        );

        if (!session.finalProgress()
                .flagIssued()) {

            throw new IllegalStateException(
                    "Final flag has not been issued."
            );
        }

        if (!isValidFlagFormat(
                submittedFlag
        )) {

            return false;
        }

        String expectedFlag =
                session.finalProgress()
                        .requireFinalFlag();

        requireValidFlagFormat(
                expectedFlag
        );

        return MessageDigest.isEqual(
                expectedFlag.getBytes(
                        StandardCharsets.US_ASCII
                ),
                submittedFlag.getBytes(
                        StandardCharsets.US_ASCII
                )
        );
    }

    // ==================================================
    // VERIFY FLAG AND UPDATE FINAL PROGRESS
    // ==================================================

    public OSIVaultFinalProgress verifyFlag(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            String submittedFlag
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        if (!matchesSubmission(
                dataset,
                session,
                submittedFlag
        )) {

            throw new IllegalArgumentException(
                    "Invalid final flag."
            );
        }

        OSIVaultFinalProgress progress =
                session.finalProgress();

        // Idempotent verification.

        if (progress.flagVerified()) {

            return progress;
        }

        OSIVaultFinalProgress verifiedProgress =
                progress.verifyFlag();

        if (!verifiedProgress.completed()) {

            throw new IllegalStateException(
                    "Final vault completion validation failed."
            );
        }

        if (verifiedProgress.awardedScore()
                .compareTo(
                        progress.awardedScore()
                ) != 0) {

            throw new IllegalStateException(
                    "Flag verification cannot modify awarded score."
            );
        }

        return verifiedProgress;
    }

    // ==================================================
    // VALIDATE COMPLETED FINAL FLAG STATE
    // ==================================================

    public void validateCompletedFlagState(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        validateFlagEligibility(
                dataset,
                session
        );

        OSIVaultFinalProgress progress =
                session.finalProgress();

        if (!progress.flagIssued()) {

            throw new IllegalStateException(
                    "Final flag has not been issued."
            );
        }

        requireValidFlagFormat(
                progress.requireFinalFlag()
        );

        if (!progress.flagVerified()) {

            throw new IllegalStateException(
                    "Final flag has not been verified."
            );
        }

        if (!progress.completed()
                || !session.completed()) {

            throw new IllegalStateException(
                    "OSIVault session is incomplete."
            );
        }
    }

    // ==================================================
    // VALIDATE FINAL FLAG ELIGIBILITY
    // ==================================================

    private void validateFlagEligibility(
            OSIVaultDataset dataset,
            OSIVaultSession session
    ) {

        session.requireFinalChallengeUnlocked();

        OSIVaultFinalProgress progress =
                session.finalProgress();

        if (!progress.integrityVerified()) {

            throw new IllegalStateException(
                    "Cross-layer integrity verification is incomplete."
            );
        }

        if (!progress.messageReconstructed()) {

            throw new IllegalStateException(
                    "Final message reconstruction is incomplete."
            );
        }

        if (!progress.vaultAuthorized()) {

            throw new IllegalStateException(
                    "Vault authorization is incomplete."
            );
        }

        if (progress.completedPhases()
                != OSIVaultFinalPhase.values().length) {

            throw new IllegalStateException(
                    "All final phases must be completed."
            );
        }

        finalArtifactEngine.validateCompletedChain(
                dataset,
                session
        );

        Map<String, Object> authorization =
                authorizationEngine
                        .requireVerifiedAuthorization(
                                dataset,
                                session
                        );

        validateAuthorization(
                dataset,
                authorization
        );
    }

    // ==================================================
    // VALIDATE AUTHORIZATION RESULT
    // ==================================================

    private void validateAuthorization(
            OSIVaultDataset dataset,
            Map<String, Object> authorization
    ) {

        require(
                dataset.datasetId().equals(
                        artifactCodec.requireString(
                                authorization,
                                "datasetId"
                        )
                ),
                "Authorization dataset mismatch."
        );

        require(
                dataset.requireResource("archive-id")
                        .equals(
                                artifactCodec.requireString(
                                        authorization,
                                        "archiveId"
                                )
                        ),
                "Authorization archive mismatch."
        );

        require(
                dataset.requireResource("recovery-reference")
                        .equals(
                                artifactCodec.requireString(
                                        authorization,
                                        "recoveryReference"
                                )
                        ),
                "Authorization recovery reference mismatch."
        );

        require(
                "AUTHORIZED".equals(
                        artifactCodec.requireString(
                                authorization,
                                "authorizationStatus"
                        )
                ),
                "Vault authorization is invalid."
        );

        require(
                Boolean.TRUE.equals(
                        authorization.get(
                                "vaultAuthorized"
                        )
                ),
                "Vault is not authorized."
        );

        require(
                Boolean.TRUE.equals(
                        authorization.get(
                                "manifestVerified"
                        )
                ),
                "Recovery manifest is not verified."
        );

        require(
                artifactCodec.requireInteger(
                        authorization,
                        "verifiedLayerCount"
                ) == OSIVaultSession.TOTAL_LAYERS,
                "Invalid authorized layer count."
        );

        require(
                artifactCodec.requireInteger(
                        authorization,
                        "verifiedKeyCount"
                ) == OSIVaultSession.TOTAL_LAYERS,
                "Invalid authorized key count."
        );

        require(
                artifactCodec.requireInteger(
                        authorization,
                        "verifiedBindingCount"
                ) == OSIVaultSession.TOTAL_LAYERS,
                "Invalid authorization binding count."
        );

        String authorizationChecksum =
                artifactCodec.requireString(
                        authorization,
                        "authorizationChecksum"
                );

        require(
                authorizationChecksum.matches(
                        "[0-9a-f]{64}"
                ),
                "Invalid authorization checksum."
        );
    }

    // ==================================================
    // FLAG FORMAT VALIDATION
    // ==================================================

    public boolean isValidFlagFormat(
            String flag
    ) {

        return flag != null

                && flag.length() == 74

                && FLAG_PATTERN.matcher(flag)
                .matches();
    }

    private void requireValidFlagFormat(
            String flag
    ) {

        if (!isValidFlagFormat(flag)) {

            throw new IllegalStateException(
                    "Invalid final flag format."
            );
        }
    }

    // ==================================================
    // COMMON VALIDATION HELPER
    // ==================================================

    private void require(
            boolean condition,
            String message
    ) {

        if (!condition) {

            throw new IllegalStateException(
                    message
            );
        }
    }
}
