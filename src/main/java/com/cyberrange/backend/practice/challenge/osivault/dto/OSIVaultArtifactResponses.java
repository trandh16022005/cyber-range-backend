package com.cyberrange.backend.practice.challenge.osivault.dto;

import java.util.List;

public final class OSIVaultArtifactResponses {

    private OSIVaultArtifactResponses() {
    }

    // ==================================================
    // ARTIFACT COLLECTION
    // ==================================================

    public record ArtifactCollectionResponse(

            Long attemptId,
            long revision,

            int collectedArtifacts,
            int totalArtifacts,

            List<ArtifactView> artifacts

    ) {
    }

    public record ArtifactView(

            String artifactId,

            String missionId,
            int layerNumber,

            String artifactType,
            String name,
            String contentType,

            String checksum,

            String parentArtifactId,

            boolean verified

    ) {
    }

    // ==================================================
    // LAYER KEY COLLECTION
    // ==================================================

    public record LayerKeyCollectionResponse(

            Long attemptId,
            long revision,

            int recoveredKeys,
            int totalKeys,

            List<LayerKeyView> keys

    ) {
    }

    public record LayerKeyView(

            int layerNumber,
            String layerName,
            String chapterName,

            String status,

            String key,

            String sourceArtifactId,
            String sourceArtifactType

    ) {
    }
}
