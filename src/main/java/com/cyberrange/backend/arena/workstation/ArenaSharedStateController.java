package com.cyberrange.backend.arena.workstation;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/matches/{matchId}/workstation")
public class ArenaSharedStateController {

    private final ArenaSharedStateService service;

    public ArenaSharedStateController(
            ArenaSharedStateService service
    ) {
        this.service = service;
    }

    @GetMapping
    public ArenaSharedStateRepository.Snapshot get(
            @PathVariable Long matchId
    ) {
        return service.get(matchId);
    }

    @PostMapping("/initialize")
    public ArenaSharedStateRepository.Snapshot initialize(
            @PathVariable Long matchId
    ) {
        return service.initialize(matchId);
    }

    @PostMapping("/actions")
    public ArenaSharedStateRepository.Snapshot execute(
            @PathVariable Long matchId,
            @Valid @RequestBody ArenaStudentActionRequest request
    ) {
        return service.execute(matchId, request);
    }
}