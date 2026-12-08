package com.cyberrange.backend.practice.challenge.osivault.controller;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.response.ApiResponse;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultRequests.*;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultArtifactResponses.*;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultWorkspaceResponse;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionAnswer;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionContent;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionSubmissionResult;

import com.cyberrange.backend.practice.challenge.osivault.service.*;
import com.cyberrange.backend.practice.challenge.osivault.service.OSIVaultHintService.HintResponse;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        "/api/v1/practice/security-fundamentals/osivault"
)
@PreAuthorize("hasRole('STUDENT')")
public class OSIVaultController {

    private final OSIVaultWorkspaceDefinitionService definitionService;

    private final OSIVaultWorkspaceService workspaceService;

    private final OSIVaultMissionSubmissionService submissionService;

    private final OSIVaultHintService hintService;

    private final OSIVaultArtifactQueryService artifactQueryService;

    public OSIVaultController(
            OSIVaultWorkspaceDefinitionService definitionService,
            OSIVaultWorkspaceService workspaceService,
            OSIVaultMissionSubmissionService submissionService,
            OSIVaultHintService hintService,
            OSIVaultArtifactQueryService artifactQueryService
    ) {

        this.definitionService = definitionService;
        this.workspaceService = workspaceService;
        this.submissionService = submissionService;
        this.hintService = hintService;
        this.artifactQueryService = artifactQueryService;
    }

    // ==================================================
    // WORKSPACE
    // ==================================================

    @GetMapping("/workspace")
    public ApiResponse<OSIVaultWorkspaceResponse> getWorkspace(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(

                "OSIVault workspace retrieved successfully.",

                definitionService.getWorkspace(
                        userId(jwt)
                )
        );
    }

    // ==================================================
    // SESSION
    // ==================================================

    @GetMapping("/session")
    public ApiResponse<OSIVaultSessionResponse> getSession(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(

                "OSIVault session retrieved successfully.",

                workspaceService.getSession(
                        userId(jwt)
                )
        );
    }

    // ==================================================
    // START
    // ==================================================

    @PostMapping("/start")
    public ApiResponse<OSIVaultSessionResponse> start(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ApiResponse.success(

                "OSIVault session started.",

                workspaceService.start(
                        userId(jwt)
                )
        );
    }

    // ==================================================
    // RESET
    // ==================================================

    @PostMapping("/reset")
    public ApiResponse<OSIVaultSessionResponse> reset(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AttemptRequest request
    ) {

        return ApiResponse.success(

                "OSIVault session reset successfully.",

                workspaceService.reset(
                        userId(jwt),
                        request.attemptId(),
                        request.revision()
                )
        );
    }

    // ==================================================
    // MISSION CONTENT
    // ==================================================

    @GetMapping("/missions/{missionId}/content")
    public ApiResponse<OSIVaultMissionContent> getMissionContent(
            @AuthenticationPrincipal Jwt jwt,

            @PathVariable("missionId")
            String missionId,

            @RequestParam("attemptId")
            Long attemptId
    ) {

        return ApiResponse.success(

                "OSIVault mission content retrieved successfully.",

                workspaceService.getMissionContent(
                        userId(jwt),
                        attemptId,
                        missionId
                )
        );
    }

    // ==================================================
    // MISSION SUBMISSION
    // ==================================================

    @PostMapping("/missions/{missionId}/submit")
    public ApiResponse<OSIVaultMissionSubmissionResult> submitMission(
            @AuthenticationPrincipal Jwt jwt,

            @PathVariable("missionId")
            String missionId,

            @Valid @RequestBody
            MissionSubmissionRequest request
    ) {

        OSIVaultMissionAnswer answer;

        try {

            answer = request.answer().toModel();

        } catch (IllegalArgumentException exception) {

            throw new BusinessException(
                    "Invalid mission answer format."
            );
        }

        OSIVaultMissionSubmissionResult result =
                submissionService.submit(

                        userId(jwt),

                        request.attemptId(),

                        request.revision(),

                        missionId,

                        answer
                );

        return ApiResponse.success(

                result.message(),

                result
        );
    }

    // ==================================================
    // MISSION HINT
    // ==================================================

    @PostMapping("/missions/{missionId}/hint")
    public ApiResponse<HintResponse> revealMissionHint(
            @AuthenticationPrincipal Jwt jwt,

            @PathVariable("missionId")
            String missionId,

            @Valid @RequestBody
            HintRequest request
    ) {

        HintResponse result =
                hintService.revealMissionHint(

                        userId(jwt),

                        request.attemptId(),

                        request.revision(),

                        missionId,

                        request.level()
                );

        return ApiResponse.success(

                result.alreadyRevealed()
                        ? "Previously revealed hint retrieved."
                        : "OSIVault hint revealed successfully.",

                result
        );
    }

    // ==================================================
    // ARTIFACT COLLECTION
    // ==================================================

    @GetMapping("/artifacts")
    public ApiResponse<ArtifactCollectionResponse> getArtifacts(
            @AuthenticationPrincipal Jwt jwt,

            @RequestParam("attemptId")
            Long attemptId
    ) {

        return ApiResponse.success(

                "OSIVault artifacts retrieved successfully.",

                artifactQueryService.getArtifacts(
                        userId(jwt),
                        attemptId
                )
        );
    }

    // ==================================================
    // LAYER KEY COLLECTION
    // ==================================================

    @GetMapping("/layer-keys")
    public ApiResponse<LayerKeyCollectionResponse> getLayerKeys(
            @AuthenticationPrincipal Jwt jwt,

            @RequestParam("attemptId")
            Long attemptId
    ) {

        return ApiResponse.success(

                "OSIVault layer keys retrieved successfully.",

                artifactQueryService.getLayerKeys(
                        userId(jwt),
                        attemptId
                )
        );
    }

    // ==================================================
    // AUTHENTICATED USER
    // ==================================================

    private Long userId(Jwt jwt) {

        return Long.valueOf(
                jwt.getSubject()
        );
    }
}
