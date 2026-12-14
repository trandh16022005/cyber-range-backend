package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class SshRedGradeRepository {

    private final JdbcClient jdbc;

    SshRedGradeRepository(JdbcClient jdbc) {

        this.jdbc = jdbc;
    }

    record ReviewReference(

            UUID reviewId,

            long actorId,

            String caseCode,

            String status,

            boolean validSubmission

    ) {
    }

    Optional<ReviewReference> findReviewForUpdate(

            UUID sessionId,

            UUID reviewId

    ) {

        return jdbc.sql("""
                SELECT
                    id,
                    actor_id,
                    case_code,
                    status,

                    (
                        submitted_at IS NOT NULL
                        AND findings IS NOT NULL
                        AND char_length(btrim(findings)) > 0
                        AND recommendation IS NOT NULL
                        AND char_length(btrim(recommendation)) > 0
                    ) AS valid_submission

                FROM public.ssh_interactive_red_reviews

                WHERE session_id = :sessionId
                  AND id = :reviewId

                FOR UPDATE
                """)
                .param("sessionId", sessionId)
                .param("reviewId", reviewId)
                .query((rs, rowNum) ->
                        new ReviewReference(
                                rs.getObject("id", UUID.class),
                                rs.getLong("actor_id"),
                                rs.getString("case_code"),
                                rs.getString("status"),
                                rs.getBoolean("valid_submission")
                        )
                )
                .optional();
    }

    boolean insert(SshRedGradeResponse grade) {

        int affected = jdbc.sql("""
                INSERT INTO public.ssh_interactive_red_grades (
                    id,
                    review_id,
                    reviewer_id,
                    findings_points,
                    risk_points,
                    recommendation_points,
                    completion_points,
                    rubric_version,
                    reviewer_comment,
                    reviewed_at
                )
                VALUES (
                    :id,
                    :reviewId,
                    :reviewerId,
                    :findingsPoints,
                    :riskPoints,
                    :recommendationPoints,
                    :completionPoints,
                    :rubricVersion,
                    :comment,
                    :reviewedAt
                )
                ON CONFLICT (review_id)
                DO NOTHING
                """)
                .param("id", grade.id())
                .param("reviewId", grade.reviewId())
                .param("reviewerId", grade.reviewerId())
                .param("findingsPoints", grade.findingsPoints())
                .param("riskPoints", grade.riskPoints())
                .param(
                        "recommendationPoints",
                        grade.recommendationPoints()
                )
                .param("completionPoints", grade.completionPoints())
                .param("rubricVersion", grade.rubricVersion())
                .param("comment", grade.comment())
                .param(
                        "reviewedAt",
                        grade.reviewedAt().atOffset(ZoneOffset.UTC)
                )
                .update();

        return affected == 1;
    }

    boolean markReviewed(

            UUID sessionId,

            UUID reviewId,

            OffsetDateTime reviewedAt

    ) {

        return jdbc.sql("""
                UPDATE public.ssh_interactive_red_reviews

                SET status = 'REVIEWED',
                    revision = revision + 1,
                    updated_at = :reviewedAt

                WHERE session_id = :sessionId
                  AND id = :reviewId
                  AND status = 'SUBMITTED'
                  AND updated_at <= :reviewedAt
                """)
                .param("sessionId", sessionId)
                .param("reviewId", reviewId)
                .param("reviewedAt", reviewedAt)
                .update() == 1;
    }

    List<SshRedGradeResponse> findByActor(

            UUID sessionId,

            long actorId

    ) {

        return jdbc.sql("""
                SELECT
                    g.id,
                    r.session_id,
                    g.review_id,
                    r.actor_id,
                    g.reviewer_id,
                    r.case_code,
                    g.completion_points,
                    g.findings_points,
                    g.risk_points,
                    g.recommendation_points,
                    g.total_points,
                    g.rubric_version,
                    g.reviewer_comment,
                    g.reviewed_at

                FROM public.ssh_interactive_red_grades g

                JOIN public.ssh_interactive_red_reviews r
                  ON r.id = g.review_id

                WHERE r.session_id = :sessionId
                  AND r.actor_id = :actorId

                ORDER BY r.case_code
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .query((rs, rowNum) ->
                        new SshRedGradeResponse(

                                rs.getObject("id", UUID.class),

                                rs.getObject(
                                        "session_id",
                                        UUID.class
                                ),

                                rs.getObject(
                                        "review_id",
                                        UUID.class
                                ),

                                rs.getLong("actor_id"),

                                rs.getLong("reviewer_id"),

                                rs.getString("case_code"),

                                rs.getInt("completion_points"),

                                rs.getInt("findings_points"),

                                rs.getInt("risk_points"),

                                rs.getInt(
                                        "recommendation_points"
                                ),

                                rs.getInt("total_points"),

                                rs.getInt("rubric_version"),

                                rs.getString("reviewer_comment"),

                                rs.getObject(
                                        "reviewed_at",
                                        OffsetDateTime.class
                                ).toInstant()
                        )
                )
                .list();
    }
}
