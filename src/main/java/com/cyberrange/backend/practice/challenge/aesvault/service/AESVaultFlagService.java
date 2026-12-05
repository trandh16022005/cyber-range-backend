package com.cyberrange.backend.practice.challenge.aesvault.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

@Service
public class AESVaultFlagService {

    private static final SecureRandom RANDOM =
            new SecureRandom();

    public String generateFlag() {

        byte[] randomBytes = new byte[16];

        RANDOM.nextBytes(randomBytes);

        return "FLAG{AESVAULT_"
                + HexFormat.of().formatHex(randomBytes)
                + "}";
    }

    public String digest(
            Long userId,
            Long attemptId,
            String flag
    ) {

        String value = userId
                + ":"
                + attemptId
                + ":"
                + flag;

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 is unavailable.",
                    exception
            );
        }
    }

    public boolean verify(
            Long userId,
            Long attemptId,
            String submittedFlag,
            String expectedDigest
    ) {

        if (submittedFlag == null
                || expectedDigest == null
                || submittedFlag.isBlank()) {

            return false;
        }

        String actualDigest = digest(
                userId,
                attemptId,
                submittedFlag.strip()
        );

        return MessageDigest.isEqual(
                actualDigest.getBytes(
                        StandardCharsets.US_ASCII
                ),
                expectedDigest.getBytes(
                        StandardCharsets.US_ASCII
                )
        );
    }
}