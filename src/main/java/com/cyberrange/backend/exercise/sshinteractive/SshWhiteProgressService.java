package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.AccessDeniedException;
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
public class SshWhiteProgressService {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final JdbcClient jdbc;

    public SshWhiteProgressService(
            SshInteractiveSessionRepository sessions,
            SshInteractiveAuthorization authorization,
            JdbcClient jdbc
    ) {
        this.sessions = sessions;
        this.authorization = authorization;
        this.jdbc = jdbc;
    }

    public SshWhiteProgressResponse getProgress(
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

        var accessRole = authorization.resolve(
                session.exerciseId(),
                actorId,
                authenticatedRole
        );

        if (accessRole != SshInteractiveAccessRole.WHITE) {

            throw new AccessDeniedException(
                    "WHITE participant permission required"
            );
        }

        if (session.status()
                == SshInteractiveStatus.CANCELLED) {

            throw new BusinessException(
                    "Interactive session is cancelled"
            );
        }

        long exerciseId = session.exerciseId();

        var participants = participantSummary(
                exerciseId
        );

        var redProgress = redProgress(
                sessionId,
                exerciseId,
                participants.redParticipants()
        );

        var blueProgress = blueProgress(
                sessionId,
                exerciseId
        );

        long eligible = Math.addExact(
                participants.redParticipants(),
                participants.blueParticipants()
        );

        boolean finished =
                session.status()
                        == SshInteractiveStatus.FINISHED;

        var assessment = finished
                ? assessmentSummary(
                        sessionId,
                        exerciseId,
                        eligible
                )
                : new SshWhiteAssessmentSummary(
                        false,
                        eligible,
                        0,
                        0,
                        0,
                        0,
                        0
                );

        Instant now = Instant.now();

        var response =
                SshInteractiveSessionResponse.from(
                        session,
                        SshInteractiveAccessRole.WHITE,
                        now
                );

        return new SshWhiteProgressResponse(
                response,
                participants,
                redProgress,
                blueProgress,
                assessment,
                now,
                true,
                true
        );
    }

    // ==========================================
    // CURRENT EXERCISE MEMBERSHIP
    // ==========================================

    private SshWhiteParticipantSummary participantSummary(
            long exerciseId
    ) {

        return jdbc.sql("""
                SELECT
                    COUNT(*) AS total_participants,
                    COUNT(*) FILTER (
                        WHERE role = 'RED'
                    ) AS red_participants,
                    COUNT(*) FILTER (
                        WHERE role = 'BLUE'
                    ) AS blue_participants,
                    COUNT(*) FILTER (
                        WHERE role = 'WHITE'
                    ) AS white_participants
                FROM exercise_participants
                WHERE exercise_id = :exerciseId
                """)
                .param("exerciseId", exerciseId)
                .query((rs, rowNum) ->
                        new SshWhiteParticipantSummary(
                                rs.getLong("total_participants"),
                                rs.getLong("red_participants"),
                                rs.getLong("blue_participants"),
                                rs.getLong("white_participants")
                        )
                )
                .single();
    }

    // ==========================================
    // RED EDUCATIONAL REPORT PROGRESS
    // ==========================================

    private SshWhiteRedProgress redProgress(
            UUID sessionId,
            long exerciseId,
            long redParticipants
    ) {

        // Six educational cases per RED participant.
        // Matches the current case catalog and migration 021.
        long expectedReports = Math.multiplyExact(
                redParticipants,
                6L
        );

        return jdbc.sql("""
                SELECT
                    COUNT(*) AS initialized_reports,
                    COUNT(*) FILTER (
                        WHERE r.status = 'NOT_STARTED'
                    ) AS not_started_reports,
                    COUNT(*) FILTER (
                        WHERE r.status = 'IN_REVIEW'
                    ) AS in_review_reports,
                    COUNT(*) FILTER (
                        WHERE r.status IN (
                            'SUBMITTED', 'REVIEWED'
                        )
                    ) AS submitted_reports,
                    COUNT(*) FILTER (
                        WHERE r.status = 'REVIEWED'
                    ) AS reviewed_reports
                FROM ssh_interactive_red_reviews r
                JOIN exercise_participants p
                  ON p.user_id = r.actor_id
                 AND p.exercise_id = :exerciseId
                 AND p.role = 'RED'
                WHERE r.session_id = :sessionId
                """)
                .param("sessionId", sessionId)
                .param("exerciseId", exerciseId)
                .query((rs, rowNum) ->
                        new SshWhiteRedProgress(
                                expectedReports,
                                rs.getLong("initialized_reports"),
                                rs.getLong("not_started_reports"),
                                rs.getLong("in_review_reports"),
                                rs.getLong("submitted_reports"),
                                rs.getLong("reviewed_reports")
                        )
                )
                .single();
    }

