package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;
import com.cyberrange.backend.exercise.repository.ExerciseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@Transactional
public class SshInteractiveReadinessService {

    private final SshInteractiveSessionRepository sessions;

    private final SshDatasetIntegrityValidator integrity;
    private final ExerciseRepository exercises;

    private final SshInteractiveAuthorization authorization;

    public SshInteractiveReadinessService(

            SshInteractiveSessionRepository sessions,

            SshDatasetIntegrityValidator integrity,
            ExerciseRepository exercises,

            SshInteractiveAuthorization authorization

    ) {

        this.sessions = sessions;
        this.integrity = integrity;
        this.exercises = exercises;
        this.authorization = authorization;
    }

    // ==========================================
    // MARK READY
    // ==========================================

    public SshInteractiveSessionResponse markReady(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            long expectedRevision

    ) {

        var session = requireSession(
                sessionId,
                actorId,
                authenticatedRole,
                expectedRevision
        );

        if (session.status()
                != SshInteractiveStatus.CREATED) {

            throw new BusinessException(
                    "Session must be CREATED"
            );
        }

        integrity.requireValidBaseline(session);

        return transition(
                session,
                SshInteractiveAction.MARK_READY
        );
    }

    // ==========================================
    // START PREPARED SESSION
    // ==========================================

    public SshInteractiveSessionResponse start(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            long expectedRevision

    ) {

        var session = requireSession(
                sessionId,
                actorId,
                authenticatedRole,
                expectedRevision
        );

        if (session.status()
                != SshInteractiveStatus.READY) {

            throw new BusinessException(
                    "Session must be READY"
            );
        }

        integrity.requireValidBaseline(session);

        return transition(
                session,
                SshInteractiveAction.START
        );
    }

    // ==========================================
    // BASELINE VALIDATION
    // ==========================================



    // ==========================================
    // SESSION AUTHORIZATION & LOCK
    // ==========================================

    private SshInteractiveSession requireSession(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            long expectedRevision

    ) {

        var snapshot = sessions
                .findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        authorization.requireManager(
                snapshot.exerciseId(),
                actorId,
                authenticatedRole
        );

        var exercise = exercises
                .findByIdForUpdate(snapshot.exerciseId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Exercise not found"
                        )
                );

        if (!"CREATED".equals(exercise.getStatus())
                && !"READY".equals(exercise.getStatus())) {
            throw new BusinessException(
                    "Exercise must be CREATED or READY"
            );
        }

        var session = sessions
                .findByIdForUpdate(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        if (session.exerciseId() != snapshot.exerciseId()) {
            throw new IllegalStateException(
                    "Session exercise scope changed"
            );
        }

        authorization.requireManager(
                session.exerciseId(),
                actorId,
                authenticatedRole
        );

        if (session.revision() != expectedRevision) {

            throw new BusinessException(
                    "Session revision conflict. Reload session."
            );
        }

        return session;
    }

    // ==========================================
    // STATE TRANSITION
    // ==========================================

    private SshInteractiveSessionResponse transition(

            SshInteractiveSession session,

            SshInteractiveAction action

    ) {

        Instant now = Instant.now()
                .truncatedTo(ChronoUnit.MICROS);

        SshInteractiveSession updated;

        try {

            updated = SshInteractiveLifecycle.transition(
                    session,
                    action,
                    now
            );

        } catch (IllegalStateException exception) {

            throw new BusinessException(
                    exception.getMessage()
            );
        }

        if (!sessions.update(
                updated,
                session.revision()
        )) {

            throw new BusinessException(
                    "Concurrent session modification"
            );
        }

        return SshInteractiveSessionResponse.from(

                updated,

                SshInteractiveAccessRole.MANAGER,

                now
        );
    }
}
