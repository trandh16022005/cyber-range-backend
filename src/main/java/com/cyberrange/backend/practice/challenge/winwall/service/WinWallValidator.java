package com.cyberrange.backend.practice.challenge.winwall.service;

import com.cyberrange.backend.practice.challenge.winwall.data.WinWallData;

import com.cyberrange.backend.practice.challenge.winwall.model.WinWallSession;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static com.cyberrange.backend.practice.challenge.winwall.model.WinWallRule.*;

public final class WinWallValidator {

    public static final String LEGACY_RULE_ID = WinWallData.LEGACY_RULE_ID;

    private static final Set<Profile> ALL_PROFILES =
            Set.of(
                    Profile.DOMAIN,
                    Profile.PRIVATE,
                    Profile.PUBLIC
            );

    private WinWallValidator() {
    }

    public record Check(
            String code,
            String title,
            boolean passed
    ) {
    }

    public record Result(
            boolean passed,
            List<Check> checks
    ) {
    }

    public static Result validate(WinWallSession session) {

        boolean profilesEnabled = Arrays.stream(Profile.values())
                .allMatch(profile ->
                        Boolean.TRUE.equals(
                                session.profiles().get(profile)
                        )
                );

        boolean legacyBlocked = session.rules().stream()
                .anyMatch(rule ->
                        rule.enabled()
                                && rule.protocol() == Protocol.TCP
                                && rule.localPort() == 23
                                && rule.action() == Action.BLOCK
                                && rule.profiles().containsAll(
                                        ALL_PROFILES
                                )
                );

        boolean internalWebAllowed = session.rules().stream()
                .anyMatch(rule ->
                        rule.enabled()
                                && rule.protocol() == Protocol.TCP
                                && rule.localPort() == 8080
                                && rule.action() == Action.ALLOW
                                && rule.profiles().equals(
                                        Set.of(Profile.PRIVATE)
                                )
                );

        boolean conflictingWebRule = session.rules().stream()
                .anyMatch(rule ->
                        rule.enabled()
                                && rule.protocol() == Protocol.TCP
                                && rule.localPort() == 8080
                                && (
                                    (
                                        rule.action() == Action.BLOCK
                                        && rule.profiles().contains(
                                                Profile.PRIVATE
                                        )
                                    )
                                    ||
                                    (
                                        rule.action() == Action.ALLOW
                                        && (
                                            rule.profiles().contains(
                                                    Profile.PUBLIC
                                            )
                                            ||
                                            rule.profiles().contains(
                                                    Profile.DOMAIN
                                            )
                                        )
                                    )
                                )
                );

        boolean unsafeRuleDisabled = session.rules().stream()
                .anyMatch(rule ->
                        LEGACY_RULE_ID.equals(rule.id())
                                && !rule.enabled()
                );

        List<Check> checks = List.of(
                new Check(
                        "FIREWALL_PROFILES",
                        "Enable all firewall profiles",
                        profilesEnabled
                ),
                new Check(
                        "BLOCK_LEGACY_SERVICE",
                        "Block unauthorized legacy service",
                        legacyBlocked
                ),
                new Check(
                        "ALLOW_INTERNAL_WEB",
                        "Allow internal web service",
                        internalWebAllowed && !conflictingWebRule
                ),
                new Check(
                        "DISABLE_UNSAFE_RULE",
                        "Disable legacy remote access rule",
                        unsafeRuleDisabled
                )
        );

        return new Result(
                checks.stream().allMatch(Check::passed),
                checks
        );
    }
}