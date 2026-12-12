package com.cyberrange.backend.competition.mission.service;

import com.cyberrange.backend.arena.repository.ArenaSessionRepository;
import com.cyberrange.backend.arena.service.ArenaMatchIntegrationService;
import com.cyberrange.backend.arena.service.ArenaReadinessGuard;
import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.competition.mission.dto.*;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.match.service.MatchAuthorizationService;
import com.cyberrange.backend.match.service.MatchClockService;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.*;

@Service
public class MissionApplicationService {

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final MatchRepository matches;
    private final ArenaSessionRepository sessions;
    private final MatchAuthorizationService authorization;
    private final ArenaMatchIntegrationService integration;
    private final ArenaReadinessGuard readiness;
    private final MatchClockService clock;
    private final MissionDatasetGenerator generator;
    private final MissionValidationEngine validator;

    public MissionApplicationService(
            JdbcClient jdbc,
            JsonMapper json,
            MatchRepository matches,
            ArenaSessionRepository sessions,
            MatchAuthorizationService authorization,
            ArenaMatchIntegrationService integration,
            ArenaReadinessGuard readiness,
            MatchClockService clock,
            MissionDatasetGenerator generator,
            MissionValidationEngine validator
    ) {
        this.jdbc = jdbc;
        this.json = json;
        this.matches = matches;
        this.sessions = sessions;
        this.authorization = authorization;
        this.integration = integration;
        this.readiness = readiness;
        this.clock = clock;
        this.generator = generator;
        this.validator = validator;
    }

    // ==============================================
    // INITIALIZE
    // ==============================================

    @Transactional
    public Map<String, Object> initialize(Long matchId) {

        authorization.requireManager();

        Match match = lockMatch(matchId);

        requireRunning(match);

        readiness.requireReady(matchId);

        var session = sessions.findByMatchIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Arena session not found"));

        Long scenarioId =
                match.getExercise().getScenario().getId();

        var definitions = jdbc.sql("""
                SELECT *
                FROM public.competition_missions
                WHERE scenario_id = :scenarioId
                  AND enabled = TRUE
                ORDER BY side, sequence_order
                """)
                .param("scenarioId", scenarioId)
                .query()
                .listOfRows();

        if (definitions.isEmpty()) {
            throw new BusinessException(
                    "No mission definitions available");
        }

        int created = 0;

        for (var definition : definitions) {

            long missionId =
                    ((Number) definition.get("id"))
                            .longValue();

            String code =
                    definition.get("mission_code").toString();

            String side =
                    definition.get("side").toString();

            var inserted = jdbc.sql("""
                    INSERT INTO public.match_missions (
                        match_id,
                        mission_id,
                        mission_code,
                        side,
                        definition
                    )
                    VALUES (
                        :matchId,
                        :missionId,
                        :code,
                        :side,
                        CAST(:definition AS jsonb)
                    )
                    ON CONFLICT (match_id, mission_id)
                    DO NOTHING
                    RETURNING id
                    """)
                    .param("matchId", matchId)
                    .param("missionId", missionId)
                    .param("code", code)
                    .param("side", side)
                    .param("definition", encode(definition))
                    .query(Long.class)
                    .optional();

            if (inserted.isEmpty()) {
                continue;
            }

            long instanceId = inserted.get();

            var generated = generator.generate(
                    matchId,
                    session.id(),
                    code
            );

            jdbc.sql("""
                    INSERT INTO
                        public.match_mission_datasets (
                            match_mission_id,
                            dataset,
                            validation_data
                        )
                    VALUES (
                        :id,
                        CAST(:dataset AS jsonb),
                        CAST(:validation AS jsonb)
                    )
                    """)
                    .param("id", instanceId)
                    .param("dataset",
                            encode(generated.dataset()))
                    .param("validation",
                            encode(generated.validationData()))
                    .update();

            jdbc.sql("""
                    INSERT INTO
                        public.match_mission_progress (
                            match_mission_id,
                            status
                        )
                    VALUES (:id, 'LOCKED')
                    """)
                    .param("id", instanceId)
                    .update();

            created++;
        }

        refreshAvailability(matchId);

        return Map.of(
                "matchId", matchId,
                "created", created,
                "total", definitions.size()
        );
    }

    // ==============================================
    // LIST MISSIONS
    // ==============================================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(Long matchId) {

        Match match = requireMatch(matchId);

        String side = requireSide(match);

