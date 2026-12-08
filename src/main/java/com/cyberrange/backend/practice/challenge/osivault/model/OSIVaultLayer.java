package com.cyberrange.backend.practice.challenge.osivault.model;

public enum OSIVaultLayer {

    PHYSICAL(
            1,
            "Physical Layer",
            "Echoes in the Noise",
            "RECOVERED_BITSTREAM"
    ),

    DATA_LINK(
            2,
            "Data Link Layer",
            "The Shattered Frames",
            "FRAME_PAYLOADS"
    ),

    NETWORK(
            3,
            "Network Layer",
            "The Lost Route",
            "IP_PAYLOADS"
    ),

    TRANSPORT(
            4,
            "Transport Layer",
            "Fragments of a Conversation",
            "REASSEMBLED_STREAM"
    ),

    SESSION(
            5,
            "Session Layer",
            "The Forgotten Connection",
            "SESSION_PAYLOAD"
    ),

    PRESENTATION(
            6,
            "Presentation Layer",
            "Behind the Cipher",
            "DECODED_DATA"
    ),

    APPLICATION(
            7,
            "Application Layer",
            "The Last Transmission",
            "ORIGINAL_MESSAGE"
    );

    private final int number;
    private final String displayName;
    private final String chapterName;
    private final String artifactType;

    OSIVaultLayer(
            int number,
            String displayName,
            String chapterName,
            String artifactType
    ) {
        this.number = number;
        this.displayName = displayName;
        this.chapterName = chapterName;
        this.artifactType = artifactType;
    }

    public int getNumber() {
        return number;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getChapterName() {
        return chapterName;
    }

    public String getArtifactType() {
        return artifactType;
    }

    public static OSIVaultLayer fromNumber(int number) {
        for (OSIVaultLayer layer : values()) {
            if (layer.number == number) {
                return layer;
            }
        }

        throw new IllegalArgumentException(
                "Invalid OSI layer number: " + number
        );
    }
}
