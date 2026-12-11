package com.cyberrange.backend.competition;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.competition.service.CompetitionApplicationService;
import com.cyberrange.backend.competition.dto.ScoreTransactionResponse;
import com.cyberrange.backend.competition.enums.MatchOutcome;
import com.cyberrange.backend.event.entity.Event;
import com.cyberrange.backend.exercise.entity.Exercise;
import com.cyberrange.backend.match.dto.*;
import com.cyberrange.backend.match.enums.*;
import com.cyberrange.backend.match.service.*;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    properties = {
        "spring.datasource.url=jdbc:postgresql://127.0.0.1:5432/cyber_range_competition_regression_check?currentSchema=public",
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
@Transactional
class CompetitionLegacyCompatibilityIntegrationTest {

    private static final long EXERCISE_ID = 5L;

    private static final String EXPECTED_DATABASE =
            "cyber_range_competition_regression_check";

    @Autowired
    private MatchApplicationService matches;

    @Autowired
    private MatchLifecycleService lifecycle;

    @Autowired
    private CompetitionApplicationService competition;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager em;

    @org.junit.jupiter.api.AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void legacyMatchWithoutCompetitionRules() {

        assertEquals(
                EXPECTED_DATABASE,
                jdbc.queryForObject(
                        "SELECT current_database()",
                        String.class
                )
        );

        assertEquals(
                0L,
                jdbc.queryForObject(
                        "SELECT COUNT(*) FROM matches",
                        Long.class
                )
        );

        authenticateTestManager();

        // Disable scoring rules inside the rollback-only
        // integration test transaction.

        em.flush();

        int disabled = jdbc.update(
                """
                UPDATE competition_scoring_rules
                SET enabled = false
                WHERE scenario_id = 7
                   OR scenario_id IS NULL
                """
        );

        assertEquals(9, disabled);

        em.clear();

        assertEquals(
                0L,
                jdbc.queryForObject(
                        """
                        SELECT COUNT(*)
                        FROM competition_scoring_rules
                        WHERE enabled = true
                          AND (
                              scenario_id = 7
                              OR scenario_id IS NULL
                          )
                        """,
                        Long.class
                )
        );

        var match = matches.create(
                new CreateMatchRequest(
                        EXERCISE_ID,
                        MatchDurationMode.FIXED,
                        3600L
                )
        );

        match = change(match, MatchAction.PREPARE);

        lifecycle.markReady(
                match.id(),
                match.revision(),
                "Legacy compatibility readiness"
        );

        match = change(
                matches.get(match.id()),
                MatchAction.START
        );

        assertEquals(MatchStatus.RUNNING, match.status());

        pass("IT14.1 LEGACY MATCH START");

        Long matchId = match.id();

        assertNoCompetitionData(matchId);

        match = change(
                matches.get(matchId),
                MatchAction.PAUSE
        );

        assertEquals(MatchStatus.PAUSED, match.status());

        match = change(
                matches.get(matchId),
                MatchAction.RESUME
        );

        assertEquals(MatchStatus.RUNNING, match.status());

        match = change(
                matches.get(matchId),
                MatchAction.FINISH
        );

        assertEquals(MatchStatus.FINISHED, match.status());

        assertEquals(
                MatchFinishReason.MANUAL,
                match.finishReason()
        );

        pass("IT14.2 LEGACY MATCH FINISH");

        assertNoCompetitionData(matchId);

        lifecycle.releaseArena(
                matchId,
                match.revision(),
                "Legacy compatibility release"
        );

        assertFalse(matches.get(matchId).arenaReserved());

        match = change(
                matches.get(matchId),
                MatchAction.REVIEW
        );

        assertEquals(MatchStatus.REVIEWED, match.status());

        assertNoCompetitionData(matchId);

        pass("IT14.3 COMPETITION DATA ISOLATION");
    }

    private void assertNoCompetitionData(Long matchId) {

        em.flush();

        for (String table : List.of(
                "match_scores",
                "match_scoring_rules",
                "match_score_ledger",
                "match_results"
        )) {
            assertEquals(
                    0L,
                    jdbc.queryForObject(
                            "SELECT COUNT(*) FROM " + table +
                            " WHERE match_id = ?",
                            Long.class,
                            matchId
                    ),
                    table
            );
        }
    }

    private MatchResponse change(
            MatchResponse match,
            MatchAction action
    ) {
        return matches.changeLifecycle(
                match.id(),
                new MatchLifecycleRequest(
                        action,
                        match.revision(),
                        "Isolated integration test " + action
                )
        );
    }

    private void score(
            Long matchId,
            String ruleCode,
            int expectedRed,
            int expectedBlue,
            long expectedSequence
    ) {
        var transaction = competition.applyEvent(
                matchId,
                ruleId(matchId, ruleCode),
                createEvent(ruleCode)
        );

        assertFalse(transaction.replayed());

        assertEquals(
                expectedSequence,
                transaction.sequenceNumber()
        );

        assertScore(
                matchId,
                expectedRed,
                expectedBlue
        );

        assertLedgerCount(
                matchId,
                expectedSequence
        );

        pass(
                ruleCode + " "
                        + expectedRed + "-"
                        + expectedBlue
        );
    }

    private Long ruleId(
            Long matchId,
            String ruleCode
    ) {
        return competition.getRules(matchId)
                .stream()
                .filter(rule ->
                        ruleCode.equals(rule.getRuleCode())
                )
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private Long createEvent(String eventType) {

        Exercise exercise = em.getReference(
                Exercise.class,
                EXERCISE_ID
        );

        Event event = new Event(
                exercise,
                null,
                null,
                eventType,
                "INFO",
                Instant.now(),
                "COMPETITION_INTEGRATION_TEST",
                null
        );

        em.persist(event);
        em.flush();

        return event.getId();
    }

    private void assertScore(
            Long matchId,
            int expectedRed,
            int expectedBlue
    ) {
        var score = competition.getScore(matchId);

        assertEquals(expectedRed, score.redScore());
        assertEquals(expectedBlue, score.blueScore());

        assertEquals(
                1000,
                score.redScore() + score.blueScore()
        );

        assertEquals(1000, score.totalScore());
    }

    private void assertLedgerCount(
            Long matchId,
            long expected
    ) {
        em.flush();

        assertEquals(
                expected,
                jdbc.queryForObject(
                        """
                        SELECT COUNT(*)
                        FROM match_score_ledger
                        WHERE match_id = ?
                        """,
                        Long.class,
                        matchId
                )
        );
    }

    private void authenticateTestManager() {

        // Test-only Spring Security context.
        // No token is issued or sent to a running server.

        Jwt jwt = Jwt.withTokenValue("integration-test")
                .header("alg", "HS256")
                .subject("1")
                .claim("role", "ADMIN")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        var authentication = new JwtAuthenticationToken(
                jwt,
                List.of(
                        new SimpleGrantedAuthority("ROLE_ADMIN")
                )
        );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    private void pass(String name) {
        System.out.println("E2E " + name + ": PASS");
    }
}