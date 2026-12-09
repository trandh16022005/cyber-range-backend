package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultContentSupport;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.zip.CRC32;

@Component
public class OSIVaultDataLinkContentProvider
        extends OSIVaultAbstractContentProvider {

    public OSIVaultDataLinkContentProvider(
            OSIVaultArtifactCodec artifactCodec
    ) {
        super(artifactCodec);
    }

    // ==================================================
    // LAYER DEFINITION
    // ==================================================

    @Override
    public OSIVaultLayer layer() {
        return OSIVaultLayer.DATA_LINK;
    }

    // ==================================================
    // CHAINED CONTENT DISPATCHER
    // ==================================================

    @Override
    protected OSIVaultMissionContent buildChainedContent(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentContent,
            Map<String, Object> parentPayload,
            Random random
    ) {

        return switch (mission.sequence()) {

            case 1 -> frameIdentification(
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 2 -> frameIntegrityAnalysis(
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            case 3 -> payloadExtraction(
                    mission,
                    parentArtifact,
                    parentPayload,
                    random
            );

            default -> throw new IllegalArgumentException(
                    "Unknown data link mission."
            );
        };
    }

    // ==================================================
    // L2-M1: FRAME IDENTIFICATION
    // ==================================================

    private OSIVaultMissionContent frameIdentification(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentPayload,
            Random random
    ) {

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

        if (!bitstream.matches("[01]+")
                || bitstream.length() != bitCount
                || bitCount % 8 != 0
                || byteCount != bitCount / 8
                || byteCount != 9) {

            throw new IllegalStateException(
                    "Invalid recovered physical bitstream."
            );
        }

        List<Map<String, Object>> records =
                new ArrayList<>();

        // Candidate A: three complete three-byte blocks.

        records.add(
                OSIVaultContentSupport.record(
                        "id", "A",
                        "description",
                        "Three complete byte-aligned blocks",
                        "startBit", 0,
                        "blockSizeBits", 24,
                        "blockCount", 3,
                        "coveredBits", 72
                )
        );

        // Candidate B: incomplete coverage.

        records.add(
                OSIVaultContentSupport.record(
                        "id", "B",
                        "description",
                        "Two blocks with incomplete coverage",
                        "startBit", 0,
                        "blockSizeBits", 24,
                        "blockCount", 2,
                        "coveredBits", 48
                )
        );

        // Candidate C: invalid byte alignment.

        records.add(
                OSIVaultContentSupport.record(
                        "id", "C",
                        "description",
                        "Three blocks with an unaligned offset",
                        "startBit", 1,
                        "blockSizeBits", 24,
                        "blockCount", 3,
                        "coveredBits", 72
                )
        );

        // Candidate D: incorrect block size.

        records.add(
                OSIVaultContentSupport.record(
                        "id", "D",
                        "description",
                        "Four blocks with invalid byte boundaries",
                        "startBit", 0,
                        "blockSizeBits", 18,
                        "blockCount", 4,
                        "coveredBits", 72
                )
        );

        return content(
                mission,
                """
                Examine the recovered physical bitstream.

                The fictional archive format uses
                three-byte data blocks.

                Identify the boundary configuration
                that covers the complete bitstream
                without gaps, overflow, or invalid
                byte alignment.
                """,
                OSIVaultInteractionType.SINGLE_SELECTION,
                OSIVaultContentSupport.shuffled(
                        records,
                        random
                ),
                Map.of(
                        "sourceArtifactId",
                        parentArtifact.id(),
                        "bitstream", bitstream,
                        "bitCount", bitCount,
                        "byteCount", byteCount,
                        "bitsPerByte", 8,
                        "requiredBlockSizeBytes", 3,
                        "simulation", true
                )
        );
    }

    // ==================================================
    // L2-M2: FRAME INTEGRITY ANALYSIS
    // ==================================================

    private OSIVaultMissionContent frameIntegrityAnalysis(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentPayload,
            Random random
    ) {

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

        List<Map<String, Object>> records =
                new ArrayList<>();

        int recordNumber = 1;

        for (int index = 0;
             index < blockCount;
             index++) {

            int start =
                    startBit + index * blockSizeBits;

            int end =
                    start + blockSizeBits;

            String block =
                    bitstream.substring(start, end);

            byte[] originalBytes =
                    binaryToBytes(block);

            String expectedChecksum =
                    checksum(originalBytes);

            String payloadHex =
                    HexFormat.of()
                            .withUpperCase()
                            .formatHex(originalBytes);

            // Original educational archive block.

            records.add(
                    frameRecord(
                            "FRAME-" + recordNumber++,
                            index + 1,
                            start,
                            end,
                            payloadHex,
                            expectedChecksum,
                            expectedChecksum
                    )
            );

            // Corrupted copy of the same fictional block.

            byte[] corruptedBytes =
                    originalBytes.clone();

            int corruptedIndex =
                    random.nextInt(
                            corruptedBytes.length
                    );

            corruptedBytes[corruptedIndex] ^=
                    (byte) (1 << random.nextInt(8));

            String corruptedHex =
                    HexFormat.of()
                            .withUpperCase()
                            .formatHex(corruptedBytes);

            records.add(
                    frameRecord(
                            "FRAME-" + recordNumber++,
                            index + 1,
                            start,
                            end,
                            corruptedHex,
                            expectedChecksum,
                            checksum(corruptedBytes)
                    )
            );
        }

        return content(
                mission,
                """
                Examine the fictional archive frame copies.

                Each original block has an integrity
                reference calculated using CRC32.

                Select every record whose observed
                checksum matches its expected checksum.

                Exclude corrupted copies and retain
                exactly one verified record per block.
                """,
                OSIVaultInteractionType.MULTIPLE_SELECTION,
                OSIVaultContentSupport.shuffled(
                        records,
                        random
                ),
                Map.of(
                        "sourceArtifactId",
                        parentArtifact.id(),
                        "integrityAlgorithm", "CRC32",
                        "expectedFrameCount", blockCount,
                        "candidateFrameCount", records.size(),
                        "blockSizeBytes", blockSizeBits / 8,
                        "simulation", true
                )
        );
    }

    // ==================================================
    // L2-M3: PAYLOAD EXTRACTION
    // ==================================================

    private OSIVaultMissionContent payloadExtraction(
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact,
            Map<String, Object> parentPayload,
            Random random
    ) {

        List<Map<String, Object>> validFrames =
                requireRecords(
                        parentPayload,
                        "validRecords"
                );

        int expectedFrameCount =
                artifactCodec.requireInteger(
                        parentPayload,
                        "recordCount"
                );

        if (validFrames.size() != expectedFrameCount
                || expectedFrameCount != 3) {

            throw new IllegalStateException(
                    "Verified frame count mismatch."
            );
        }

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (Map<String, Object> frame : validFrames) {

            int position =
                    artifactCodec.requireInteger(
                            frame,
                            "position"
                    );

            String frameId =
                    artifactCodec.requireString(
                            frame,
                            "id"
                    );

            String payloadHex =
                    artifactCodec.requireString(
                            frame,
                            "payloadHex"
                    );

            byte[] payloadBytes =
                    HexFormat.of()
                            .parseHex(payloadHex);

            if (payloadBytes.length != 3) {

                throw new IllegalStateException(
                        "Invalid verified block length."
                );
            }

            String expectedChecksum =
                    artifactCodec.requireString(
                            frame,
                            "expected"
                    );

            String observedChecksum =
                    artifactCodec.requireString(
                            frame,
                            "observed"
                    );

            String calculatedChecksum =
                    checksum(payloadBytes);

            if (!expectedChecksum.equals(
                    observedChecksum
            ) || !expectedChecksum.equals(
                    calculatedChecksum
            )) {

                throw new IllegalStateException(
                        "Verified frame integrity mismatch."
                );
            }

            records.add(
                    OSIVaultContentSupport.record(
                            "id", "PAYLOAD-" + position,
                            "frameId", frameId,
                            "position", position,
                            "header", "BLOCK-" + position,
                            "payloadHex", payloadHex,
                            "trailer", observedChecksum,
                            "payloadLength", payloadBytes.length
                    )
            );
        }

        long distinctPositions =
                records.stream()
                        .map(record -> record.get("position"))
                        .distinct()
                        .count();

        if (distinctPositions != expectedFrameCount
                || records.stream().anyMatch(record -> {
            int position =
                    artifactCodec.requireInteger(
                            record,
                            "position"
                    );
            return position < 1
                    || position > expectedFrameCount;
        })) {

            throw new IllegalStateException(
                    "Invalid verified block positions."
            );
        }

        return content(
                mission,
                """
                Examine the verified archive blocks.

                Extract only the hexadecimal payload
                from each block.

                Arrange the payloads by block position.

                Decode the combined hexadecimal data
                using US-ASCII and submit the recovered
                archive reference as text.

                Exclude header and trailer information.
                """,
                OSIVaultInteractionType.TEXT_RECONSTRUCTION,
                OSIVaultContentSupport.shuffled(
                        records,
                        random
                ),
                Map.of(
                        "sourceArtifactId",
                        parentArtifact.id(),
                        "frameCount", expectedFrameCount,
                        "payloadEncoding", "HEX",
                        "characterSet",
                        StandardCharsets.US_ASCII.name(),
                        "expectedByteCount",
                        expectedFrameCount * 3,
                        "simulation", true
                )
        );
    }

    // ==================================================
    // SYNTHETIC FRAME RECORD
    // ==================================================

    private Map<String, Object> frameRecord(
            String id,
            int position,
            int startBit,
            int endBit,
            String payloadHex,
            String expectedChecksum,
            String observedChecksum
    ) {

        return OSIVaultContentSupport.record(
                "id", id,
                "position", position,
                "startBit", startBit,
                "endBit", endBit,
                "payloadHex", payloadHex,
                "expected", expectedChecksum,
                "observed", observedChecksum,
                "integrityAlgorithm", "CRC32"
        );
    }

    // ==================================================
    // BINARY CONVERSION
    // ==================================================

    private byte[] binaryToBytes(String binary) {

        if (binary == null
                || !binary.matches("[01]+")
                || binary.length() % 8 != 0) {

            throw new IllegalArgumentException(
                    "Invalid byte-aligned binary data."
            );
        }

        byte[] result =
                new byte[binary.length() / 8];

        for (int index = 0;
             index < result.length;
             index++) {

            int start = index * 8;

            result[index] = (byte) Integer.parseInt(
                    binary.substring(start, start + 8),
                    2
            );
        }

        return result;
    }

    // ==================================================
    // EDUCATIONAL INTEGRITY CHECKSUM
    // ==================================================

    private String checksum(byte[] bytes) {

        CRC32 crc32 = new CRC32();

        crc32.update(bytes);

        return HexFormat.of()
                .withUpperCase()
                .toHexDigits((int) crc32.getValue());
    }

    // ==================================================
    // ARTIFACT RECORD EXTRACTION
    // ==================================================

    private List<Map<String, Object>> requireRecords(
            Map<String, Object> payload,
            String field
    ) {

        Object value =
                payload.get(field);

        if (!(value instanceof List<?> source)
                || source.isEmpty()) {

            throw new IllegalStateException(
                    "Missing artifact records: " + field
            );
        }

        List<Map<String, Object>> records =
                new ArrayList<>();

        for (Object item : source) {

            if (!(item instanceof Map<?, ?> rawRecord)) {

                throw new IllegalStateException(
                        "Invalid artifact record."
                );
            }

            Map<String, Object> record =
                    new LinkedHashMap<>();

            for (var entry : rawRecord.entrySet()) {

                if (!(entry.getKey() instanceof String key)
                        || key.isBlank()
                        || entry.getValue() == null) {

                    throw new IllegalStateException(
                            "Invalid artifact record field."
                    );
                }

                record.put(
                        key,
                        entry.getValue()
                );
            }

            records.add(record);
        }

        return List.copyOf(records);
    }
}
