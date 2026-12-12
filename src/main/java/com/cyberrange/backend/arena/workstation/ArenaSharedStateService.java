package com.cyberrange.backend.arena.workstation;

import com.cyberrange.backend.arena.repository.ArenaSessionRepository;
import com.cyberrange.backend.arena.service.ArenaMatchIntegrationService;
import com.cyberrange.backend.arena.service.ArenaReadinessGuard;
import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;
import com.cyberrange.backend.match.service.MatchAuthorizationService;
import com.cyberrange.backend.match.service.MatchClockService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.UUID;

@Service
public class ArenaSharedStateService {

    private final ArenaSharedStateRepository states;
    private final ArenaSessionRepository sessions;
    private final MatchRepository matches;
    private final MatchAuthorizationService authorization;
    private final ArenaMatchIntegrationService integration;
    private final ArenaReadinessGuard readiness;
    private final MatchClockService clock;

    public ArenaSharedStateService(
            ArenaSharedStateRepository states,
            ArenaSessionRepository sessions,
            MatchRepository matches,
            MatchAuthorizationService authorization,
            ArenaMatchIntegrationService integration,
            ArenaReadinessGuard readiness,
            MatchClockService clock
    ) {
        this.states = states;
        this.sessions = sessions;
        this.matches = matches;
        this.authorization = authorization;
        this.integration = integration;
        this.readiness = readiness;
        this.clock = clock;
    }

    @Transactional
    public ArenaSharedStateRepository.Snapshot initialize(
            Long matchId
    ) {
        authorization.requireManager();

        Match match = lockMatch(matchId);

        authorization.requireMatchAccess(
                match.getExercise().getId());

        requireRunning(match);
        readiness.requireReady(matchId);

        UUID sessionId = requireSession(matchId);

        states.initialize(sessionId);

        return requireState(sessionId);
    }

    @Transactional(readOnly = true)
    public ArenaSharedStateRepository.Snapshot get(
            Long matchId
    ) {
        authorization.requireCurrentUser();

        Match match = matches.findById(matchId)
                .orElseThrow(() ->
                        new BusinessException("Match not found"));

        requireSupported(match);
        String side = requireSide(match);

        return visibleState(
                requireState(requireSession(matchId)),
                side);
    }

    @Transactional
    public ArenaSharedStateRepository.Snapshot execute(
            Long matchId,
            ArenaStudentActionRequest request
    ) {
        authorization.requireCurrentUser();

        Match match = lockMatch(matchId);

        String side = requireSide(match);

        if (!"RED".equals(side) && !"BLUE".equals(side)) {
            throw new AccessDeniedException(
                    "Assigned participant required");
        }

        requireRunning(match);
        readiness.requireReady(matchId);

        UUID sessionId = requireSession(matchId);

        var current = requireState(sessionId);

        if (request.expectedRevision() == null
                || current.revision() != request.expectedRevision()) {
            throw new BusinessException(
                    "State changed. Refresh workstation.");
        }

        if (!(current.state() instanceof ObjectNode original)) {
            throw new BusinessException(
                    "Invalid workstation state");
        }

        ObjectNode next = original.deepCopy();

        if (!next.path("simulated").asBoolean(false)
                || next.path("schemaVersion").asInt(-1) != 1) {
            throw new BusinessException(
                    "Unsupported workstation state");
        }

        switch (request.action()) {

            case "SAVE_CONFIGURATION" -> {
                requireBlue(side);

                JsonNode submitted;

                try {
                    submitted = JsonMapper.builder()
                            .build()
                            .readTree(request.value());
                } catch (Exception exception) {
                    throw new BusinessException(
                            "Invalid configuration JSON");
                }

                if (submitted == null
                        || !submitted.isObject()
                        || submitted.size() != 3) {
                    throw new BusinessException(
                            "Invalid configuration structure");
                }

                String[] fields = {
                        "auditLogging",
                        "documentReview",
                        "backupVerification"
                };

                for (String field : fields) {
                    JsonNode value = submitted.get(field);

                    if (value == null || !value.isBoolean()) {
                        throw new BusinessException(
                                "Invalid configuration field: " + field);
                    }
                }

                ObjectNode policy =
                        requireObject(next, "securityPolicy");

                ObjectNode configuration =
                        requireObject(policy, "configuration");

                boolean changed = false;

                for (String field : fields) {
                    boolean value =
                            submitted.get(field).asBoolean();

                    if (!configuration.path(field).isBoolean()
                            || configuration.path(field).asBoolean() != value) {
                        changed = true;
                    }

                    configuration.put(field, value);
                }

                if (changed) {
                    policy.put("practicalVerified", false);
                    policy.put("practicalStatus", "UNVERIFIED");
                }
            }

            case "VALIDATE_CONFIGURATION" -> {
                requireBlue(side);

                if (!"CHECK".equals(request.value())) {
                    throw new BusinessException(
                            "Invalid validation request");
                }

                ObjectNode policy =
                        requireObject(next, "securityPolicy");

                ObjectNode configuration =
                        requireObject(policy, "configuration");

                boolean valid =
                        configuration.path("auditLogging")
                                .asBoolean(false)
                        && configuration.path("documentReview")
                                .asBoolean(false)
                        && configuration.path("backupVerification")
                                .asBoolean(false);

                policy.put("practicalVerified", valid);

                policy.put(
                        "practicalStatus",
                        valid ? "VERIFIED" : "NEEDS_CORRECTION");
            }

            case "RECORD_POLICY_REVIEW" -> {
                requireBlue(side);

                String value = request.value();

                if (!"COMPLIANT".equals(value)
                        && !"NEEDS_REVIEW".equals(value)) {
                    throw new BusinessException(
                            "Invalid policy classification");
                }

                ObjectNode policy =
                        requireObject(next, "securityPolicy");

                policy.put("reviewStatus", "REVIEWED");
                policy.put("baselineStatus", value);
            }

            case "RECORD_INVESTIGATION" -> {

                String value = request.value();

                if (!"NORMAL_ACTIVITY".equals(value)
                        && !"REQUIRES_REVIEW".equals(value)
                        && !"INSUFFICIENT_EVIDENCE".equals(value)) {
                    throw new BusinessException(
                            "Invalid investigation classification");
                }

                ObjectNode investigation =
                        requireObject(next, "investigation");

                investigation.put("status", "IN_PROGRESS");

                // Separate team observations.
                // These are not verified mission results.
                investigation.put(
                        "BLUE".equals(side)
                                ? "blueObservation"
                                : "redObservation",
                        value
                );
            }

            case "RECORD_RECOVERY_PLAN" -> {
                requireBlue(side);

                if (!"BASELINE_REVIEW".equals(request.value())
                        && !"SERVICE_VALIDATION".equals(request.value())) {
                    throw new BusinessException(
                            "Invalid recovery plan");
                }

                ObjectNode recovery =
                        requireObject(next, "recovery");

                recovery.put("status", "PLANNED");
                recovery.put("plan", request.value());
                recovery.put("verified", false);
            }

            default -> throw new BusinessException(
                    "Unsupported workstation action");
        }

        if (next.equals(original)) {
            return visibleState(current, side);
        }

        if (!states.update(
                sessionId,
                current.revision(),
                next
        )) {
            throw new BusinessException(
                    "Concurrent workstation update");
        }

        return visibleState(requireState(sessionId), side);
    }

