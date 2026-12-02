package com.cyberrange.backend.practice.challenge.eduvault.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.practice.challenge.eduvault.dto.EduVaultRequests.*;
import com.cyberrange.backend.practice.challenge.eduvault.dto.EduVaultResponses.*;
import com.cyberrange.backend.practice.challenge.eduvault.service.*;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/practice/database-security/eduvault")
@PreAuthorize("hasRole('STUDENT')")
public class EduVaultController {

    private final EduVaultService service;

    private final EduVaultWorkspaceService workspaceService;

    private final EduVaultSessionMapper mapper;

    public EduVaultController(
            EduVaultService service,
            EduVaultWorkspaceService workspaceService,
            EduVaultSessionMapper mapper
    ) {

        this.service = service;
        this.workspaceService = workspaceService;
        this.mapper = mapper;
    }

    @GetMapping("/workspace")
    public ApiResponse<WorkspaceResponse> getWorkspace(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "EduVault workspace retrieved successfully.",
                workspaceService.getWorkspace(getUserId(jwt))
        );
    }

    @GetMapping("/session")
    public ApiResponse<SessionResponse> getSession(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "EduVault session retrieved successfully.",
                mapper.toResponse(
                        service.getSession(getUserId(jwt))
                )
        );
    }

    @PostMapping("/start")
    public ApiResponse<SessionResponse> start(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "EduVault session started successfully.",
                mapper.toResponse(
                        service.start(getUserId(jwt))
                )
        );
    }

    @GetMapping("/missions")
    public ApiResponse<List<MissionResponse>> getMissions(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "EduVault missions retrieved successfully.",
                workspaceService.getMissions(getUserId(jwt))
        );
    }

    @GetMapping("/missions/{number}")
    public ApiResponse<MissionResponse> getMission(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number
    ) {

        return ApiResponse.success(
                "EduVault mission retrieved successfully.",
                workspaceService.getMission(
                        getUserId(jwt),
                        number
                )
        );
    }

    @GetMapping("/score")
    public ApiResponse<ScoreResponse> getScore(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "EduVault score retrieved successfully.",
                mapper.toScoreResponse(
                        service.getScore(getUserId(jwt))
                )
        );
    }

    @PostMapping("/reset")
    public ApiResponse<SessionResponse> reset(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AttemptRequest request
    ) {

        return ApiResponse.success(
                "EduVault session reset successfully.",
                mapper.toResponse(
                        service.reset(
                                getUserId(jwt),
                                request.attemptId(),
                                request.revision()
                        )
                )
        );
    }

    private Long getUserId(Jwt jwt) {

        return Long.valueOf(jwt.getSubject());
    }
}