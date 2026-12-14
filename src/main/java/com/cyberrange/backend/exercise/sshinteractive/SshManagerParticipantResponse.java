package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.exercise.entity.ExerciseParticipant;

import java.time.Instant;
import java.util.UUID;

public record SshManagerParticipantResponse(

        UUID sessionId,

        long exerciseId,

        Long participantId,

        Long actorId,

        String username,

        String fullName,

        Long teamId,

        String teamName,

        String participantRole,

        Instant joinedAt,

        boolean simulated

) {

    public static SshManagerParticipantResponse fromEntity(

            SshInteractiveSession session,

            ExerciseParticipant participant

    ) {

        var team = participant.getTeam();

        var user = participant.getUser();

        return new SshManagerParticipantResponse(

                session.id(),

                session.exerciseId(),

                participant.getId(),

                user.getId(),

                user.getUsername(),

                user.getFullName(),

                team == null
                        ? null
                        : team.getId(),

                team == null
                        ? null
                        : team.getName(),

                participant.getRole(),

                participant.getJoinedAt(),

                true
        );
    }
}
