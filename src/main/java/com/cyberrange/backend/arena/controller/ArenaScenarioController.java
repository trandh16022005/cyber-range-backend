package com.cyberrange.backend.arena.controller;

import com.cyberrange.backend.arena.dto.ArenaScenarioDispatchRequest;
import com.cyberrange.backend.arena.dto.ArenaTelemetryReceipt;
import com.cyberrange.backend.arena.scenario.ArenaScenarioDefinition;
import com.cyberrange.backend.arena.service.ArenaScenarioDispatchService;
import com.cyberrange.backend.common.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/arena/scenarios")
@PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
public class ArenaScenarioController {

    private final ArenaScenarioDispatchService service;

    public ArenaScenarioController(
            ArenaScenarioDispatchService service
    ) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<ArenaScenarioDefinition>> list(
            @PathVariable Long matchId
    ) {
        return ApiResponse.success(
                "Arena scenarios retrieved",
                service.list(matchId)
        );
    }

    @PostMapping("/dispatch")
    public ApiResponse<List<ArenaTelemetryReceipt>> dispatch(
            @PathVariable Long matchId,
            @Valid @RequestBody
            ArenaScenarioDispatchRequest request
    ) {
        return ApiResponse.success(
                "Simulated scenario dispatched",
                service.dispatch(matchId, request)
        );
    }
}
