package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.CRC32;

@Component
public class OSIVaultDataLinkMissionValidator
        extends OSIVaultAbstractMissionValidator {

    public OSIVaultDataLinkMissionValidator(
            OSIVaultAnswerMatcher matcher,
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(matcher, artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.DATA_LINK;
    }

    // ==================================================
    // MISSION VALIDATION DISPATCHER
    // ==================================================

    @Override
    protected OSIVaultValidationResult validateMission(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        return switch (mission.sequence()) {

            case 1 -> validateFrameBoundaries(
                    mission, content, parent, answer
            );

            case 2 -> validateIntegrityRecords(
                    mission, content, parent, answer
            );

            case 3 -> validatePayloadExtraction(
                    dataset, mission, content, parent, answer
            );

            default -> throw new IllegalArgumentException(
                    "Unknown data link mission."
            );
        };
    }

    // ==================================================
    // L2-M1: FRAME IDENTIFICATION
    // ==================================================

    private OSIVaultValidationResult validateFrameBoundaries(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(parent);

        String bitstream =
                artifactCodec.requireString(
                        parentPayload,
                        "bitstream"
                );

        int bitCount =
                artifactCodec.requireInteger(
                        parentPayload,
                        "bitCount"
                );

        int byteCount =
                artifactCodec.requireInteger(
                        parentPayload,
                        "byteCount"
                );

        int requiredBlockSizeBytes =
                artifactCodec.requireInteger(
                        content.metadata(),
                        "requiredBlockSizeBytes"
                );

        if (!bitstream.matches("[01]+")
                || bitCount != bitstream.length()
                || bitCount % 8 != 0
                || byteCount != bitCount / 8
                || byteCount != 9
                || requiredBlockSizeBytes != 3) {

            throw new IllegalStateException(
                    "Invalid recovered physical bitstream."
            );
        }

        int requiredBlockSizeBits =
                requiredBlockSizeBytes * 8;

        Map<String, Object> selected =
                requireSingleRecord(
                        matchingRecords(
                                content,
                                record -> {

                                    int startBit =
                                            intValue(
                                                    record,
                                                    "startBit"
                                            );

                                    int blockSizeBits =
                                            intValue(
                                                    record,
                                                    "blockSizeBits"
                                            );

                                    int blockCount =
                                            intValue(
                                                    record,
                                                    "blockCount"
                                            );

                                    int coveredBits =
                                            intValue(
                                                    record,
                                                    "coveredBits"
                                            );

                                    return startBit == 0
                                            && blockSizeBits
                                            == requiredBlockSizeBits
                                            && blockCount > 0
                                            && blockSizeBits % 8 == 0
                                            && coveredBits == bitCount
                                            && (long) blockSizeBits
                                            * blockCount == bitCount;
                                }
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
                        "bitstream", bitstream,
                        "bitCount", bitCount,
                        "byteCount", byteCount,
                        "startBit",
                        intValue(selected, "startBit"),
                        "blockSizeBits",
                        intValue(selected, "blockSizeBits"),
                        "blockCount",
                        intValue(selected, "blockCount"),
                        "coveredBits",
                        intValue(selected, "coveredBits"),
                        "boundaryRecord", selected
                )
        );
    }

    // ==================================================
    // L2-M2: FRAME INTEGRITY ANALYSIS
    // ==================================================

    private OSIVaultValidationResult validateIntegrityRecords(
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(parent);

        String bitstream =
                artifactCodec.requireString(
                        parentPayload,
                        "bitstream"
                );

        int blockSizeBits =
                artifactCodec.requireInteger(
                        parentPayload,
                        "blockSizeBits"
                );

        int blockCount =
                artifactCodec.requireInteger(
                        parentPayload,
                        "blockCount"
                );

        int startBit =
                artifactCodec.requireInteger(
                        parentPayload,
                        "startBit"
                );

        if (!bitstream.matches("[01]+")
                || startBit != 0
                || blockSizeBits != 24
                || blockCount != 3
                || bitstream.length() != 72) {

            throw new IllegalStateException(
                    "Invalid verified frame boundaries."
            );
        }

        List<Map<String, Object>> validRecords =
                matchingRecords(
                        content,
                        record -> isValidFrame(
                                record,
                                bitstream,
                                blockSizeBits,
                                blockCount
                        )
                );

        if (validRecords.size() != blockCount) {

            throw new IllegalStateException(
                    "Invalid verified frame count."
            );
        }

        List<Map<String, Object>> orderedRecords =
                sortByNumber(
                        validRecords,
                        "position"
                );

        validateFramePositions(
                orderedRecords,
                blockCount
        );

        if (!matcher.matchesMultiple(
                answer,
                recordIds(validRecords)
        )) {
            return incorrect();
        }

        return success(
                mission,
                parent,
                Map.of(
                        "validRecords", orderedRecords,
                        "recordCount", orderedRecords.size(),
                        "blockSizeBytes", blockSizeBits / 8,
                        "integrityAlgorithm", "CRC32",
                        "bitstream", bitstream
                )
        );
    }

    // ==================================================
    // L2-M3: PAYLOAD EXTRACTION
    // ==================================================

    private OSIVaultValidationResult validatePayloadExtraction(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parent,
            OSIVaultMissionAnswer answer
    ) {

        Map<String, Object> parentPayload =
                artifactCodec.requirePayload(parent);

        int expectedFrameCount =
                artifactCodec.requireInteger(
                        parentPayload,
                        "recordCount"
                );

        String originalBitstream =
                artifactCodec.requireString(
                        parentPayload,
                        "bitstream"
                );

        if (expectedFrameCount != 3
                || content.records().size()
                != expectedFrameCount
                || !originalBitstream.matches("[01]{72}")) {

            throw new IllegalStateException(
                    "Invalid payload extraction records."
            );
        }

        List<Map<String, Object>> orderedRecords =
                sortByNumber(
                        content.records(),
                        "position"
                );

        validateFramePositions(
                orderedRecords,
                expectedFrameCount
        );

        StringBuilder combinedHex =
                new StringBuilder();

        for (Map<String, Object> record : orderedRecords) {

            String payloadHex =
                    artifactCodec.requireString(
                            record,
                            "payloadHex"
                    );

            byte[] bytes =
                    decodeHex(payloadHex);

            if (bytes.length != 3) {

                throw new IllegalStateException(
                        "Invalid recovered payload length."
                );
            }

            String trailer =
                    artifactCodec.requireString(
                            record,
                            "trailer"
                    );

            if (!checksum(bytes).equals(trailer)) {

                throw new IllegalStateException(
                        "Payload integrity verification failed."
                );
            }

            combinedHex.append(
                    HexFormat.of()
                            .withUpperCase()
                            .formatHex(bytes)
            );
        }

        byte[] recoveredBytes =
                decodeHex(combinedHex.toString());

        if (recoveredBytes.length != 9) {

            throw new IllegalStateException(
                    "Invalid combined payload length."
            );
        }

        // Confirm that the recovered payload is identical
        // to the verified Physical Layer bitstream.

        String originalHex =
                binaryToHex(originalBitstream);

        if (!originalHex.equals(
                combinedHex.toString()
        )) {

            throw new IllegalStateException(
                    "Cross-layer payload mismatch."
            );
        }

        String recoveredText =
                new String(
                        recoveredBytes,
                        StandardCharsets.US_ASCII
                );

        if (!recoveredText.matches("NX:[0-9]{6}")) {

            throw new IllegalStateException(
                    "Invalid recovered archive reference."
            );
        }

        String archiveId =
                "NX07-" + recoveredText.substring(3);

        if (!archiveId.equals(
                dataset.requireResource("archive-id")
        )) {

            throw new IllegalStateException(
                    "Recovered archive identifier mismatch."
            );
        }

        if (!matcher.matchesText(
                answer,
                recoveredText
        )) {
            return incorrect();
        }

        // Final verified Data Link Layer artifact.

        return success(
                mission,
                parent,
                Map.of(
                        "archiveId", archiveId,
                        "recoveredText", recoveredText,
                        "payloadHex", combinedHex.toString(),
                        "payloads", orderedRecords,
                        "frameCount", expectedFrameCount,
                        "byteCount", recoveredBytes.length,
                        "characterSet", "US-ASCII",
                        "integrityAlgorithm", "CRC32"
                )
        );
    }

    // ==================================================
    // FRAME INTEGRITY VALIDATION
    // ==================================================

    private boolean isValidFrame(
            Map<String, Object> record,
            String bitstream,
            int blockSizeBits,
            int blockCount
    ) {

        int position =
                artifactCodec.requireInteger(
                        record,
                        "position"
                );

        if (position < 1 || position > blockCount) {
            return false;
        }

        int expectedStart =
                (position - 1) * blockSizeBits;

        int expectedEnd =
                expectedStart + blockSizeBits;

        int actualStart =
                artifactCodec.requireInteger(
                        record,
                        "startBit"
                );

        int actualEnd =
                artifactCodec.requireInteger(
                        record,
                        "endBit"
                );

        if (actualStart != expectedStart
                || actualEnd != expectedEnd
                || expectedEnd > bitstream.length()) {

            return false;
        }

        String payloadHex =
                artifactCodec.requireString(
                        record,
                        "payloadHex"
                );

        byte[] payloadBytes =
                decodeHex(payloadHex);

        if (payloadBytes.length != blockSizeBits / 8) {
            return false;
        }

        String expected =
                artifactCodec.requireString(
                        record,
                        "expected"
                );

        String observed =
                artifactCodec.requireString(
                        record,
                        "observed"
                );

        String calculated =
                checksum(payloadBytes);

        String originalBlock =
                bitstream.substring(
                        expectedStart,
                        expectedEnd
                );

        String originalHex =
                binaryToHex(originalBlock);

        String normalizedPayloadHex =
                HexFormat.of()
                        .withUpperCase()
                        .formatHex(payloadBytes);

        return expected.equals(observed)
                && expected.equals(calculated)
                && originalHex.equals(normalizedPayloadHex);
    }

    // ==================================================
    // FRAME POSITION VALIDATION
    // ==================================================

    private void validateFramePositions(
            List<Map<String, Object>> records,
            int expectedCount
    ) {

        if (records.size() != expectedCount) {

            throw new IllegalStateException(
                    "Frame position count mismatch."
            );
        }

        Set<String> identifiers =
                new HashSet<>();

        Set<Integer> positions =
                new HashSet<>();

        for (Map<String, Object> record : records) {

            String id =
                    artifactCodec.requireString(
                            record,
                            "id"
                    );

            int position =
                    artifactCodec.requireInteger(
                            record,
                            "position"
                    );

            if (position < 1
                    || position > expectedCount) {

                throw new IllegalStateException(
                        "Invalid frame position."
                );
            }

            if (!identifiers.add(id)) {

                throw new IllegalStateException(
                        "Duplicate frame identifier."
                );
            }

            if (!positions.add(position)) {

                throw new IllegalStateException(
                        "Duplicate frame position."
                );
            }
        }
    }

    // ==================================================
    // HEXADECIMAL DECODING
    // ==================================================

    private byte[] decodeHex(String hex) {

        if (hex == null
                || hex.isEmpty()
                || hex.length() % 2 != 0
                || !hex.matches("[0-9A-Fa-f]+")) {

            throw new IllegalStateException(
                    "Invalid hexadecimal payload."
            );
        }

        return HexFormat.of().parseHex(hex);
    }

    // ==================================================
    // BINARY TO HEX CONVERSION
    // ==================================================

    private String binaryToHex(String binary) {

        if (binary == null
                || !binary.matches("[01]+")
                || binary.length() % 8 != 0) {

            throw new IllegalStateException(
                    "Invalid byte-aligned binary payload."
            );
        }

        byte[] bytes =
                new byte[binary.length() / 8];

        for (int index = 0;
             index < bytes.length;
             index++) {

            int start = index * 8;

            bytes[index] = (byte) Integer.parseInt(
                    binary.substring(start, start + 8),
                    2
            );
        }

        return HexFormat.of()
                .withUpperCase()
                .formatHex(bytes);
    }

    // ==================================================
    // EDUCATIONAL CRC32 CHECKSUM
    // ==================================================

    private String checksum(byte[] bytes) {

        CRC32 crc32 = new CRC32();

        crc32.update(bytes);

        return HexFormat.of()
                .withUpperCase()
                .toHexDigits((int) crc32.getValue());
    }
}
