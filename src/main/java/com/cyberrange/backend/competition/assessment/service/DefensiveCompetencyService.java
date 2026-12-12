package com.cyberrange.backend.competition.assessment.service;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DefensiveCompetencyService {

    private final JdbcClient db;

    public DefensiveCompetencyService(JdbcClient db) {
        this.db = db;
    }

    public List<Map<String, Object>> getCompetencies(long matchId) {
        return db.sql("""
            SELECT *
            FROM public.competition_competency_summary
            WHERE match_id = ?
            ORDER BY CASE competency
                WHEN 'DETECTION' THEN 1
                WHEN 'INVESTIGATION' THEN 2
                WHEN 'CONTAINMENT' THEN 3
                WHEN 'RECOVERY' THEN 4
                WHEN 'REPORTING' THEN 5
                ELSE 6
            END
            """)
            .param(matchId)
            .query()
            .listOfRows();
    }

    public List<Map<String, Object>> getMissionResults(long matchId) {
        return db.sql("""
            SELECT *
            FROM public.competition_competency_results
            WHERE match_id = ?
            ORDER BY mission_code
            """)
            .param(matchId)
            .query()
            .listOfRows();
    }
}