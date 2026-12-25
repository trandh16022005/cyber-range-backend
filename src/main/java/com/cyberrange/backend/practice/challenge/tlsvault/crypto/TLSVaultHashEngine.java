package com.cyberrange.backend.practice.challenge.tlsvault.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

@Component
public class TLSVaultHashEngine {

    public String sha256(String message) {

        if (message == null || message.length() > 16384) {
            throw new IllegalArgumentException(
                    "Invalid training message."
            );
        }

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                    digest.digest(
                            message.getBytes(StandardCharsets.UTF_8)
                    )
            );

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 unavailable.", ex
            );
        }
    }

    public boolean verify(String message, String expectedHash) {

        if (expectedHash == null
                || !expectedHash.matches("[0-9a-fA-F]{64}")) {
            return false;
        }

        byte[] actual = HexFormat.of().parseHex(sha256(message));
        byte[] expected = HexFormat.of().parseHex(expectedHash);

        return MessageDigest.isEqual(actual, expected);
    }
}
