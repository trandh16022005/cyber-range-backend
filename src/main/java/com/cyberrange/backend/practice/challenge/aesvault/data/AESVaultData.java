package com.cyberrange.backend.practice.challenge.aesvault.data;

import java.math.BigDecimal;
import java.util.List;

public final class AESVaultData {

    private AESVaultData() {
    }

    public static final String LAB_SLUG =
            "cryptography-aesvault";

    public static final String WORKSPACE_TYPE =
            "AESVAULT";

    public static final int WORKSPACE_VERSION = 1;

    public static final String CHALLENGE_NAME =
            "AESVault - The Encrypted Secret";

    public static final BigDecimal MAX_SCORE =
            new BigDecimal("100.00");

    public static final String ALGORITHM = "AES-128";

    public static final String MODE = "CBC";

    public static final String PADDING = "PKCS#7";

    public static final String ENCODING = "Base64";

    public static final String TRANSFORMATION =
            "AES/CBC/PKCS5Padding";

    public static final int KEY_LENGTH_BYTES = 16;

    public static final int IV_LENGTH_BYTES = 16;

    public static final int MAX_HINTS = 1;

    public static final String BRIEFING = """
            An encrypted message has been discovered
            inside a simulated cryptographic archive.

            Analyze the provided challenge resources,
            identify the secret key from the available
            clues, and recover the original message.

            Submit the recovered flag to complete
            the challenge.
            """;

    public static final List<String> OBJECTIVES = List.of(
            "Understand AES-128 symmetric encryption.",
            "Identify the cipher mode and padding scheme.",
            "Understand the role of an initialization vector.",
            "Analyze the provided cryptographic artifacts.",
            "Recover and submit the challenge flag."
    );

    public static final String HINT = """
            AES-128 requires a 16-byte key.

            Review the clue file carefully and check
            the character encoding of the key.

            The initialization vector is provided
            in the cryptographic configuration.
            """;

    public static final String ENCRYPTED_RESOURCE =
            "encrypted_message.txt";

    public static final String CONFIG_RESOURCE =
            "crypto_config.json";

    public static final String CLUE_RESOURCE =
            "clue.txt";
}