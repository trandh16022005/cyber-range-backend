package com.cyberrange.backend.practice.challenge.tlsvault.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import com.cyberrange.backend.practice.challenge.tlsvault.service.TLSVaultMissionValidator.*;

public final class TLSVaultRequests {

    private TLSVaultRequests() {}

    public record AttemptRequest(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision
    ) {}

    public record HintRequest(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision,
            @NotNull @Min(1) @Max(3) Integer level
    ) {}

    public record ProtocolSubmission(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision,
            @NotNull @Valid ProtocolAnswer answer
    ) {}

    public record CryptoSubmission(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision,
            @NotNull @Valid CryptoAnswer answer
    ) {}

    public record PolicySubmission(
            @NotNull @Positive Long attemptId,
            @NotNull @PositiveOrZero Long revision,
            @NotNull @Valid PolicyAnswer answer
    ) {}
}
