package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SshBlueDefensiveDecisionService {

    private static final int MAX_PERSONAL_DECISIONS = 200;

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshBlueDefensiveDecisionRepository decisions;

    public SshBlueDefensiveDecisionService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshBlueDefensiveDecisionRepository decisions

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.decisions = decisions;
    }

    public SshBlueDefensiveDecisionResponse submit(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            SshBlueDefensiveDecisionRequest request

    ) {

        var session = sessions
                .findByIdForUpdate(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        authorization.requireDefensiveReview(

                session.exerciseId(),

                actorId,

                authenticatedRole
        );

        requireActive(session);

        validateRequest(request);

        String label = request.targetLabel().strip();

        if (!decisions.evidenceMatches(

                sessionId,

                request.evidenceKey(),

                request.targetType(),

                label

        )) {

            throw new BusinessException(
                    "Evidence does not match selected target"
            );
        }

        if (decisions.countByActor(sessionId, actorId)
                >= MAX_PERSONAL_DECISIONS) {

            throw new BusinessException(
                    "Personal decision limit reached"
            );
        }

        Instant now = requireActive(session);

        var response = new SshBlueDefensiveDecisionResponse(

                UUID.randomUUID(),

                sessionId,

                actorId,

                request.targetType(),

                label,

                request.decision(),

                request.evidenceKey(),

                request.reasoning().strip(),

                now,

                true
        );

        decisions.insert(response);

        return response;
    }

    @Transactional(readOnly = true)
    public List<SshBlueDefensiveDecisionResponse> getMyDecisions(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            int page,

            int size

    ) {

        var session = sessions.findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        authorization.requireDefensiveReview(

                session.exerciseId(),

                actorId,

                authenticatedRole
        );

        if (session.status()
                != SshInteractiveStatus.RUNNING
                && session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Decision history is unavailable"
            );
        }

        if (page < 0
                || size < 1
                || size > SshInteractiveConstants.MAX_PAGE_SIZE) {

            throw new BusinessException(
                    "Invalid pagination parameters"
            );
        }

        return decisions.findByActor(

                sessionId,

                actorId,

                page,

                size
        );
    }

    private Instant requireActive(
            SshInteractiveSession session
    ) {

        Instant now = Instant.now()
                .truncatedTo(ChronoUnit.MICROS);

        if (session.status()
                != SshInteractiveStatus.RUNNING
                || session.startedAt() == null
                || now.isBefore(session.startedAt())
                || !session.acceptsActions(now)) {

            throw new BusinessException(
                    "Session is not accepting defensive decisions"
            );
        }

        return now;
    }

    private void validateRequest(
            SshBlueDefensiveDecisionRequest request
    ) {

        if (request == null
                || request.targetType() == null
                || request.decision() == null
                || request.evidenceKey() == null) {

            throw new BusinessException(
                    "Incomplete defensive decision"
            );
        }

        if (request.targetLabel() == null
                || request.targetLabel().isBlank()
                || request.targetLabel().length() > 100) {

            throw new BusinessException(
                    "Invalid target label"
            );
        }

        if (request.reasoning() == null
                || request.reasoning().isBlank()
                || request.reasoning().length() > 4000) {

            throw new BusinessException(
                    "Invalid defensive reasoning"
            );
        }
    }
}
