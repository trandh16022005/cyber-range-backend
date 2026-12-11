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
@Transactional
class CompetitionIntegrityIntegrationTest {

    private static final long EXERCISE_ID = 5L;

    private static final String EXPECTED_DATABASE =
            "cyber_range_competition_check_20261211_204046";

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

    private MatchResponse startMatch() {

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

        MatchResponse match = matches.create(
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
                "Integrity integration test readiness"
        );

        match = change(
                matches.get(match.id()),
                MatchAction.START
        );

        assertEquals(MatchStatus.RUNNING, match.status());
        assertScore(match.id(), 500, 500);

        return match;
    }

    @org.junit.jupiter.api.AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void maximumAwards() {

        Long matchId = startMatch().id();

        String code = "RED_FINAL_OBJECTIVE";
        Long rule = ruleId(matchId, code);

        competition.applyEvent(
                matchId, rule, createEvent(code)
        );

        assertScore(matchId, 650, 350);
        assertLedgerCount(matchId, 1);

        Long extraEvent = createEvent(code);

        BusinessException error = assertThrows(
                BusinessException.class,
                () -> competition.applyEvent(
                        matchId, rule, extraEvent
                )
        );

        assertTrue(
                error.getMessage().contains("award limit"),
                error.getMessage()
        );

        assertScore(matchId, 650, 350);
        assertLedgerCount(matchId, 1);

        pass("IT01 MAXIMUM AWARDS");
    }

    @Test
    void scoreBoundaryAndZeroTransfer() {

        Long matchId = startMatch().id();

        for (int i = 0; i < 5; i++) {
            competition.applyEvent(
                    matchId,
                    ruleId(matchId, "RED_OBJECTIVE_COMPLETED"),
                    createEvent("RED_OBJECTIVE_COMPLETED")
            );
        }

        assertScore(matchId, 750, 250);

        for (int i = 0; i < 3; i++) {
            competition.applyEvent(
                    matchId,
                    ruleId(matchId, "RED_CHALLENGE_COMPLETED"),
                    createEvent("RED_CHALLENGE_COMPLETED")
            );
        }

        assertScore(matchId, 975, 25);

        var boundary = competition.applyEvent(
                matchId,
                ruleId(matchId, "RED_MISSION_COMPLETED"),
                createEvent("RED_MISSION_COMPLETED")
        );

        assertEquals(100, boundary.requestedPoints());
        assertEquals(25, boundary.transferredPoints());

        assertScore(matchId, 1000, 0);
        assertLedgerCount(matchId, 9);

        pass("IT02 SCORE BOUNDARY");

        var zero = competition.applyEvent(
                matchId,
                ruleId(matchId, "RED_MISSION_COMPLETED"),
                createEvent("RED_MISSION_COMPLETED")
        );

        assertEquals(100, zero.requestedPoints());
        assertEquals(0, zero.transferredPoints());
        assertFalse(zero.replayed());

        assertScore(matchId, 1000, 0);
        assertLedgerCount(matchId, 10);

        pass("IT03 ZERO TRANSFER");

        Long rule = ruleId(
                matchId, "RED_MISSION_COMPLETED"
        );

        Long event = createEvent(
                "RED_MISSION_COMPLETED"
        );

        BusinessException error = assertThrows(
                BusinessException.class,
                () -> competition.applyEvent(
                        matchId, rule, event
                )
        );

        assertTrue(
                error.getMessage().contains("award limit"),
                error.getMessage()
        );

        assertLedgerCount(matchId, 10);

        pass("IT03 ZERO TRANSFER CONSUMES AWARD");
    }

    @Test
    void invalidEventType() {

        Long matchId = startMatch().id();

        Long rule = ruleId(
                matchId, "BLUE_INCIDENT_DETECTED"
        );

        Long event = createEvent(
                "RED_OBJECTIVE_COMPLETED"
        );

        assertThrows(
                BusinessException.class,
                () -> competition.applyEvent(
                        matchId, rule, event
                )
        );

        assertScore(matchId, 500, 500);
        assertLedgerCount(matchId, 0);

        pass("IT04 INVALID EVENT TYPE");
    }

