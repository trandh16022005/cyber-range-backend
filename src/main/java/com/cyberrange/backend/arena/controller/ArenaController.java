package com.cyberrange.backend.arena.controller;

import com.cyberrange.backend.arena.dto.ArenaStatusResponse;
import com.cyberrange.backend.arena.service.ArenaApplicationService;
import com.cyberrange.backend.common.response.ApiResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/arena")
public class ArenaController {

    private final ArenaApplicationService application;

    public ArenaController(
            ArenaApplicationService application
    ) {
        this.application = application;
    }

    @GetMapping
    public ApiResponse<ArenaStatusResponse> getStatus(
            @PathVariable Long matchId
    ) {
        return ApiResponse.success(
                "Arena status retrieved",
                application.getStatus(matchId)
        );
    }
}
