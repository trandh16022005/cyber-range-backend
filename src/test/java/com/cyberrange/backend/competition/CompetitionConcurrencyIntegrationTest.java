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
        "spring.datasource.url=jdbc:postgresql://127.0.0.1:5432/cyber_range_competition_final_check?currentSchema=public",
        "spring.datasource.username=postgres",
        "spring.datasource.password=${COMPETITION_TEST_DB_PASSWORD}",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.sql.init.mode=never",
        "spring.flyway.enabled=false",
        "spring.liquibase.enabled=false",
        "cyber.range.runtime.active=false",
        "cyber-range.match.scheduler.enabled=false",
        "app.jwt.secret=${COMPETITION_TEST_JWT_SECRET}"
    }
)
class CompetitionConcurrencyIntegrationTest {

    private static final long EXERCISE_ID = 5L;

    private static final String EXPECTED_DATABASE =
            "cyber_range_competition_final_check";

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

    @Autowired
    private org.springframework.transaction.PlatformTransactionManager transactionManager;

    @Autowired
    private MatchRecoveryService recovery;

    private void verifyDatabase() {
        assertEquals(
                EXPECTED_DATABASE,
                jdbc.queryForObject(
                        "SELECT current_database()",
                        String.class
                )
        );
    }

    private <T> T tx(java.util.function.Supplier<T> work) {
        var template =
                new org.springframework.transaction.support.TransactionTemplate(
                        transactionManager
                );

        return template.execute(status -> work.get());
    }

    private void authenticate(long userId, String role) {
        Jwt jwt = Jwt.withTokenValue("integration-test")
                .header("alg", "HS256")
                .subject(Long.toString(userId))
                .claim("role", role)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(
                        jwt,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + role
                                )
                        )
                )
        );
    }

    private MatchResponse createMatch(long duration) {
        verifyDatabase();

        assertEquals(
                0L,
                jdbc.queryForObject(
                        "SELECT COUNT(*) FROM matches",
                        Long.class
                )
        );

        authenticateTestManager();

        return matches.create(
                new CreateMatchRequest(
                        EXERCISE_ID,
                        MatchDurationMode.FIXED,
                        duration
                )
        );
    }

    private MatchResponse startMatch(long duration) {
        var match = createMatch(duration);

        match = change(match, MatchAction.PREPARE);

        lifecycle.markReady(
                match.id(),
                match.revision(),
                "Final acceptance readiness"
        );

        return change(
                matches.get(match.id()),
                MatchAction.START
        );
    }

    @org.junit.jupiter.api.AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    private ScoreTransactionResponse worker(
            Long matchId,
            Long ruleId,
            Long eventId,
            java.util.concurrent.CyclicBarrier barrier
    ) throws Exception {
        authenticateTestManager();

        try {
            barrier.await(
                    15,
                    java.util.concurrent.TimeUnit.SECONDS
            );

            return competition.applyEvent(
                    matchId, ruleId, eventId
            );
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void verifyConcurrentTransactionsAndCommit() throws Exception {
        verifyDatabase();

        // Setup is committed before worker threads start.
        Long matchId = tx(() -> startMatch(3600L).id());

        Long redRule = ruleId(
                matchId, "RED_OBJECTIVE_COMPLETED"
        );

        Long blueRule = ruleId(
                matchId, "BLUE_INCIDENT_DETECTED"
        );

        Long redEvent = tx(() ->
                createEvent("RED_OBJECTIVE_COMPLETED")
        );

        Long blueEvent = tx(() ->
                createEvent("BLUE_INCIDENT_DETECTED")
        );

        var pool =
                java.util.concurrent.Executors.newFixedThreadPool(2);

        try {
            var barrier =
                    new java.util.concurrent.CyclicBarrier(2);

            var red = pool.submit(() ->
                    worker(matchId, redRule, redEvent, barrier)
            );

            var blue = pool.submit(() ->
                    worker(matchId, blueRule, blueEvent, barrier)
            );

            var a = red.get(
                    30, java.util.concurrent.TimeUnit.SECONDS
            );

            var b = blue.get(
                    30, java.util.concurrent.TimeUnit.SECONDS
            );

            assertFalse(a.replayed());
            assertFalse(b.replayed());

            assertEquals(
                    java.util.Set.of(1L, 2L),
                    java.util.Set.of(
                            a.sequenceNumber(),
                            b.sequenceNumber()
                    )
            );

            assertScore(matchId, 500, 500);

            assertEquals(
                    2L,
                    jdbc.queryForObject(
                            "SELECT COUNT(*) FROM match_score_ledger WHERE match_id = ?",
                            Long.class,
                            matchId
                    )
            );

            Long duplicateEvent = tx(() ->
                    createEvent("RED_OBJECTIVE_COMPLETED")
            );

            var duplicateBarrier =
                    new java.util.concurrent.CyclicBarrier(2);

            var first = pool.submit(() ->
                    worker(
                            matchId,
                            redRule,
                            duplicateEvent,
                            duplicateBarrier
                    )
            );

            var second = pool.submit(() ->
                    worker(
                            matchId,
                            redRule,
                            duplicateEvent,
                            duplicateBarrier
                    )
            );

            var x = first.get(
                    30, java.util.concurrent.TimeUnit.SECONDS
            );

            var y = second.get(
                    30, java.util.concurrent.TimeUnit.SECONDS
            );

            assertEquals(x.id(), y.id());
            assertNotEquals(x.replayed(), y.replayed());

            assertScore(matchId, 550, 450);

            assertEquals(
                    3L,
                    jdbc.queryForObject(
                            "SELECT COUNT(*) FROM match_score_ledger WHERE match_id = ?",
                            Long.class,
                            matchId
                    )
            );

            pass("IT09 CONCURRENT TRANSACTIONS");

        } finally {
            pool.shutdownNow();

            assertTrue(
                    pool.awaitTermination(
                            30,
                            java.util.concurrent.TimeUnit.SECONDS
                    )
            );
        }

        // Finalization commits through the application service.
        change(matches.get(matchId), MatchAction.FINISH);

        // Independent transaction reads committed state.
        tx(() -> {
            assertScore(matchId, 550, 450);

            var result = competition.getResult(matchId);

            assertEquals(MatchOutcome.RED_WIN, result.outcome());
            assertEquals(550, result.redFinalScore());
            assertEquals(450, result.blueFinalScore());
            assertEquals(3L, result.totalTransactions());

            assertTrue(competition.getScore(matchId).frozen());

            return null;
        });

        assertEquals(
                1L,
                jdbc.queryForObject(
                        "SELECT COUNT(*) FROM match_results WHERE match_id = ?",
                        Long.class,
                        matchId
                )
        );

        pass("IT10 COMMIT AND PERSISTENCE");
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