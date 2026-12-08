package com.cyberrange.backend.practice.challenge.osivault.model;

import java.util.Objects;

public record OSIVaultValidationResult(
        boolean correct,
        String message,
        String artifactContent,
        String artifactContentType
) {

    public OSIVaultValidationResult {

        Objects.requireNonNull(message);

        if (message.isBlank()) {
            throw new IllegalArgumentException(
                    "Validation message is required."
            );
        }

        if (correct) {

            if (artifactContent == null
                    || artifactContent.isBlank()
                    || artifactContentType == null
                    || artifactContentType.isBlank()) {

                throw new IllegalArgumentException(
                        "Successful validation requires an artifact."
                );
            }

        } else if (artifactContent != null
                || artifactContentType != null) {

            throw new IllegalArgumentException(
                    "Failed validation cannot produce an artifact."
            );
        }
    }

    public static OSIVaultValidationResult success(
            String artifactContent,
            String artifactContentType
    ) {

        return new OSIVaultValidationResult(
                true,
                "Mission successfully verified.",
                artifactContent,
                artifactContentType
        );
    }

    public static OSIVaultValidationResult failure(
            String message
    ) {

        return new OSIVaultValidationResult(
                false,
                message,
                null,
                null
        );
    }
}
