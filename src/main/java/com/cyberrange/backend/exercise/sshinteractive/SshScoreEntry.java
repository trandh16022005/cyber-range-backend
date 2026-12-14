package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

record SshScoreEntry(

        UUID id,

        UUID sessionId,

        long actorId,

        SshAssessmentRuleType ruleType,

        int points,

        String deduplicationKey,

        UUID referenceId,

        int rubricVersion,

        String reason,

        Instant createdAt

) {

    SshScoreEntry {

        Objects.requireNonNull(id);
        Objects.requireNonNull(sessionId);
        Objects.requireNonNull(ruleType);
        Objects.requireNonNull(deduplicationKey);
        Objects.requireNonNull(reason);
        Objects.requireNonNull(createdAt);

        if (actorId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid actor identity"
            );
        }

        if (rubricVersion <= 0) {

            throw new IllegalArgumentException(
                    "Invalid rubric version"
            );
        }

        if (points < -1000 || points > 1000) {

            throw new IllegalArgumentException(
                    "Invalid score points"
            );
        }

        if (deduplicationKey.isBlank()
                || deduplicationKey.length() > 200) {

            throw new IllegalArgumentException(
                    "Invalid deduplication key"
            );
        }

        if (reason.isBlank()
                || reason.length() > 2000) {

            throw new IllegalArgumentException(
                    "Invalid score reason"
            );
        }
    }
}
