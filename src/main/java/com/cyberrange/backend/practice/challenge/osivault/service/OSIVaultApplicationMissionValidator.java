package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class OSIVaultApplicationMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultApplicationMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.APPLICATION;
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

            case 1 -> validateProtocol(
                    mission, content, parent, answer
            );

            case 2 -> validateMessageOrder(
                    mission, content, parent, answer
            );

            case 3 -> validateMessageIntegrity(
                    mission, content, parent, answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown application mission."
            );
        };
    }

    private OSIVaultValidationResult validateProtocol(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> "Message-ID".equals(
                                        record.get("field")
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
                        "protocol", "AETHER/1.0",
                        "messageId",
                        stringValue(selected, "value"),
                        "messageStructure", content.records()
                )
        );
    }

    private OSIVaultValidationResult validateMessageOrder(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        List<Map<String, Object>> ordered =
                sortByNumber(
                        content.records(),
                        "position"
                );

        if (!matcher.matchesOrder(
                answer,
                recordIds(ordered)
        )) {
            return incorrect();
        }

        String message = ordered.stream()
                .map(record ->
                        stringValue(record, "text")
                )
                .collect(Collectors.joining(" "));

        Map<?, ?> parentPayload =
                requirePayload(parent);

        return success(
                mission,
                parent,
                Map.of(
                        "protocol", "AETHER/1.0",
                        "messageId",
                        requireText(parentPayload, "messageId"),
                        "recoveredMessage", message,
                        "fragmentCount", ordered.size()
                )
        );
    }

    private OSIVaultValidationResult validateMessageIntegrity(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        String referenceOrigin = stringValue(
                content.metadata(),
                "referenceOrigin"
        );

        String referenceIntegrity = stringValue(
                content.metadata(),
                "referenceIntegrity"
        );

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record ->
                                        Objects.equals(
                                                referenceOrigin,
                                                record.get("origin")
                                        )
                                                && Objects.equals(
                                                referenceIntegrity,
                                                record.get(
                                                        "integrityLabel"
                                                )
                                        )
                                                && "COMPLETE".equals(
                                                record.get("status")
                                        )
                        )
                );

        if (!matcher.matchesSingle(
                answer,
                stringValue(selected, "id")
        )) {
            return incorrect();
        }

        Map<?, ?> parentPayload =
                requirePayload(parent);

        return success(
                mission,
                parent,
                Map.of(
                        "protocol", "AETHER/1.0",
                        "originStation", referenceOrigin,
                        "messageId",
                        requireText(parentPayload, "messageId"),
                        "originalMessage",
                        requireText(
                                parentPayload,
                                "recoveredMessage"
                        ),
                        "messageIntegrity", referenceIntegrity,
                        "verifiedRecord", selected
                )
        );
    }

    private Map<?, ?> requirePayload(
            OSIVaultArtifact artifact
    ) {

        Object payload = artifactCodec
                .decode(artifact.content())
                .get("payload");

        if (!(payload instanceof Map<?, ?> result)) {

            throw new IllegalStateException(
                    "Invalid application artifact payload."
            );
        }

        return result;
    }

    private String requireText(
            Map<?, ?> payload,
            String field
    ) {

        Object value = payload.get(field);

        if (!(value instanceof String text)
                || text.isBlank()) {

            throw new IllegalStateException(
                    "Missing application field: " + field
            );
        }

        return text;
    }
}
