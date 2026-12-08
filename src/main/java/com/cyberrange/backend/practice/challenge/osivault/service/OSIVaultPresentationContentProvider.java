package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultPresentationContentProvider
        extends OSIVaultAbstractContentProvider {

    public OSIVaultPresentationContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.PRESENTATION;
    }

    @Override
    protected OSIVaultMissionContent buildContent(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Random random
    ) {

        return switch (mission.sequence()) {

            case 1 -> formatIdentification(
                    mission, parentArtifact, parentContent, random
            );

            case 2 -> encodingReconstruction(
                    mission, parentArtifact, parentContent, random
            );

            case 3 -> integrityRecovery(
                    mission, parentArtifact, parentContent, random
            );

            default -> throw new IllegalArgumentException(
                    "Unknown presentation mission."
            );
        };
    }

    private OSIVaultMissionContent formatIdentification(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        List<Map<String, Object>> records = List.of(

                Map.of(
                        "id", "ENCODING",
                        "description",
                        "Changes the representation of data"
                ),

                Map.of(
                        "id", "COMPRESSION",
                        "description",
                        "Reduces the storage size of data"
                ),

                Map.of(
                        "id", "ENCRYPTION",
                        "description",
                        "Protects data confidentiality using a key"
                )
        );

        return content(
                mission,
                """
                Identify the operation that changes data
                representation without requiring a secret key.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }

    private OSIVaultMissionContent encodingReconstruction(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        String message =
                "NEXUS-07 RECOVERY RECORD "
                        + (1000 + random.nextInt(9000));

        String encoded = Base64.getEncoder()
                .encodeToString(
                        message.getBytes(
                                StandardCharsets.UTF_8
                        )
                );

        return content(
                mission,
                """
                Decode the fictional Base64 archive record.
                Preserve the original text, spaces and
                character case.
                """,
                OSIVaultInteractionType.TEXT_RECONSTRUCTION,
                List.of(
                        Map.of(
                                "id", "ENCODED-BLOCK",
                                "format", "BASE64",
                                "content", encoded
                        )
                ),
                Map.of(
                        "characterSet", "UTF-8",
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }

    private OSIVaultMissionContent integrityRecovery(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        String reference =
                "CHECK-" + (1000 + random.nextInt(9000));

        List<Map<String, Object>> records = List.of(

                Map.of(
                        "id", "BLOCK-A",
                        "observedLabel", reference,
                        "format", "UTF-8"
                ),

                Map.of(
                        "id", "BLOCK-B",
                        "observedLabel", reference + "-X",
                        "format", "UTF-8"
                ),

                Map.of(
                        "id", "BLOCK-C",
                        "observedLabel", reference,
                        "format", "UNKNOWN"
                )
        );

        return content(
                mission,
                """
                Select the fictional record whose
                integrity label and character format
                match the archive manifest.
                """,
                OSIVaultInteractionType.INTEGRITY_VERIFICATION,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "referenceLabel", reference,
                        "referenceFormat", "UTF-8",
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }
}
