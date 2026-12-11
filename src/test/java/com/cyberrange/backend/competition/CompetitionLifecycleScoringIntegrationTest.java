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
class CompetitionLifecycleScoringIntegrationTest {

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

    @Test
    void verifyCompleteCompetitionLifecycle() {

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
                        "SELECT COUNT(*) FROM matches WHERE exercise_id = ?",
                        Long.class,
                        EXERCISE_ID
                )
        );

        authenticateTestManager();

        try {
            MatchResponse match = matches.create(
                    new CreateMatchRequest(
                            EXERCISE_ID,
                            MatchDurationMode.FIXED,
                            3600L
                    )
            );

            Long matchId = match.id();

            assertNotNull(matchId);
            assertEquals(MatchStatus.CREATED, match.status());

            pass("CREATE");

            match = change(match, MatchAction.PREPARE);

            assertEquals(MatchStatus.PREPARING, match.status());
            assertTrue(match.arenaReserved());

            pass("PREPARE AND TEAM VALIDATION");

            lifecycle.markReady(
                    matchId,
                    match.revision(),
                    "Isolated integration test readiness"
            );

            match = matches.get(matchId);

            assertEquals(MatchStatus.READY, match.status());

            pass("MARK_READY");

            match = change(match, MatchAction.START);

            assertEquals(MatchStatus.RUNNING, match.status());
            assertTrue(match.clockRunning());

            pass("START");

            assertScore(matchId, 500, 500);
            assertLedgerCount(matchId, 0);

            pass("INITIAL SCORE 500-500");

            assertEquals(
                    9,
                    competition.getRules(matchId).size()
            );

            pass("RULE SNAPSHOT");

            score(
                    matchId,
                    "RED_OBJECTIVE_COMPLETED",
                    550, 450, 1
            );

            score(
                    matchId,
                    "BLUE_INCIDENT_DETECTED",
                    500, 500, 2
            );

            score(
                    matchId,
                    "BLUE_INCIDENT_ANALYZED",
                    425, 575, 3
            );

            score(
                    matchId,
                    "RED_CHALLENGE_COMPLETED",
                    500, 500, 4
            );

            Long lastRuleId = ruleId(
                    matchId,
                    "BLUE_INCIDENT_CONTAINED"
            );

            Long lastEventId = createEvent(
                    "BLUE_INCIDENT_CONTAINED"
            );

            var last = competition.applyEvent(
                    matchId,
                    lastRuleId,
                    lastEventId
            );

            assertFalse(last.replayed());
            assertEquals(5L, last.sequenceNumber());

            assertScore(matchId, 400, 600);
            assertLedgerCount(matchId, 5);

            pass("FIVE ZERO-SUM TRANSACTIONS");

            var replay = competition.applyEvent(
                    matchId,
                    lastRuleId,
                    lastEventId
            );

            assertTrue(replay.replayed());
            assertEquals(last.id(), replay.id());

            assertScore(matchId, 400, 600);
            assertLedgerCount(matchId, 5);

            pass("IDEMPOTENCY");

            match = change(
                    matches.get(matchId),
                    MatchAction.PAUSE
            );

            assertEquals(MatchStatus.PAUSED, match.status());
            assertFalse(match.clockRunning());

            long pausedElapsed = match.elapsedMillis();

            assertEquals(
                    pausedElapsed,
                    matches.get(matchId).elapsedMillis()
            );

            pass("PAUSE");

            match = change(match, MatchAction.RESUME);

            assertEquals(MatchStatus.RUNNING, match.status());
            assertTrue(match.clockRunning());

            assertTrue(
                    match.elapsedMillis() >= pausedElapsed
            );

            assertScore(matchId, 400, 600);

            pass("RESUME");

            match = change(match, MatchAction.FINISH);

            assertEquals(MatchStatus.FINISHED, match.status());
            assertFalse(match.clockRunning());

            assertEquals(
                    MatchFinishReason.MANUAL,
                    match.finishReason()
            );

            pass("FINISH");

            var result = competition.getResult(matchId);

            assertEquals(
                    MatchOutcome.BLUE_WIN,
                    result.outcome()
            );

            assertEquals(400, result.redFinalScore());
            assertEquals(600, result.blueFinalScore());
            assertEquals(5L, result.totalTransactions());

            assertEquals(
                    MatchFinishReason.MANUAL,
                    result.finishReason()
            );

            pass("FINAL RESULT BLUE_WIN 400-600");

            assertTrue(
                    competition.getScore(matchId).frozen()
            );

            assertLedgerCount(matchId, 5);

            pass("SCORE FROZEN");

            lifecycle.releaseArena(
                    matchId,
                    match.revision(),
                    "Isolated integration test release"
            );

            match = matches.get(matchId);

            assertFalse(match.arenaReserved());

            pass("ARENA RELEASE");

            match = change(match, MatchAction.REVIEW);

            assertEquals(MatchStatus.REVIEWED, match.status());

            assertScore(matchId, 400, 600);

            pass("REVIEW");

            em.flush();

            System.out.println(
                    "COMPETITION LIFECYCLE SCORING E2E: PASS"
            );

        } finally {
            SecurityContextHolder.clearContext();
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