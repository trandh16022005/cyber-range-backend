package com.cyberrange.backend.competition;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    properties = {
        "spring.datasource.url=jdbc:postgresql://127.0.0.1:5432/cyber_range_competition_check_20261211_204046?currentSchema=public",
        "spring.datasource.username=postgres",
        "spring.datasource.password=${COMPETITION_TEST_DB_PASSWORD}",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.sql.init.mode=never",
        "spring.flyway.enabled=false",
        "spring.liquibase.enabled=false",
        "cyber.range.runtime.active=false",
        "app.jwt.secret=${COMPETITION_TEST_JWT_SECRET}"
    }
)
class CompetitionRuntimeIntegrationTest {

    private static final String EXPECTED_DATABASE =
            "cyber_range_competition_check_20261211_204046";

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void verifyIsolatedDatabase() {
        String database = jdbc.queryForObject(
                "SELECT current_database()",
                String.class
        );

        assertEquals(EXPECTED_DATABASE, database);
        assertNotEquals("cyber_range_db", database);

        System.out.println(
                "RT01 Database Isolation: PASS"
        );
    }

    @Test
    void verifyOfficialScenario() {
        String status = jdbc.queryForObject(
                """
                SELECT status
                FROM scenarios
                WHERE id = 7
                  AND name = 'Enterprise Cyber Defense Arena'
                """,
                String.class
        );

        assertEquals("PUBLISHED", status);

        System.out.println(
                "RT02 Official Scenario: PASS"
        );
    }

    @Test
    void verifyOfficialExercise() {
        Integer count = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM exercises
                WHERE id = 5
                  AND scenario_id = 7
                  AND cyber_range_id = 4
                  AND status = 'CREATED'
                """,
                Integer.class
        );

        assertEquals(1, count);

        System.out.println(
                "RT03 Official Exercise: PASS"
        );
    }

    @Test
    void verifyParticipants() {
        Integer count = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM exercise_participants
                WHERE exercise_id = 5
                """,
                Integer.class
        );

        assertEquals(5, count);

        System.out.println(
                "RT04 Official Participants: PASS"
        );
    }

    @Test
    void verifyScoringRules() {
        Integer count = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM competition_scoring_rules
                WHERE scenario_id = 7
                  AND enabled = true
                """,
                Integer.class
        );

        assertEquals(9, count);

        System.out.println(
                "RT05 Scoring Rules: PASS"
        );
    }

    @Test
    void verifyBalancedScoringBudget() {
        for (String side : new String[]{"RED", "BLUE"}) {
            Integer budget = jdbc.queryForObject(
                    """
                    SELECT SUM(points * max_awards)
                    FROM competition_scoring_rules
                    WHERE scenario_id = 7
                      AND enabled = true
                      AND beneficiary_side = ?
                    """,
                    Integer.class,
                    side
            );

            assertEquals(825, budget);
        }

        System.out.println(
                "RT06 Scoring Budget: PASS"
        );
    }

    @Test
    void verifyCompetitionSchema() {
        for (String table : new String[]{
                "competition_scoring_rules",
                "match_scores",
                "match_scoring_rules",
                "match_score_ledger",
                "match_results"
        }) {
            Boolean exists = jdbc.queryForObject(
                    """
                    SELECT EXISTS (
                        SELECT 1
                        FROM information_schema.tables
                        WHERE table_schema = 'public'
                          AND table_name = ?
                    )
                    """,
                    Boolean.class,
                    table
            );

            assertEquals(Boolean.TRUE, exists);
        }

        System.out.println(
                "RT07 Competition Schema: PASS"
        );
    }
}