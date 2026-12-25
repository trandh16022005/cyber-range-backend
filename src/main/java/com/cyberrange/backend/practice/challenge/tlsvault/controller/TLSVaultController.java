package com.cyberrange.backend.practice.challenge.tlsvault.controller;

import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.response.ApiResponse;

import com.cyberrange.backend.practice.challenge.tlsvault.dto.TLSVaultRequests.*;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.Mission;
import com.cyberrange.backend.practice.challenge.tlsvault.service.TLSVaultApplicationService;

@RestController
@RequestMapping("/api/v1/practice/cryptography/tlsvault")
@PreAuthorize("hasRole('STUDENT')")
public class TLSVaultController {

    private final TLSVaultApplicationService service;

    public TLSVaultController(
            TLSVaultApplicationService service
    ) {
        this.service = service;
    }

    @GetMapping("/workspace")
    public ApiResponse<Map<String, Object>> workspace() {

        return ApiResponse.success(
                "TLSVault workspace retrieved.",
                Map.of(
                        "title", "TLSVault - The Broken Handshake",
                        "theme", "LIGHT",
                        "simulated", true,
                        "totalMissions", 3,
                        "maxScore", 100,
                        "estimatedMinutes", 30,
                        "timeLimitEnabled", false
                )
        );
    }

    @GetMapping("/session")
    public ApiResponse<Map<String, Object>> session(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.success(
                "TLSVault session retrieved.",
                service.current(userId(jwt))
        );
    }

    @PostMapping("/start")
    public ApiResponse<Map<String, Object>> start(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.success(
                "TLSVault session ready.",
                service.start(userId(jwt))
        );
    }

    @PostMapping("/reset")
    public ApiResponse<Map<String, Object>> reset(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AttemptRequest request
    ) {
        return ApiResponse.success(
                "TLSVault session reset.",
                service.reset(userId(jwt), request)
        );
    }

    @PostMapping("/missions/HTTPS_ANALYSIS/submit")
    public ApiResponse<Map<String, Object>> submitProtocol(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ProtocolSubmission request
    ) {
        return ApiResponse.success(
                "Protocol answer evaluated.",
                service.submitProtocol(userId(jwt), request)
        );
    }

    @PostMapping("/missions/CRYPTOGRAPHIC_RECOVERY/submit")
    public ApiResponse<Map<String, Object>> submitCrypto(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CryptoSubmission request
    ) {
        return ApiResponse.success(
                "Cryptography answer evaluated.",
                service.submitCrypto(userId(jwt), request)
        );
    }

    @PostMapping("/missions/SECURE_COMMUNICATION/submit")
    public ApiResponse<Map<String, Object>> submitPolicy(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PolicySubmission request
    ) {
        return ApiResponse.success(
                "Security policy evaluated.",
                service.submitPolicy(userId(jwt), request)
        );
    }

    @PostMapping("/missions/{mission}/hint")
    public ApiResponse<Map<String, Object>> hint(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("mission") String mission,
            @Valid @RequestBody HintRequest request
    ) {
        Mission selected;

        try {
            selected = Mission.valueOf(mission);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(
                    "Unknown TLSVault mission."
            );
        }

        return ApiResponse.success(
                "TLSVault hint retrieved.",
                service.useHint(
                        userId(jwt),
                        selected,
                        request
                )
        );
    }

    private Long userId(Jwt jwt) {

        if (jwt == null) {
            throw new BusinessException(
                    "Authentication required."
            );
        }

        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException exception) {
            throw new BusinessException(
                    "Invalid authenticated user."
            );
        }
    }
}
