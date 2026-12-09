package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class OSIVaultPhysicalMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultPhysicalMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.PHYSICAL;
    }

    // ==================================================
    // MISSION VALIDATION DISPATCHER
    // ==================================================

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

    // ==================================================
    // L1-M1: SIGNAL INVESTIGATION
    // ==================================================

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
                Map.of(
                        "signal", selected,
                        "referenceFrequency",
                        referenceFrequency
                )
        );
    }

    // ==================================================
    // L1-M2: NOISE FILTERING
    // ==================================================

    private OSIVaultValidationResult validateSamples(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(parent);

        Map<String, Object> selectedSignal =
                artifactCodec.requireObject(
                        parentPayload,
                        "signal"
                );

        String signalId =
                artifactCodec.requireString(
                        selectedSignal,
                        "id"
                );

        if (!signalId.equals(
                stringValue(
                        content.metadata(),
                        "signalId"
                )
        )) {

            throw new IllegalStateException(
                    "Signal artifact reference mismatch."
            );
        }

        int lowMin = intValue(
                content.metadata(),
                "lowRangeMin"
        );

        int lowMax = intValue(
                content.metadata(),
                "lowRangeMax"
        );

        int highMin = intValue(
                content.metadata(),
                "highRangeMin"
        );

        int highMax = intValue(
                content.metadata(),
                "highRangeMax"
        );

        validateAmplitudeRanges(
                lowMin,
                lowMax,
                highMin,
                highMax
        );

        int expectedBitCount = intValue(
                content.metadata(),
                "expectedBitCount"
        );

        List<Map<String, Object>> validSamples =
                matchingRecords(
                        content,
                        record -> {

                            int amplitude =
                                    intValue(
                                            record,
                                            "amplitude"
                                    );

                            return isValidAmplitude(
                                    amplitude,
                                    lowMin,
                                    lowMax,
                                    highMin,
                                    highMax
                            );
                        }
                );

        // Validate the generated signal length.

        if (expectedBitCount <= 0
                || expectedBitCount % 8 != 0
                || validSamples.size()
                != expectedBitCount) {

            throw new IllegalStateException(
                    "Invalid synthetic signal length."
            );
        }

        List<Map<String, Object>> orderedSamples =
                sortByNumber(
                        validSamples,
                        "position"
                );

        validateSamplePositions(orderedSamples);

        // Validate the submitted sample selection.

        if (!matcher.matchesMultiple(
                answer,
                recordIds(validSamples)
        )) {
            return incorrect();
        }

        // Preserve the verified signal for L1-M3.

        return success(
                mission,
                parent,
                Map.of(
                        "signalId", signalId,
                        "samples", orderedSamples,
                        "sampleCount", orderedSamples.size(),
                        "expectedBitCount", expectedBitCount,
                        "lowRangeMin", lowMin,
                        "lowRangeMax", lowMax,
                        "highRangeMin", highMin,
                        "highRangeMax", highMax
                )
        );
    }

    // ==================================================
    // L1-M3: BINARY RECONSTRUCTION
    // ==================================================

    private OSIVaultValidationResult validateBinary(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> payload =
                artifactCodec.requirePayload(parent);

        List<Map<String, Object>> samples =
                requireSamples(payload);

        int lowMin =
                intValue(payload, "lowRangeMin");

        int lowMax =
                intValue(payload, "lowRangeMax");

        int highMin =
                intValue(payload, "highRangeMin");

        int highMax =
                intValue(payload, "highRangeMax");

        int expectedBitCount =
                intValue(payload, "expectedBitCount");

        int sampleCount =
                intValue(payload, "sampleCount");

        validateAmplitudeRanges(
                lowMin,
                lowMax,
                highMin,
                highMax
        );

        List<Map<String, Object>> orderedSamples =
                sortByNumber(
                        samples,
                        "position"
                );

        validateSamplePositions(orderedSamples);

        if (expectedBitCount <= 0
                || expectedBitCount % 8 != 0
                || samples.size() != expectedBitCount
                || samples.size() != sampleCount) {

            throw new IllegalStateException(
                    "Verified sample count mismatch."
            );
        }

        // Reconstruct the verified synthetic bitstream.

        StringBuilder binary =
                new StringBuilder(expectedBitCount);

        for (Map<String, Object> sample : orderedSamples) {

            int amplitude =
                    intValue(sample, "amplitude");

            if (amplitude >= lowMin
                    && amplitude <= lowMax) {

                binary.append('0');

            } else if (amplitude >= highMin
                    && amplitude <= highMax) {

                binary.append('1');

            } else {

                throw new IllegalStateException(
                        "Invalid amplitude in clean signal."
                );
            }
        }

        String expectedBinary =
                binary.toString();

        // Validate byte alignment.

        if (expectedBinary.isEmpty()
                || expectedBinary.length() % 8 != 0
                || expectedBinary.length()
                != expectedBitCount) {

            throw new IllegalStateException(
                    "Recovered bitstream is not byte-aligned."
            );
        }

        // Validate the submitted binary reconstruction.

        if (!matcher.matchesBinary(
                answer,
                expectedBinary
        )) {
            return incorrect();
        }

        // Create the final Physical Layer artifact.

        return success(
                mission,
                parent,
                Map.of(
                        "signalId",
                        artifactCodec.requireString(
                                payload,
                                "signalId"
                        ),
                        "bitstream", expectedBinary,
                        "bitCount", expectedBinary.length(),
                        "byteCount", expectedBinary.length() / 8,
                        "bitsPerByte", 8
                )
        );
    }

    // ==================================================
    // SAMPLE PAYLOAD EXTRACTION
    // ==================================================

    private List<Map<String, Object>> requireSamples(
            Map<String, Object> payload
    ) {

        Object rawSamples =
                payload.get("samples");

        if (!(rawSamples instanceof List<?> source)
                || source.isEmpty()) {

            throw new IllegalStateException(
                    "Verified signal samples are unavailable."
            );
        }

        List<Map<String, Object>> samples =
                new ArrayList<>();

        for (Object item : source) {

            if (!(item instanceof Map<?, ?> rawSample)) {

                throw new IllegalStateException(
                        "Invalid verified signal sample."
                );
            }

            Map<String, Object> sample =
                    new LinkedHashMap<>();

            for (var entry : rawSample.entrySet()) {

                if (!(entry.getKey() instanceof String key)
                        || key.isBlank()
                        || entry.getValue() == null) {

                    throw new IllegalStateException(
                            "Invalid signal sample field."
                    );
                }

                sample.put(
                        key,
                        entry.getValue()
                );
            }

            artifactCodec.requireString(sample, "id");
            artifactCodec.requireInteger(sample, "position");
            artifactCodec.requireInteger(sample, "amplitude");

            samples.add(sample);
        }

        return List.copyOf(samples);
    }

    // ==================================================
    // AMPLITUDE VALIDATION
    // ==================================================

    private boolean isValidAmplitude(
            int amplitude,
            int lowMin,
            int lowMax,
            int highMin,
            int highMax
    ) {

        return (amplitude >= lowMin
                && amplitude <= lowMax)
                || (amplitude >= highMin
                && amplitude <= highMax);
    }

    private void validateAmplitudeRanges(
            int lowMin,
            int lowMax,
            int highMin,
            int highMax
    ) {

        if (lowMin < 0
                || lowMax < lowMin
                || highMin <= lowMax
                || highMax < highMin
                || highMax > 100) {

            throw new IllegalStateException(
                    "Invalid synthetic amplitude ranges."
            );
        }
    }

    // ==================================================
    // SAMPLE POSITION VALIDATION
    // ==================================================

    private void validateSamplePositions(
            List<Map<String, Object>> samples
    ) {

        Set<String> sampleIds =
                new HashSet<>();

        Set<Integer> positions =
                new HashSet<>();

        for (Map<String, Object> sample : samples) {

            String sampleId =
                    artifactCodec.requireString(
                            sample,
                            "id"
                    );

            int position =
                    artifactCodec.requireInteger(
                            sample,
                            "position"
                    );

            if (position <= 0) {

                throw new IllegalStateException(
                        "Invalid signal sample position."
                );
            }

            if (!sampleIds.add(sampleId)) {

                throw new IllegalStateException(
                        "Duplicate signal sample identifier."
                );
            }

            if (!positions.add(position)) {

                throw new IllegalStateException(
                        "Duplicate signal sample position."
                );
            }
        }
    }
}
