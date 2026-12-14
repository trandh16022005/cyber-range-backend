package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;
import com.cyberrange.backend.exercise.repository.ExerciseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SshInteractiveApplicationService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final ExerciseRepository exercises;

    public SshInteractiveApplicationService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            ExerciseRepository exercises

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.exercises = exercises;
    }

    // ==========================================
    // CREATE SESSION
    // ==========================================

    public SshInteractiveSessionResponse create(

            long exerciseId,

            long actorId,

            String authenticatedRole

    ) {

        authorization.requireManager(
                exerciseId,
                actorId,
                authenticatedRole
        );

        var exercise = exercises
                .findByIdForUpdate(exerciseId)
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

        if (sessions.findActiveByExerciseId(exerciseId)
                .isPresent()) {

            throw new BusinessException(
                    "An active interactive session already exists"
            );
        }

        Instant now = serverTime();

        SshInteractiveSession session =
                SshInteractiveLifecycle.create(
                        exerciseId,
                        actorId,
                        now
                );

        sessions.insert(session);

        return SshInteractiveSessionResponse.from(
                session,
                SshInteractiveAccessRole.MANAGER,
                now
        );
    }

    // ==========================================
    // GET SESSION
    // ==========================================

    @Transactional(readOnly = true)
    public List<SshInteractiveSessionResponse> listByExercise(
            long exerciseId,
            long actorId,
            String authenticatedRole
    ) {
        SshInteractiveAccessRole accessRole =
                authorization.resolve(
                        exerciseId,
                        actorId,
                        authenticatedRole
                );

        Instant now = serverTime();

        return sessions.findByExerciseId(exerciseId)
                .stream()
                .map(session -> {
                    if (session.exerciseId() != exerciseId) {
                        throw new IllegalStateException(
                                "Session exercise scope mismatch"
                        );
                    }

                    return SshInteractiveSessionResponse.from(
                            session,
                            accessRole,
                            now
                    );
                })
                .toList();
    }

    public SshInteractiveSessionResponse get(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        SshInteractiveSession session =
                requireLockedSession(sessionId);

        SshInteractiveAccessRole accessRole =
                authorization.resolve(
                        session.exerciseId(),
                        actorId,
                        authenticatedRole
                );

        Instant now = serverTime();

        session = reconcile(session, now);

        return SshInteractiveSessionResponse.from(
                session,
                accessRole,
                now
        );
    }

    // ==========================================
    // CANCEL UNSTARTED SESSION
    // ==========================================

    public SshInteractiveSessionResponse cancel(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            long expectedRevision

    ) {

        SshInteractiveSession session =
                requireLockedSession(sessionId);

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

        Instant now = serverTime();

        SshInteractiveSession updated;

        try {

            updated = SshInteractiveLifecycle.transition(
                    session,
                    SshInteractiveAction.CANCEL,
                    now
            );

        } catch (IllegalStateException exception) {

            throw new BusinessException(
                    exception.getMessage()
            );
        }

        persist(session, updated);

        return SshInteractiveSessionResponse.from(
                updated,
                SshInteractiveAccessRole.MANAGER,
                now
        );
    }

    // ==========================================
    // EXPIRATION RECONCILIATION
    // ==========================================

    public boolean reconcileExpired(UUID sessionId) {

        var existing =
                sessions.findByIdForUpdate(sessionId);

        if (existing.isEmpty()) {
            return false;
        }

        SshInteractiveSession previous = existing.get();

        SshInteractiveSession updated =
                reconcile(previous, serverTime());

        return updated.revision() != previous.revision();
    }

    private SshInteractiveSession reconcile(

            SshInteractiveSession session,

            Instant now

    ) {

        SshInteractiveSession updated =
                SshInteractiveLifecycle.reconcile(
                        session,
                        now
                );

        if (updated.revision() != session.revision()) {
            persist(session, updated);
        }

        return updated;
    }

    // ==========================================
    // PERSISTENCE HELPERS
    // ==========================================

    private SshInteractiveSession requireLockedSession(
            UUID sessionId
    ) {

        return sessions.findByIdForUpdate(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );
    }

    private void persist(

            SshInteractiveSession previous,

            SshInteractiveSession updated

    ) {

        if (!sessions.update(
                updated,
                previous.revision()
        )) {

            throw new BusinessException(
                    "Concurrent session modification"
            );
        }
    }

    private Instant serverTime() {

        return Instant.now()
                .truncatedTo(ChronoUnit.MICROS);
    }
}
