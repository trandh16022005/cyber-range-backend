package com.cyberrange.backend.practice.challenge.winwall.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

@Service
public class WinWallFlagService {

    private final SecureRandom random = new SecureRandom();

    public String generateFlag() {

        byte[] bytes = new byte[24];

        random.nextBytes(bytes);

        return "FLAG{WINWALL_"
                + HexFormat.of().formatHex(bytes)
                + "}";
    }

    public String digest(
            Long userId,
            Long attemptId,
            String flag
    ) {

        String value = userId + ":" + attemptId + ":" + flag;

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
            String flag,
            String expectedDigest
    ) {

        if (flag == null
                || expectedDigest == null
                || flag.length() > 200) {

            return false;
        }

        String actualDigest =
                digest(userId, attemptId, flag.strip());

        return MessageDigest.isEqual(
                actualDigest.getBytes(StandardCharsets.UTF_8),
                expectedDigest.getBytes(StandardCharsets.UTF_8)
        );
    }
}