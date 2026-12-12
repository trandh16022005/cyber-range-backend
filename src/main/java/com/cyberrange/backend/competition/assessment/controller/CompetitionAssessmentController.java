package com.cyberrange.backend.competition.assessment.controller;

import com.cyberrange.backend.competition.assessment.service.CompetitionAssessmentService;
import com.cyberrange.backend.common.response.ApiResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/defensive-assessment")
@PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
public class CompetitionAssessmentController {

    private final CompetitionAssessmentService service;

    public CompetitionAssessmentController(
        CompetitionAssessmentService service
    ) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getSummary(
        @PathVariable("matchId") long matchId
    ) {
        return ApiResponse.success(
            "Defensive assessment summary",
            service.getSummary(matchId)
        );
    }
}