    @Test
    void pausedMatchProtection() {

        MatchResponse match = startMatch();

        Long matchId = match.id();

        match = change(
                matches.get(matchId),
                MatchAction.PAUSE
        );

        assertEquals(MatchStatus.PAUSED, match.status());

        Long rule = ruleId(
                matchId, "BLUE_INCIDENT_DETECTED"
        );

        Long event = createEvent(
                "BLUE_INCIDENT_DETECTED"
        );

        assertThrows(
                BusinessException.class,
                () -> competition.applyEvent(
                        matchId, rule, event
                )
        );

        assertScore(matchId, 500, 500);
        assertLedgerCount(matchId, 0);

        pass("IT05 PAUSED MATCH PROTECTION");
    }

    @Test
    void frozenScoreProtection() {

        MatchResponse match = startMatch();
        Long matchId = match.id();

        String code = "BLUE_INCIDENT_DETECTED";

        Long rule = ruleId(matchId, code);
        Long acceptedEvent = createEvent(code);

        var original = competition.applyEvent(
                matchId, rule, acceptedEvent
        );

        Long pendingEvent = createEvent(code);

        match = change(
                matches.get(matchId),
                MatchAction.FINISH
        );

        assertEquals(
                MatchStatus.FINISHED,
                match.status()
        );

        assertTrue(
                competition.getScore(matchId).frozen()
        );

        var replay = competition.applyEvent(
                matchId, rule, acceptedEvent
        );

        assertTrue(replay.replayed());
        assertEquals(original.id(), replay.id());

        assertThrows(
                BusinessException.class,
                () -> competition.applyEvent(
                        matchId, rule, pendingEvent
                )
        );

        assertScore(matchId, 450, 550);
        assertLedgerCount(matchId, 1);

        var result = competition.getResult(matchId);

        assertEquals(450, result.redFinalScore());
        assertEquals(550, result.blueFinalScore());
        assertEquals(MatchOutcome.BLUE_WIN, result.outcome());
        assertEquals(1L, result.totalTransactions());

        pass("IT06 FROZEN SCORE PROTECTION");
    }

    @Test
    void snapshotIndependence() {

        Long matchId = startMatch().id();

        String code = "RED_OBJECTIVE_COMPLETED";

        var original = competition.getRules(matchId)
                .stream()
                .filter(r -> code.equals(r.getRuleCode()))
                .findFirst()
                .orElseThrow();

        assertEquals(50, original.getPoints());

        em.flush();

        // Test-only change to source rule.
        // The surrounding test transaction rolls back.

        int updated = jdbc.update(
                """
                UPDATE competition_scoring_rules
                SET points = 99,
                    revision = revision + 1,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """,
                original.getSourceRuleId()
        );

        assertEquals(1, updated);

        em.clear();

        assertEquals(
                99,
                jdbc.queryForObject(
                        """
                        SELECT points
                        FROM competition_scoring_rules
                        WHERE id = ?
                        """,
                        Integer.class,
                        original.getSourceRuleId()
                )
        );

        var snapshot = competition.getRules(matchId)
                .stream()
                .filter(r -> code.equals(r.getRuleCode()))
                .findFirst()
                .orElseThrow();

        assertEquals(50, snapshot.getPoints());

        assertEquals(
                original.getSourceRuleRevision(),
                snapshot.getSourceRuleRevision()
        );

        var transaction = competition.applyEvent(
                matchId,
                snapshot.getId(),
                createEvent(code)
        );

        assertEquals(50, transaction.requestedPoints());
        assertEquals(50, transaction.transferredPoints());

        assertScore(matchId, 550, 450);
        assertLedgerCount(matchId, 1);

        pass("IT07 SNAPSHOT INDEPENDENCE");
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