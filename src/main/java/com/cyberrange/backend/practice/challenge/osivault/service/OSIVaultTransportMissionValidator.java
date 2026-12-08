package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class OSIVaultTransportMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultTransportMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.TRANSPORT;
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

            case 1 -> validateSegments(
                    mission, content, parent, answer
            );

            case 2 -> validateSequence(
                    mission, content, parent, answer
            );

            case 3 -> validateStream(
                    mission, parent, answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown transport mission."
            );
        };
    }

    private OSIVaultValidationResult validateSegments(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        String reference = stringValue(
                content.metadata(),
                "referenceConversation"
        );

        List<Map<String, Object>> selected =
                matchingRecords(
                        content,
                        record -> Objects.equals(
                                reference,
                                record.get("conversation")
                        )
                );

        if (!matcher.matchesMultiple(
                answer,
                recordIds(selected)
        )) {
            return incorrect();
        }

        return success(
                mission,
                parent,
                Map.of(
                        "conversationId", reference,
                        "segments", sortByNumber(
                                selected, "position"
                        ),
                        "segmentCount", selected.size()
                )
        );
    }

    private OSIVaultValidationResult validateSequence(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        List<Map<String, Object>> ordered =
                sortByNumber(
                        content.records(),
                        "sequence"
                );

        if (!matcher.matchesOrder(
                answer,
                recordIds(ordered)
        )) {
            return incorrect();
        }

        Map<?, ?> parentPayload =
                requirePayload(parent);

        Object conversationId =
                parentPayload.get("conversationId");

        if (!(conversationId instanceof String reference)
                || reference.isBlank()) {

            throw new IllegalStateException(
                    "Conversation identifier is unavailable."
            );
        }

        return success(
                mission,
                parent,
                Map.of(
                        "conversationId", reference,
                        "orderedSegments", ordered
                )
        );
    }

    private OSIVaultValidationResult validateStream(
            OSIVaultMission mission,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<?, ?> payload = requirePayload(parent);

        Object rawSegments =
                payload.get("orderedSegments");

        if (!(rawSegments instanceof List<?> segments)
                || segments.isEmpty()) {

            throw new IllegalStateException(
                    "Ordered segments are unavailable."
            );
        }

        String expectedText = segments.stream()
                .map(segment -> {

                    if (!(segment instanceof Map<?, ?> record)
                            || !(record.get("content")
                            instanceof String text)) {

                        throw new IllegalStateException(
                                "Invalid segment content."
                        );
                    }

                    return text;
                })
                .collect(Collectors.joining(" "));

        if (!matcher.matchesText(
                answer,
                expectedText
        )) {
            return incorrect();
        }

        Object conversationId =
                payload.get("conversationId");

        if (!(conversationId instanceof String reference)
                || reference.isBlank()) {

            throw new IllegalStateException(
                    "Conversation identifier is unavailable."
            );
        }

        return success(
                mission,
                parent,
                Map.of(
                        "conversationId", reference,
                        "reassembledStream", expectedText,
                        "segmentCount", segments.size()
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
                    "Invalid transport artifact payload."
            );
        }

        return result;
    }
}
