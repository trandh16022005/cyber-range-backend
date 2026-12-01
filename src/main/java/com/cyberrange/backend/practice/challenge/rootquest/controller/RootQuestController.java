package com.cyberrange.backend.practice.challenge.rootquest.controller;

import com.cyberrange.backend.common.response.ApiResponse;

import com.cyberrange.backend.practice.challenge.rootquest.dto.*;
import com.cyberrange.backend.practice.challenge.rootquest.service.RootQuestService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/practice/linux/rootquest")
@PreAuthorize("hasRole('STUDENT')")
public class RootQuestController {

    private final RootQuestService rootQuestService;

    public RootQuestController(
            RootQuestService rootQuestService
    ) {

        this.rootQuestService = rootQuestService;
    }

    @GetMapping
    public ApiResponse<RootQuestResponse> getChallenge() {

        return ApiResponse.success(
                "RootQuest challenge retrieved successfully",
                rootQuestService.getChallenge()
        );
    }

    @GetMapping("/session")
    public ApiResponse<RootQuestSessionResponse> getSession(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "RootQuest session retrieved successfully",
                rootQuestService.getSession(
                        getUserId(jwt)
                )
        );
    }

    @PostMapping("/start")
    public ApiResponse<RootQuestSessionResponse> start(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(
                "RootQuest session started successfully",
                rootQuestService.start(
                        getUserId(jwt)
                )
        );
    }

    @PostMapping("/execute")
    public ApiResponse<ExecutionResponse> execute(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ExecutionRequest request
    ) {

        return ApiResponse.success(
                "Simulation action processed",
                rootQuestService.execute(
                        getUserId(jwt),
                        request
                )
        );
    }

    @PostMapping("/terminal")
    public ApiResponse<TerminalResponse> terminal(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TerminalRequest request
    ) {

        return ApiResponse.success(
                "Virtual terminal command processed",
                rootQuestService.terminal(
                        getUserId(jwt),
                        request
                )
        );
    }

    @PostMapping("/hints/{number}")
    public ApiResponse<HintResponse> revealHint(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable int number,
            @Valid @RequestBody HintRequest request
    ) {

        return ApiResponse.success(
                "RootQuest hint retrieved successfully",
                rootQuestService.revealHint(
                        getUserId(jwt),
                        request.attemptId(),
                        request.revision(),
                        number
                )
        );
    }

    @PostMapping("/submit")
    public ApiResponse<FlagSubmissionResponse> submit(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody FlagSubmissionRequest request
    ) {

        return ApiResponse.success(
                "Flag submission processed",
                rootQuestService.submit(
                        getUserId(jwt),
                        request
                )
        );
    }

    @PostMapping("/reset")
    public ApiResponse<RootQuestSessionResponse> reset(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ResetRequest request
    ) {

        return ApiResponse.success(
                "RootQuest session reset successfully",
                rootQuestService.reset(
                        getUserId(jwt),
                        request
                )
        );
    }

    private Long getUserId(Jwt jwt) {

        return Long.valueOf(jwt.getSubject());
    }
}