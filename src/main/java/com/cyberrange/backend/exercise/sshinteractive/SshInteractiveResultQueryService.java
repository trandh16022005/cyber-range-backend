package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
class SshInteractiveResultQueryService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshInteractiveResultRepository results;

    private final SshRedGradeRepository redGrades;

    SshInteractiveResultQueryService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshInteractiveResultRepository results,

            SshRedGradeRepository redGrades

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.results = results;
        this.redGrades = redGrades;
    }

    // ==========================================
    // MANAGER: SESSION RESULTS
    // ==========================================

    public List<SshInteractiveResult> getSessionResults(

            UUID sessionId,

            long managerId,

            String authenticatedRole

    ) {

        requireManagerSession(
                sessionId,
                managerId,
                authenticatedRole
        );

        return results.findBySession(sessionId);
    }

    // ==========================================
    // STUDENT: PERSONAL RESULT
    // ==========================================

    public SshInteractiveResult getMyResult(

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

        if (role != SshInteractiveAccessRole.RED
                && role != SshInteractiveAccessRole.BLUE) {

            throw new AccessDeniedException(
                    "Participant result access denied"
            );
        }

        if (session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Session must be finished"
            );
        }

        var result = results.find(
                sessionId,
                actorId
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Assessment result not available"
                )
        );

        if (!role.name().equals(
                result.participantRole()
        )) {

            throw new AccessDeniedException(
                    "Result role mismatch"
            );
        }

        return result;
    }

    // ==========================================
    // MANAGER: RED GRADE HISTORY
    // ==========================================

    public List<SshRedGradeResponse> getRedGrades(

            UUID sessionId,

            long actorId,

            long managerId,

            String authenticatedRole

    ) {

        var session = requireManagerSession(

                sessionId,

                managerId,

                authenticatedRole
        );

        var participantRole = authorization.resolve(

                session.exerciseId(),

                actorId,

                "STUDENT"
        );

        if (participantRole
                != SshInteractiveAccessRole.RED) {

            throw new BusinessException(
                    "RED participant required"
            );
        }

        return redGrades.findByActor(
                sessionId,
                actorId
        );
    }

    // ==========================================
    // SHARED MANAGER VALIDATION
    // ==========================================

    private SshInteractiveSession requireManagerSession(

            UUID sessionId,

            long managerId,

            String authenticatedRole

    ) {

        var session = sessions.findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        authorization.requireManager(

                session.exerciseId(),

                managerId,

                authenticatedRole
        );

        if (session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Session must be finished"
            );
        }

        return session;
    }
}
