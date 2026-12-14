package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(
        "/api/v1/ssh-interactive/sessions/{sessionId}/blue"
)
@ConditionalOnProperty(
        prefix = "cyberrange.ssh-interactive",
        name = "enabled",
        havingValue = "true"
)
public class SshBlueWorkspaceController {

    private final SshBlueWorkspaceService workspace;

    private final SshBlueInvestigationService investigations;

    private final SshBlueAnalysisService analysis;

    private final SshBlueDefensiveDecisionService decisions;

    private final SshBlueServiceImpactService impact;

    public SshBlueWorkspaceController(

            SshBlueWorkspaceService workspace,

            SshBlueInvestigationService investigations,

            SshBlueAnalysisService analysis,

            SshBlueDefensiveDecisionService decisions,

            SshBlueServiceImpactService impact

    ) {

        this.workspace = workspace;
        this.investigations = investigations;
        this.analysis = analysis;
        this.decisions = decisions;
        this.impact = impact;
    }

    // ==========================================
    // 1. BLUE WORKSPACE
    // ==========================================

    @GetMapping("/workspace")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshBlueWorkspaceResponse> workspace(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "BLUE workspace retrieved",

                workspace.getWorkspace(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // 2. ACCOUNT ANALYSIS
    // ==========================================

    @GetMapping("/analysis/accounts")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshBlueAnalysisResponse> accounts(

            @PathVariable UUID sessionId,

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "50")
            int size,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Account analysis retrieved",

                analysis.analyzeAccounts(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        search,
                        page,
                        size
                )
        );
    }

    // ==========================================
    // 3. SOURCE ANALYSIS
    // ==========================================

    @GetMapping("/analysis/sources")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshBlueAnalysisResponse> sources(

            @PathVariable UUID sessionId,

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "50")
            int size,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Source analysis retrieved",

                analysis.analyzeSources(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        search,
                        page,
                        size
                )
        );
    }

    // ==========================================
    // 4. SUBMIT INVESTIGATION
    // ==========================================

    @PostMapping("/investigations")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<SshBlueInvestigationResponse> submitInvestigation(

            @PathVariable UUID sessionId,

            @Valid
            @RequestBody SshBlueInvestigationRequest request,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Investigation submitted",

                investigations.submit(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        request
                )
        );
    }

    // ==========================================
    // 5. PERSONAL INVESTIGATION HISTORY
    // ==========================================

    @GetMapping("/investigations")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<SshBlueInvestigationResponse>> investigations(

            @PathVariable UUID sessionId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "50")
            int size,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Personal investigations retrieved",

                investigations.getMyReviews(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        page,
                        size
                )
        );
    }

    // ==========================================
    // 6. SUBMIT SIMULATED DEFENSIVE DECISION
    // ==========================================

    @PostMapping("/decisions")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<SshBlueDefensiveDecisionResponse> submitDecision(

            @PathVariable UUID sessionId,

            @Valid
            @RequestBody SshBlueDefensiveDecisionRequest request,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Simulated defensive decision recorded",

                decisions.submit(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        request
                )
        );
    }

    // ==========================================
    // 7. PERSONAL DECISION HISTORY
    // ==========================================

    @GetMapping("/decisions")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<SshBlueDefensiveDecisionResponse>> decisions(

            @PathVariable UUID sessionId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "50")
            int size,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Personal defensive decisions retrieved",

                decisions.getMyDecisions(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        page,
                        size
                )
        );
    }

    // ==========================================
    // 8. SIMULATED POLICY STATE
    // ==========================================

    @GetMapping("/policy-state")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshBluePolicyStateResponse> policyState(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Simulated policy state retrieved",

                impact.getPolicyState(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // 9. SERVICE IMPACT ESTIMATION
    // ==========================================

    @GetMapping("/service-impact")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshBlueServiceImpactResponse> serviceImpact(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Potential service impact retrieved",

                impact.evaluate(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // AUTHENTICATED ACTOR
    // ==========================================

    private static long actorId(Jwt jwt) {

        if (jwt == null) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        try {

            long id = Long.parseLong(
                    jwt.getSubject()
            );

            if (id <= 0) {

                throw new NumberFormatException();
            }

            return id;

        } catch (NumberFormatException exception) {

            throw new AccessDeniedException(
                    "Invalid authenticated identity"
            );
        }
    }
}
