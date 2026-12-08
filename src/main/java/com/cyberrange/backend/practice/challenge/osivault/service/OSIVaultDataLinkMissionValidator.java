package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultDataLinkMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultDataLinkMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.DATA_LINK;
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

            case 1 -> validateFrameConcept(
                    mission, content, parent, answer
            );

            case 2 -> validateIntegrityRecords(
                    mission, content, parent, answer
            );

            case 3 -> validatePayloadConcept(
                    mission, content, parent, answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown data link mission."
            );
        };
    }

    private OSIVaultValidationResult validateFrameConcept(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> "A".equals(
                                        record.get("id")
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
                        "frameConcept", selected,
                        "source",
                        artifactCodec.decode(parent.content())
                )
        );
    }

    private OSIVaultValidationResult validateIntegrityRecords(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        List<Map<String, Object>> validRecords =
                matchingRecords(
                        content,
                        record -> Objects.equals(
                                record.get("expected"),
                                record.get("observed")
                        )
                );

        if (!matcher.matchesMultiple(
                answer,
                recordIds(validRecords)
        )) {
            return incorrect();
        }

        return success(
                mission,
                parent,
                Map.of(
                        "validRecords", validRecords,
                        "recordCount", validRecords.size()
                )
        );
    }

    private OSIVaultValidationResult validatePayloadConcept(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> "PAYLOAD".equals(
                                        record.get("id")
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
                        "payloadConcept", selected,
                        "source",
                        artifactCodec.decode(parent.content())
                )
        );
    }
}
