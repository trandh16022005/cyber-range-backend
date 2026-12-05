package com.cyberrange.backend.practice.challenge.aesvault.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class AESVaultResponses {

    private AESVaultResponses() {
    }

    // ==================================================
    // CRYPTOGRAPHIC INFORMATION
    // ==================================================

    public record CryptoInfo(

            String algorithm,
            String mode,
            String padding,
            String encoding,
            String keyEncoding,
            String ivEncoding,
            int keyLengthBytes,
            int ivLengthBytes

    ) {
    }

    // ==================================================
    // WORKSPACE RESPONSE
    // ==================================================

    public record WorkspaceResponse(

            String labSlug,
            String workspaceType,
            int version,
            String challengeName,
            String briefing,
            Integer estimatedMinutes,
            BigDecimal maxScore,
            List<String> objectives,
            CryptoInfo cryptoInfo,
            int totalHints,
            boolean resetSupported

    ) {
    }

    // ==================================================
    // CHALLENGE RESOURCE
    // ==================================================

    public record ResourceResponse(

            String id,
            String filename,
            String description,
            String contentType,
            String content

    ) {
    }

    // ==================================================
    // HINT RESPONSE
    // ==================================================

    public record HintResponse(

            boolean revealed,
            String content

    ) {
    }

    // ==================================================
    // SESSION RESPONSE
    // ==================================================

    public record SessionResponse(

            Long attemptId,
            long revision,
            String status,
            BigDecimal score,
            BigDecimal maxScore,

            boolean hintRevealed,
            boolean messageRecovered,

            int decryptionAttempts,
            int flagAttempts,

            Instant startedAt,
            Instant completedAt,

            HintResponse hint,
            List<ResourceResponse> resources

    ) {
    }

    // ==================================================
    // DECRYPTION RESPONSE
    // ==================================================

    public record DecryptResponse(

            boolean successful,
            String message,
            String plaintext,
            SessionResponse session

    ) {
    }

    // ==================================================
    // FLAG SUBMISSION RESPONSE
    // ==================================================

    public record SubmissionResponse(

            boolean correct,
            String message,
            SessionResponse session

    ) {
    }
}