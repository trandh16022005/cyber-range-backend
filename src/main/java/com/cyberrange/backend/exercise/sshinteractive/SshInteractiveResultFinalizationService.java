package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@Transactional
class SshInteractiveResultFinalizationService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshInteractiveResultRepository results;

    SshInteractiveResultFinalizationService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshInteractiveResultRepository results

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.results = results;
    }

    public SshInteractiveResult finalizeResult(

            UUID sessionId,

            long actorId,

            long managerId,

            String authenticatedRole,

            SshResultFinalizeRequest request

    ) {

        // ======================================
        // SESSION LOCK & AUTHORIZATION
        // ======================================

        var session = sessions
                .findByIdForUpdate(sessionId)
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

        if (actorId == managerId) {

            throw new BusinessException(
                    "Self finalization is not allowed"
            );
        }

        // ======================================
        // REQUEST VALIDATION
        // ======================================

        if (request == null
                || request.expectedRevision() == null
                || request.expectedRevision() < 0) {

            throw new BusinessException(
                    "Invalid expected result revision"
            );
        }

        // ======================================
        // LOAD RESULT
        // ======================================

        var result = results.find(

                sessionId,

                actorId

        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Assessment result not found"
                )
        );

        if (result.status()
                == SshInteractiveResultStatus.FINALIZED) {

            throw new BusinessException(
                    "Result has already been finalized"
            );
        }

        if (result.revision()
                != request.expectedRevision()) {

            throw new BusinessException(
                    "Result revision conflict"
            );
        }

        if (result.status()
                != SshInteractiveResultStatus.READY) {

            throw new BusinessException(
                    "Result is not ready for finalization"
            );
        }

        // ======================================
        // PARTICIPANT CONSISTENCY
        // ======================================

        var participantRole = authorization.resolve(

                session.exerciseId(),

                actorId,

                "STUDENT"
        );

        if (!participantRole.name().equals(
                result.participantRole()
        )) {

            throw new BusinessException(
                    "Participant role has changed"
            );
        }

        // BLUE evaluation is not complete yet.

        if (participantRole
                != SshInteractiveAccessRole.RED) {

            throw new BusinessException(
                    "Finalization is unavailable for this role"
            );
        }

        if (!sessionId.equals(result.sessionId())
                || result.actorId() != actorId
                || result.rubricVersion() != 1) {

            throw new BusinessException(
                    "Invalid assessment result scope"
            );
        }

        if (result.maxScore() == null
                || result.maxScore().compareTo(
                        BigDecimal.valueOf(100)
                ) != 0
                || result.score() == null
                || result.score().signum() < 0
                || result.score().compareTo(
                        result.maxScore()
                ) > 0) {

            throw new BusinessException(
                    "Invalid assessment score"
            );
        }

        // ======================================
        // FINALIZE RESULT
        // ======================================

        Instant now = Instant.now()
                .truncatedTo(ChronoUnit.MICROS);

        if (now.isBefore(result.evaluatedAt())) {

            throw new BusinessException(
                    "Invalid finalization timestamp"
            );
        }

        boolean finalized = results.finalizeResult(

                sessionId,

                actorId,

                managerId,

                result.revision(),

                now
        );

        if (!finalized) {

            throw new BusinessException(
                    "Unable to finalize assessment result"
            );
        }

        return results.find(

                sessionId,

                actorId

        ).orElseThrow(() ->
                new IllegalStateException(
                        "Finalized result not found"
                )
        );
    }
}
