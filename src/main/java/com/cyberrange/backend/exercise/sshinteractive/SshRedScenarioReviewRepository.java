package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SshRedScenarioReviewRepository {

    private final JdbcClient jdbc;

    private static final String COLUMNS = """
            id,
            session_id,
            actor_id,
            case_code,
            status,
            findings,
            recommendation,
            revision,
            created_at,
            updated_at,
            submitted_at
            """;

    public SshRedScenarioReviewRepository(
            JdbcClient jdbc
    ) {

        this.jdbc = jdbc;
    }

    // ==========================================
    // INITIALIZE REVIEW
    // ==========================================

    public boolean initialize(

            UUID sessionId,

            long actorId,

            String caseCode,

            Instant now

    ) {

        int affected = jdbc.sql("""
                INSERT INTO public.ssh_interactive_red_reviews (
                    id,
                    session_id,
                    actor_id,
                    case_code,
                    status,
                    revision,
                    created_at,
                    updated_at
                )
                VALUES (
                    :id,
                    :sessionId,
                    :actorId,
                    :caseCode,
                    'NOT_STARTED',
                    0,
                    :now,
                    :now
                )
                ON CONFLICT (
                    session_id,
                    actor_id,
                    case_code
                )
                DO NOTHING
                """)
                .param("id", UUID.randomUUID())
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("caseCode", caseCode)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .update();

        return affected == 1;
    }

    // ==========================================
    // FIND ACTOR REVIEWS
    // ==========================================

    public List<SshRedScenarioReview> findByActor(

            UUID sessionId,

            long actorId

    ) {

        return jdbc.sql(
                "SELECT " + COLUMNS + """
                FROM public.ssh_interactive_red_reviews
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                ORDER BY case_code
                """
        )
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .query(this::map)
                .list();
    }

    // ==========================================
    // FIND REVIEW FOR UPDATE
    // ==========================================

    public Optional<SshRedScenarioReview> findForUpdate(

            UUID sessionId,

            long actorId,

            String caseCode

    ) {

        return jdbc.sql(
                "SELECT " + COLUMNS + """
                FROM public.ssh_interactive_red_reviews
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                  AND case_code = :caseCode
                FOR UPDATE
                """
        )
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("caseCode", caseCode)
                .query(this::map)
                .optional();
    }

    // ==========================================
    // SAVE REVIEW DRAFT
    // ==========================================

    public boolean saveDraft(

            UUID sessionId,

            long actorId,

            String caseCode,

            String findings,

            String recommendation,

            long expectedRevision,

            Instant now

    ) {

        int affected = jdbc.sql("""
                UPDATE public.ssh_interactive_red_reviews
                SET status = 'IN_REVIEW',
                    findings = :findings,
                    recommendation = :recommendation,
                    revision = revision + 1,
                    updated_at = :now
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                  AND case_code = :caseCode
                  AND revision = :expectedRevision
                  AND status IN (
                      'NOT_STARTED',
                      'IN_REVIEW'
                  )
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("caseCode", caseCode)
                .param("findings", findings)
                .param("recommendation", recommendation)
                .param("expectedRevision", expectedRevision)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .update();

        return affected == 1;
    }

    // ==========================================
    // SUBMIT REVIEW
    // ==========================================

    public boolean submit(

            UUID sessionId,

            long actorId,

            String caseCode,

            long expectedRevision,

            Instant now

    ) {

        int affected = jdbc.sql("""
                UPDATE public.ssh_interactive_red_reviews
                SET status = 'SUBMITTED',
                    revision = revision + 1,
                    submitted_at = :now,
                    updated_at = :now
                WHERE session_id = :sessionId
                  AND actor_id = :actorId
                  AND case_code = :caseCode
                  AND revision = :expectedRevision
                  AND status = 'IN_REVIEW'
                  AND findings IS NOT NULL
                  AND recommendation IS NOT NULL
                """)
                .param("sessionId", sessionId)
                .param("actorId", actorId)
                .param("caseCode", caseCode)
                .param("expectedRevision", expectedRevision)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .update();

        return affected == 1;
    }

    // ==========================================
    // ROW MAPPER
    // ==========================================

    private SshRedScenarioReview map(

            ResultSet rs,

            int rowNumber

    ) throws SQLException {

        return new SshRedScenarioReview(

                rs.getObject("id", UUID.class),

                rs.getObject("session_id", UUID.class),

                rs.getLong("actor_id"),

                rs.getString("case_code"),

                SshRedReviewStatus.valueOf(
                        rs.getString("status")
                ),

                rs.getString("findings"),

                rs.getString("recommendation"),

                rs.getLong("revision"),

                timestamp(rs, "created_at"),

                timestamp(rs, "updated_at"),

                timestamp(rs, "submitted_at")
        );
    }

    private Instant timestamp(

            ResultSet rs,

            String column

    ) throws SQLException {

        OffsetDateTime value =
                rs.getObject(
                        column,
                        OffsetDateTime.class
                );

        return value == null
                ? null
                : value.toInstant();
    }
}
