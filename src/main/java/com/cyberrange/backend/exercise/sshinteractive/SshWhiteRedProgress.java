package com.cyberrange.backend.exercise.sshinteractive;

/**
 * Aggregate educational review progress.
 * Submitted reports include reviewed reports.
 */
public record SshWhiteRedProgress(

        long expectedReports,

        long initializedReports,

        long notStartedReports,

        long inReviewReports,

        long submittedReports,

        long reviewedReports

) {

    public SshWhiteRedProgress {

        if (expectedReports < 0
                || initializedReports < 0
                || notStartedReports < 0
                || inReviewReports < 0
                || submittedReports < 0
                || reviewedReports < 0) {

            throw new IllegalArgumentException(
                    "RED progress counts must be non-negative"
            );
        }

        if (initializedReports > expectedReports
                || reviewedReports > submittedReports) {

            throw new IllegalArgumentException(
                    "Invalid RED progress bounds"
            );
        }

        long accountedReports = Math.addExact(
                Math.addExact(
                        notStartedReports,
                        inReviewReports
                ),
                submittedReports
        );

        if (initializedReports != accountedReports) {

            throw new IllegalArgumentException(
                    "RED report totals are inconsistent"
            );
        }
    }

    public long uninitializedReports() {

        return expectedReports - initializedReports;
    }

    public long pendingReviewReports() {

        return submittedReports - reviewedReports;
    }
}
