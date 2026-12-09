package com.cyberrange.backend.practice.challenge.osivault.controller;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.response.ApiResponse;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultRequests.*;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultArtifactResponses.*;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalRequests.*;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalResponses.*;

import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultSessionResponse;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultWorkspaceResponse;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalSubmissionResult;
import com.cyberrange.backend.practice.challenge.osivault.dto.OSIVaultFinalFlagSubmissionResult;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionAnswer;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionContent;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionSubmissionResult;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultFinalPhase;

import com.cyberrange.backend.practice.challenge.osivault.service.*;
import com.cyberrange.backend.practice.challenge.osivault.service.OSIVaultHintService.HintResponse;
import com.cyberrange.backend.practice.challenge.osivault.service.OSIVaultFinalHintService.FinalHintResponse;
import com.cyberrange.backend.practice.challenge.osivault.service.OSIVaultFinalCompletionService.FinalFlagIssueResponse;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping(
        "/api/v1/practice/security-fundamentals/osivault"
)
@PreAuthorize("hasRole('STUDENT')")
public class OSIVaultController {

    // ==================================================
    // CORE WORKSPACE SERVICES
    // ==================================================

    private final OSIVaultWorkspaceDefinitionService definitionService;

    private final OSIVaultWorkspaceService workspaceService;

    private final OSIVaultMissionSubmissionService submissionService;

    private final OSIVaultHintService hintService;

    private final OSIVaultArtifactQueryService artifactQueryService;

    // ==================================================
    // FINAL VAULT SERVICES
    // ==================================================

    private final OSIVaultFinalQueryService finalQueryService;

    private final OSIVaultFinalHintService finalHintService;

    private final OSIVaultFinalSubmissionService finalSubmissionService;

    private final OSIVaultFinalCompletionService finalCompletionService;

    public OSIVaultController(
            OSIVaultWorkspaceDefinitionService definitionService,
            OSIVaultWorkspaceService workspaceService,
            OSIVaultMissionSubmissionService submissionService,
            OSIVaultHintService hintService,
            OSIVaultArtifactQueryService artifactQueryService,
            OSIVaultFinalQueryService finalQueryService,
            OSIVaultFinalHintService finalHintService,
            OSIVaultFinalSubmissionService finalSubmissionService,
            OSIVaultFinalCompletionService finalCompletionService
    ) {

        this.definitionService =
                Objects.requireNonNull(definitionService);

        this.workspaceService =
                Objects.requireNonNull(workspaceService);

        this.submissionService =
                Objects.requireNonNull(submissionService);

        this.hintService =
                Objects.requireNonNull(hintService);

        this.artifactQueryService =
                Objects.requireNonNull(artifactQueryService);

        this.finalQueryService =
                Objects.requireNonNull(finalQueryService);

        this.finalHintService =
                Objects.requireNonNull(finalHintService);

        this.finalSubmissionService =
                Objects.requireNonNull(finalSubmissionService);

        this.finalCompletionService =
                Objects.requireNonNull(finalCompletionService);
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

            @Valid @RequestBody
            AttemptRequest request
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
    // MISSION ARTIFACT COLLECTION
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
    // FINAL VAULT STATUS
    // ==================================================

    @GetMapping("/final/status")
    public ApiResponse<FinalVaultStatusResponse> getFinalStatus(
            @AuthenticationPrincipal Jwt jwt,

            @RequestParam("attemptId")
            Long attemptId
    ) {

        return ApiResponse.success(

                "OSIVault Final Vault status retrieved successfully.",

                finalQueryService.getFinalStatus(
                        userId(jwt),
                        attemptId
                )
        );
    }

    // ==================================================
    // FINAL PHASE CONTENT
    // ==================================================

    @GetMapping("/final/phases/{phase}/content")
    public ApiResponse<FinalContentResponse> getFinalContent(
            @AuthenticationPrincipal Jwt jwt,

            @PathVariable("phase")
            OSIVaultFinalPhase phase,

            @RequestParam("attemptId")
            Long attemptId
    ) {

        return ApiResponse.success(

                "OSIVault final phase content retrieved successfully.",

                finalQueryService.getFinalContent(
                        userId(jwt),
                        attemptId,
                        phase
                )
        );
    }

    // ==================================================
    // FINAL PHASE HINT
    // ==================================================

    @PostMapping("/final/phases/{phase}/hint")
    public ApiResponse<FinalHintResponse> revealFinalHint(
            @AuthenticationPrincipal Jwt jwt,

            @PathVariable("phase")
            OSIVaultFinalPhase phase,

            @Valid @RequestBody
            FinalHintRequest request
    ) {

        FinalHintResponse result =
                finalHintService.revealFinalHint(

                        userId(jwt),

                        request.attemptId(),

                        request.revision(),

                        phase,

                        request.level()
                );

        return ApiResponse.success(

                result.alreadyRevealed()
                        ? "Previously revealed final hint retrieved."
                        : "OSIVault final hint revealed successfully.",

                result
        );
    }

    // ==================================================
    // FINAL PHASE SUBMISSION
    // ==================================================

    @PostMapping("/final/phases/{phase}/submit")
    public ApiResponse<OSIVaultFinalSubmissionResult> submitFinalPhase(
            @AuthenticationPrincipal Jwt jwt,

            @PathVariable("phase")
            OSIVaultFinalPhase phase,

            @Valid @RequestBody
            FinalPhaseSubmissionRequest request
    ) {

        OSIVaultMissionAnswer answer;

        try {

            answer = request.answer().toModel();

        } catch (IllegalArgumentException exception) {

            throw new BusinessException(
                    "Invalid final phase answer format."
            );
        }

        OSIVaultFinalSubmissionResult result =
                finalSubmissionService.submit(

                        userId(jwt),

                        request.attemptId(),

                        request.revision(),

                        phase,

                        answer
                );

        return ApiResponse.success(

                result.message(),

                result
        );
    }

    // ==================================================
    // FINAL ARTIFACT COLLECTION
    // ==================================================

    @GetMapping("/final/artifacts")
    public ApiResponse<FinalArtifactCollectionResponse> getFinalArtifacts(
            @AuthenticationPrincipal Jwt jwt,

            @RequestParam("attemptId")
            Long attemptId
    ) {

        return ApiResponse.success(

                "OSIVault final artifacts retrieved successfully.",

                finalQueryService.getFinalArtifacts(
                        userId(jwt),
                        attemptId
                )
        );
    }

    // ==================================================
    // FINAL FLAG ISSUANCE
    // ==================================================

    @PostMapping("/final/flag/issue")
    public ApiResponse<FinalFlagIssueResponse> issueFinalFlag(
            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            FinalFlagIssueRequest request
    ) {

        FinalFlagIssueResponse result =
                finalCompletionService.issueFlag(

                        userId(jwt),

                        request.attemptId(),

                        request.revision()
                );

        return ApiResponse.success(

                result.alreadyIssued()
                        ? "Previously issued final flag retrieved."
                        : "OSIVault final flag issued successfully.",

                result
        );
    }

    // ==================================================
    // FINAL FLAG SUBMISSION
    // ==================================================

    @PostMapping("/final/flag/submit")
    public ApiResponse<OSIVaultFinalFlagSubmissionResult> submitFinalFlag(
            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            FinalFlagSubmissionRequest request
    ) {

        OSIVaultFinalFlagSubmissionResult result =
                finalCompletionService.submitFlag(

                        userId(jwt),

                        request.attemptId(),

                        request.revision(),

                        request.flag()
                );

        return ApiResponse.success(

                result.message(),

                result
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
