package com.cyberrange.backend.assessment.repository;

import com.cyberrange.backend.assessment.entity.AssessmentScoreEvidence;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentScoreEvidenceRepository
        extends JpaRepository<AssessmentScoreEvidence, Long> {

    @org.springframework.data.jpa.repository.Query(value = """
            SELECT EXISTS(SELECT FROM evidence e JOIN practice_submissions s ON s.id=e.submission_id
              JOIN training_practice_runs r ON r.id=s.run_id JOIN training_lab_sessions l ON l.id=r.session_id
              WHERE e.id=:evidence AND l.assessment_id=:assessment AND s.version=(
                SELECT max(v.version) FROM practice_submissions v WHERE v.run_id=r.id))
            """, nativeQuery=true)
    boolean belongsToCurrentSubmission(long evidence,long assessment);

    /**
     * Find all evidence linked to an assessment score.
     * Fetch related entities to avoid lazy-loading issues.
     */
    @EntityGraph(attributePaths = {
            "assessmentScore",
            "evidence",
            "evidence.exercise",
            "evidence.event"
    })
    List<AssessmentScoreEvidence>
    findByAssessmentScore_Id(Long assessmentScoreId);

    /**
     * Find all assessment score links associated with an evidence.
     */
    List<AssessmentScoreEvidence> findByEvidence_Id(Long evidenceId);

    /**
     * Check whether evidence is already linked to an assessment score.
     */
    boolean existsByAssessmentScore_IdAndEvidence_Id(
            Long assessmentScoreId,
            Long evidenceId
    );
}
