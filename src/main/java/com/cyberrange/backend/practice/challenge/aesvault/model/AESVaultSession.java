package com.cyberrange.backend.practice.challenge.aesvault.model;

public record AESVaultSession(
        int schemaVersion,
        long revision,
        boolean hintRevealed,
        boolean messageRecovered,
        int decryptionAttempts,
        int flagAttempts
) {

    public static final int SCHEMA_VERSION = 1;

    public AESVaultSession {

        if (schemaVersion != SCHEMA_VERSION) {
            throw new IllegalArgumentException(
                    "Unsupported AESVault session version."
            );
        }

        if (revision < 0) {
            throw new IllegalArgumentException(
                    "Invalid session revision."
            );
        }

        if (decryptionAttempts < 0) {
            throw new IllegalArgumentException(
                    "Invalid decryption attempt count."
            );
        }

        if (flagAttempts < 0) {
            throw new IllegalArgumentException(
                    "Invalid flag attempt count."
            );
        }
    }

    public static AESVaultSession initial() {

        return new AESVaultSession(
                SCHEMA_VERSION,
                0,
                false,
                false,
                0,
                0
        );
    }

    public AESVaultSession recordDecryption(
            boolean successful
    ) {

        return new AESVaultSession(
                schemaVersion,
                Math.incrementExact(revision),
                hintRevealed,
                messageRecovered || successful,
                Math.incrementExact(decryptionAttempts),
                flagAttempts
        );
    }

    public AESVaultSession recordFlagSubmission() {

        return new AESVaultSession(
                schemaVersion,
                Math.incrementExact(revision),
                hintRevealed,
                messageRecovered,
                decryptionAttempts,
                Math.incrementExact(flagAttempts)
        );
    }

    public AESVaultSession revealHint() {

        if (hintRevealed) {
            return this;
        }

        return new AESVaultSession(
                schemaVersion,
                Math.incrementExact(revision),
                true,
                messageRecovered,
                decryptionAttempts,
                flagAttempts
        );
    }
}