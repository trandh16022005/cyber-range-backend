package com.cyberrange.backend.practice.challenge.aesvault.controller;

import com.cyberrange.backend.common.response.ApiResponse;

import com.cyberrange.backend.practice.challenge.aesvault.dto.AESVaultRequests.*;
import com.cyberrange.backend.practice.challenge.aesvault.dto.AESVaultResponses.*;
import com.cyberrange.backend.practice.challenge.aesvault.service.AESVaultService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/practice/cryptography/aesvault")
@PreAuthorize("hasRole('STUDENT')")
public class AESVaultController {

    private final AESVaultService service;

    public AESVaultController(
            AESVaultService service
    ) {

        this.service = service;
    }

    // ==================================================
    // WORKSPACE
    // ==================================================

    @GetMapping("/workspace")
    public ApiResponse<WorkspaceResponse> getWorkspace(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "AESVault workspace retrieved successfully.",
                service.getWorkspace(userId(jwt))
        );
    }

    // ==================================================
    // SESSION
    // ==================================================

    @GetMapping("/session")
    public ApiResponse<SessionResponse> getSession(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "AESVault session retrieved successfully.",
                service.getSession(userId(jwt))
        );
    }

    // ==================================================
    // START
    // ==================================================

    @PostMapping("/start")
    public ApiResponse<SessionResponse> start(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "AESVault session started.",
                service.start(userId(jwt))
        );
    }

    // ==================================================
    // RESET
    // ==================================================

    @PostMapping("/reset")
    public ApiResponse<SessionResponse> reset(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AttemptRequest request
    ) {

        return ApiResponse.success(
                "AESVault session reset successfully.",
                service.reset(
                        userId(jwt),
                        request
                )
        );
    }

    // ==================================================
    // RESOURCES
    // ==================================================

    @GetMapping("/resources")
    public ApiResponse<List<ResourceResponse>> getResources(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "AESVault resources retrieved successfully.",
                service.getResources(userId(jwt))
        );
    }

    @GetMapping("/resources/{resourceId}")
    public ApiResponse<ResourceResponse> getResource(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("resourceId") String resourceId
    ) {

        return ApiResponse.success(
                "AESVault resource retrieved successfully.",
                service.getResource(
                        userId(jwt),
                        resourceId
                )
        );
    }

    // ==================================================
    // DECRYPTION
    // ==================================================

    @PostMapping("/decrypt")
    public ApiResponse<DecryptResponse> decrypt(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody DecryptRequest request
    ) {

        DecryptResponse response =
                service.decrypt(
                        userId(jwt),
                        request
                );

        return ApiResponse.success(
                response.message(),
                response
        );
    }

    // ==================================================
    // HINT
    // ==================================================

    @PostMapping("/hint")
    public ApiResponse<SessionResponse> revealHint(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AttemptRequest request
    ) {

        return ApiResponse.success(
                "AESVault hint retrieved.",
                service.revealHint(
                        userId(jwt),
                        request
                )
        );
    }

    // ==================================================
    // FLAG SUBMISSION
    // ==================================================

    @PostMapping("/submit")
    public ApiResponse<SubmissionResponse> submitFlag(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody FlagRequest request
    ) {

        SubmissionResponse response =
                service.submitFlag(
                        userId(jwt),
                        request
                );

        return ApiResponse.success(
                response.message(),
                response
        );
    }

    // ==================================================
    // AUTHENTICATED USER
    // ==================================================

    private Long userId(Jwt jwt) {

        return Long.valueOf(jwt.getSubject());
    }
}