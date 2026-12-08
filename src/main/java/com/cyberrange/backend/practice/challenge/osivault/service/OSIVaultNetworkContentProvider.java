package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultNetworkContentProvider
        extends OSIVaultAbstractContentProvider {

    public OSIVaultNetworkContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.NETWORK;
    }

    @Override
    protected OSIVaultMissionContent buildContent(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Random random
    ) {

        return switch (mission.sequence()) {

            case 1 -> content(
                    mission,
                    """
                    Identify the communication function
                    associated with the network layer.
                    """,
                    OSIVaultInteractionType.SINGLE_SELECTION,
                    OSIVaultContentSupport.shuffled(
                            List.of(
                                    Map.<String, Object>of(
                                            "id", "A",
                                            "description",
                                            "Logical addressing and routing"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "B",
                                            "description",
                                            "Physical signal representation"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "C",
                                            "description",
                                            "Application data formatting"
                                    )
                            ),
                            random
                    ),
                    Map.of(
                            "sourceArtifactId",
                            parentArtifact.id(),
                            "sourceContent",
                            parentContent
                    )
            );

            case 2 -> content(
                    mission,
                    """
                    Arrange the fictional observation records
                    in chronological order to reconstruct
                    the archived transmission timeline.
                    """,
                    OSIVaultInteractionType.ORDERING,
                    OSIVaultContentSupport.shuffled(
                            List.of(
                                    Map.<String, Object>of(
                                            "id", "OBS-A",
                                            "station", "NEXUS-07",
                                            "time", "08:00:01"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "OBS-B",
                                            "station", "RELAY-A",
                                            "time", "08:00:03"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "OBS-C",
                                            "station", "RELAY-C",
                                            "time", "08:00:06"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "OBS-D",
                                            "station", "ARCHIVE",
                                            "time", "08:00:09"
                                    )
                            ),
                            random
                    ),
                    Map.of(
                            "sourceArtifactId",
                            parentArtifact.id(),
                            "recordType",
                            "FICTIONAL_OBSERVATION"
                    )
            );

            case 3 -> content(
                    mission,
                    """
                    Reconstruct the fictional archive phrase
                    by arranging the supplied text fragments
                    according to their position labels.
                    """,
                    OSIVaultInteractionType.ORDERING,
                    OSIVaultContentSupport.shuffled(
                            List.of(
                                    Map.<String, Object>of(
                                            "id", "PART-A",
                                            "position", 1,
                                            "text", "RECOVERY"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "PART-B",
                                            "position", 2,
                                            "text", "ARCHIVE"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "PART-C",
                                            "position", 3,
                                            "text", "READY"
                                    )
                            ),
                            random
                    ),
                    Map.of(
                            "sourceArtifactId",
                            parentArtifact.id(),
                            "sourceContent",
                            parentContent
                    )
            );

            default -> throw new IllegalArgumentException(
                    "Unknown network layer mission."
            );
        };
    }
}
