package com.cyberrange.backend.practice.challenge.tlsvault.service;

import java.math.BigInteger;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.cyberrange.backend.practice.challenge.tlsvault.dataset.TLSVaultDataset;
import com.cyberrange.backend.practice.challenge.tlsvault.crypto.TLSVaultRsaEngine;
import com.cyberrange.backend.practice.challenge.tlsvault.crypto.TLSVaultHashEngine;

@Component
public class TLSVaultMissionValidator {

    private final TLSVaultRsaEngine rsa;
    private final TLSVaultHashEngine hash;

    public TLSVaultMissionValidator(
            TLSVaultRsaEngine rsa,
            TLSVaultHashEngine hash
    ) {
        this.rsa = rsa;
        this.hash = hash;
    }

    public record ProtocolAnswer(
            Set<String> insecureHttpSessions,
            Set<String> legacyTlsSessions,
            boolean downgradeEvidenceIdentified
    ) {}

    public record CryptoAnswer(
            BigInteger n,
            BigInteger phi,
            BigInteger d,
            BigInteger ciphertext,
            BigInteger recoveredMessage,
            String recoveredPlaintext,
            String sha256
    ) {}

    public record PolicyAnswer(
            String certificateId,
            boolean enforceHttps,
            boolean enableHsts,
            boolean requireTls13,
            boolean disableLegacyRsaTransport,
            boolean validateCertificateChain,
            boolean verifyHostname
    ) {}

    public boolean validateProtocol(
            TLSVaultDataset dataset,
            ProtocolAnswer answer
    ) {
        if (answer == null) return false;

        Set<String> insecure = dataset.connections().stream()
                .filter(c -> "HTTP".equals(c.currentProtocol()))
                .map(TLSVaultDataset.ConnectionRecord::id)
                .collect(Collectors.toSet());

        Set<String> legacy = dataset.connections().stream()
                .filter(c -> "1.0".equals(c.currentTlsVersion())
                        || "1.1".equals(c.currentTlsVersion()))
                .map(TLSVaultDataset.ConnectionRecord::id)
                .collect(Collectors.toSet());

        return insecure.equals(answer.insecureHttpSessions())
                && legacy.equals(answer.legacyTlsSessions())
                && answer.downgradeEvidenceIdentified();
    }

    public boolean validateCrypto(
            TLSVaultDataset dataset,
            CryptoAnswer answer
    ) {
        if (answer == null
                || answer.recoveredPlaintext() == null
                || answer.recoveredPlaintext().length() > 4096
                || answer.sha256() == null) {
            return false;
        }

        var exercise = dataset.rsa();

        var expected = rsa.calculate(
                exercise.p(),
                exercise.q(),
                exercise.e(),
                exercise.message()
        );

        return expected.n().equals(answer.n())
                && expected.phi().equals(answer.phi())
                && expected.d().equals(answer.d())
                && expected.ciphertext().equals(answer.ciphertext())
                && expected.recoveredMessage()
                    .equals(answer.recoveredMessage())
                && hash.verify(
                    answer.recoveredPlaintext(),
                    dataset.trustedDigest()
                )
                && dataset.trustedDigest()
                    .equalsIgnoreCase(answer.sha256());
    }

    public boolean validatePolicy(
            TLSVaultDataset dataset,
            PolicyAnswer answer
    ) {
        if (answer == null) return false;

        boolean validCertificate =
                dataset.certificates().stream()
                .anyMatch(c ->
                        c.id().equals(answer.certificateId())
                        && c.trustedIssuer()
                        && c.withinValidity()
                        && c.hostnameMatches()
                );

        return validCertificate
                && answer.enforceHttps()
                && answer.enableHsts()
                && answer.requireTls13()
                && answer.disableLegacyRsaTransport()
                && answer.validateCertificateChain()
                && answer.verifyHostname();
    }
}
