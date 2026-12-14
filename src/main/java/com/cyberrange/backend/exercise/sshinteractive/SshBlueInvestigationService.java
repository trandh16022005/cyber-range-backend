package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SshBlueInvestigationService {

    private static final int MAX_EVIDENCE_KEYS = 50;

    private static final int MAX_PERSONAL_REVIEWS = 200;

    private final SshInteractiveSessionRepository sessions;

    private final SshAuthenticationObservationRepository observations;

    private final SshBlueInvestigationRepository investigations;

    private final SshInteractiveAuthorization authorization;

    public SshBlueInvestigationService(

            SshInteractiveSessionRepository sessions,

            SshAuthenticationObservationRepository observations,

            SshBlueInvestigationRepository investigations,

            SshInteractiveAuthorization authorization

    ) {

        this.sessions = sessions;
        this.observations = observations;
        this.investigations = investigations;
        this.authorization = authorization;
    }

    // ==========================================
    // SUBMIT INVESTIGATION
    // ==========================================

    public SshBlueInvestigationResponse submit(

            UUID sessionId,

            long actorId,

            String authenticatedRole,

            SshBlueInvestigationRequest request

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

        List<UUID> evidenceKeys =
                List.copyOf(request.evidenceKeys());

        if (new HashSet<>(evidenceKeys).size()
                != evidenceKeys.size()) {

            throw new BusinessException(
                    "Duplicate evidence keys are not allowed"
            );
        }

        // Every evidence record must belong
        // to the current interactive session.

        for (UUID evidenceKey : evidenceKeys) {

            if (!observations.exists(
                    sessionId,
                    evidenceKey
            )) {

                throw new BusinessException(
                        "Invalid evidence reference"
                );
            }
        }

        long existingCount =
                investigations.countByActor(
                        sessionId,
                        actorId
                );

        if (existingCount >= MAX_PERSONAL_REVIEWS) {

            throw new BusinessException(
                    "Personal investigation limit reached"
            );
        }

        Instant now = requireActive(session);

        var review = new SshBlueInvestigationResponse(

                UUID.randomUUID(),

                sessionId,

                actorId,

                request.classification(),

                evidenceKeys,

                request.reasoning().strip(),

                now,

                true
        );

        investigations.insert(review);

        return review;
    }

    // ==========================================
    // PERSONAL INVESTIGATION HISTORY
    // ==========================================

    @Transactional(readOnly = true)
    public List<SshBlueInvestigationResponse> getMyReviews(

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
                    "Investigation history is unavailable"
            );
        }

        if (page < 0 || size < 1 || size > 200) {

            throw new BusinessException(
                    "Invalid pagination parameters"
            );
        }

        return investigations.findByActor(

                sessionId,

                actorId,

                page,

                size
        );
    }

    // ==========================================
    // SESSION DEADLINE GUARD
    // ==========================================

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
                    "Session is not accepting investigations"
            );
        }

        return now;
    }

    // ==========================================
    // REQUEST VALIDATION
    // ==========================================

    private void validateRequest(
            SshBlueInvestigationRequest request
    ) {

        if (request == null
                || request.classification() == null) {

            throw new BusinessException(
                    "Investigation classification is required"
            );
        }

        if (request.evidenceKeys() == null
                || request.evidenceKeys().isEmpty()
                || request.evidenceKeys().size()
                    > MAX_EVIDENCE_KEYS) {

            throw new BusinessException(
                    "Select between 1 and 50 evidence records"
            );
        }

        for (UUID key : request.evidenceKeys()) {

            if (key == null) {

                throw new BusinessException(
                        "Invalid evidence reference"
                );
            }
        }

        if (request.reasoning() == null
                || request.reasoning().isBlank()
                || request.reasoning().length() > 4000) {

            throw new BusinessException(
                    "Invalid investigation reasoning"
            );
        }
    }
}
