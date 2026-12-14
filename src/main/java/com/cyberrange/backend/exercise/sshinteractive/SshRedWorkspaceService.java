package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SshRedWorkspaceService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshDefensiveCaseLibrary caseLibrary;

    public SshRedWorkspaceService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshDefensiveCaseLibrary caseLibrary

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.caseLibrary = caseLibrary;
    }

    // ==========================================
    // GET WORKSPACE
    // ==========================================

    public SshRedWorkspaceResponse getWorkspace(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        var session = sessions.findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        var role = authorization.resolve(

                session.exerciseId(),

                actorId,

                authenticatedRole
        );

        requireWorkspaceAccess(role);

        if (session.status()
                == SshInteractiveStatus.CANCELLED) {

            throw new BusinessException(
                    "Interactive session is cancelled"
            );
        }

        Instant now = Instant.now();

        boolean running =
                session.status()
                        == SshInteractiveStatus.RUNNING
                        && session.startedAt() != null
                        && !now.isBefore(session.startedAt())
                        && session.acceptsActions(now);

        boolean reviewAvailable =
                role == SshInteractiveAccessRole.RED
                        && running;

        var cases = caseLibrary.findAll()
                .stream()
                .map(SshRedCaseSummary::from)
                .toList();

        return new SshRedWorkspaceResponse(

                session.id(),

                session.exerciseId(),

                session.status().name(),

                role.name(),

                SshInteractiveConstants.DURATION_SECONDS,

                session.remainingMillis(now),

                now,

                session.deadlineAt(),

                session.revision(),

                cases.size(),

                reviewAvailable,

                true,

                cases
        );
    }

    // ==========================================
    // WORKSPACE AUTHORIZATION
    // ==========================================

    private void requireWorkspaceAccess(
            SshInteractiveAccessRole role
    ) {

        if (role != SshInteractiveAccessRole.RED
                && role != SshInteractiveAccessRole.WHITE
                && role != SshInteractiveAccessRole.MANAGER) {

            throw new AccessDeniedException(
                    "RED workspace access denied"
            );
        }
    }
}