        var rows = jdbc.sql("""
                SELECT
                    mm.id,
                    mm.mission_code,
                    mm.side,
                    mm.definition::text AS definition,
                    mp.status,
                    mp.revision,
                    mp.started_at,
                    mp.completed_at
                FROM public.match_missions mm
                JOIN public.match_mission_progress mp
                  ON mp.match_mission_id = mm.id
                WHERE mm.match_id = :matchId
                  AND (
                      :side = 'ALL'
                      OR mm.side = :side
                  )
                ORDER BY
                    mm.side,
                    (mm.definition->>'sequence_order')::int
                """)
                .param("matchId", matchId)
                .param("side", side)
                .query()
                .listOfRows();

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (var row : rows) {

            Map<String, Object> item =
                    new LinkedHashMap<>(row);

            item.put(
                    "definition",
                    decode(row.get("definition").toString())
            );

            result.add(item);
        }

        return result;
    }

    // ==============================================
    // GET DATASET
    // ==============================================

    @Transactional(readOnly = true)
    public JsonNode dataset(
            Long matchId,
            Long missionId
    ) {

        Match match = requireMatch(matchId);

        var mission = requireMission(
                matchId, missionId);

        requireMissionAccess(match, mission);

        if ("LOCKED".equals(mission.get("status"))) {
            throw new BusinessException(
                    "Mission is locked");
        }

        String dataset = jdbc.sql("""
                SELECT dataset::text
                FROM public.match_mission_datasets
                WHERE match_mission_id = :id
                """)
                .param("id", missionId)
                .query(String.class)
                .single();

        return decode(dataset);
    }

    // ==============================================
    // START MISSION
    // ==============================================

    @Transactional
    public Map<String, Object> start(
            Long matchId,
            Long missionId
    ) {

        Match match = lockMatch(matchId);

        requireRunning(match);

        readiness.requireReady(matchId);

        var mission = requireMission(
                matchId, missionId);

        requireParticipant(match, mission);

        String status = mission.get("status").toString();

        if ("IN_PROGRESS".equals(status)) {
            return Map.of(
                    "missionId", missionId,
                    "status", status
            );
        }

        int updated = jdbc.sql("""
                UPDATE public.match_mission_progress
                SET status = 'IN_PROGRESS',
                    started_at = COALESCE(started_at, NOW()),
                    revision = revision + 1,
                    updated_at = NOW()
                WHERE match_mission_id = :id
                  AND status = 'AVAILABLE'
                """)
                .param("id", missionId)
                .update();

        if (updated != 1) {
            throw new BusinessException(
                    "Mission cannot be started");
        }

        return Map.of(
                "missionId", missionId,
                "status", "IN_PROGRESS"
        );
    }

    // ==============================================
    // SUBMIT ANSWER
    // ==============================================

    @Transactional
    public MissionValidationResult submit(
            Long matchId,
            Long missionId,
            MissionAnswerRequest answer
    ) {

        var actor = authorization.requireCurrentUser();

        Match match = lockMatch(matchId);

        requireRunning(match);

        readiness.requireReady(matchId);

        var mission = requireMission(
                matchId, missionId);

        requireParticipant(match, mission);

        if (!"IN_PROGRESS".equals(
                mission.get("status"))) {

            throw new BusinessException(
                    "Mission is not in progress");
        }

        requirePracticalCompletion(matchId, mission);

        String expected = jdbc.sql("""
                SELECT validation_data::text
                FROM public.match_mission_datasets
                WHERE match_mission_id = :id
                """)
                .param("id", missionId)
                .query(String.class)
                .single();

        MissionValidationResult result =
                validator.validate(
                        answer,
                        decode(expected)
                );

        jdbc.sql("""
                INSERT INTO
                    public.match_mission_attempts (
                        match_mission_id,
                        submitted_by,
                        answer,
                        validation_result,
                        status
                    )
                VALUES (
                    :missionId,
                    :userId,
                    CAST(:answer AS jsonb),
                    CAST(:result AS jsonb),
                    :status
                )
                """)
                .param("missionId", missionId)
                .param("userId", actor.getId())
                .param("answer", encode(answer))
                .param("result", encode(result))
                .param("status",
                        result.accepted()
                                ? "VALIDATED"
                                : "REJECTED")
                .update();

        if (result.accepted()) {

            jdbc.sql("""
                    UPDATE public.match_mission_progress
                    SET status = 'SUBMITTED',
                        revision = revision + 1,
                        updated_at = NOW()
                    WHERE match_mission_id = :id
                      AND status = 'IN_PROGRESS'
                    """)
                    .param("id", missionId)
                    .update();
        }

        return result;
    }

    // ==============================================
    // DEPENDENCY RESOLUTION
    // ==============================================

    private void requirePracticalCompletion(
            Long matchId,
            Map<String, Object> mission
    ) {
        if (!"BLUE".equals(mission.get("side"))
                || !"B08".equals(mission.get("mission_code"))) {
            return;
        }

        var session = sessions.findByMatchId(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Arena session not found"));

        var persisted = jdbc.sql("""
                SELECT state::text
                FROM public.arena_shared_states
                WHERE session_id = :sessionId
                """)
                .param("sessionId", session.id())
                .query(String.class)
                .optional();

        if (persisted.isEmpty()) {
            throw new BusinessException(
                    "Initialize the security workstation first");
        }

        JsonNode state = decode(persisted.get());

        JsonNode policy = state.path("securityPolicy");

        JsonNode configuration =
                policy.path("configuration");

        boolean valid =
                state.path("simulated").asBoolean(false)
                && state.path("schemaVersion").asInt(-1) == 1
                && policy.path("practicalVerified").asBoolean(false)
                && "VERIFIED".equals(
                        policy.path("practicalStatus").asText())
                && configuration.path("auditLogging").isBoolean()
                && configuration.path("auditLogging").asBoolean(false)
                && configuration.path("documentReview").isBoolean()
                && configuration.path("documentReview").asBoolean(false)
                && configuration.path("backupVerification").isBoolean()
                && configuration.path("backupVerification").asBoolean(false);

        if (!valid) {
            throw new BusinessException(
                    "Complete and validate the Enterprise "
                    + "Configuration Integrity challenge "
                    + "before submitting this mission");
        }
    }

    private void refreshAvailability(Long matchId) {

        jdbc.sql("""
                UPDATE public.match_mission_progress p
                SET status = 'AVAILABLE',
                    revision = revision + 1,
                    updated_at = NOW()
                FROM public.match_missions mm
                WHERE p.match_mission_id = mm.id
                  AND mm.match_id = :matchId
                  AND p.status = 'LOCKED'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM
                        public.competition_mission_dependencies d
                      WHERE d.mission_id = mm.mission_id
                        AND NOT EXISTS (
                            SELECT 1
                            FROM public.match_missions pm
                            JOIN
                              public.match_mission_progress pp
                              ON pp.match_mission_id = pm.id
                            WHERE pm.match_id = mm.match_id
                              AND pm.mission_id =
                                  d.prerequisite_id
                              AND pp.status = 'COMPLETED'
                        )
                  )
                """)
                .param("matchId", matchId)
                .update();
    }

    // ==============================================
    // AUTHORIZATION AND STATE GUARDS
    // ==============================================

    private Match requireMatch(Long matchId) {

        Match match = matches.findById(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Match not found"));

        requireSupported(match);

        return match;
    }

    private Match lockMatch(Long matchId) {

        Match match = matches.findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Match not found"));

        requireSupported(match);

        return match;
    }

    private void requireSupported(Match match) {

        if (!integration.supports(match)) {

            throw new BusinessException(
                    "Mission engine is not enabled "
                    + "for this match");
        }
    }

    private void requireRunning(Match match) {

        if (match.isArchived()
                || match.getStatus() != MatchStatus.RUNNING
                || !match.isArenaReserved()
                || clock.isExpired(
                        match,
                        clock.nowFor(match))) {

            throw new BusinessException(
                    "Match does not accept mission actions");
        }
    }

    private String requireSide(Match match) {

        authorization.requireCurrentUser();

        String side = authorization.requireMatchAccess(
                match.getExercise().getId()
        ).name();

        if ("RED".equals(side) || "BLUE".equals(side)) {
            return side;
        }

        authorization.requireManager();

        return "ALL";
    }

    private Map<String, Object> requireMission(
            Long matchId,
            Long missionId
    ) {

        return jdbc.sql("""
                SELECT
                    mm.id,
                    mm.side,
                    mm.mission_code,
                    mp.status
                FROM public.match_missions mm
                JOIN public.match_mission_progress mp
                  ON mp.match_mission_id = mm.id
                WHERE mm.match_id = :matchId
                  AND mm.id = :missionId
                """)
                .param("matchId", matchId)
                .param("missionId", missionId)
                .query()
                .listOfRows()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new BusinessException(
                                "Mission not found"));
    }

    private void requireMissionAccess(
            Match match,
            Map<String, Object> mission
    ) {

        String side = requireSide(match);

        if (!"ALL".equals(side)
                && !side.equals(mission.get("side"))) {

            throw new AccessDeniedException(
                    "Mission belongs to another team");
        }
    }

    private void requireParticipant(
            Match match,
            Map<String, Object> mission
    ) {

        String side = requireSide(match);

        if ("ALL".equals(side)
                || !side.equals(mission.get("side"))) {

            throw new AccessDeniedException(
                    "Assigned team participant required");
        }
    }

    // ==============================================
    // JSON HELPERS
    // ==============================================

    private String encode(Object value) {

        try {
            return json.writeValueAsString(value);
        } catch (Exception error) {

            throw new IllegalStateException(
                    "Mission JSON serialization failed",
                    error
            );
        }
    }

    private JsonNode decode(String value) {

        try {
            return json.readTree(value);
        } catch (Exception error) {

            throw new IllegalStateException(
                    "Mission JSON parsing failed",
                    error
            );
        }
    }
}