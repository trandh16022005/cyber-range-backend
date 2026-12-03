package com.cyberrange.backend.practice.challenge.winwall.dto;

import com.cyberrange.backend.practice.challenge.winwall.model.WinWallRule;
import com.cyberrange.backend.practice.challenge.winwall.model.WinWallRule.Profile;

import jakarta.validation.constraints.*;
import java.util.Set;

public final class WinWallRequests {

    private WinWallRequests() {
    }

    public record AttemptRequest(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision
    ) {
    }

    public record ProfileRequest(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision,
            @NotNull WinWallRule.Profile profile,
            @NotNull Boolean enabled
    ) {
    }

    public record RuleRequest(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision,

            @NotBlank
            @Size(max = 100)
            String name,

            @NotNull
            WinWallRule.Protocol protocol,

            @NotNull
            @Min(1)
            @Max(65535)
            Integer localPort,

            @NotNull
            WinWallRule.Action action,

            @NotEmpty
            @Size(max = 3)
            Set<@NotNull Profile> profiles,

            @NotNull
            Boolean enabled
    ) {
    }

    public record RuleStatusRequest(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision,
            @NotNull Boolean enabled
    ) {
    }

    public record FlagRequest(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision,
            @NotBlank @Size(max = 200) String flag
    ) {
    }
}