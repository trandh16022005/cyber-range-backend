package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultDataset;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Component
public class OSIVaultDatasetEngine {

    private final SecureRandom random = new SecureRandom();

    public OSIVaultDataset generate() {

        String datasetId = UUID.randomUUID().toString();

        String archiveId = String.format(
                Locale.ROOT,
                "NX07-%06d",
                random.nextInt(1_000_000)
        );

        String channelId = String.format(
                Locale.ROOT,
                "CH-%02d",
                random.nextInt(90) + 10
        );

        Map<String, String> resources =
                new LinkedHashMap<>();

        resources.put(
                "briefing",
                OSIVaultData.BRIEFING
        );

        resources.put(
                "archive-manifest",
                """
                ORGANIZATION: AETHER Research Corporation
                STATION: NEXUS-07
                OPERATION: Last Signal
                ARCHIVE: %s
                CHANNEL: %s
                STATUS: RECOVERY_REQUIRED
                RESOURCE_TYPE: EDUCATIONAL_SIMULATION
                """.formatted(archiveId, channelId)
        );

        resources.put(
                "recovery-policy",
                """
                Investigate only the supplied fictional archive.
                Preserve verified artifacts.
                Complete each mission in sequence.
                Verify data before continuing.
                """
        );

        return new OSIVaultDataset(
                OSIVaultDataset.SCHEMA_VERSION,
                datasetId,
                "NEXUS-07-LAST-SIGNAL",
                resources
        );
    }
}
