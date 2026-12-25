package com.cyberrange.backend.practice.challenge.tlsvault.crypto;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

@Component
public class TLSVaultAesEngine {

    private static final int KEY_BYTES = 16;
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    private static final String TRANSFORMATION =
            "AES/GCM/NoPadding";

    private static final byte[] AAD =
            "TLSVault-Educational-Message-v1"
                    .getBytes(StandardCharsets.UTF_8);

    private final SecureRandom random = new SecureRandom();

    public record Envelope(
            String keyBase64,
            String nonceBase64,
            String ciphertextBase64
    ) {}

    public Envelope encryptTrainingMessage(String plaintext) {

        if (plaintext == null || plaintext.length() > 4096) {
            throw new IllegalArgumentException(
                    "Invalid training message."
            );
        }

        byte[] key = new byte[KEY_BYTES];
        byte[] nonce = new byte[NONCE_BYTES];

        random.nextBytes(key);
        random.nextBytes(nonce);

        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(TAG_BITS, nonce)
            );

            cipher.updateAAD(AAD);

            byte[] ciphertext = cipher.doFinal(
                    plaintext.getBytes(StandardCharsets.UTF_8)
            );

            Base64.Encoder encoder = Base64.getEncoder();

            return new Envelope(
                    encoder.encodeToString(key),
                    encoder.encodeToString(nonce),
                    encoder.encodeToString(ciphertext)
            );

        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(
                    "Unable to encrypt training message.", ex
            );
        }
    }

    public String decryptTrainingMessage(Envelope envelope) {

        if (envelope == null
                || envelope.keyBase64() == null
                || envelope.nonceBase64() == null
                || envelope.ciphertextBase64() == null
                || envelope.keyBase64().length() > 64
                || envelope.nonceBase64().length() > 64
                || envelope.ciphertextBase64().length() > 32768) {

            throw new IllegalArgumentException(
                    "Invalid training envelope."
            );
        }

        try {
            Base64.Decoder decoder = Base64.getDecoder();

            byte[] key = decoder.decode(envelope.keyBase64());
            byte[] nonce = decoder.decode(envelope.nonceBase64());
            byte[] ciphertext =
                    decoder.decode(envelope.ciphertextBase64());

            if (key.length != KEY_BYTES
                    || nonce.length != NONCE_BYTES
                    || ciphertext.length < 16) {

                throw new IllegalArgumentException(
                        "Invalid AES-GCM parameters."
                );
            }

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(TAG_BITS, nonce)
            );

            cipher.updateAAD(AAD);

            return new String(
                    cipher.doFinal(ciphertext),
                    StandardCharsets.UTF_8
            );

        } catch (GeneralSecurityException ex) {
            throw new IllegalArgumentException(
                    "AES-GCM authentication failed."
            );
        }
    }
}
