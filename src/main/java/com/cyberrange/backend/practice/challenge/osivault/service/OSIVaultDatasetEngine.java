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

    private final OSIVaultDatasetValidator datasetValidator;

    public OSIVaultDatasetEngine(
            OSIVaultDatasetValidator datasetValidator
    ) {
        this.datasetValidator = datasetValidator;
    }

    // ==================================================
    // GENERATE DATASET
    // ==================================================

    public OSIVaultDataset generate() {

        String datasetId = UUID.randomUUID().toString();

        String archiveId = identifier("NX07");
        String transmissionId = identifier("TX");
        String sessionReference = identifier("SESSION");
        String messageId = identifier("MSG");
        String recoveryReference = identifier("REC");

        String channelId = String.format(
                Locale.ROOT,
                "CH-%02d",
                random.nextInt(90) + 10
        );

        String originalMessage = """
                NEXUS-07 research archive recovered.
                Archive reference: %s.
                Recovery reference: %s.
                All research records are preserved.
                Proceed to final integrity verification.
                """.formatted(
                archiveId,
                recoveryReference
        ).strip();

        Map<String, String> resources =
                new LinkedHashMap<>();

        // ==================================================
        // PUBLIC SCENARIO RESOURCES
        // ==================================================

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

        // ==================================================
        // SERVER-SIDE SYNTHETIC DATASET RESOURCES
        // ==================================================

        resources.put("dataset-profile", "CHAINED_V1");

        // Archive identity.

        resources.put("archive-id", archiveId);
        resources.put("channel-id", channelId);

        // Network identity.

        resources.put("origin-station", "NEXUS-07");
        resources.put("destination-station", "ARCHIVE");

        // Transmission and session identity.

        resources.put("transmission-id", transmissionId);
        resources.put("session-reference", sessionReference);
        resources.put("message-id", messageId);
        resources.put("recovery-reference", recoveryReference);

        // Protocol definitions.

        resources.put("session-protocol", "AETHER-SESSION/1.0");
        resources.put("application-protocol", "AETHER/1.0");

        // Presentation definitions.

        resources.put("content-format", "text/plain");
        resources.put("character-set", "UTF-8");
        resources.put("content-encoding", "BASE64");

        // Original application message.

        resources.put("original-message", originalMessage);

        // ==================================================
        // CREATE DATASET
        // ==================================================

        OSIVaultDataset dataset = new OSIVaultDataset(
                OSIVaultDataset.SCHEMA_VERSION,
                datasetId,
                "NEXUS-07-LAST-SIGNAL",
                resources
        );

        // ==================================================
        // VALIDATE DATASET
        // ==================================================

        datasetValidator.validateDataset(dataset);

        return dataset;
    }

    // ==================================================
    // IDENTIFIER GENERATOR
    // ==================================================

    private String identifier(String prefix) {

        return String.format(
                Locale.ROOT,
                "%s-%06d",
                prefix,
                random.nextInt(1_000_000)
        );
    }
}
