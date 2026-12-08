package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class OSIVaultPhysicalMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultPhysicalMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.PHYSICAL;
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

            case 1 -> validateSignal(
                    mission, content, answer
            );

            case 2 -> validateSamples(
                    mission, content, parent, answer
            );

            case 3 -> validateBinary(
                    mission, parent, answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown physical mission."
            );
        };
    }

    private OSIVaultValidationResult validateSignal(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultMissionAnswer answer
    ) {

        int referenceFrequency = intValue(
                content.metadata(),
                "referenceFrequency"
        );

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> intValue(
                                        record,
                                        "frequency"
                                ) == referenceFrequency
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
                null,
                Map.of("signal", selected)
        );
    }

    private OSIVaultValidationResult validateSamples(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        int lowMin = intValue(
                content.metadata(), "lowRangeMin"
        );

        int lowMax = intValue(
                content.metadata(), "lowRangeMax"
        );

        int highMin = intValue(
                content.metadata(), "highRangeMin"
        );

        int highMax = intValue(
                content.metadata(), "highRangeMax"
        );

        List<Map<String, Object>> validSamples =
                matchingRecords(
                        content,
                        record -> {

                            int amplitude =
                                    intValue(record, "amplitude");

                            return (amplitude >= lowMin
                                    && amplitude <= lowMax)
                                    || (amplitude >= highMin
                                    && amplitude <= highMax);
                        }
                );

        if (!matcher.matchesMultiple(
                answer,
                recordIds(validSamples)
        )) {
            return incorrect();
        }

        List<Map<String, Object>> orderedSamples =
                sortByNumber(validSamples, "position");

        return success(
                mission,
                parent,
                Map.of(
                        "samples", orderedSamples,
                        "lowRangeMax", lowMax,
                        "highRangeMin", highMin
                )
        );
    }

    @SuppressWarnings("unchecked")
    private OSIVaultValidationResult validateBinary(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> decoded =
                artifactCodec.decode(parent.content());

        Map<String, Object> payload =
                (Map<String, Object>) decoded.get("payload");

        List<Map<String, Object>> samples =
                (List<Map<String, Object>>) payload.get("samples");

        int lowMax =
                intValue(payload, "lowRangeMax");

        String expectedBinary = samples.stream()
                .map(sample ->
                        intValue(sample, "amplitude") <= lowMax
                                ? "0"
                                : "1"
                )
                .collect(Collectors.joining());

        if (!matcher.matchesBinary(
                answer,
                expectedBinary
        )) {
            return incorrect();
        }

        return success(
                mission,
                parent,
                Map.of(
                        "bitstream", expectedBinary,
                        "bitCount", expectedBinary.length()
                )
        );
    }
}
