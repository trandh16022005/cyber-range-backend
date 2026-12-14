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
public class SshBlueWorkspaceService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshObservationQueryService observations;

    public SshBlueWorkspaceService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshObservationQueryService observations

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.observations = observations;
    }

    // ==========================================
    // GET BLUE WORKSPACE
    // ==========================================

    public SshBlueWorkspaceResponse getWorkspace(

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

        boolean blueParticipant =
                role == SshInteractiveAccessRole.BLUE;

        boolean running =
                session.status()
                        == SshInteractiveStatus.RUNNING
                && session.startedAt() != null
                && !now.isBefore(session.startedAt())
                && session.acceptsActions(now);

        boolean finished =
                session.status()
                        == SshInteractiveStatus.FINISHED;

        // BLUE cannot inspect observations before start.
        // WHITE and MANAGER may inspect preparation data.

        boolean canRead =
                !blueParticipant
                || running
                || finished;

        SshObservationStatisticsResponse statistics = null;

        if (canRead) {

            statistics = observations.statistics(

                    sessionId,

                    actorId,

                    authenticatedRole
            );
        }

        var capabilities =
                new SshBlueWorkspaceCapabilities(

                        canRead,

                        canRead,

                        blueParticipant && running,

                        canRead,

                        blueParticipant && running
                );

        return new SshBlueWorkspaceResponse(

                session.id(),

                session.exerciseId(),

                session.status().name(),

                role.name(),

                SshInteractiveConstants.DURATION_SECONDS,

                session.remainingMillis(now),

                now,

                session.startedAt(),

                session.deadlineAt(),

                session.revision(),

                true,

                capabilities,

                statistics
        );
    }

    // ==========================================
    // WORKSPACE AUTHORIZATION
    // ==========================================

    private void requireWorkspaceAccess(
            SshInteractiveAccessRole role
    ) {

        if (role != SshInteractiveAccessRole.BLUE
                && role != SshInteractiveAccessRole.WHITE
                && role != SshInteractiveAccessRole.MANAGER) {

            throw new AccessDeniedException(
                    "BLUE workspace access denied"
            );
        }
    }
}
