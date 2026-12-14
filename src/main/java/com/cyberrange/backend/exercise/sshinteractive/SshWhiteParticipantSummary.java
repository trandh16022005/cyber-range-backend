package com.cyberrange.backend.exercise.sshinteractive;

/**
 * Current exercise membership counts.
 * Not a historical session roster or online presence indicator.
 */
public record SshWhiteParticipantSummary(

        long totalParticipants,

        long redParticipants,

        long blueParticipants,

        long whiteParticipants

) {

    public SshWhiteParticipantSummary {

        if (totalParticipants < 0
                || redParticipants < 0
                || blueParticipants < 0
                || whiteParticipants < 0) {

            throw new IllegalArgumentException(
                    "Participant counts must be non-negative"
            );
        }

        long expectedTotal = Math.addExact(
                Math.addExact(
                        redParticipants,
                        blueParticipants
                ),
                whiteParticipants
        );

        if (totalParticipants != expectedTotal) {

            throw new IllegalArgumentException(
                    "Participant totals are inconsistent"
            );
        }
    }
}
