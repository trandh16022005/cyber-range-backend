
package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultData;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultSession;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Objects;

public final class EduVaultFlagService {

    private static final String HMAC_ALGORITHM =
            "HmacSHA256";

    private static final String FLAG_PREFIX =
            "EDUVAULT{";

    private static final String FLAG_SUFFIX =
            "}";

    private static final int MIN_SECRET_BYTES =
            32;

    private static final int MAX_FLAG_LENGTH =
            200;

    private final SecretKeySpec secretKey;

    private final EduVaultSessionEngine sessionEngine =
            new EduVaultSessionEngine();

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public EduVaultFlagService(
            String secret
    ) {

        Objects.requireNonNull(
                secret,
                "Flag secret is required."
        );

        byte[] secretBytes =
                secret.getBytes(
                        StandardCharsets.UTF_8
                );

        if (secret.isBlank()
                || secretBytes.length < MIN_SECRET_BYTES) {

            throw new IllegalArgumentException(
                    "Flag secret must contain "
                            + "at least 32 bytes."
            );
        }

        this.secretKey =
                new SecretKeySpec(
                        secretBytes,
                        HMAC_ALGORITHM
                );
    }

    // =========================================================
    // FLAG ELIGIBILITY
    // =========================================================

    public boolean canIssueFlag(
            EduVaultSession session,
            int missionNumber
    ) {

        Objects.requireNonNull(session);

        requireMissionNumber(missionNumber);

        return session.isActive()
                && sessionEngine.isMissionEligible(
                session,
                missionNumber
        );
    }

    // =========================================================
    // ISSUE MISSION FLAG
    // =========================================================

    public String issueFlag(
            EduVaultSession session,
            long userId,
            long attemptId,
            int missionNumber
    ) {

        requireContext(
                userId,
                attemptId,
                missionNumber
        );

        Objects.requireNonNull(session);

        sessionEngine.validateIntegrity(session);

        if (!canIssueFlag(
                session,
                missionNumber
        )) {

            throw new IllegalStateException(
                    "Mission is not eligible for flag issuance."
            );
        }

        return generateFlag(
                userId,
                attemptId,
                missionNumber
        );
    }

    // =========================================================
    // VERIFY SUBMITTED FLAG
    // =========================================================

    public boolean verifyFlag(
            EduVaultSession session,
            long userId,
            long attemptId,
            int missionNumber,
            String submittedFlag
    ) {

        requireContext(
                userId,
                attemptId,
                missionNumber
        );

        Objects.requireNonNull(session);

        sessionEngine.validateIntegrity(session);

        if (!canIssueFlag(
                session,
                missionNumber
        )) {

            return false;
        }

        if (!isValidFlagFormat(
                submittedFlag
        )) {

            return false;
        }

        String expectedFlag =
                generateFlag(
                        userId,
                        attemptId,
                        missionNumber
                );

        return MessageDigest.isEqual(

                expectedFlag.getBytes(
                        StandardCharsets.UTF_8
                ),

                submittedFlag.getBytes(
                        StandardCharsets.UTF_8
                )
        );
    }

    // =========================================================
    // SUBMIT FLAG
    // =========================================================

    public EduVaultSession submitFlag(
            EduVaultSession session,
            long userId,
            long attemptId,
            int missionNumber,
            String submittedFlag
    ) {

        Objects.requireNonNull(session);

        requireContext(
                userId,
                attemptId,
                missionNumber
        );

        if (!session.isActive()) {

            throw new IllegalStateException(
                    "EduVault session is not active."
            );
        }

        if (!verifyFlag(
                session,
                userId,
                attemptId,
                missionNumber,
                submittedFlag
        )) {

            throw new IllegalArgumentException(
                    "Flag verification failed."
            );
        }

        EduVaultSession updatedSession =
                sessionEngine.confirmVerifiedMission(
                        session,
                        missionNumber
                );

        sessionEngine.validateIntegrity(
                updatedSession
        );

        return updatedSession;
    }

    // =========================================================
    // FLAG FORMAT VALIDATION
    // =========================================================

    public boolean isValidFlagFormat(
            String flag
    ) {

        if (flag == null
                || flag.isBlank()
                || flag.length() > MAX_FLAG_LENGTH) {

            return false;
        }

        return flag.matches(
                "EDUVAULT\\{[0-9a-f]{64}\\}"
        );
    }

    // =========================================================
    // GENERATE FLAG
    // INTERNAL USE ONLY
    // =========================================================

    private String generateFlag(
            long userId,
            long attemptId,
            int missionNumber
    ) {

        String payload =
                EduVaultData.LAB_SLUG
                        + "|"
                        + EduVaultData.WORKSPACE_VERSION
                        + "|"
                        + userId
                        + "|"
                        + attemptId
                        + "|"
                        + missionNumber;

        byte[] signature =
                sign(payload);

        String encoded =
                HexFormat.of()
                        .formatHex(signature);

        return FLAG_PREFIX
                + encoded
                + FLAG_SUFFIX;
    }

    // =========================================================
    // HMAC SIGNATURE
    // =========================================================

    private byte[] sign(
            String payload
    ) {

        try {

            Mac mac =
                    Mac.getInstance(
                            HMAC_ALGORITHM
                    );

            mac.init(secretKey);

            return mac.doFinal(
                    payload.getBytes(
                            StandardCharsets.UTF_8
                    )
            );

        } catch (GeneralSecurityException exception) {

            throw new IllegalStateException(
                    "Unable to generate EduVault flag.",
                    exception
            );
        }
    }

    // =========================================================
    // CONTEXT VALIDATION
    // =========================================================

    private void requireContext(
            long userId,
            long attemptId,
            int missionNumber
    ) {

        if (userId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        if (attemptId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid attempt ID."
            );
        }

        requireMissionNumber(
                missionNumber
        );
    }

    // =========================================================
    // MISSION NUMBER VALIDATION
    // =========================================================

    private void requireMissionNumber(
            int missionNumber
    ) {

        if (missionNumber < 1
                || missionNumber
                > EduVaultData.TOTAL_MISSIONS) {

            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }
    }
}
