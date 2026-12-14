package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.response.ApiResponse;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ssh-interactive/sessions/{sessionId}")
@ConditionalOnProperty(
        prefix = "cyberrange.ssh-interactive",
        name = "enabled",
        havingValue = "true"
)
public class SshInteractiveObservationController {

    private final SshDatasetInitializationService initialization;

    private final SshObservationQueryService query;

    public SshInteractiveObservationController(

            SshDatasetInitializationService initialization,

            SshObservationQueryService query

    ) {

        this.initialization = initialization;
        this.query = query;
    }

    // ==========================================
    // INITIALIZE DATASET
    // ==========================================

    @PostMapping("/dataset/initialize")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<SshDatasetInitializationResponse> initialize(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Authentication dataset initialized",

                initialization.initialize(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // DATASET STATUS
    // ==========================================

    @GetMapping("/dataset/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<SshDatasetInitializationResponse> datasetStatus(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Dataset status retrieved",

                initialization.getStatus(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // OBSERVATION SEARCH
    // ==========================================

    @GetMapping("/observations")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshObservationPageResponse> observations(

            @PathVariable UUID sessionId,

            @RequestParam(required = false)
            String source,

            @RequestParam(required = false)
            String account,

            @RequestParam(required = false)
            SshAuthenticationOutcome outcome,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "50")
            int size,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Authentication observations retrieved",

                query.search(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        source,
                        account,
                        outcome,
                        page,
                        size
                )
        );
    }

    // ==========================================
    // OBSERVATION STATISTICS
    // ==========================================

    @GetMapping("/observations/statistics")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshObservationStatisticsResponse> statistics(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(

                "Authentication statistics retrieved",

                query.statistics(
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

            long id = Long.parseLong(jwt.getSubject());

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
