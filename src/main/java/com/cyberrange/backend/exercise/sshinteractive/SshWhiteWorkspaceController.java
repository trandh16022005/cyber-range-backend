package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.response.ApiResponse;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@ConditionalOnProperty(
        prefix = "cyberrange.ssh-interactive",
        name = "enabled",
        havingValue = "true"
)
public class SshWhiteWorkspaceController {

    private final SshWhiteWorkspaceService workspace;

    public SshWhiteWorkspaceController(
            SshWhiteWorkspaceService workspace
    ) {
        this.workspace = workspace;
    }

    @GetMapping("/ssh-interactive/sessions/{sessionId}/white/workspace")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<SshWhiteWorkspaceResponse>> getWorkspace(

            @PathVariable("sessionId") UUID sessionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        long actorId = authenticatedActorId(jwt);

        String authenticatedRole =
                jwt.getClaimAsString("role");

        if (!"STUDENT".equals(authenticatedRole)) {

            throw new AccessDeniedException(
                    "Student authentication required"
            );
        }

        SshWhiteWorkspaceResponse response =
                workspace.getWorkspace(
                        sessionId,
                        actorId,
                        authenticatedRole
                );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(
                        "WHITE workspace retrieved",
                        response
                ));
    }

    private static long authenticatedActorId(Jwt jwt) {

        if (jwt == null) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        try {

            long id = Long.parseLong(jwt.getSubject());

            if (id <= 0) {

                throw new NumberFormatException(
                        "Invalid actor identity"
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
