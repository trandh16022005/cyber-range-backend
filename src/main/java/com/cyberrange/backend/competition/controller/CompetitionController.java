package com.cyberrange.backend.competition.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.common.response.PageResponse;
import com.cyberrange.backend.competition.dto.*;
import com.cyberrange.backend.competition.entity.MatchScoringRule;
import com.cyberrange.backend.competition.service.CompetitionApplicationService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/competition")
public class CompetitionController {

    private final CompetitionApplicationService application;

    public CompetitionController(
            CompetitionApplicationService application
    ) {
        this.application = application;
    }

    @GetMapping("/my-objectives")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<TeamObjectiveResponse>> getMyObjectives(
            @PathVariable Long matchId
    ) {
        return ApiResponse.success(
                "Team objectives retrieved successfully",
                application.getMyObjectives(matchId)
        );
    }

    @GetMapping("/score")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<MatchScoreResponse> getScore(
            @PathVariable Long matchId
    ) {
        return ApiResponse.success(
                "Score retrieved successfully",
                application.getScore(matchId)
        );
    }

    @GetMapping("/rules")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<MatchScoringRule>> getRules(
            @PathVariable Long matchId
    ) {
        return ApiResponse.success(
                "Rules retrieved successfully",
                application.getRules(matchId)
        );
    }

    @GetMapping("/ledger")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<PageResponse<ScoreTransactionResponse>> getLedger(
            @PathVariable Long matchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(
                "Ledger retrieved successfully",
                application.getLedger(matchId, page, size)
        );
    }

    @GetMapping("/result")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<MatchResultResponse> getResult(
            @PathVariable Long matchId
    ) {
        return ApiResponse.success(
                "Result retrieved successfully",
                application.getResult(matchId)
        );
    }

    @PostMapping("/rules/{ruleId}/events/{eventId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<ScoreTransactionResponse> applyEvent(
            @PathVariable Long matchId,
            @PathVariable Long ruleId,
            @PathVariable Long eventId
    ) {
        return ApiResponse.success(
                "Event processed successfully",
                application.applyEvent(matchId, ruleId, eventId)
        );
    }
}