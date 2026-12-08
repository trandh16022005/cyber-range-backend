package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

public abstract class OSIVaultAbstractMissionValidator
        implements OSIVaultMissionValidator {

    protected final OSIVaultAnswerMatcher matcher;

    protected final OSIVaultArtifactCodec artifactCodec;

    protected OSIVaultAbstractMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        this.matcher = matcher;
        this.artifactCodec = artifactCodec;
    }

    @Override
    public final OSIVaultValidationResult validate(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parentArtifact,
            OSIVaultMissionAnswer answer
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(mission);
        Objects.requireNonNull(content);
        Objects.requireNonNull(answer);

        if (mission.layer() != layer()) {
            throw new IllegalArgumentException(
                    "Mission layer mismatch."
            );
        }

        if (!mission.id().equals(content.missionId())) {
            throw new IllegalArgumentException(
                    "Mission content mismatch."
            );
        }

        if (mission.globalSequence() > 1) {

            if (parentArtifact == null
                    || !mission.inputArtifactType()
                    .equals(parentArtifact.type())) {

                throw new IllegalStateException(
                        "Required parent artifact is unavailable."
                );
            }
        }

        return validateMission(
                dataset,
                mission,
                content,
                parentArtifact,
                answer
        );
    }

    protected abstract OSIVaultValidationResult validateMission(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parentArtifact,
            OSIVaultMissionAnswer answer
    );

    protected String stringValue(
            Map<String, Object> record,
            String field
    ) {

        Object value = record.get(field);

        if (!(value instanceof String text)) {
            throw new IllegalStateException(
                    "Invalid string field: " + field
            );
        }

        return text;
    }

    protected int intValue(
            Map<String, Object> record,
            String field
    ) {

        Object value = record.get(field);

        if (!(value instanceof Number number)) {
            throw new IllegalStateException(
                    "Invalid numeric field: " + field
            );
        }

        return number.intValue();
    }

    protected List<Map<String, Object>> matchingRecords(
            OSIVaultMissionContent content,
            Predicate<Map<String, Object>> predicate
    ) {

        return content.records()
                .stream()
                .filter(predicate)
                .toList();
    }

    protected List<String> recordIds(
            List<Map<String, Object>> records
    ) {

        return records.stream()
                .map(record -> stringValue(record, "id"))
                .toList();
    }

    protected List<Map<String, Object>> sortByNumber(
            List<Map<String, Object>> records,
            String field
    ) {

        return records.stream()
                .sorted(
                        Comparator.comparingInt(
                                record -> intValue(record, field)
                        )
                )
                .toList();
    }

    protected Map<String, Object> requireSingleRecord(
            List<Map<String, Object>> records
    ) {

        if (records.size() != 1) {
            throw new IllegalStateException(
                    "Expected exactly one matching record."
            );
        }

        return records.get(0);
    }

    protected OSIVaultValidationResult success(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload
    ) {

        Map<String, Object> artifact =
                new LinkedHashMap<>();

        artifact.put("schemaVersion", 1);
        artifact.put("missionId", mission.id());
        artifact.put(
                "layerNumber",
                mission.layer().getNumber()
        );
        artifact.put(
                "artifactType",
                mission.outputArtifactType()
        );

        if (parent != null) {
            artifact.put(
                    "parentArtifactId",
                    parent.id()
            );
        }

        artifact.put("payload", payload);

        return OSIVaultValidationResult.success(
                artifactCodec.encode(artifact),
                OSIVaultArtifactCodec.CONTENT_TYPE
        );
    }

    protected OSIVaultValidationResult incorrect() {

        return OSIVaultValidationResult.failure(
                "The submitted answer is incorrect. "
                        + "Review the available records."
        );
    }
}
