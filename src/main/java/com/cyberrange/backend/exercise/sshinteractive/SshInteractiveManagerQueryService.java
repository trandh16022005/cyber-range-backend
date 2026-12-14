package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;
import com.cyberrange.backend.exercise.repository.ExerciseParticipantRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SshInteractiveManagerQueryService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final ExerciseParticipantRepository participants;

    private final SshRedScenarioReviewRepository redReviews;

    private final SshBlueInvestigationRepository blueInvestigations;

    public SshInteractiveManagerQueryService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            ExerciseParticipantRepository participants,

            SshRedScenarioReviewRepository redReviews,

            SshBlueInvestigationRepository blueInvestigations

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.participants = participants;
        this.redReviews = redReviews;
        this.blueInvestigations = blueInvestigations;
    }

    // ==========================================
    // MANAGER: CURRENT EXERCISE PARTICIPANTS
    // ==========================================

    public List<SshManagerParticipantResponse> getParticipants(

            UUID sessionId,

            long managerId,

            String authenticatedRole

    ) {

        var session = requireManagerSession(

                sessionId,

                managerId,

                authenticatedRole
        );

        return participants
                .findByExercise_IdOrderByJoinedAtAsc(
                        session.exerciseId()
                )
                .stream()
                .map(participant ->
                        SshManagerParticipantResponse.fromEntity(
                                session,
                                participant
                        )
                )
                .toList();
    }

    // ==========================================
    // MANAGER: SUBMITTED RED REPORTS
    // ==========================================

    public List<SshRedScenarioReview> getRedReports(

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

        if (session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Session must be finished"
            );
        }

        if (actorId <= 0) {

            throw new BusinessException(
                    "Invalid participant ID"
            );
        }

        var participantRole = authorization.resolve(

                session.exerciseId(),

                actorId,

                "STUDENT"
        );

        if (participantRole
                != SshInteractiveAccessRole.RED) {

            throw new AccessDeniedException(
                    "RED participant required"
            );
        }

        return redReviews.findByActor(
                        sessionId,
                        actorId
                )
                .stream()
                .filter(review ->
                        review.status()
                                == SshRedReviewStatus.SUBMITTED
                        || review.status()
                                == SshRedReviewStatus.REVIEWED
                )
                .filter(review ->
                        sessionId.equals(review.sessionId())
                        && review.actorId() == actorId
                )
                .toList();
    }

    // ==========================================
    // MANAGER: BLUE INVESTIGATION REPORTS
    // ==========================================

    public List<SshBlueInvestigationResponse> getBlueInvestigations(

            UUID sessionId,

            long actorId,

            long managerId,

            String authenticatedRole,

            int page,

            int size

    ) {

        var session = requireManagerSession(

                sessionId,

                managerId,

                authenticatedRole
        );

        if (session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Session must be finished"
            );
        }

        if (actorId <= 0) {

            throw new BusinessException(
                    "Invalid participant ID"
            );
        }

        if (page < 0 || size < 1 || size > 200) {

            throw new BusinessException(
                    "Invalid pagination parameters"
            );
        }

        var participantRole = authorization.resolve(

                session.exerciseId(),

                actorId,

                "STUDENT"
        );

        if (participantRole
                != SshInteractiveAccessRole.BLUE) {

            throw new AccessDeniedException(
                    "BLUE participant required"
            );
        }

        var reports = blueInvestigations.findByActor(

                sessionId,

                actorId,

                page,

                size
        );

        for (var report : reports) {

            if (!sessionId.equals(report.sessionId())
                    || report.actorId() != actorId
                    || !report.simulated()) {

                throw new IllegalStateException(
                        "Investigation scope mismatch"
                );
            }
        }

        return List.copyOf(reports);
    }

    // ==========================================
    // SHARED MANAGER SESSION VALIDATION
    // ==========================================

    private SshInteractiveSession requireManagerSession(

            UUID sessionId,

            long managerId,

            String authenticatedRole

    ) {

        if (managerId <= 0
                || (!"ADMIN".equals(authenticatedRole)
                && !"INSTRUCTOR".equals(authenticatedRole))) {

            throw new AccessDeniedException(
                    "Management permission required"
            );
        }

        if (sessionId == null) {

            throw new BusinessException(
                    "Session ID is required"
            );
        }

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
                == SshInteractiveStatus.CANCELLED) {

            throw new BusinessException(
                    "Cancelled session is unavailable"
            );
        }

        return session;
    }
}
