package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class OSIVaultSessionContentProvider
        extends OSIVaultAbstractContentProvider {

    public OSIVaultSessionContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.SESSION;
    }

    @Override
    protected OSIVaultMissionContent buildContent(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Random random
    ) {

        return switch (mission.sequence()) {

            case 1 -> sessionIdentification(
                    mission, parentArtifact, parentContent, random
            );

            case 2 -> timelineAnalysis(
                    mission, parentArtifact, parentContent, random
            );

            case 3 -> sessionRecovery(
                    mission, parentArtifact, parentContent, random
            );

            default -> throw new IllegalArgumentException(
                    "Unknown session mission."
            );
        };
    }

    private OSIVaultMissionContent sessionIdentification(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        String reference =
                "SESSION-" + (10000 + random.nextInt(90000));

        List<Map<String, Object>> records = List.of(

                Map.of(
                        "id", "RECORD-A",
                        "sessionReference", reference,
                        "station", "NEXUS-07",
                        "state", "RECOVERABLE"
                ),

                Map.of(
                        "id", "RECORD-B",
                        "sessionReference", reference + "-B",
                        "station", "NEXUS-02",
                        "state", "CLOSED"
                ),

                Map.of(
                        "id", "RECORD-C",
                        "sessionReference", reference + "-C",
                        "station", "NEXUS-07",
                        "state", "INCOMPLETE"
                ),

                Map.of(
                        "id", "RECORD-D",
                        "sessionReference", reference + "-D",
                        "station", "NEXUS-04",
                        "state", "RECOVERABLE"
                )
        );

        return content(
                mission,
                """
                Identify the recoverable fictional session
                matching the station and reference.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "referenceSession", reference,
                        "referenceStation", "NEXUS-07",
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }

    private OSIVaultMissionContent timelineAnalysis(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        List<String> events = List.of(
                "SESSION_OPEN",
                "SESSION_ACTIVE",
                "CHECKPOINT",
                "SESSION_RESTORE",
                "SESSION_CLOSE"
        );

        List<Map<String, Object>> records =
                new ArrayList<>();

        int elapsed = random.nextInt(100);

        for (int i = 0; i < events.size(); i++) {

            elapsed += 10 + random.nextInt(40);

            records.add(
                    OSIVaultContentSupport.record(
                            "id", "EVENT-" + (i + 1),
                            "event", events.get(i),
                            "elapsedSeconds", elapsed
                    )
            );
        }

        return content(
                mission,
                """
                Reconstruct the fictional session timeline.
                Arrange the events by elapsed time.
                """,
                OSIVaultInteractionType.ORDERING,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "protocol", "AETHER-SESSION/1.0",
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }

    private OSIVaultMissionContent sessionRecovery(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> parentContent,
            Random random
    ) {

        List<Map<String, Object>> records = List.of(

                Map.of(
                        "id", "STATE-A",
                        "checkpoint", "COMPLETE",
                        "integrity", "MATCH",
                        "recoveryState", "READY"
                ),

                Map.of(
                        "id", "STATE-B",
                        "checkpoint", "INCOMPLETE",
                        "integrity", "MATCH",
                        "recoveryState", "WAITING"
                ),

                Map.of(
                        "id", "STATE-C",
                        "checkpoint", "COMPLETE",
                        "integrity", "MISMATCH",
                        "recoveryState", "INVALID"
                )
        );

        return content(
                mission,
                """
                Select the fictional session state with
                a complete checkpoint, matching integrity
                and ready recovery status.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                OSIVaultContentSupport.shuffled(records, random),
                Map.of(
                        "sourceArtifactId", parent.id(),
                        "sourceContent", parentContent
                )
        );
    }
}
