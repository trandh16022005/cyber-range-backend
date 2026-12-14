package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

@Component
public class SshAuthenticationDatasetGenerator {

    private static final String[] DEPARTMENTS = {

            "finance",
            "support",
            "engineering",
            "operations",
            "administration",
            "research"
    };

    public SshAuthenticationDataset generateBaseline(

            UUID sessionId,

            Instant referenceTime

    ) {

        Objects.requireNonNull(sessionId);
        Objects.requireNonNull(referenceTime);

        Random random = new Random(
                sessionId.getMostSignificantBits()
                        ^ sessionId.getLeastSignificantBits()
        );

        List<String> accounts = createAccounts();

        List<String> sources = createSources();

        List<SshAuthenticationObservation> observations =
                new ArrayList<>(
                        SshInteractiveConstants
                                .INITIAL_OBSERVATION_COUNT
                );

        for (int i = 0;
             i < SshInteractiveConstants
                     .INITIAL_OBSERVATION_COUNT;
             i++) {

            String account = accounts.get(
                    random.nextInt(accounts.size())
            );

            String source = sources.get(
                    random.nextInt(sources.size())
            );

            Instant observedAt =
                    referenceTime.minusSeconds(
                            1L + random.nextInt(86400)
                    );

            SshAuthenticationOutcome outcome =
                    normalOutcome(random);

            observations.add(
                    new SshAuthenticationObservation(
                            new UUID(
                                    random.nextLong(),
                                    random.nextLong()
                            ),
                            sessionId,
                            observedAt,
                            source,
                            account,
                            outcome
                    )
            );
        }

        observations.sort(
                Comparator.comparing(
                        SshAuthenticationObservation::observedAt
                ).thenComparing(
                        SshAuthenticationObservation::recordKey
                )
        );

        return new SshAuthenticationDataset(
                sessionId,
                accounts,
                sources,
                observations
        );
    }

    private List<String> createAccounts() {

        List<String> accounts = new ArrayList<>();

        for (int i = 0;
             i < SshInteractiveConstants.NORMAL_ACCOUNT_COUNT;
             i++) {

            String department =
                    DEPARTMENTS[i % DEPARTMENTS.length];

            accounts.add(
                    String.format(
                            Locale.ROOT,
                            "%s.user%03d",
                            department,
                            i + 1
                    )
            );
        }

        return List.copyOf(accounts);
    }

    private List<String> createSources() {

        List<String> sources = new ArrayList<>();

        for (int i = 0;
             i < SshInteractiveConstants.NORMAL_SOURCE_COUNT;
             i++) {

            // RFC 5737 documentation-only addresses.
            sources.add("192.0.2." + (i + 1));
        }

        return List.copyOf(sources);
    }

    private SshAuthenticationOutcome normalOutcome(
            Random random
    ) {

        int value = random.nextInt(100);

        if (value < 80) {
            return SshAuthenticationOutcome.ACCEPTED;
        }

        if (value < 92) {
            return SshAuthenticationOutcome.DISCONNECTED;
        }

        return SshAuthenticationOutcome.FAILED;
    }
}
