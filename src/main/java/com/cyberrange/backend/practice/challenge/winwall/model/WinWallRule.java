package com.cyberrange.backend.practice.challenge.winwall.model;

import java.util.Set;

public record WinWallRule(
        String id,
        String name,
        Protocol protocol,
        int localPort,
        Action action,
        Set<Profile> profiles,
        boolean enabled
) {

    public enum Protocol {
        TCP,
        UDP
    }

    public enum Action {
        ALLOW,
        BLOCK
    }

    public enum Profile {
        DOMAIN,
        PRIVATE,
        PUBLIC
    }

    public WinWallRule {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "Rule ID is required."
            );
        }

        if (name == null
                || name.isBlank()
                || name.length() > 100) {

            throw new IllegalArgumentException(
                    "Invalid rule name."
            );
        }

        if (protocol == null || action == null) {
            throw new IllegalArgumentException(
                    "Protocol and action are required."
            );
        }

        if (localPort < 1 || localPort > 65535) {
            throw new IllegalArgumentException(
                    "Invalid local port."
            );
        }

        if (profiles == null || profiles.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one profile is required."
            );
        }

        name = name.strip();

        profiles = Set.copyOf(profiles);
    }

    public WinWallRule withEnabled(boolean enabled) {

        return new WinWallRule(
                id,
                name,
                protocol,
                localPort,
                action,
                profiles,
                enabled
        );
    }
}
