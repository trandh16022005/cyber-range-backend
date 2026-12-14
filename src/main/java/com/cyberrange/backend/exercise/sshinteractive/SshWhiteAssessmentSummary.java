package com.cyberrange.backend.exercise.sshinteractive;

/**
 * Stored assessment status counts only.
 * No individual scores, answer labels or reviewer comments.
 */
public record SshWhiteAssessmentSummary(

        boolean available,

        long eligibleParticipants,

        long pendingResults,

        long provisionalResults,

        long pendingReviewResults,

        long readyResults,

        long finalizedResults

) {

    public SshWhiteAssessmentSummary {

        if (eligibleParticipants < 0
                || pendingResults < 0
                || provisionalResults < 0
                || pendingReviewResults < 0
                || readyResults < 0
                || finalizedResults < 0) {

            throw new IllegalArgumentException(
                    "Assessment counts must be non-negative"
            );
        }

        long stored = Math.addExact(
                Math.addExact(
                        pendingResults,
                        provisionalResults
                ),
                Math.addExact(
                        pendingReviewResults,
                        Math.addExact(
                                readyResults,
                                finalizedResults
                        )
                )
        );

        if (stored > eligibleParticipants) {

            throw new IllegalArgumentException(
                    "Assessment count exceeds eligible participants"
            );
        }

        if (!available && stored != 0) {

            throw new IllegalArgumentException(
                    "Unavailable assessment must not expose results"
            );
        }
    }

    public long storedResults() {

        return pendingResults
                + provisionalResults
                + pendingReviewResults
                + readyResults
                + finalizedResults;
    }

    public long participantsWithoutResult() {

        return eligibleParticipants - storedResults();
    }
}
