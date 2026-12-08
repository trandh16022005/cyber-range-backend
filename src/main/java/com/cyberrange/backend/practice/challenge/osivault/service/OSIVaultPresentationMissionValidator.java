package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultPresentationMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultPresentationMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.PRESENTATION;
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

            case 1 -> validateFormat(
                    mission, content, parent, answer
            );

            case 2 -> validateDecoding(
                    mission, content, parent, answer
            );

            case 3 -> validateIntegrity(
                    mission, content, parent, answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown presentation mission."
            );
        };
    }

    private OSIVaultValidationResult validateFormat(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> "ENCODING".equals(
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
                        "operation", "ENCODING",
                        "formatRecord", selected
                )
        );
    }

    private OSIVaultValidationResult validateDecoding(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> block =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> "BASE64".equals(
                                        record.get("format")
                                )
                        )
                );

        String encoded =
                stringValue(block, "content");

        String decoded;

        try {

            decoded = new String(
                    Base64.getDecoder().decode(encoded),
                    StandardCharsets.UTF_8
            );

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    "Invalid educational archive block.",
                    exception
            );
        }

        if (!matcher.matchesText(
                answer,
                decoded
        )) {
            return incorrect();
        }

        return success(
                mission,
                parent,
                Map.of(
                        "encoding", "BASE64",
                        "characterSet", "UTF-8",
                        "decodedText", decoded
                )
        );
    }

    private OSIVaultValidationResult validateIntegrity(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        String referenceLabel = stringValue(
                content.metadata(),
                "referenceLabel"
        );

        String referenceFormat = stringValue(
                content.metadata(),
                "referenceFormat"
        );

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record ->
                                        Objects.equals(
                                                referenceLabel,
                                                record.get(
                                                        "observedLabel"
                                                )
                                        )
                                                && Objects.equals(
                                                referenceFormat,
                                                record.get("format")
                                        )
                        )
                );

        if (!matcher.matchesSingle(
                answer,
                stringValue(selected, "id")
        )) {
            return incorrect();
        }

        Object rawPayload = artifactCodec
                .decode(parent.content())
                .get("payload");

        if (!(rawPayload instanceof Map<?, ?> payload)
                || !(payload.get("decodedText")
                instanceof String decodedText)) {

            throw new IllegalStateException(
                    "Decoded presentation data is unavailable."
            );
        }

        return success(
                mission,
                parent,
                Map.of(
                        "contentFormat", referenceFormat,
                        "decodedText", decodedText,
                        "integrityLabel", referenceLabel,
                        "verifiedRecord", selected
                )
        );
    }
}
