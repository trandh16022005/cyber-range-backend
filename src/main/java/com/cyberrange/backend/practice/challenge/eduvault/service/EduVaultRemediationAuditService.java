package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.model.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class EduVaultRemediationAuditService {

    private static final int MAX_AUDIT_ENTRIES = 10000;

    private final EduVaultRemediationEngine engine =
            new EduVaultRemediationEngine();

    public List<EduVaultRemediationAudit> recordChanges(
            List<EduVaultRemediationAudit> existing,
            List<EduVaultRemediationState> before,
            List<EduVaultRemediationState> after,
            String operation
    ) {

        Objects.requireNonNull(existing);

        engine.validateStates(before);
        engine.validateStates(after);

        if (operation == null || !java.util.Set.of(
                "APPLY", "REVERT", "VALIDATE", "RESET"
        ).contains(operation)) {
            throw new IllegalArgumentException(
                    "Invalid audit operation."
            );
        }

        var updated =
                new ArrayList<EduVaultRemediationAudit>(existing);

        Instant now = Instant.now();

        for (var current : after) {

            var previous = engine.requireState(
                    before,
                    current.actionCode()
            );

            if (previous.equals(current)) {
                continue;
            }

            updated.add(
                    new EduVaultRemediationAudit(
                            UUID.randomUUID().toString(),
                            current.missionNumber(),
                            current.actionCode(),
                            operation,
                            previous.status(),
                            current.status(),
                            now
                    )
            );
        }

        if (updated.size() > MAX_AUDIT_ENTRIES) {
            throw new IllegalStateException(
                    "Audit entry limit exceeded."
            );
        }

        return List.copyOf(updated);
    }

    public List<EduVaultRemediationAudit> findByMission(
            List<EduVaultRemediationAudit> entries,
            int missionNumber
    ) {

        Objects.requireNonNull(entries);

        if (missionNumber < 1 || missionNumber > 3) {
            throw new IllegalArgumentException(
                    "Invalid mission number."
            );
        }

        return entries.stream()
                .filter(entry ->
                        entry.missionNumber() == missionNumber
                )
                .toList();
    }

    public long countByMission(
            List<EduVaultRemediationAudit> entries,
            int missionNumber
    ) {

        return findByMission(
                entries,
                missionNumber
        ).size();
    }
}