    // ==========================================
    // BLUE AGGREGATE ACTIVITY
    // ==========================================

    private SshWhiteBlueProgress blueProgress(
            UUID sessionId,
            long exerciseId
    ) {

        return jdbc.sql("""
                WITH investigations AS (
                    SELECT
                        COUNT(DISTINCT r.actor_id)
                            AS investigation_participants,
                        COUNT(*) AS investigation_count
                    FROM ssh_interactive_reviews r
                    JOIN exercise_participants p
                      ON p.user_id = r.actor_id
                     AND p.exercise_id = :exerciseId
                     AND p.role = 'BLUE'
                    WHERE r.session_id = :sessionId
                ),
                decisions AS (
                    SELECT
                        COUNT(DISTINCT d.actor_id)
                            AS decision_participants,
                        COUNT(*) AS decision_count
                    FROM ssh_interactive_defensive_decisions d
                    JOIN exercise_participants p
                      ON p.user_id = d.actor_id
                     AND p.exercise_id = :exerciseId
                     AND p.role = 'BLUE'
                    WHERE d.session_id = :sessionId
                )
                SELECT
                    i.investigation_participants,
                    i.investigation_count,
                    d.decision_participants,
                    d.decision_count
                FROM investigations i
                CROSS JOIN decisions d
                """)
                .param("sessionId", sessionId)
                .param("exerciseId", exerciseId)
                .query((rs, rowNum) ->
                        new SshWhiteBlueProgress(
                                rs.getLong(
                                        "investigation_participants"
                                ),
                                rs.getLong(
                                        "investigation_count"
                                ),
                                rs.getLong(
                                        "decision_participants"
                                ),
                                rs.getLong(
                                        "decision_count"
                                )
                        )
                )
                .single();
    }

    // ==========================================
    // STORED ASSESSMENT STATUS COUNTS
    // ==========================================

    private SshWhiteAssessmentSummary assessmentSummary(
            UUID sessionId,
            long exerciseId,
            long eligibleParticipants
    ) {

        return jdbc.sql("""
                SELECT
                    COUNT(*) FILTER (
                        WHERE r.status = 'PENDING'
                    ) AS pending_results,
                    COUNT(*) FILTER (
                        WHERE r.status = 'PROVISIONAL'
                    ) AS provisional_results,
                    COUNT(*) FILTER (
                        WHERE r.status = 'PENDING_REVIEW'
                    ) AS pending_review_results,
                    COUNT(*) FILTER (
                        WHERE r.status = 'READY'
                    ) AS ready_results,
                    COUNT(*) FILTER (
                        WHERE r.status = 'FINALIZED'
                    ) AS finalized_results,
                    COUNT(*) FILTER (
                        WHERE NOT (
                            (
                                r.participant_role = 'BLUE'
                                AND r.status = 'PROVISIONAL'
                            )
                            OR
                            (
                                r.participant_role = 'RED'
                                AND r.status IN (
                                    'PENDING_REVIEW',
                                    'READY',
                                    'FINALIZED'
                                )
                            )
                        )
                    ) AS invalid_results
                FROM ssh_interactive_results r
                JOIN exercise_participants p
                  ON p.user_id = r.actor_id
                 AND p.exercise_id = :exerciseId
                 AND p.role = r.participant_role
                WHERE r.session_id = :sessionId
                  AND p.role IN ('RED', 'BLUE')
                """)
                .param("sessionId", sessionId)
                .param("exerciseId", exerciseId)
                .query((rs, rowNum) -> {

                    if (rs.getLong("invalid_results") != 0) {

                        throw new BusinessException(
                                "Unexpected assessment status contract"
                        );
                    }

                    return new SshWhiteAssessmentSummary(
                            true,
                            eligibleParticipants,
                            rs.getLong("pending_results"),
                            rs.getLong("provisional_results"),
                            rs.getLong("pending_review_results"),
                            rs.getLong("ready_results"),
                            rs.getLong("finalized_results")
                    );
                })
                .single();
    }
}
