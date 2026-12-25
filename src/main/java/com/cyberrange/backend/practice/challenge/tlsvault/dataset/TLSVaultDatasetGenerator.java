package com.cyberrange.backend.practice.challenge.tlsvault.dataset;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.cyberrange.backend.practice.challenge.tlsvault.crypto.TLSVaultAesEngine;
import com.cyberrange.backend.practice.challenge.tlsvault.crypto.TLSVaultHashEngine;
import com.cyberrange.backend.practice.challenge.tlsvault.crypto.TLSVaultRsaEngine;

@Component
public class TLSVaultDatasetGenerator {

    private final TLSVaultAesEngine aes;
    private final TLSVaultHashEngine hash;
    private final TLSVaultRsaEngine rsa;

    private final SecureRandom random = new SecureRandom();

    public TLSVaultDatasetGenerator(
            TLSVaultAesEngine aes,
            TLSVaultHashEngine hash,
            TLSVaultRsaEngine rsa
    ) {
        this.aes = aes;
        this.hash = hash;
        this.rsa = rsa;
    }

    public TLSVaultDataset generate() {

        UUID id = UUID.randomUUID();

        String incident = "NT-" +
                id.toString().substring(0, 8).toUpperCase();

        var connections =
                new ArrayList<TLSVaultDataset.ConnectionRecord>();

        connections.add(new TLSVaultDataset.ConnectionRecord(
                "NT-001", "portal.novatrust.example",
                "HTTPS", "HTTPS", "1.3", "1.3"
        ));

        connections.add(new TLSVaultDataset.ConnectionRecord(
                "NT-002", "billing.novatrust.example",
                "HTTPS", "HTTPS", "1.2", "1.2"
        ));

        connections.add(new TLSVaultDataset.ConnectionRecord(
                "NT-003", "reports.novatrust.example",
                "HTTPS", "HTTP", "1.3", "NONE"
        ));

        connections.add(new TLSVaultDataset.ConnectionRecord(
                "NT-004", "archive.novatrust.example",
                "HTTPS", "HTTPS", "1.2", "1.0"
        ));

        Collections.shuffle(connections, random);

        int[] primes = {
                53, 59, 61, 67, 71,
                73, 79, 83, 89, 97
        };

        int p = primes[random.nextInt(primes.length)];
        int q;

        do {
            q = primes[random.nextInt(primes.length)];
        } while (p == q);

        int e = 17;
        int message = 32 + random.nextInt(95);

        try {
            rsa.calculate(p, q, e, message);
        } catch (IllegalArgumentException ex) {
            e = 65537;

            // Use a valid small exponent for the toy modulus.
            for (int candidate : new int[]{3, 5, 7, 11, 13, 19}) {
                try {
                    rsa.calculate(p, q, candidate, message);
                    e = candidate;
                    break;
                } catch (IllegalArgumentException ignored) {
                    // Try the next educational exponent.
                }
            }

            rsa.calculate(p, q, e, message);
        }

        var rsaExercise = new TLSVaultDataset.RsaExercise(
                p, q, e, message
        );

        String plaintext =
                "NOVATRUST TRAINING RECORD | " + incident
                + " | INTEGRITY VERIFIED";

        var envelope = aes.encryptTrainingMessage(plaintext);

        var certificates =
                new ArrayList<TLSVaultDataset.CertificateRecord>();

        certificates.add(new TLSVaultDataset.CertificateRecord(
                "CERT-001", "portal.novatrust.example",
                true, true, true
        ));

        certificates.add(new TLSVaultDataset.CertificateRecord(
                "CERT-002", "portal.novatrust.example",
                true, false, true
        ));

        certificates.add(new TLSVaultDataset.CertificateRecord(
                "CERT-003", "portal.novatrust.example",
                false, true, true
        ));

        certificates.add(new TLSVaultDataset.CertificateRecord(
                "CERT-004", "other.novatrust.example",
                true, true, false
        ));

        Collections.shuffle(certificates, random);

        return new TLSVaultDataset(
                id,
                incident,
                List.copyOf(connections),
                rsaExercise,
                envelope,
                hash.sha256(plaintext),
                List.copyOf(certificates)
        );
    }
}
