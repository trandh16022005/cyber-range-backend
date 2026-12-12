package com.cyberrange.backend.match.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.common.response.PageResponse;

import com.cyberrange.backend.match.dto.CreateMatchRequest;
import com.cyberrange.backend.match.dto.MatchClockResponse;
import com.cyberrange.backend.match.dto.MatchHistoryResponse;
import com.cyberrange.backend.match.dto.MatchLifecycleRequest;
import com.cyberrange.backend.match.dto.MatchResponse;
import com.cyberrange.backend.match.dto.MatchManagementRequest;

import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.service.MatchApplicationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/matches")
public class MatchController {

    private final MatchApplicationService application;

    private final com.cyberrange.backend.runtime.RuntimeStatusService runtime;

    public MatchController(
            MatchApplicationService application,
            com.cyberrange.backend.runtime.RuntimeStatusService runtime
    ) {
        this.application = application;
        this.runtime = runtime;
    }

    // ====================================
    // CREATE MATCH
    // ====================================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ResponseEntity<ApiResponse<MatchResponse>> create(
            @Valid @RequestBody CreateMatchRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Match created successfully",
                        application.create(request)
                ));
    }

    // ====================================
    // MANAGEMENT MATCH LIST
    // ====================================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<PageResponse<MatchResponse>> list(
            @RequestParam(required = false)
            MatchStatus status,

            @RequestParam(defaultValue = "false")
            boolean archived,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {
        return ApiResponse.success(
                "Matches retrieved successfully",
                PageResponse.from(
                        application.list(status, archived, page, size)
                )
        );
    }

    // ====================================
    // STUDENT MATCH LIST
    // ====================================

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<PageResponse<MatchResponse>> myMatches(
            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {
        return ApiResponse.success(
                "My matches retrieved successfully",
                PageResponse.from(
                        application.listMyMatches(page, size)
                )
        );
    }

    // ====================================
    // MATCH DETAILS
    // ====================================

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<MatchResponse> get(
            @PathVariable Long id
    ) {
        return ApiResponse.success(
                "Match retrieved successfully",
                application.get(id)
        );
    }

    // ====================================
    // MATCH CLOCK
    // ====================================

    @GetMapping("/{id}/clock")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<MatchClockResponse> getClock(
            @PathVariable Long id
    ) {
        return ApiResponse.success(
                "Match clock retrieved successfully",
                application.getClock(id)
        );
    }

    // ====================================
    // MATCH HISTORY
    // ====================================

    @GetMapping("/{id}/history")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<PageResponse<MatchHistoryResponse>> getHistory(
            @PathVariable Long id,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {
        return ApiResponse.success(
                "Match history retrieved successfully",
                PageResponse.from(
                        application.getHistory(id, page, size)
                )
        );
    }

    // ====================================
    // MATCH LIFECYCLE
    // ====================================

    @PostMapping("/{id}/lifecycle")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<MatchResponse> changeLifecycle(
            @PathVariable Long id,

            @Valid @RequestBody
            MatchLifecycleRequest request
    ) {
        return ApiResponse.success(
                "Match lifecycle updated successfully",
                application.changeLifecycle(id, request)
        );
    }

    // ====================================
    // ARCHIVE MATCH
    // ====================================

    @PostMapping("/{id}/arena/confirm-ready")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<MatchResponse> confirmReady(
            @PathVariable Long id,
            @Valid @RequestBody
            com.cyberrange.backend.match.dto.ArenaConfirmationRequest request
    ) {
        return ApiResponse.success(
                "Arena readiness confirmed",
                application.confirmArena(id, request, true, runtime)
        );
    }

    @PostMapping("/{id}/arena/confirm-release")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<MatchResponse> confirmRelease(
            @PathVariable Long id,
            @Valid @RequestBody
            com.cyberrange.backend.match.dto.ArenaConfirmationRequest request
    ) {
        return ApiResponse.success(
                "Arena release confirmed",
                application.confirmArena(id, request, false, runtime)
        );
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MatchResponse> archive(
            @PathVariable Long id,

            @Valid @RequestBody
            MatchManagementRequest request
    ) {
        return ApiResponse.success(
                "Match archived successfully",
                application.archive(id, request)
        );
    }

    // ====================================
    // RESTORE MATCH
    // ====================================

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MatchResponse> restore(
            @PathVariable Long id,

            @Valid @RequestBody
            MatchManagementRequest request
    ) {
        return ApiResponse.success(
                "Match restored successfully",
                application.restore(id, request)
        );
    }

    // ====================================
    // DELETE MATCH
    // ====================================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(
            @PathVariable Long id,

            @Valid @RequestBody
            MatchManagementRequest request
    ) {
        application.delete(id, request);

        return ApiResponse.success(
                "Match deleted successfully",
                null
        );
    }

}
