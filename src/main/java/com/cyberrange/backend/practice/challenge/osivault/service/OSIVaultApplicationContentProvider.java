package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultApplicationContentProvider
        extends OSIVaultAbstractContentProvider {

    public OSIVaultApplicationContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.APPLICATION;
    }

    @Override
    protected OSIVaultMissionContent buildContent(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Random random
    ) {

        return switch (mission.sequence()) {

            case 1 -> protocolInvestigation(
                    mission, parentArtifact, parentContent, random
            );

            case 2 -> messageReconstruction(
                    mission, parentArtifact, parentContent, random
            );

            case 3 -> messageVerification(
                    mission, parentArtifact, parentContent, random
            );

            default -> throw new IllegalArgumentException(
                    "Unknown application mission."
            );
        };
    }

    private OSIVaultMissionContent protocolInvestigation(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        List<Map<String, Object>> records = List.of(

                Map.of(
                        "id", "FIELD-A",
                        "field", "Origin",
                        "value", "NEXUS-07"
                ),

                Map.of(
                        "id", "FIELD-B",
                        "field", "Content-Type",
                        "value", "text/plain"
                ),

                Map.of(
                        "id", "FIELD-C",
                        "field", "Message-ID",
                        "value",
                        "MSG-" + (10000 + random.nextInt(90000))
                ),

                Map.of(
                        "id", "FIELD-D",
                        "field", "Body",
                        "value", "Archived research transmission"
                )
        );

        return content(
                mission,
                """
                Examine the fictional AETHER/1.0 message.
                Identify the field that uniquely identifies
                the application message.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "protocol", "AETHER/1.0",
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }

    private OSIVaultMissionContent messageReconstruction(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        List<String> fragments = List.of(
                "NEXUS-07 research archive recovered.",
                "All communication records are preserved.",
                "The recovery manifest is ready.",
                "Proceed to final integrity verification."
        );

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (int i = 0; i < fragments.size(); i++) {

            records.add(
                    OSIVaultContentSupport.record(
                            "id", "MESSAGE-PART-" + (i + 1),
                            "position", i + 1,
                            "text", fragments.get(i)
                    )
            );
        }

        return content(
                mission,
                """
                Reconstruct the fictional research message
                by arranging its fragments in their
                documented order.
                """,
                OSIVaultInteractionType.ORDERING,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "protocol", "AETHER/1.0",
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }

    private OSIVaultMissionContent messageVerification(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        String reference =
                "MSG-CHECK-" + (1000 + random.nextInt(9000));

        List<Map<String, Object>> records = List.of(

                Map.of(
                        "id", "MESSAGE-A",
                        "origin", "NEXUS-07",
                        "integrityLabel", reference,
                        "status", "COMPLETE"
                ),

                Map.of(
                        "id", "MESSAGE-B",
                        "origin", "NEXUS-02",
                        "integrityLabel", reference,
                        "status", "COMPLETE"
                ),

                Map.of(
                        "id", "MESSAGE-C",
                        "origin", "NEXUS-07",
                        "integrityLabel", reference + "-X",
                        "status", "COMPLETE"
                ),

                Map.of(
                        "id", "MESSAGE-D",
                        "origin", "NEXUS-07",
                        "integrityLabel", reference,
                        "status", "INCOMPLETE"
                )
        );

        return content(
                mission,
                """
                Identify the complete fictional message
                whose origin and integrity label match
                the recovery manifest.
                """,
                OSIVaultInteractionType.INTEGRITY_VERIFICATION,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "referenceOrigin", "NEXUS-07",
                        "referenceIntegrity", reference,
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }
}
