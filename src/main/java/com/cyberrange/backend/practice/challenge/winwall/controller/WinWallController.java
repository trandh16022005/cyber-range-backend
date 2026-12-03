package com.cyberrange.backend.practice.challenge.winwall.controller;

import com.cyberrange.backend.common.response.ApiResponse;

import com.cyberrange.backend.practice.challenge.winwall.dto.WinWallRequests.*;
import com.cyberrange.backend.practice.challenge.winwall.dto.WinWallResponses.*;
import com.cyberrange.backend.practice.challenge.winwall.service.WinWallService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/practice/windows-security/winwall")
@PreAuthorize("hasRole('STUDENT')")
public class WinWallController {

    private final WinWallService service;

    public WinWallController(WinWallService service) {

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
                "WinWall workspace retrieved successfully.",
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
                "WinWall session retrieved successfully.",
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
                "WinWall session started.",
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
                "WinWall session reset successfully.",
                service.reset(
                        userId(jwt),
                        request
                )
        );
    }

    // ==================================================
    // FIREWALL PROFILES
    // ==================================================

    @PostMapping("/profiles")
    public ApiResponse<SessionResponse> updateProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ProfileRequest request
    ) {

        return ApiResponse.success(
                "Firewall profile updated.",
                service.updateProfile(
                        userId(jwt),
                        request
                )
        );
    }

    // ==================================================
    // CREATE RULE
    // ==================================================

    @PostMapping("/rules")
    public ApiResponse<SessionResponse> createRule(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RuleRequest request
    ) {

        return ApiResponse.success(
                "Firewall rule created.",
                service.createRule(
                        userId(jwt),
                        request
                )
        );
    }

    // ==================================================
    // UPDATE RULE
    // ==================================================

    @PutMapping("/rules/{ruleId}")
    public ApiResponse<SessionResponse> updateRule(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("ruleId") String ruleId,
            @Valid @RequestBody RuleRequest request
    ) {

        return ApiResponse.success(
                "Firewall rule updated.",
                service.updateRule(
                        userId(jwt),
                        ruleId,
                        request
                )
        );
    }

    // ==================================================
    // RULE STATUS
    // ==================================================

    @PostMapping("/rules/{ruleId}/status")
    public ApiResponse<SessionResponse> updateRuleStatus(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("ruleId") String ruleId,
            @Valid @RequestBody RuleStatusRequest request
    ) {

        return ApiResponse.success(
                "Firewall rule status updated.",
                service.updateRuleStatus(
                        userId(jwt),
                        ruleId,
                        request
                )
        );
    }

    // ==================================================
    // REMOVE RULE
    // ==================================================

    @PostMapping("/rules/{ruleId}/remove")
    public ApiResponse<SessionResponse> removeRule(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("ruleId") String ruleId,
            @Valid @RequestBody AttemptRequest request
    ) {

        return ApiResponse.success(
                "Firewall rule removed.",
                service.removeRule(
                        userId(jwt),
                        ruleId,
                        request
                )
        );
    }

    // ==================================================
    // CHECK CONFIGURATION
    // ==================================================

    @PostMapping("/check")
    public ApiResponse<ConfigurationResponse> checkConfiguration(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AttemptRequest request
    ) {

        return ApiResponse.success(
                "Firewall configuration checked.",
                service.checkConfiguration(
                        userId(jwt),
                        request
                )
        );
    }

    // ==================================================
    // ISSUE FLAG
    // ==================================================

    @PostMapping("/flag")
    public ApiResponse<FlagResponse> issueFlag(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AttemptRequest request
    ) {

        return ApiResponse.success(
                "WinWall flag issued.",
                service.issueFlag(
                        userId(jwt),
                        request
                )
        );
    }

    // ==================================================
    // SUBMIT FLAG
    // ==================================================

    @PostMapping("/submit")
    public ApiResponse<SubmissionResponse> submitFlag(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody FlagRequest request
    ) {

        SubmissionResponse response = service.submitFlag(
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
                "WinWall hint retrieved.",
                service.revealHint(
                        userId(jwt),
                        request
                )
        );
    }

    // ==================================================
    // AUTHENTICATED USER
    // ==================================================

    private Long userId(Jwt jwt) {

        return Long.valueOf(jwt.getSubject());
    }
}