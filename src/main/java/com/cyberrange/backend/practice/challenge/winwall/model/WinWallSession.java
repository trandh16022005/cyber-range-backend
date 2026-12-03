package com.cyberrange.backend.practice.challenge.winwall.model;

import com.cyberrange.backend.practice.challenge.winwall.data.WinWallData;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record WinWallSession(
        int schemaVersion,
        long revision,
        Map<WinWallRule.Profile, Boolean> profiles,
        List<WinWallRule> rules,
        boolean hintRevealed,
        boolean configurationChecked
) {

    public static final int SCHEMA_VERSION = 1;

    public static final int MAX_RULES = 30;

    public WinWallSession {

        if (schemaVersion != SCHEMA_VERSION) {
            throw new IllegalArgumentException(
                    "Unsupported session version."
            );
        }

        if (revision < 0) {
            throw new IllegalArgumentException(
                    "Invalid session revision."
            );
        }

        Objects.requireNonNull(profiles);
        Objects.requireNonNull(rules);

        profiles = Map.copyOf(profiles);
        rules = List.copyOf(rules);

        for (WinWallRule.Profile profile
                : WinWallRule.Profile.values()) {

            if (!profiles.containsKey(profile)) {
                throw new IllegalArgumentException(
                        "Missing firewall profile."
                );
            }
        }

        if (rules.size() > MAX_RULES) {
            throw new IllegalArgumentException(
                    "Too many firewall rules."
            );
        }

        long uniqueRuleIds = rules.stream()
                .map(WinWallRule::id)
                .distinct()
                .count();

        if (uniqueRuleIds != rules.size()) {
            throw new IllegalArgumentException(
                    "Duplicate rule IDs."
            );
        }
    }

    public static WinWallSession initial() {

        return new WinWallSession(
                SCHEMA_VERSION,
                0,
                WinWallData.initialProfiles(),
                WinWallData.initialRules(),
                false,
                false
        );
    }

    public WinWallSession updateConfiguration(
            Map<WinWallRule.Profile, Boolean> profiles,
            List<WinWallRule> rules
    ) {

        return new WinWallSession(
                schemaVersion,
                Math.incrementExact(revision),
                profiles,
                rules,
                hintRevealed,
                false
        );
    }

    public WinWallSession markChecked(boolean passed) {

        return new WinWallSession(
                schemaVersion,
                Math.incrementExact(revision),
                profiles,
                rules,
                hintRevealed,
                passed
        );
    }

    public WinWallSession revealHint() {

        if (hintRevealed) {
            return this;
        }

        return new WinWallSession(
                schemaVersion,
                Math.incrementExact(revision),
                profiles,
                rules,
                true,
                configurationChecked
        );
    }
}