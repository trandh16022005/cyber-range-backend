package com.cyberrange.backend.competition.assessment.service;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CompetitionAssessmentService {

    private final JdbcClient db;

    public CompetitionAssessmentService(JdbcClient db) {
        this.db = db;
    }

    public List<Map<String, Object>> getSummary(long matchId) {
        return db.sql("""
            SELECT
                match_id,
                exercise_id,
                total_missions,
                completed_missions,
                average_completion_seconds,
                CASE
                    WHEN total_missions = 0 THEN NULL
                    ELSE ROUND(
                        completed_missions * 100.0
                        / total_missions, 2
                    )
                END AS completion_percentage
            FROM competition_defensive_summary
            WHERE match_id = ?
            """)
            .param(matchId)
            .query()
            .listOfRows();
    }
}