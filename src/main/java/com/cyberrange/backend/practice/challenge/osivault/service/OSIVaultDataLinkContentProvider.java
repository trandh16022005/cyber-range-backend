package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultDataLinkContentProvider
        extends OSIVaultAbstractContentProvider {

    public OSIVaultDataLinkContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.DATA_LINK;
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
                    Examine the recovered educational bitstream.
                    Identify which communication-layer description
                    corresponds to frame boundaries.
                    """,
                    OSIVaultInteractionType.SINGLE_SELECTION,
                    OSIVaultContentSupport.shuffled(
                            List.of(
                                    Map.<String, Object>of(
                                            "id", "A",
                                            "description",
                                            "Organizes data into frames"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "B",
                                            "description",
                                            "Defines application messages"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "C",
                                            "description",
                                            "Manages application sessions"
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
                    Compare the fictional archive integrity records.
                    Select the records whose observed label matches
                    the expected label.
                    """,
                    OSIVaultInteractionType.MULTIPLE_SELECTION,
                    OSIVaultContentSupport.shuffled(
                            List.of(
                                    Map.<String, Object>of(
                                            "id", "FRAME-A",
                                            "expected", "K7",
                                            "observed", "K7"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "FRAME-B",
                                            "expected", "M4",
                                            "observed", "M9"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "FRAME-C",
                                            "expected", "P2",
                                            "observed", "P2"
                                    )
                            ),
                            random
                    ),
                    Map.of(
                            "sourceArtifactId",
                            parentArtifact.id()
                    )
            );

            case 3 -> content(
                    mission,
                    """
                    Identify the part of a frame that carries
                    the encapsulated data for the next layer.
                    """,
                    OSIVaultInteractionType.SINGLE_SELECTION,
                    OSIVaultContentSupport.shuffled(
                            List.of(
                                    Map.<String, Object>of(
                                            "id", "HEADER",
                                            "description",
                                            "Frame control information"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "PAYLOAD",
                                            "description",
                                            "Encapsulated data"
                                    ),
                                    Map.<String, Object>of(
                                            "id", "TRAILER",
                                            "description",
                                            "Frame integrity information"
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
                    "Unknown data link mission."
            );
        };
    }
}
