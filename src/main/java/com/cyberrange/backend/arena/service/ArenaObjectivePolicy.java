package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.common.exception.BusinessException;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ArenaObjectivePolicy {

    private static final Set<String> INCIDENT_TYPES =
            Set.of(
                    "ARENA_AUTHENTICATION",
                    "ARENA_ACCOUNT_ACTIVITY",
                    "ARENA_CONFIGURATION_AUDIT",
                    "ARENA_SERVICE_HEALTH",
                    "ARENA_SECURITY_ALERT"
            );

    private static final Set<String> IDENTITY_TYPES =
            Set.of(
                    "ARENA_AUTHENTICATION",
                    "ARENA_ACCOUNT_ACTIVITY",
                    "ARENA_CONFIGURATION_AUDIT"
            );

    public void validate(
            String ruleCode,
            String eventType
    ) {
        if (ruleCode == null || eventType == null) {
            throw new BusinessException(
                    "Objective evidence is incomplete");
        }

        boolean compatible = switch (ruleCode) {

            case "BLUE_INCIDENT_DETECTED",
                 "BLUE_INCIDENT_ANALYZED" ->
                    INCIDENT_TYPES.contains(eventType);

            case "BLUE_INCIDENT_CONTAINED" ->
                    IDENTITY_TYPES.contains(eventType);

            case "BLUE_SERVICE_RECOVERED" ->
                    "ARENA_SERVICE_HEALTH".equals(eventType);

            case "BLUE_FINAL_OBJECTIVE",
                 "RED_OBJECTIVE_COMPLETED",
                 "RED_CHALLENGE_COMPLETED",
                 "RED_MISSION_COMPLETED",
                 "RED_FINAL_OBJECTIVE" ->
                    INCIDENT_TYPES.contains(eventType);

            default -> false;
        };

        if (!compatible) {
            throw new BusinessException(
                    "Evidence type is incompatible with objective");
        }
    }
}
