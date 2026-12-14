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
        "/api/v1/ssh-interactive/sessions/{sessionId}"
)
@ConditionalOnProperty(
        prefix = "cyberrange.ssh-interactive",
        name = "enabled",
        havingValue = "true"
)
public class SshInteractiveScoringController {

    private final SshRedGradeService grades;

    private final SshInteractiveResultAggregationService aggregation;

    private final SshInteractiveResultFinalizationService finalization;

    private final SshInteractiveResultQueryService queries;

    public SshInteractiveScoringController(

            SshRedGradeService grades,

            SshInteractiveResultAggregationService aggregation,

            SshInteractiveResultFinalizationService finalization,

            SshInteractiveResultQueryService queries

    ) {

        this.grades = grades;
        this.aggregation = aggregation;
        this.finalization = finalization;
        this.queries = queries;
    }

    // ==========================================
    // 1. GRADE RED REPORT
    // ==========================================

    @PostMapping("/red/reviews/{reviewId}/grade")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<SshRedGradeResponse> gradeRedReport(

            @PathVariable UUID sessionId,

            @PathVariable UUID reviewId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody SshRedGradeRequest request

    ) {

        return ApiResponse.success(

                "RED report graded",

                grades.grade(

                        sessionId,

                        reviewId,

                        actorId(jwt),

                        jwt.getClaimAsString("role"),

                        request
                )
        );
    }

    // ==========================================
    // 2. GET RED GRADES
    // ==========================================

    @GetMapping("/red/participants/{actorId}/grades")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<List<SshRedGradeResponse>> getRedGrades(

            @PathVariable UUID sessionId,

            @PathVariable long actorId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "RED grades retrieved",

                queries.getRedGrades(

                        sessionId,

                        actorId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // 3. AGGREGATE PARTICIPANT RESULT
    // ==========================================

    @PostMapping("/results/{actorId}/aggregate")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<SshInteractiveResult> aggregateResult(

            @PathVariable UUID sessionId,

            @PathVariable long actorId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Assessment result aggregated",

                aggregation.aggregate(

                        sessionId,

                        actorId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // 4. FINALIZE PARTICIPANT RESULT
    // ==========================================

    @PostMapping("/results/{actorId}/finalize")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<SshInteractiveResult> finalizeResult(

            @PathVariable UUID sessionId,

            @PathVariable long actorId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody SshResultFinalizeRequest request

    ) {

        return ApiResponse.success(

                "Assessment result finalized",

                finalization.finalizeResult(

                        sessionId,

                        actorId,

                        actorId(jwt),

                        jwt.getClaimAsString("role"),

                        request
                )
        );
    }

    // ==========================================
    // 5. GET SESSION RESULTS
    // ==========================================

    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<List<SshInteractiveResult>> getResults(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Session results retrieved",

                queries.getSessionResults(

                        sessionId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // 6. GET PERSONAL RESULT
    // ==========================================

    @GetMapping("/results/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<SshInteractiveResult> getMyResult(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Personal result retrieved",

                queries.getMyResult(

                        sessionId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // JWT IDENTITY
    // ==========================================

    private static long actorId(Jwt jwt) {

        if (jwt == null) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        try {

            long id = Long.parseLong(jwt.getSubject());

            if (id <= 0) {

                throw new NumberFormatException(
                        "Invalid actor ID"
                );
            }

            return id;

        } catch (NumberFormatException exception) {

            throw new AccessDeniedException(
                    "Invalid authenticated identity"
            );
        }
    }
}
