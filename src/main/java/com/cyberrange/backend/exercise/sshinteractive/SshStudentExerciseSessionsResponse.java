package com.cyberrange.backend.exercise.sshinteractive;

import java.util.List;
import java.util.Objects;

public record SshStudentExerciseSessionsResponse(

        long exerciseId,

        String exerciseName,

        String accessRole,

        List<SshInteractiveSessionResponse> sessions

) {

    public SshStudentExerciseSessionsResponse {

        if (exerciseId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid exercise identity"
            );
        }

        Objects.requireNonNull(
                exerciseName,
                "Exercise name is required"
        );

        if (exerciseName.isBlank()) {
            throw new IllegalArgumentException(
                    "Exercise name is required"
            );
        }

        if (!"RED".equals(accessRole)
                && !"BLUE".equals(accessRole)
                && !"WHITE".equals(accessRole)) {

            throw new IllegalArgumentException(
                    "Invalid student access role"
            );
        }

        sessions = List.copyOf(sessions);

        if (sessions.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one session is required"
            );
        }

        for (var session : sessions) {

            if (session.exerciseId() != exerciseId
                    || !accessRole.equals(session.accessRole())
                    || !session.simulated()) {

                throw new IllegalArgumentException(
                        "Invalid student session scope"
                );
            }
        }

        long distinctSessionCount = sessions.stream()
                .map(SshInteractiveSessionResponse::sessionId)
                .distinct()
                .count();

        if (distinctSessionCount != sessions.size()) {
            throw new IllegalArgumentException(
                    "Duplicate session identity"
            );
        }
    }
}
