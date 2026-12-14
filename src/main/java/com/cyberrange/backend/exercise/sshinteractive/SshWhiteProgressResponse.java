package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.Objects;

/**
 * Read-only aggregate monitoring response.
 * All counts must be scoped to the same session and current roster.
 */
public record SshWhiteProgressResponse(

        SshInteractiveSessionResponse session,

        SshWhiteParticipantSummary participants,

        SshWhiteRedProgress redProgress,

        SshWhiteBlueProgress blueProgress,

        SshWhiteAssessmentSummary assessment,

        Instant observedAt,

        boolean readOnly,

        boolean simulated

) {

    public SshWhiteProgressResponse {

        Objects.requireNonNull(session, "session");

        Objects.requireNonNull(participants, "participants");

        Objects.requireNonNull(redProgress, "redProgress");

        Objects.requireNonNull(blueProgress, "blueProgress");

        Objects.requireNonNull(assessment, "assessment");

        Objects.requireNonNull(observedAt, "observedAt");

        if (!"WHITE".equals(session.accessRole())) {

            throw new IllegalArgumentException(
                    "WHITE workspace role required"
            );
        }

        if ("CANCELLED".equals(session.status())) {

            throw new IllegalArgumentException(
                    "Cancelled workspace is unavailable"
            );
        }

        if (!readOnly || !simulated || !session.simulated()) {

            throw new IllegalArgumentException(
                    "Expected a read-only simulated workspace"
            );
        }

        long eligible = Math.addExact(
                participants.redParticipants(),
                participants.blueParticipants()
        );

        if (assessment.eligibleParticipants() != eligible) {

            throw new IllegalArgumentException(
                    "Assessment participant scope mismatch"
            );
        }

        if (assessment.available()
                != "FINISHED".equals(session.status())) {

            throw new IllegalArgumentException(
                    "Assessment availability mismatch"
            );
        }

        if (blueProgress.participantsWithInvestigations()
                    > participants.blueParticipants()
                || blueProgress.participantsWithDecisions()
                    > participants.blueParticipants()) {

            throw new IllegalArgumentException(
                    "BLUE participant scope mismatch"
            );
        }

        if (assessment.provisionalResults()
                    > participants.blueParticipants()) {

            throw new IllegalArgumentException(
                    "BLUE assessment count exceeds roster"
            );
        }

        long redResults = Math.addExact(
                assessment.pendingReviewResults(),
                Math.addExact(
                        assessment.readyResults(),
                        assessment.finalizedResults()
                )
        );

        if (redResults > participants.redParticipants()) {

            throw new IllegalArgumentException(
                    "RED assessment count exceeds roster"
            );
        }
    }
}
