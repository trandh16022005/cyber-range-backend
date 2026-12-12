package com.cyberrange.backend.arena.controller;

import com.cyberrange.backend.arena.dto.*;
import com.cyberrange.backend.arena.service.ArenaObjectiveService;
import com.cyberrange.backend.common.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/arena/objectives")
public class ArenaObjectiveController {

    private final ArenaObjectiveService service;

    public ArenaObjectiveController(
            ArenaObjectiveService service
    ) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')")
    public ApiResponse<List<ArenaObjectiveResponse>> list(
            @PathVariable Long matchId
    ) {
        return ApiResponse.success(
                "Arena objectives retrieved",
                service.list(matchId)
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<ArenaObjectiveResponse> submit(
            @PathVariable Long matchId,
            @Valid @RequestBody ArenaObjectiveSubmitRequest request
    ) {
        return ApiResponse.success(
                "Objective submitted",
                service.submit(matchId, request)
        );
    }

    @PostMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<ArenaObjectiveResponse> review(
            @PathVariable Long matchId,
            @PathVariable UUID id,
            @Valid @RequestBody ArenaObjectiveReviewRequest request
    ) {
        return ApiResponse.success(
                "Objective reviewed",
                service.review(matchId, id, request)
        );
    }
}
