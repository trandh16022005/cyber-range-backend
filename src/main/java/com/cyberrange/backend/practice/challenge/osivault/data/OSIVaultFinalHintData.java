package com.cyberrange.backend.practice.challenge.osivault.data;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultFinalPhase;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class OSIVaultFinalHintData {

    public static final int MAX_HINTS = 3;

    private OSIVaultFinalHintData() {
    }

    // ==================================================
    // FINAL HINT DEFINITION
    // ==================================================

    public record HintDefinition(

            int level,

            String title,

            String content

    ) {

        public HintDefinition {

            if (level < 1 || level > MAX_HINTS) {

                throw new IllegalArgumentException(
                        "Invalid final hint level."
                );
            }

            if (title == null || title.isBlank()) {

                throw new IllegalArgumentException(
                        "Final hint title is required."
                );
            }

            if (content == null || content.isBlank()) {

                throw new IllegalArgumentException(
                        "Final hint content is required."
                );
            }
        }
    }

    // ==================================================
    // PHASE I - CROSS-LAYER INTEGRITY
    // ==================================================

    private static final List<HintDefinition>
            INTEGRITY_HINTS = List.of(

            new HintDefinition(
                    1,

                    "Concept - Evidence Consistency",

                    """
                    A recovered artifact is trustworthy only
                    when its identity and integrity information
                    agree with the previously verified evidence.

                    An artifact identifier alone is not enough
                    to establish consistency.
                    """.strip()
            ),

            new HintDefinition(
                    2,

                    "Direction - Compare Recovered Evidence",

                    """
                    Examine the reference artifacts associated
                    with the seven OSI layers.

                    Compare each candidate using its artifact
                    identifier, artifact type, checksum and
                    evidence reference.

                    Reject candidates whose information does
                    not agree with the recovered evidence.
                    """.strip()
            ),

            new HintDefinition(
                    3,

                    "Guided - Reconstruct the Artifact Chain",

                    """
                    Process the candidates one layer at a time.

                    For each layer:

                    1. Locate its recovered reference artifact.
                    2. Compare the artifact identifier.
                    3. Compare the artifact type.
                    4. Compare the complete checksum.
                    5. Compare the evidence reference.
                    6. Retain only the consistent candidate.

                    After identifying seven consistent records,
                    arrange them in ascending OSI layer order.

                    Submit the ordered candidate identifiers,
                    not the original artifact identifiers.
                    """.strip()
            )
    );

    // ==================================================
    // PHASE II - FINAL MESSAGE RECONSTRUCTION
    // ==================================================

    private static final List<HintDefinition>
            MANIFEST_HINTS = List.of(

            new HintDefinition(
                    1,

                    "Concept - Cross-Layer Reconstruction",

                    """
                    The recovery manifest combines information
                    recovered at different stages of the
                    investigation.

                    No single field describes the entire
                    recovered message.

                    Preserve the distinction between network,
                    transport, session, presentation and
                    application evidence.
                    """.strip()
            ),

            new HintDefinition(
                    2,

                    "Direction - Locate Manifest Sources",

                    """
                    Review the verified evidence from
                    Layers 3 through 7.

                    Network evidence describes the origin.
                    Transport evidence identifies the transmission.
                    Session evidence identifies the restored session.
                    Presentation evidence describes the content format.
                    Application evidence identifies the message
                    and its integrity information.

                    Use the recovered original message rather
                    than an encoded representation.
                    """.strip()
            ),

            new HintDefinition(
                    3,

                    "Guided - Complete the Recovery Manifest",

                    """
                    Complete the six required fields using
                    the following evidence categories:

                    Origin Station:
                    Review the recovered network context.

                    Transmission Identifier:
                    Review the reconstructed transport stream.

                    Session Reference:
                    Review the restored session information.

                    Content Format:
                    Review the decoded presentation metadata.

                    Message Identifier:
                    Review the verified application message.

                    Message Integrity:
                    Review the original message checksum.

                    Finally, reconstruct the complete original
                    message while preserving its formatting.

                    Do not substitute the encoded content,
                    artifact checksum or archive identifier
                    for the message itself.
                    """.strip()
            )
    );

    // ==================================================
    // PHASE III - VAULT AUTHORIZATION
    // ==================================================

    private static final List<HintDefinition>
            AUTHORIZATION_HINTS = List.of(

            new HintDefinition(
                    1,

                    "Concept - Functional Association",

                    """
                    Each recovered Layer Key represents
                    a different stage of the investigation.

                    Authorization depends on associating
                    recovery purposes with the correct
                    recovered evidence.

                    The displayed record order does not
                    represent the original OSI layer order.
                    """.strip()
            ),

            new HintDefinition(
                    2,

                    "Direction - Identify Recovery Purposes",

                    """
                    Read the purpose and description of
                    every authorization record.

                    Identify whether the record describes
                    signal recovery, frame validation,
                    network reconstruction, stream recovery,
                    session restoration, data decoding or
                    application message verification.

                    Review your recovered Layer Keys and
                    associate each purpose with its
                    corresponding recovery stage.
                    """.strip()
            ),

            new HintDefinition(
                    3,

                    "Guided - Verify All Associations",

                    """
                    Complete the authorization records
                    individually.

                    For each record:

                    1. Identify the recovery operation.
                    2. Determine which OSI layer performed it.
                    3. Locate that layer's recovered key.
                    4. Associate the key with the record.

                    Before submitting, verify that:

                    - All seven records have an association.
                    - Every recovered key is used exactly once.
                    - No association depends only on the
                      displayed record position.
                    - Every key belongs to the current attempt.

                    Submit the complete set of associations
                    together.
                    """.strip()
            )
    );

    // ==================================================
    // FINAL HINT REGISTRY
    // ==================================================

    private static final Map<
            OSIVaultFinalPhase,
            List<HintDefinition>
            > HINTS = Map.of(

            OSIVaultFinalPhase.CROSS_LAYER_INTEGRITY,
            INTEGRITY_HINTS,

            OSIVaultFinalPhase.FINAL_MESSAGE_RECONSTRUCTION,
            MANIFEST_HINTS,

            OSIVaultFinalPhase.VAULT_AUTHORIZATION,
            AUTHORIZATION_HINTS
    );

    // ==================================================
    // VALIDATE REGISTRY
    // ==================================================

    static {

        for (OSIVaultFinalPhase phase :
                OSIVaultFinalPhase.values()) {

            List<HintDefinition> definitions =
                    HINTS.get(phase);

            if (definitions == null
                    || definitions.size() != MAX_HINTS) {

                throw new IllegalStateException(
                        "Incomplete final hint definitions: "
                                + phase.name()
                );
            }

            for (int index = 0;
                 index < definitions.size();
                 index++) {

                if (definitions.get(index).level()
                        != index + 1) {

                    throw new IllegalStateException(
                            "Invalid final hint ordering: "
                                    + phase.name()
                    );
                }
            }
        }
    }

    // ==================================================
    // REQUIRE HINT
    // ==================================================

    public static HintDefinition require(
            OSIVaultFinalPhase phase,
            int level
    ) {

        Objects.requireNonNull(
                phase,
                "Final phase is required."
        );

        if (level < 1 || level > MAX_HINTS) {

            throw new IllegalArgumentException(
                    "Invalid final hint level."
            );
        }

        return byPhase(phase).get(level - 1);
    }

    // ==================================================
    // GET PHASE HINT DEFINITIONS
    // ==================================================

    public static List<HintDefinition> byPhase(
            OSIVaultFinalPhase phase
    ) {

        Objects.requireNonNull(phase);

        List<HintDefinition> definitions =
                HINTS.get(phase);

        if (definitions == null) {

            throw new IllegalStateException(
                    "Final hint definitions are unavailable."
            );
        }

        return definitions;
    }

    // ==================================================
    // GET PREVIOUSLY REVEALED HINTS
    // ==================================================

    public static List<HintDefinition> revealedHints(
            OSIVaultFinalPhase phase,
            int hintsUsed
    ) {

        Objects.requireNonNull(phase);

        if (hintsUsed < 0 || hintsUsed > MAX_HINTS) {

            throw new IllegalArgumentException(
                    "Invalid final hint count."
            );
        }

        return List.copyOf(
                byPhase(phase).subList(
                        0,
                        hintsUsed
                )
        );
    }

    // ==================================================
    // REGISTRY INFORMATION
    // ==================================================

    public static int totalHints() {

        return HINTS.values()
                .stream()
                .mapToInt(List::size)
                .sum();
    }

    public static int maxHintsPerPhase() {

        return MAX_HINTS;
    }
}