    private ArenaSharedStateRepository.Snapshot visibleState(
            ArenaSharedStateRepository.Snapshot snapshot,
            String side
    ) {
        if ("ALL".equals(side)) {
            return snapshot;
        }

        if (!(snapshot.state() instanceof ObjectNode original)) {
            throw new BusinessException(
                    "Invalid workstation state");
        }

        ObjectNode visible = original.deepCopy();

        ObjectNode investigation =
                requireObject(visible, "investigation");

        if ("RED".equals(side)) {
            investigation.remove("blueObservation");

            ObjectNode policy =
                    requireObject(visible, "securityPolicy");

            policy.remove("reviewStatus");
            policy.remove("baselineStatus");
            policy.remove("practicalVerified");
            policy.remove("practicalStatus");

            ObjectNode recovery =
                    requireObject(visible, "recovery");

            recovery.remove("plan");
        } else if ("BLUE".equals(side)) {
            investigation.remove("redObservation");
        } else {
            throw new AccessDeniedException(
                    "Unsupported workstation participant");
        }

        return new ArenaSharedStateRepository.Snapshot(
                snapshot.sessionId(),
                visible,
                snapshot.revision());
    }

    private Match lockMatch(Long matchId) {

        Match match = matches.findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException("Match not found"));

        requireSupported(match);

        return match;
    }

    private void requireSupported(Match match) {

        if (!integration.supports(match)) {
            throw new BusinessException(
                    "Workstation is not enabled for this match");
        }
    }

    private void requireRunning(Match match) {

        if (match.isArchived()
                || match.getStatus() != MatchStatus.RUNNING
                || !match.isArenaReserved()
                || clock.isExpired(match, clock.nowFor(match))) {

            throw new BusinessException(
                    "Match does not accept workstation actions");
        }
    }

    private String requireSide(Match match) {

        String side = authorization.requireMatchAccess(
                match.getExercise().getId()
        ).name();

        if ("RED".equals(side) || "BLUE".equals(side)) {
            return side;
        }

        authorization.requireManager();

        return "ALL";
    }

    private UUID requireSession(Long matchId) {

        return sessions.findByMatchId(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Arena session not found"))
                .id();
    }

    private ArenaSharedStateRepository.Snapshot requireState(
            UUID sessionId
    ) {

        return states.find(sessionId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Workstation state not initialized"));
    }

    private void requireBlue(String side) {

        if (!"BLUE".equals(side)) {
            throw new AccessDeniedException(
                    "Blue Team participant required");
        }
    }

    private ObjectNode requireObject(
            ObjectNode parent,
            String field
    ) {

        JsonNode node = parent.get(field);

        if (!(node instanceof ObjectNode object)) {
            throw new BusinessException(
                    "Invalid workstation state section");
        }

        return object;
    }
}