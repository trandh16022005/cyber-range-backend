package com.cyberrange.backend.competition.mission.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.competition.mission.dto.*;
import com.cyberrange.backend.competition.mission.service.MissionApplicationService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/missions")
public class MissionController {

    private final MissionApplicationService service;

    public MissionController(
            MissionApplicationService service
    ) {
        this.service = service;
    }

    @PostMapping("/initialize")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ApiResponse<?> initialize(
            @PathVariable Long matchId
    ) {

        return ApiResponse.success(
                "Missions initialized",
                service.initialize(matchId)
        );
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<?> list(
            @PathVariable Long matchId
    ) {

        return ApiResponse.success(
                "Missions retrieved",
                service.list(matchId)
        );
    }

    @GetMapping("/{missionId}/dataset")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<?> dataset(
            @PathVariable Long matchId,
            @PathVariable Long missionId
    ) {

        return ApiResponse.success(
                "Mission dataset retrieved",
                service.dataset(matchId, missionId)
        );
    }

    @PostMapping("/{missionId}/start")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<?> start(
            @PathVariable Long matchId,
            @PathVariable Long missionId
    ) {

        return ApiResponse.success(
                "Mission started",
                service.start(matchId, missionId)
        );
    }

    @PostMapping("/{missionId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<?> submit(
            @PathVariable Long matchId,
            @PathVariable Long missionId,
            @Valid @RequestBody MissionAnswerRequest request
    ) {

        return ApiResponse.success(
                "Mission answer evaluated",
                service.submit(
                        matchId,
                        missionId,
                        request
                )
        );
    }
}