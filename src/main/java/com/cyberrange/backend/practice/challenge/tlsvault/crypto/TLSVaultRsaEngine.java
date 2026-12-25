package com.cyberrange.backend.practice.challenge.tlsvault.crypto;

import java.math.BigInteger;

import org.springframework.stereotype.Component;

@Component
public class TLSVaultRsaEngine {

    public record Result(
            BigInteger p,
            BigInteger q,
            BigInteger n,
            BigInteger phi,
            BigInteger e,
            BigInteger d,
            BigInteger message,
            BigInteger ciphertext,
            BigInteger recoveredMessage
    ) {
        public boolean verified() {
            return message.equals(recoveredMessage);
        }
    }

    public Result calculate(int pValue, int qValue,
                            int eValue, int messageValue) {

        if (pValue < 3 || pValue > 199
                || qValue < 3 || qValue > 199
                || pValue == qValue) {
            throw new IllegalArgumentException(
                    "Use distinct educational primes between 3 and 199."
            );
        }

        BigInteger p = BigInteger.valueOf(pValue);
        BigInteger q = BigInteger.valueOf(qValue);
        BigInteger e = BigInteger.valueOf(eValue);
        BigInteger message = BigInteger.valueOf(messageValue);

        if (!p.isProbablePrime(40) || !q.isProbablePrime(40)) {
            throw new IllegalArgumentException(
                    "Both p and q must be prime."
            );
        }

        BigInteger n = p.multiply(q);

        BigInteger phi = p.subtract(BigInteger.ONE)
                .multiply(q.subtract(BigInteger.ONE));

        if (e.compareTo(BigInteger.ONE) <= 0
                || e.compareTo(phi) >= 0
                || !e.gcd(phi).equals(BigInteger.ONE)) {
            throw new IllegalArgumentException(
                    "Invalid educational public exponent."
            );
        }

        if (message.signum() < 0 || message.compareTo(n) >= 0) {
            throw new IllegalArgumentException(
                    "Message must satisfy 0 <= m < n."
            );
        }

        BigInteger d = e.modInverse(phi);
        BigInteger ciphertext = message.modPow(e, n);
        BigInteger recovered = ciphertext.modPow(d, n);

        return new Result(
                p, q, n, phi, e, d,
                message, ciphertext, recovered
        );
    }
}
