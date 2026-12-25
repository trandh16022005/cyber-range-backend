package com.cyberrange.backend.practice.challenge.tlsvault.service;

import org.springframework.stereotype.Component;

import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.Mission;

@Component
public class TLSVaultHintEngine {

    public String getHint(Mission mission, int level) {

        if (level < 1 || level > 3) {
            throw new IllegalArgumentException("Invalid hint level.");
        }

        String[] hints = switch (mission) {

            case HTTPS_ANALYSIS -> new String[]{
                "HTTPS uses TLS to protect communication.",
                "Compare previous and current protocol records.",
                "Identify HTTP records and deprecated TLS versions separately."
            };

            case CRYPTOGRAPHIC_RECOVERY -> new String[]{
                "RSA uses modular arithmetic with two distinct primes.",
                "Calculate n, Euler's totient and the modular inverse of e.",
                "Use the supplied training AES key and nonce, then compare the SHA-256 digest with the trusted reference."
            };

            case SECURE_COMMUNICATION -> new String[]{
                "A trusted certificate must be valid for the intended hostname.",
                "Check issuer trust, validity period and hostname matching.",
                "Apply the fictional enterprise policy requiring HTTPS, TLS 1.3 and certificate validation."
            };
        };

        return hints[level - 1];
    }

    public int penalty(int level) {
        if (level < 1 || level > 3) {
            throw new IllegalArgumentException("Invalid hint level.");
        }

        return level;
    }
}
