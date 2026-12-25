package com.cyberrange.backend.practice.challenge.tlsvault.crypto;

import java.math.BigInteger;
import java.util.Base64;

public final class TLSVaultCryptoSelfTest {

    private TLSVaultCryptoSelfTest() {}

    public static void main(String[] args) {

        TLSVaultRsaEngine rsa = new TLSVaultRsaEngine();
        TLSVaultAesEngine aes = new TLSVaultAesEngine();
        TLSVaultHashEngine hash = new TLSVaultHashEngine();

        var result = rsa.calculate(61, 53, 17, 65);

        require(result.n().equals(BigInteger.valueOf(3233)),
                "RSA modulus");

        require(result.phi().equals(BigInteger.valueOf(3120)),
                "RSA Euler totient");

        require(result.d().equals(BigInteger.valueOf(2753)),
                "RSA private exponent");

        require(result.ciphertext().equals(BigInteger.valueOf(2790)),
                "RSA ciphertext");

        require(result.verified(), "RSA round-trip");

        expectRejected(
                () -> rsa.calculate(61, 61, 17, 65),
                "RSA identical primes rejected"
        );

        expectRejected(
                () -> rsa.calculate(60, 53, 17, 65),
                "RSA composite parameter rejected"
        );

        String message = "TLSVault educational message";

        var envelope = aes.encryptTrainingMessage(message);

        require(message.equals(aes.decryptTrainingMessage(envelope)),
                "AES-128-GCM round-trip");

        byte[] modified = Base64.getDecoder()
                .decode(envelope.ciphertextBase64());

        modified[0] ^= 1;

        var invalidEnvelope = new TLSVaultAesEngine.Envelope(
                envelope.keyBase64(),
                envelope.nonceBase64(),
                Base64.getEncoder().encodeToString(modified)
        );

        expectRejected(
                () -> aes.decryptTrainingMessage(invalidEnvelope),
                "AES-GCM modified data rejected"
        );

        require(
                hash.sha256("abc").equals(
                        "ba7816bf8f01cfea414140de5dae2223"
                        + "b00361a396177a9cb410ff61f20015ad"
                ),
                "SHA-256 known test vector"
        );

        require(hash.verify(message, hash.sha256(message)),
                "SHA-256 matching digest");

        require(!hash.verify(message + "!", hash.sha256(message)),
                "SHA-256 modified message rejected");

        System.out.println("TLSVAULT CRYPTO SELF-TEST: PASS");
    }

    private static void require(boolean condition, String label) {

        if (!condition) {
            throw new IllegalStateException("FAIL: " + label);
        }

        System.out.println("PASS: " + label);
    }

    private static void expectRejected(
            Runnable action, String label) {

        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: " + label);
            return;
        }

        throw new IllegalStateException("FAIL: " + label);
    }
}
