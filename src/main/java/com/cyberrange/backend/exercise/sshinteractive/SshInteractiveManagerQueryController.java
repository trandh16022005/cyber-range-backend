package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.response.ApiResponse;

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
@PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
public class SshInteractiveManagerQueryController {

    private final SshInteractiveManagerQueryService queries;

    public SshInteractiveManagerQueryController(

            SshInteractiveManagerQueryService queries

    ) {

        this.queries = queries;
    }

    // ==========================================
    // GET PARTICIPANTS
    // ==========================================

    @GetMapping("/participants")
    public ApiResponse<List<SshManagerParticipantResponse>>
    getParticipants(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Current exercise participants retrieved",

                queries.getParticipants(

                        sessionId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // GET SUBMITTED RED REPORTS
    // ==========================================

    @GetMapping("/red/participants/{actorId}/reviews")
    public ApiResponse<List<SshRedScenarioReview>>
    getRedReports(

            @PathVariable UUID sessionId,

            @PathVariable long actorId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Submitted RED reports retrieved",

                queries.getRedReports(

                        sessionId,

                        actorId,

                        actorId(jwt),

                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // GET BLUE INVESTIGATION REPORTS
    // ==========================================

    @GetMapping("/blue/participants/{actorId}/investigations")
    public ApiResponse<List<SshBlueInvestigationResponse>>
    getBlueInvestigations(

            @PathVariable UUID sessionId,

            @PathVariable long actorId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "50")
            int size,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "BLUE investigation reports retrieved",

                queries.getBlueInvestigations(

                        sessionId,

                        actorId,

                        actorId(jwt),

                        jwt.getClaimAsString("role"),

                        page,

                        size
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
