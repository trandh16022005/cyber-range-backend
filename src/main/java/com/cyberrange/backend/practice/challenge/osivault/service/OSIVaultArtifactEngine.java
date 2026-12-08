package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultArtifact;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMission;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

@Component
public class OSIVaultArtifactEngine {

    public OSIVaultArtifact createVerifiedArtifact(
            OSIVaultMission mission,
            String verifiedContent,
            String contentType,
            OSIVaultArtifact parent
    ) {

        Objects.requireNonNull(mission);
        Objects.requireNonNull(verifiedContent);
        Objects.requireNonNull(contentType);

        if (verifiedContent.isBlank()) {
            throw new IllegalArgumentException(
                    "Artifact content is empty."
            );
        }

        if (mission.globalSequence() > 1) {

            if (parent == null) {
                throw new IllegalStateException(
                        "Parent artifact is required."
                );
            }

            if (!mission.inputArtifactType()
                    .equals(parent.type())) {

                throw new IllegalStateException(
                        "Parent artifact type mismatch."
                );
            }

            if (!verifyIntegrity(parent)) {
                throw new IllegalStateException(
                        "Parent artifact integrity check failed."
                );
            }

        } else if (parent != null) {

            throw new IllegalArgumentException(
                    "The first mission cannot have a parent artifact."
            );
        }

        return new OSIVaultArtifact(
                UUID.randomUUID().toString(),
                mission.id(),
                mission.layer().getNumber(),
                mission.outputArtifactType(),
                mission.title() + " Artifact",
                contentType,
                verifiedContent,
                checksum(verifiedContent),
                parent == null ? null : parent.id()
        );
    }

    public boolean verifyIntegrity(
            OSIVaultArtifact artifact
    ) {

        Objects.requireNonNull(artifact);

        return MessageDigest.isEqual(
                checksum(artifact.content())
                        .getBytes(StandardCharsets.US_ASCII),
                artifact.checksum()
                        .getBytes(StandardCharsets.US_ASCII)
        );
    }

    public String checksum(String content) {

        Objects.requireNonNull(content);

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                    digest.digest(
                            content.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    )
            );

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 is unavailable.",
                    exception
            );
        }
    }
}
