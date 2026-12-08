package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultSessionMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultSessionMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.SESSION;
    }

    @Override
    protected OSIVaultValidationResult validateMission(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        return switch (mission.sequence()) {

            case 1 -> validateSession(
                    mission, content, parent, answer
            );

            case 2 -> validateTimeline(
                    mission, content, parent, answer
            );

            case 3 -> validateRecovery(
                    mission, content, parent, answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown session mission."
            );
        };
    }

    private OSIVaultValidationResult validateSession(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        String reference = stringValue(
                content.metadata(),
                "referenceSession"
        );

        String station = stringValue(
                content.metadata(),
                "referenceStation"
        );

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record ->
                                        Objects.equals(
                                                reference,
                                                record.get(
                                                        "sessionReference"
                                                )
                                        )
                                                && Objects.equals(
                                                station,
                                                record.get("station")
                                        )
                                                && "RECOVERABLE".equals(
                                                record.get("state")
                                        )
                        )
                );

        if (!matcher.matchesSingle(
                answer,
                stringValue(selected, "id")
        )) {
            return incorrect();
        }

        return success(
                mission,
                parent,
                Map.of(
                        "sessionReference", reference,
                        "station", station,
                        "sessionRecord", selected
                )
        );
    }

    private OSIVaultValidationResult validateTimeline(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        List<Map<String, Object>> ordered =
                sortByNumber(
                        content.records(),
                        "elapsedSeconds"
                );

        if (!matcher.matchesOrder(
                answer,
                recordIds(ordered)
        )) {
            return incorrect();
        }

        return success(
                mission,
                parent,
                Map.of(
                        "sessionReference",
                        requireSessionReference(parent),
                        "protocol", "AETHER-SESSION/1.0",
                        "timeline", ordered,
                        "eventCount", ordered.size()
                )
        );
    }

    private OSIVaultValidationResult validateRecovery(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record ->
                                        "COMPLETE".equals(
                                                record.get("checkpoint")
                                        )
                                                && "MATCH".equals(
                                                record.get("integrity")
                                        )
                                                && "READY".equals(
                                                record.get("recoveryState")
                                        )
                        )
                );

        if (!matcher.matchesSingle(
                answer,
                stringValue(selected, "id")
        )) {
            return incorrect();
        }

        return success(
                mission,
                parent,
                Map.of(
                        "sessionReference",
                        requireSessionReference(parent),
                        "protocol", "AETHER-SESSION/1.0",
                        "recoveryState", "READY",
                        "verifiedState", selected
                )
        );
    }

    private String requireSessionReference(
            OSIVaultArtifact artifact
    ) {

        Object rawPayload = artifactCodec
                .decode(artifact.content())
                .get("payload");

        if (!(rawPayload instanceof Map<?, ?> payload)
                || !(payload.get("sessionReference")
                instanceof String reference)
                || reference.isBlank()) {

            throw new IllegalStateException(
                    "Session reference is unavailable."
            );
        }

        return reference;
    }
}
