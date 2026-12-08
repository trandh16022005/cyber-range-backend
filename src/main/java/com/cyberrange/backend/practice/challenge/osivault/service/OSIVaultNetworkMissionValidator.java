package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class OSIVaultNetworkMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultNetworkMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.NETWORK;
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

            case 1 -> validateNetworkConcept(
                    mission, content, parent, answer
            );

            case 2 -> validateObservationOrder(
                    mission, content, parent, answer
            );

            case 3 -> validateFragmentOrder(
                    mission, content, parent, answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown network mission."
            );
        };
    }

    private OSIVaultValidationResult validateNetworkConcept(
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
                        "networkConcept", selected,
                        "source",
                        artifactCodec.decode(parent.content())
                )
        );
    }

    private OSIVaultValidationResult validateObservationOrder(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        List<Map<String, Object>> orderedRecords =
                content.records()
                        .stream()
                        .sorted(
                                Comparator.comparing(
                                        record ->
                                                stringValue(
                                                        record,
                                                        "time"
                                                )
                                )
                        )
                        .toList();

        if (!matcher.matchesOrder(
                answer,
                recordIds(orderedRecords)
        )) {
            return incorrect();
        }

        List<String> stations =
                orderedRecords.stream()
                        .map(record ->
                                stringValue(record, "station")
                        )
                        .toList();

        return success(
                mission,
                parent,
                Map.of(
                        "observations", orderedRecords,
                        "stations", stations,
                        "originStation", stations.get(0)
                )
        );
    }

    private OSIVaultValidationResult validateFragmentOrder(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        List<Map<String, Object>> orderedFragments =
                sortByNumber(
                        content.records(),
                        "position"
                );

        if (!matcher.matchesOrder(
                answer,
                recordIds(orderedFragments)
        )) {
            return incorrect();
        }

        String recoveredText =
                orderedFragments.stream()
                        .map(record ->
                                stringValue(record, "text")
                        )
                        .collect(Collectors.joining(" "));

        return success(
                mission,
                parent,
                Map.of(
                        "fragments", orderedFragments,
                        "recoveredText", recoveredText,
                        "source",
                        artifactCodec.decode(parent.content())
                )
        );
    }
}
