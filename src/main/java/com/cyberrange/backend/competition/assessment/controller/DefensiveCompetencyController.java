package com.cyberrange.backend.competition.assessment.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.competition.assessment.service.DefensiveCompetencyService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/defensive-assessment")
@PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
public class DefensiveCompetencyController {

    private final DefensiveCompetencyService service;

    public DefensiveCompetencyController(
            DefensiveCompetencyService service
    ) {
        this.service = service;
    }

    @GetMapping("/competencies")
    public ApiResponse<List<Map<String, Object>>> competencies(
            @PathVariable("matchId") long matchId
    ) {
        return ApiResponse.success(
                "Defensive competencies",
                service.getCompetencies(matchId)
        );
    }

    @GetMapping("/mission-results")
    public ApiResponse<List<Map<String, Object>>> missionResults(
            @PathVariable("matchId") long matchId
    ) {
        return ApiResponse.success(
                "Defensive mission results",
                service.getMissionResults(matchId)
        );
    }
}