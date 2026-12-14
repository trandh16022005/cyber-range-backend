package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;
import java.util.HashSet;
import java.util.UUID;

@Repository
class SshAssessmentTruthRepository {

    private final JdbcClient jdbc;

    SshAssessmentTruthRepository(
            JdbcClient jdbc
    ) {

        this.jdbc = jdbc;
    }

    void insert(
            SshAssessmentTruth truth
    ) {

        int affected = jdbc.sql("""
                INSERT INTO
                    public.ssh_interactive_assessment_truth (
                        session_id,
                        record_key,
                        expected_classification,
                        rubric_version
                    )
                VALUES (
                    :sessionId,
                    :recordKey,
                    :classification,
                    :rubricVersion
                )
                """)
                .param(
                        "sessionId",
                        truth.sessionId()
                )
                .param(
                        "recordKey",
                        truth.recordKey()
                )
                .param(
                        "classification",
                        truth.expectedClassification().name()
                )
                .param(
                        "rubricVersion",
                        truth.rubricVersion()
                )
                .update();

        if (affected != 1) {

            throw new IllegalStateException(
                    "Assessment truth persistence failed"
            );
        }
    }

    Optional<SshAssessmentTruth> find(

            UUID sessionId,

            UUID recordKey

    ) {

        return jdbc.sql("""
                SELECT
                    session_id,
                    record_key,
                    expected_classification,
                    rubric_version

                FROM public.ssh_interactive_assessment_truth

                WHERE session_id = :sessionId
                  AND record_key = :recordKey
                """)
                .param("sessionId", sessionId)
                .param("recordKey", recordKey)
                .query((rs, rowNum) ->
                        new SshAssessmentTruth(

                                rs.getObject(
                                        "session_id",
                                        UUID.class
                                ),

                                rs.getObject(
                                        "record_key",
                                        UUID.class
                                ),

                                SshBlueClassification.valueOf(
                                        rs.getString(
                                                "expected_classification"
                                        )
                                ),

                                rs.getInt(
                                        "rubric_version"
                                )
                        )
                )
                .optional();
    }

    void insertBaseline(
            UUID sessionId,
            List<SshAuthenticationObservation> observations
    ) {
        if (observations == null
                || observations.size()
                    != SshInteractiveConstants.INITIAL_OBSERVATION_COUNT) {
            throw new IllegalArgumentException(
                    "Invalid baseline truth input"
            );
        }

        var keys = new HashSet<UUID>();

        for (var observation : observations) {
            if (!sessionId.equals(observation.sessionId())
                    || !keys.add(observation.recordKey())) {
                throw new IllegalArgumentException(
                        "Invalid baseline truth scope"
                );
            }
        }

        int affected = jdbc.sql("""
                INSERT INTO public.ssh_interactive_assessment_truth (
                    session_id,
                    record_key,
                    expected_classification,
                    rubric_version
                )
                SELECT
                    session_id,
                    record_key,
                    'NORMAL',
                    :rubricVersion
                FROM public.ssh_interactive_observations
                WHERE session_id = :sessionId
                """)
                .param("sessionId", sessionId)
                .param(
                        "rubricVersion",
                        SshAssessmentRules.RUBRIC_VERSION
                )
                .update();

        if (affected != observations.size()) {
            throw new IllegalStateException(
                    "Baseline truth persistence failed"
            );
        }
    }

    boolean hasCompleteNormalBaseline(
            UUID sessionId
    ) {
        long expected =
                SshInteractiveConstants.INITIAL_OBSERVATION_COUNT;

        long total = countBySessionId(sessionId);

        if (total != expected) {
            return false;
        }

        long matched = jdbc.sql("""
                SELECT COUNT(*)
                FROM public.ssh_interactive_observations o
                JOIN public.ssh_interactive_assessment_truth t
                  ON t.session_id = o.session_id
                 AND t.record_key = o.record_key
                WHERE o.session_id = :sessionId
                  AND t.expected_classification = 'NORMAL'
                  AND t.rubric_version = :rubricVersion
                """)
                .param("sessionId", sessionId)
                .param(
                        "rubricVersion",
                        SshAssessmentRules.RUBRIC_VERSION
                )
                .query(Long.class)
                .single();

        return matched == expected;
    }

    long countBySessionId(
            UUID sessionId
    ) {

        return jdbc.sql("""
                SELECT COUNT(*)
                FROM public.ssh_interactive_assessment_truth
                WHERE session_id = :sessionId
                """)
                .param("sessionId", sessionId)
                .query(Long.class)
                .single();
    }
}
