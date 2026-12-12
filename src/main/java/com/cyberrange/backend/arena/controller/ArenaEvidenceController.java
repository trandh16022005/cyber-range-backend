package com.cyberrange.backend.arena.controller;

import com.cyberrange.backend.arena.dto.ArenaEvidenceResponse;
import com.cyberrange.backend.arena.service.ArenaEvidenceService;
import com.cyberrange.backend.common.response.ApiResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/arena/evidence")
public class ArenaEvidenceController {

    private final ArenaEvidenceService service;

    public ArenaEvidenceController(
            ArenaEvidenceService service
    ) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR','STUDENT')")
    public ApiResponse<List<ArenaEvidenceResponse>> list(
            @PathVariable Long matchId
    ) {
        return ApiResponse.success(
                "Arena evidence retrieved",
                service.list(matchId)
        );
    }


    @org.springframework.web.bind.annotation.PostMapping(
            "/{evidenceId}/verify")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ApiResponse<String> verify(
            @PathVariable Long matchId,
            @PathVariable Long evidenceId,
            @jakarta.validation.Valid
            @org.springframework.web.bind.annotation.RequestBody
            com.cyberrange.backend.arena.dto.ArenaEvidenceVerifyRequest request
    ) {
        service.verify(matchId, evidenceId, request);

        return ApiResponse.success(
                "Arena evidence reviewed",
                request.verificationStatus()
        );
    }
}
