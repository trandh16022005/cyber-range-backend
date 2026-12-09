package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

public abstract class OSIVaultAbstractMissionValidator
        implements OSIVaultMissionValidator {

    private static final int ARTIFACT_SCHEMA_VERSION = 1;

    protected final OSIVaultAnswerMatcher matcher;

    protected final OSIVaultArtifactCodec artifactCodec;

    protected OSIVaultAbstractMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {

        this.matcher = Objects.requireNonNull(
                matcher,
                "Answer matcher is required."
        );

        this.artifactCodec = Objects.requireNonNull(
                artifactCodec,
                "Artifact codec is required."
        );
    }

    // ==================================================
    // SHARED MISSION VALIDATION ENTRY POINT
    // ==================================================

    @Override
    public final OSIVaultValidationResult validate(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parentArtifact,
            OSIVaultMissionAnswer answer
    ) {

        Objects.requireNonNull(
                dataset,
                "Dataset is required."
        );

        Objects.requireNonNull(
                mission,
                "Mission is required."
        );

        Objects.requireNonNull(
                content,
                "Mission content is required."
        );

        Objects.requireNonNull(
                answer,
                "Mission answer is required."
        );

        validateMissionDefinition(mission, content);

        validateParentArtifact(mission, parentArtifact);

        validateRecordIdentifiers(content.records());

        OSIVaultValidationResult result =
                validateMission(
                        dataset,
                        mission,
                        content,
                        parentArtifact,
                        answer
                );

        return Objects.requireNonNull(
                result,
                "Mission validation result is required."
        );
    }

    // ==================================================
    // LAYER-SPECIFIC VALIDATION CONTRACT
    // ==================================================

    protected abstract OSIVaultValidationResult validateMission(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parentArtifact,
            OSIVaultMissionAnswer answer
    );

    // ==================================================
    // MISSION DEFINITION VALIDATION
    // ==================================================

    private void validateMissionDefinition(
            OSIVaultMission mission,
            OSIVaultMissionContent content
    ) {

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

        if (!mission.toolId().equals(content.toolId())) {

            throw new IllegalStateException(
                    "Mission tool mismatch."
            );
        }

        if (mission.sequence() < 1
                || mission.sequence() > 3) {

            throw new IllegalStateException(
                    "Invalid mission sequence."
            );
        }
    }

    // ==================================================
    // PARENT ARTIFACT VALIDATION
    // ==================================================

    private void validateParentArtifact(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    ) {

        // The first Physical Layer mission has no
        // previously recovered artifact.

        if (mission.globalSequence() == 1) {

            if (parentArtifact != null) {

                throw new IllegalStateException(
                        "The first mission must not have "
                                + "a parent artifact."
                );
            }

            return;
        }

        if (parentArtifact == null) {

            throw new IllegalStateException(
                    "Required parent artifact is unavailable."
            );
        }

        if (!mission.inputArtifactType()
                .equals(parentArtifact.type())) {

            throw new IllegalStateException(
                    "Parent artifact type mismatch."
            );
        }

        int expectedParentLayer =
                mission.sequence() == 1
                        ? mission.layer().getNumber() - 1
                        : mission.layer().getNumber();

        int expectedParentSequence =
                mission.sequence() == 1
                        ? 3
                        : mission.sequence() - 1;

        String expectedParentMissionId =
                "L" + expectedParentLayer
                        + "-M" + expectedParentSequence;

        if (parentArtifact.layerNumber()
                != expectedParentLayer) {

            throw new IllegalStateException(
                    "Parent artifact layer mismatch."
            );
        }

        if (!expectedParentMissionId.equals(
                parentArtifact.missionId()
        )) {

            throw new IllegalStateException(
                    "Parent artifact mission mismatch."
            );
        }

        // Decode and validate the shared artifact envelope.

        Map<String, Object> envelope =
                artifactCodec.decode(
                        parentArtifact.content()
                );

        artifactCodec.validateEnvelope(
                parentArtifact,
                envelope
        );
    }

    // ==================================================
    // STRING FIELD EXTRACTION
    // ==================================================

    protected String stringValue(
            Map<String, Object> record,
            String field
    ) {

        Objects.requireNonNull(
                record,
                "Record is required."
        );

        Objects.requireNonNull(
                field,
                "Field name is required."
        );

        Object value = record.get(field);

        if (!(value instanceof String text)) {

            throw new IllegalStateException(
                    "Invalid string field: " + field
            );
        }

        // Preserve whitespace, empty separators,
        // and original newline characters.

        return text;
    }

    // ==================================================
    // EXACT INTEGER FIELD EXTRACTION
    // ==================================================

    protected int intValue(
            Map<String, Object> record,
            String field
    ) {

        Objects.requireNonNull(
                record,
                "Record is required."
        );

        Objects.requireNonNull(
                field,
                "Field name is required."
        );

        // Reject fractional values and integer overflow.

        return artifactCodec.requireInteger(
                record,
                field
        );
    }

    // ==================================================
    // RECORD FILTERING
    // ==================================================

    protected List<Map<String, Object>> matchingRecords(
            OSIVaultMissionContent content,
            Predicate<Map<String, Object>> predicate
    ) {

        Objects.requireNonNull(
                content,
                "Mission content is required."
        );

        Objects.requireNonNull(
                predicate,
                "Record predicate is required."
        );

        return content.records()
                .stream()
                .filter(predicate)
                .toList();
    }

    // ==================================================
    // RECORD IDENTIFIER EXTRACTION
    // ==================================================

    protected List<String> recordIds(
            List<Map<String, Object>> records
    ) {

        validateRecordIdentifiers(records);

        return records.stream()
                .map(record -> stringValue(record, "id"))
                .toList();
    }

    // ==================================================
    // NUMERIC RECORD ORDERING
    // ==================================================

    protected List<Map<String, Object>> sortByNumber(
            List<Map<String, Object>> records,
            String field
    ) {

        Objects.requireNonNull(
                records,
                "Records are required."
        );

        Objects.requireNonNull(
                field,
                "Sort field is required."
        );

        // Validate every value, including single-record lists.

        for (Map<String, Object> record : records) {

            intValue(record, field);
        }

        return records.stream()
                .sorted(
                        Comparator.comparingInt(
                                record -> intValue(
                                        record,
                                        field
                                )
                        )
                )
                .toList();
    }

    // ==================================================
    // SINGLE RECORD VALIDATION
    // ==================================================

    protected Map<String, Object> requireSingleRecord(
            List<Map<String, Object>> records
    ) {

        Objects.requireNonNull(
                records,
                "Records are required."
        );

        if (records.size() != 1) {

            throw new IllegalStateException(
                    "Expected exactly one matching record."
            );
        }

        validateRecordIdentifiers(records);

        return records.getFirst();
    }

    // ==================================================
    // SHARED RECORD IDENTIFIER VALIDATION
    // ==================================================

    private void validateRecordIdentifiers(
            List<Map<String, Object>> records
    ) {

        Objects.requireNonNull(
                records,
                "Records are required."
        );

        Set<String> identifiers =
                new HashSet<>();

        for (Map<String, Object> record : records) {

            if (record == null) {

                throw new IllegalStateException(
                        "Mission record must not be null."
                );
            }

            String identifier =
                    stringValue(record, "id");

            if (identifier.isBlank()) {

                throw new IllegalStateException(
                        "Mission record identifier "
                                + "must not be blank."
                );
            }

            if (!identifiers.add(identifier)) {

                throw new IllegalStateException(
                        "Duplicate mission record identifier: "
                                + identifier
                );
            }
        }
    }

    // ==================================================
    // SUCCESSFUL VALIDATION AND ARTIFACT ENVELOPE
    // ==================================================

    protected OSIVaultValidationResult success(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            Map<String, Object> payload
    ) {

        Objects.requireNonNull(
                mission,
                "Mission is required."
        );

        Objects.requireNonNull(
                payload,
                "Artifact payload is required."
        );

        if (mission.layer() != layer()) {

            throw new IllegalStateException(
                    "Output artifact layer mismatch."
            );
        }

        validateParentArtifact(mission, parent);

        if (payload.isEmpty()) {

            throw new IllegalStateException(
                    "Artifact payload must not be empty."
            );
        }

        for (Map.Entry<String, Object> entry
                : payload.entrySet()) {

            if (entry.getKey() == null
                    || entry.getKey().isBlank()
                    || entry.getValue() == null) {

                throw new IllegalStateException(
                        "Invalid artifact payload field."
                );
            }
        }

        Map<String, Object> artifact =
                new LinkedHashMap<>();

        artifact.put(
                "schemaVersion",
                ARTIFACT_SCHEMA_VERSION
        );

        artifact.put(
                "missionId",
                mission.id()
        );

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

        artifact.put(
                "payload",
                new LinkedHashMap<>(payload)
        );

        String encodedArtifact =
                artifactCodec.encode(artifact);

        if (encodedArtifact == null
                || encodedArtifact.isBlank()) {

            throw new IllegalStateException(
                    "Encoded artifact content is unavailable."
            );
        }

        return OSIVaultValidationResult.success(
                encodedArtifact,
                OSIVaultArtifactCodec.CONTENT_TYPE
        );
    }

    // ==================================================
    // INCORRECT STUDENT ANSWER
    // ==================================================

    protected OSIVaultValidationResult incorrect() {

        return OSIVaultValidationResult.failure(
                "The submitted answer is incorrect. "
                        + "Review the available records."
        );
    }
}
