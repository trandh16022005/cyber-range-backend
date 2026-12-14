package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public class SshBlueServiceImpactService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshBlueServiceImpactRepository impact;

    public SshBlueServiceImpactService(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshBlueServiceImpactRepository impact

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.impact = impact;
    }

    // ==========================================
    // GET CURRENT POLICY STATE
    // ==========================================

    public SshBluePolicyStateResponse getPolicyState(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        requireAccess(

                sessionId,

                actorId,

                authenticatedRole
        );

        return impact.getPolicyState(

                sessionId,

                Instant.now()
        );
    }

    // ==========================================
    // EVALUATE POTENTIAL SERVICE IMPACT
    // ==========================================

    public SshBlueServiceImpactResponse evaluate(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        var session = requireAccess(

                sessionId,

                actorId,

                authenticatedRole
        );

        var counts = impact.calculateImpact(
                sessionId
        );

        long totalAccepted =
                counts.totalAccepted();

        long potentiallyAffected =
                counts.potentiallyAffected();

        if (potentiallyAffected < 0
                || potentiallyAffected > totalAccepted) {

            throw new IllegalStateException(
                    "Invalid impact calculation"
            );
        }

        long unaffected =
                totalAccepted - potentiallyAffected;

        double percentage =
                totalAccepted == 0

                        ? 0.0

                        : potentiallyAffected
                            * 100.0
                            / totalAccepted;

        percentage =
                Math.round(percentage * 100.0)
                        / 100.0;

        SshBlueServiceImpactLevel level;

        if (totalAccepted == 0) {

            level =
                    SshBlueServiceImpactLevel.NOT_EVALUATED;

        } else if (potentiallyAffected == 0) {

            level =
                    SshBlueServiceImpactLevel.NO_OBSERVED_IMPACT;

        } else {

            level =
                    SshBlueServiceImpactLevel.REVIEW_REQUIRED;
        }

        return new SshBlueServiceImpactResponse(

                sessionId,

                session.status().name(),

                totalAccepted,

                potentiallyAffected,

                unaffected,

                percentage,

                level,

                true,

                Instant.now()
        );
    }

    // ==========================================
    // ACCESS VALIDATION
    // ==========================================

    private SshInteractiveSession requireAccess(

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

        authorization.requireInvestigation(

                session.exerciseId(),

                actorId,

                authenticatedRole
        );

        var role = authorization.resolve(

                session.exerciseId(),

                actorId,

                authenticatedRole
        );

        if (session.status()
                == SshInteractiveStatus.CANCELLED) {

            throw new BusinessException(
                    "Interactive session is cancelled"
            );
        }

        if (role == SshInteractiveAccessRole.BLUE
                && session.status()
                    != SshInteractiveStatus.RUNNING
                && session.status()
                    != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Service impact is unavailable before session start"
            );
        }

        return session;
    }
}
