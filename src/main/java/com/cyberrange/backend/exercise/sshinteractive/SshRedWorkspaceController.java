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
        "/api/v1/ssh-interactive/sessions/{sessionId}/red"
)
@ConditionalOnProperty(
        prefix = "cyberrange.ssh-interactive",
        name = "enabled",
        havingValue = "true"
)
public class SshRedWorkspaceController {

    private final SshRedWorkspaceService workspace;

    private final SshRedScenarioReviewService reviews;

    private final SshRedSecurityEvaluationService evaluation;

    public SshRedWorkspaceController(

            SshRedWorkspaceService workspace,

            SshRedScenarioReviewService reviews,

            SshRedSecurityEvaluationService evaluation

    ) {

        this.workspace = workspace;
        this.reviews = reviews;
        this.evaluation = evaluation;
    }

    // ==========================================
    // 1. GET WORKSPACE
    // ==========================================

    @GetMapping("/workspace")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshRedWorkspaceResponse> workspace(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "RED workspace retrieved",

                workspace.getWorkspace(

                        sessionId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // 2. INITIALIZE PERSONAL REVIEWS
    // ==========================================

    @PostMapping("/reviews/initialize")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<SshRedScenarioReview>> initialize(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Personal security reviews initialized",

                reviews.initialize(

                        sessionId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // 3. GET PERSONAL REVIEWS
    // ==========================================

    @GetMapping("/reviews")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<SshRedScenarioReview>> reviews(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Personal security reviews retrieved",

                reviews.getMyReviews(

                        sessionId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // 4. SAVE REVIEW DRAFT
    // ==========================================

    @PutMapping("/reviews/{caseCode}/draft")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<SshRedScenarioReview> saveDraft(

            @PathVariable UUID sessionId,

            @PathVariable String caseCode,

            @Valid
            @RequestBody SshRedSaveDraftRequest request,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Security review draft saved",

                reviews.saveDraft(

                        sessionId,

                        actorId(jwt),

                        jwt.getClaimAsString("role"),

                        caseCode,

                        request
                )
        );
    }

    // ==========================================
    // 5. SUBMIT REVIEW
    // ==========================================

    @PostMapping("/reviews/{caseCode}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<SshRedScenarioReview> submit(

            @PathVariable UUID sessionId,

            @PathVariable String caseCode,

            @Valid
            @RequestBody SshRedSubmitReviewRequest request,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Security review submitted",

                reviews.submit(

                        sessionId,

                        actorId(jwt),

                        jwt.getClaimAsString("role"),

                        caseCode,

                        request
                )
        );
    }

    // ==========================================
    // 6. GET EVALUATION SUMMARY
    // ==========================================

    @GetMapping("/evaluation")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<SshRedEvaluationSummary> evaluation(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Security evaluation summary retrieved",

                evaluation.getMySummary(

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
