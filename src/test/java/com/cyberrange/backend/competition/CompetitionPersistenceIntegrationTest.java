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
@Transactional
class CompetitionPersistenceIntegrationTest {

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

    @Test
    void verifyRecovery() {
        verifyDatabase();

        Long matchId = startMatch(3600L).id();

        competition.applyEvent(
                matchId,
                ruleId(matchId, "BLUE_INCIDENT_DETECTED"),
                createEvent("BLUE_INCIDENT_DETECTED")
        );

        lifecycle.persistClockCheckpoint(matchId);

        em.flush();

        Long persistedElapsed = jdbc.queryForObject(
                """
                SELECT elapsed_millis
                FROM match_clock_checkpoints
                WHERE match_id = ?
                """,
                Long.class,
                matchId
        );

        assertNotNull(persistedElapsed);

        recovery.run(
                new org.springframework.boot.DefaultApplicationArguments(
                        new String[0]
                )
        );

        em.flush();
        em.clear();

        var recovered = matches.get(matchId);

        assertEquals(MatchStatus.PAUSED, recovered.status());
        assertFalse(recovered.clockRunning());

        assertEquals(
                persistedElapsed.longValue(),
                recovered.elapsedMillis()
        );

        assertScore(matchId, 450, 550);
        assertLedgerCount(matchId, 1);

        assertEquals(
                0L,
                jdbc.queryForObject(
                        "SELECT COUNT(*) FROM match_clock_checkpoints WHERE match_id = ?",
                        Long.class,
                        matchId
                )
        );

        pass("IT11 RECOVERY SERVICE");
    }

    @Test
    void verifyTimeExpiration() throws Exception {
        Long matchId = startMatch(2L).id();

        // Scheduler is disabled for deterministic execution.
        Thread.sleep(2200L);

        lifecycle.expireIfDue(matchId);

        em.flush();
        em.clear();

        var match = matches.get(matchId);

        assertEquals(MatchStatus.FINISHED, match.status());

        assertEquals(
                MatchFinishReason.TIME_EXPIRED,
                match.finishReason()
        );

        assertEquals(2000L, match.elapsedMillis());

        var result = competition.getResult(matchId);

        assertEquals(MatchOutcome.DRAW, result.outcome());
        assertEquals(MatchFinishReason.TIME_EXPIRED, result.finishReason());

        assertEquals(500, result.redFinalScore());
        assertEquals(500, result.blueFinalScore());
        assertEquals(0L, result.totalTransactions());

        assertTrue(competition.getScore(matchId).frozen());

        pass("IT12 TIME EXPIRATION");
    }

    @Test
    void verifyCancellationBeforeStart() {
        var match = createMatch(3600L);

        match = change(match, MatchAction.PREPARE);

        match = change(match, MatchAction.CANCEL);

        assertEquals(MatchStatus.CANCELLED, match.status());

        assertEquals(
                MatchFinishReason.CANCELLED,
                match.finishReason()
        );

        Long matchId = match.id();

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
                    )
            );
        }

        lifecycle.releaseArena(
                matchId,
                match.revision(),
                "Cancellation acceptance release"
        );

        assertFalse(matches.get(matchId).arenaReserved());

        pass("IT13 CANCELLATION BEFORE START");
    }

    @Test
    void rejectCancellationAfterStart() {
        var match = startMatch(3600L);

        assertThrows(
                BusinessException.class,
                () -> change(
                        matches.get(match.id()),
                        MatchAction.CANCEL
                )
        );

        assertEquals(
                MatchStatus.RUNNING,
                matches.get(match.id()).status()
        );

        assertScore(match.id(), 500, 500);

        pass("IT13 CANCELLATION AFTER START REJECTED");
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