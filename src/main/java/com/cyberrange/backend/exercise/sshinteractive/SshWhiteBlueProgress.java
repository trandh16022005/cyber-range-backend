package com.cyberrange.backend.exercise.sshinteractive;

/**
 * Aggregate activity counts for synthetic defensive exercises.
 * Activity does not imply correctness or task completion.
 */
public record SshWhiteBlueProgress(

        long participantsWithInvestigations,

        long submittedInvestigations,

        long participantsWithDecisions,

        long submittedDefensiveDecisions

) {

    public SshWhiteBlueProgress {

        if (participantsWithInvestigations < 0
                || submittedInvestigations < 0
                || participantsWithDecisions < 0
                || submittedDefensiveDecisions < 0) {

            throw new IllegalArgumentException(
                    "BLUE progress counts must be non-negative"
            );
        }

        if (participantsWithInvestigations
                    > submittedInvestigations
                || participantsWithDecisions
                    > submittedDefensiveDecisions) {

            throw new IllegalArgumentException(
                    "Invalid BLUE activity counts"
            );
        }

        if ((participantsWithInvestigations == 0)
                    != (submittedInvestigations == 0)
                || (participantsWithDecisions == 0)
                    != (submittedDefensiveDecisions == 0)) {

            throw new IllegalArgumentException(
                    "BLUE activity totals are inconsistent"
            );
        }
    }
}
