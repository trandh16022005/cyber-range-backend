package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@ConditionalOnProperty(
        prefix = "cyberrange.ssh-interactive",
        name = "enabled",
        havingValue = "true"
)
public class SshInteractiveSessionController {

    private final SshInteractiveApplicationService service;

    private final SshInteractiveReadinessService readiness;

    public SshInteractiveSessionController(
            SshInteractiveApplicationService service,
            SshInteractiveReadinessService readiness
    ) {
        this.service = service;
        this.readiness = readiness;
    }

    // ==========================================
    // CREATE SESSION
    // ==========================================

    @PostMapping(
            "/exercises/{exerciseId}/ssh-interactive/sessions"
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ResponseEntity<ApiResponse<SshInteractiveSessionResponse>>
    create(

            @PathVariable long exerciseId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        var result = service.create(
                exerciseId,
                actorId(jwt),
                jwt.getClaimAsString("role")
        );

        return ResponseEntity.status(201).body(
                ApiResponse.success(
                        "Interactive session created",
                        result
                )
        );
    }

    // ==========================================
    // GET SESSION
    // ==========================================

    @GetMapping(
            "/exercises/{exerciseId}/ssh-interactive/sessions"
    )
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<List<SshInteractiveSessionResponse>>
    listByExercise(
            @PathVariable long exerciseId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.success(
                "Interactive sessions retrieved",
                service.listByExercise(
                        exerciseId,
                        actorId(jwt),
                        jwt.getClaimAsString("role")
                )
        );
    }

    @GetMapping(
            "/ssh-interactive/sessions/{sessionId}"
    )
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'INSTRUCTOR', 'STUDENT')"
    )
    public ApiResponse<SshInteractiveSessionResponse> get(

            @PathVariable UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(
                "Interactive session retrieved",
                service.get(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role")
                )
        );
    }

    // ==========================================
    // CANCEL SESSION
    // ==========================================

    @PostMapping(
            "/ssh-interactive/sessions/{sessionId}/cancel"
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<SshInteractiveSessionResponse> cancel(

            @PathVariable UUID sessionId,

            @Valid @RequestBody
            SshInteractiveCancelRequest request,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(
                "Interactive session cancelled",
                service.cancel(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        request.expectedRevision()
                )
        );
    }

    // ==========================================
    // MARK SESSION READY
    // ==========================================

    @PostMapping(
            "/ssh-interactive/sessions/{sessionId}/ready"
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<SshInteractiveSessionResponse> markReady(

            @PathVariable UUID sessionId,

            @Valid @RequestBody
            SshInteractiveCancelRequest request,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(
                "Interactive session ready",
                readiness.markReady(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        request.expectedRevision()
                )
        );
    }

    // ==========================================
    // START SIMULATED TRAINING SESSION
    // ==========================================

    @PostMapping(
            "/ssh-interactive/sessions/{sessionId}/start"
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ApiResponse<SshInteractiveSessionResponse> start(

            @PathVariable UUID sessionId,

            @Valid @RequestBody
            SshInteractiveCancelRequest request,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return ApiResponse.success(
                "Interactive session started",
                readiness.start(
                        sessionId,
                        actorId(jwt),
                        jwt.getClaimAsString("role"),
                        request.expectedRevision()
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
