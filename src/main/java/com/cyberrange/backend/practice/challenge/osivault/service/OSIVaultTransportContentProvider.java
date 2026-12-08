package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultTransportContentProvider
        extends OSIVaultAbstractContentProvider {

    public OSIVaultTransportContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.TRANSPORT;
    }

    @Override
    protected OSIVaultMissionContent buildContent(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Random random
    ) {

        return switch (mission.sequence()) {

            case 1 -> segmentInvestigation(
                    mission, parentArtifact, parentContent, random
            );

            case 2 -> sequenceReconstruction(
                    mission, parentArtifact, parentContent, random
            );

            case 3 -> streamRecovery(
                    mission, parentArtifact, parentContent
            );

            default -> throw new IllegalArgumentException(
                    "Unknown transport mission."
            );
        };
    }

    private OSIVaultMissionContent segmentInvestigation(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        String reference =
                "CONV-" + (1000 + random.nextInt(9000));

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (int i = 1; i <= 8; i++) {

            records.add(
                    OSIVaultContentSupport.record(
                            "id", "SEG-" + i,
                            "conversation",
                            i % 2 == 0
                                    ? reference
                                    : reference + "-OTHER",
                            "position", i,
                            "recordType", "SIMULATED_SEGMENT"
                    )
            );
        }

        return content(
                mission,
                """
                Examine the fictional conversation archive.
                Select all records belonging to the
                reference conversation.
                """,
                OSIVaultInteractionType.MULTIPLE_SELECTION,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "referenceConversation", reference,
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }

    private OSIVaultMissionContent sequenceReconstruction(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        List<String> words = List.of(
                "NEXUS",
                "RECOVERY",
                "CHANNEL",
                "RESTORED"
        );

        int start = 100 + random.nextInt(900);

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (int i = 0; i < words.size(); i++) {

            records.add(
                    OSIVaultContentSupport.record(
                            "id", "PART-" + (i + 1),
                            "sequence", start + i * 10,
                            "content", words.get(i)
                    )
            );
        }

        return content(
                mission,
                """
                Arrange the educational segment records
                in ascending sequence order.
                """,
                OSIVaultInteractionType.ORDERING,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }

    private OSIVaultMissionContent streamRecovery(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent
    ) {

        return content(
                mission,
                """
                Reconstruct the archived text from the
                verified ordered records.

                Preserve the original word order and
                separate each word with one space.
                """,
                OSIVaultInteractionType.TEXT_RECONSTRUCTION,
                List.of(
                        Map.of(
                                "id", "ORDERED-STREAM",
                                "content", parentContent
                        )
                ),
                Map.of(
                        "separator", " ",
                        "sourceArtifactId", parent.id()
                )
        );
    }
}
