package com.cyberrange.backend.practice.challenge.osivault.data;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultDataset;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public final class OSIVaultContentSupport {

    private OSIVaultContentSupport() {
    }

    public static Random deterministicRandom(
            OSIVaultDataset dataset,
            String namespace
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(namespace);

        String material =
                dataset.datasetId() + ":" + namespace;

        try {

            byte[] digest = MessageDigest
                    .getInstance("SHA-256")
                    .digest(
                            material.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            long seed = ByteBuffer.wrap(digest).getLong();

            return new Random(seed);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "Unable to initialize dataset generator.",
                    exception
            );
        }
    }

    public static Map<String, Object> record(
            Object... entries
    ) {

        if (entries.length % 2 != 0) {
            throw new IllegalArgumentException(
                    "Record requires key-value pairs."
            );
        }

        Map<String, Object> result =
                new LinkedHashMap<>();

        for (int index = 0;
             index < entries.length;
             index += 2) {

            if (!(entries[index] instanceof String key)
                    || key.isBlank()) {

                throw new IllegalArgumentException(
                        "Invalid record key."
                );
            }

            if (result.containsKey(key)) {

                throw new IllegalArgumentException(
                        "Duplicate record key."
                );
            }

            result.put(
                    key,
                    Objects.requireNonNull(entries[index + 1])
            );
        }

        return Collections.unmodifiableMap(result);
    }

    public static <T> List<T> shuffled(
            List<T> values,
            Random random
    ) {

        List<T> copy = new ArrayList<>(values);

        Collections.shuffle(copy, random);

        return List.copyOf(copy);
    }
}
