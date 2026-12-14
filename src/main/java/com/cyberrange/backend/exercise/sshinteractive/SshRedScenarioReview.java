package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record SshRedScenarioReview(

        UUID id,

        UUID sessionId,

        long actorId,

        String caseCode,

        SshRedReviewStatus status,

        String findings,

        String recommendation,

        long revision,

        Instant createdAt,

        Instant updatedAt,

        Instant submittedAt

) {

    public SshRedScenarioReview {

        Objects.requireNonNull(id);
        Objects.requireNonNull(sessionId);
        Objects.requireNonNull(caseCode);
        Objects.requireNonNull(status);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);

        if (actorId <= 0 || revision < 0) {

            throw new IllegalArgumentException(
                    "Invalid review identity or revision"
            );
        }

        if (!caseCode.matches("SSH-0[1-6]")) {

            throw new IllegalArgumentException(
                    "Invalid case code"
            );
        }

        validateText(findings);

        validateText(recommendation);

        if (updatedAt.isBefore(createdAt)) {

            throw new IllegalArgumentException(
                    "Invalid review timestamp"
            );
        }

        boolean submitted =
                status == SshRedReviewStatus.SUBMITTED
                || status == SshRedReviewStatus.REVIEWED;

        if (submitted != (submittedAt != null)) {

            throw new IllegalArgumentException(
                    "Invalid submission state"
            );
        }

        if (submitted) {

            if (findings == null
                    || recommendation == null
                    || submittedAt.isBefore(createdAt)
                    || submittedAt.isAfter(updatedAt)) {

                throw new IllegalArgumentException(
                        "Incomplete submitted review"
                );
            }
        }
    }

    private static void validateText(String value) {

        if (value != null
                && (value.isBlank()
                    || value.length() > 4000)) {

            throw new IllegalArgumentException(
                    "Invalid review text"
            );
        }
    }
}
