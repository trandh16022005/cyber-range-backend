package com.cyberrange.backend.practice.challenge.tlsvault.dataset;

import java.util.List;
import java.util.UUID;

import com.cyberrange.backend.practice.challenge.tlsvault.crypto.TLSVaultAesEngine;

public record TLSVaultDataset(
        UUID datasetId,
        String incidentId,
        List<ConnectionRecord> connections,
        RsaExercise rsa,
        TLSVaultAesEngine.Envelope envelope,
        String trustedDigest,
        List<CertificateRecord> certificates
) {
    public TLSVaultDataset {
        connections = List.copyOf(connections);
        certificates = List.copyOf(certificates);
    }

    public record ConnectionRecord(
            String id,
            String hostname,
            String previousProtocol,
            String currentProtocol,
            String previousTlsVersion,
            String currentTlsVersion
    ) {}

    public record RsaExercise(
            int p,
            int q,
            int e,
            int message
    ) {}

    public record CertificateRecord(
            String id,
            String hostname,
            boolean trustedIssuer,
            boolean withinValidity,
            boolean hostnameMatches
    ) {}
}
