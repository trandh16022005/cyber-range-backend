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
public class SshWhiteWorkspaceService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshObservationQueryService observations;

    public SshWhiteWorkspaceService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshObservationQueryService observations

    ) {

        this.sessions = sessions;

        this.authorization = authorization;

        this.observations = observations;
    }

    public SshWhiteWorkspaceResponse getWorkspace(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        if (sessionId == null) {

            throw new IllegalArgumentException(
                    "Session identifier is required"
            );
        }

        if (actorId <= 0
                || !"STUDENT".equals(authenticatedRole)) {

            throw new AccessDeniedException(
                    "WHITE participant permission required"
            );
        }

        var session = sessions.findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        requireWhite(

                session.exerciseId(),

                actorId,

                authenticatedRole
        );

        requireAvailable(session);

        var statistics = observations.statistics(

                sessionId,

                actorId,

                authenticatedRole
        );

        // Recheck the persisted session and current membership
        // before returning the read-only workspace snapshot.

        var current = sessions.findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        if (current.exerciseId() != session.exerciseId()) {

            throw new IllegalStateException(
                    "Unexpected session exercise scope"
            );
        }

        requireWhite(

                current.exerciseId(),

                actorId,

                authenticatedRole
        );

        requireAvailable(current);

        if (current.revision() != session.revision()
                || current.status() != session.status()) {

            throw new BusinessException(
                    "Session state changed. Refresh workspace."
            );
        }

        Instant now = Instant.now();

        var response = SshInteractiveSessionResponse.from(

                current,

                SshInteractiveAccessRole.WHITE,

                now
        );

        return new SshWhiteWorkspaceResponse(

                response,

                statistics,

                true,

                true
        );
    }

    private void requireWhite(

            long exerciseId,

            long actorId,

            String authenticatedRole

    ) {

        var accessRole = authorization.resolve(

                exerciseId,

                actorId,

                authenticatedRole
        );

        if (accessRole != SshInteractiveAccessRole.WHITE) {

            throw new AccessDeniedException(
                    "WHITE participant permission required"
            );
        }
    }

    private void requireAvailable(
            SshInteractiveSession session
    ) {

        if (session.status()
                == SshInteractiveStatus.CANCELLED) {

            throw new BusinessException(
                    "Interactive session is cancelled"
            );
        }
    }
}
