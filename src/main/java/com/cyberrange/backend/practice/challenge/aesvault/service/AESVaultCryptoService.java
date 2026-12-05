package com.cyberrange.backend.practice.challenge.aesvault.service;

import com.cyberrange.backend.practice.challenge.aesvault.data.AESVaultData;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;

@Service
public class AESVaultCryptoService {

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private static final String KEY_PREFIX =
            "AESVault";

    // ==================================================
    // CHALLENGE DATA
    // ==================================================

    public record ChallengeData(
            String ciphertext,
            String iv,
            String clue
    ) {
    }

    // ==================================================
    // DECRYPTION RESULT
    // ==================================================

    public record DecryptionResult(
            boolean successful,
            String message,
            String plaintext
    ) {

        public static DecryptionResult failure(
                String message
        ) {

            return new DecryptionResult(
                    false,
                    message,
                    null
            );
        }

        public static DecryptionResult success(
                String plaintext
        ) {

            return new DecryptionResult(
                    true,
                    "Message recovered successfully.",
                    plaintext
            );
        }
    }

    // ==================================================
    // GENERATE CHALLENGE
    // ==================================================

    public ChallengeData generateChallenge(
            String flag
    ) {

        Objects.requireNonNull(flag);

        byte[] suffixBytes = new byte[4];

        RANDOM.nextBytes(suffixBytes);

        String suffix = HexFormat.of()
                .formatHex(suffixBytes);

        String key = KEY_PREFIX + suffix;

        byte[] iv = new byte[
                AESVaultData.IV_LENGTH_BYTES
                ];

        RANDOM.nextBytes(iv);

        String plaintext = """
                AESVault Confidential Training Archive

                The encrypted message has been
                successfully recovered.

                Challenge flag:
                %s
                """.formatted(flag);

        String clue = """
                Archive Recovery Note

                Project identifier: AESVault
                Archive reference: %s

                The recovery key consists of the
                project identifier followed immediately
                by the archive reference.

                Preserve the original character case.
                Do not insert spaces or separators.
                """.formatted(suffix);

        try {

            Cipher cipher = Cipher.getInstance(
                    AESVaultData.TRANSFORMATION
            );

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(
                            key.getBytes(
                                    StandardCharsets.UTF_8
                            ),
                            "AES"
                    ),
                    new IvParameterSpec(iv)
            );

            byte[] encrypted = cipher.doFinal(
                    plaintext.getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            return new ChallengeData(
                    Base64.getEncoder()
                            .encodeToString(encrypted),
                    HexFormat.of().formatHex(iv),
                    clue
            );

        } catch (GeneralSecurityException exception) {

            throw new IllegalStateException(
                    "Unable to generate AESVault challenge.",
                    exception
            );
        }
    }

    // ==================================================
    // DECRYPT CHALLENGE
    // ==================================================

    public DecryptionResult decrypt(
            ChallengeData challenge,
            String ciphertext,
            String key,
            String iv
    ) {

        Objects.requireNonNull(challenge);

        if (ciphertext == null
                || key == null
                || iv == null) {

            return DecryptionResult.failure(
                    "All cryptographic inputs are required."
            );
        }

        byte[] keyBytes = key.getBytes(
                StandardCharsets.UTF_8
        );

        if (keyBytes.length
                != AESVaultData.KEY_LENGTH_BYTES) {

            return DecryptionResult.failure(
                    "AES-128 requires exactly 16 key bytes."
            );
        }

        byte[] ivBytes;
        byte[] encryptedBytes;

        try {

            ivBytes = HexFormat.of().parseHex(
                    iv.strip()
            );

            encryptedBytes = Base64.getDecoder()
                    .decode(ciphertext.strip());

        } catch (IllegalArgumentException exception) {

            return DecryptionResult.failure(
                    "Invalid Base64 or hexadecimal input."
            );
        }

        if (ivBytes.length
                != AESVaultData.IV_LENGTH_BYTES) {

            return DecryptionResult.failure(
                    "The IV must contain exactly 16 bytes."
            );
        }

        if (encryptedBytes.length == 0
                || encryptedBytes.length > 3072
                || encryptedBytes.length % 16 != 0) {

            return DecryptionResult.failure(
                    "Invalid ciphertext length."
            );
        }

        // Restrict decryption to the current
        // synthetic AESVault challenge.

        byte[] expectedCiphertext =
                Base64.getDecoder().decode(
                        challenge.ciphertext()
                );

        byte[] expectedIv =
                HexFormat.of().parseHex(
                        challenge.iv()
                );

        if (!MessageDigest.isEqual(
                encryptedBytes,
                expectedCiphertext
        ) || !MessageDigest.isEqual(
                ivBytes,
                expectedIv
        )) {

            return DecryptionResult.failure(
                    "Inputs do not match the current challenge."
            );
        }

        try {

            Cipher cipher = Cipher.getInstance(
                    AESVaultData.TRANSFORMATION
            );

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    new SecretKeySpec(keyBytes, "AES"),
                    new IvParameterSpec(ivBytes)
            );

            byte[] decrypted = cipher.doFinal(
                    encryptedBytes
            );

            String plaintext = new String(
                    decrypted,
                    StandardCharsets.UTF_8
            );

            if (!plaintext.startsWith(
                    "AESVault Confidential Training Archive"
            )) {

                return DecryptionResult.failure(
                        "Unable to recover the message."
                );
            }

            return DecryptionResult.success(
                    plaintext
            );

        } catch (GeneralSecurityException exception) {

            return DecryptionResult.failure(
                    "Unable to recover the message."
            );
        }
    }
}