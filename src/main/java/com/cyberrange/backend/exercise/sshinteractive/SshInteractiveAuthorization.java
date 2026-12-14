package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.exercise.repository.ExerciseParticipantRepository;
import com.cyberrange.backend.exercise.repository.ExerciseRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SshInteractiveAuthorization {

    private final ExerciseParticipantRepository participants;

    private final ExerciseRepository exercises;

    public SshInteractiveAuthorization(
            ExerciseParticipantRepository participants,
            ExerciseRepository exercises
    ) {
        this.participants = participants;
        this.exercises = exercises;
    }

    public SshInteractiveAccessRole resolve(

            long exerciseId,

            long actorId,

            String authenticatedRole

    ) {

        if (exerciseId <= 0 || actorId <= 0
                || authenticatedRole == null) {

            throw new AccessDeniedException(
                    "Invalid authenticated identity"
            );
        }

        // Administrators may manage any existing Exercise.
        if ("ADMIN".equals(authenticatedRole)) {

            if (!exercises.existsById(exerciseId)) {
                throw new AccessDeniedException(
                        "Exercise management permission required"
                );
            }

            return SshInteractiveAccessRole.MANAGER;
        }

        // Instructors may manage only Exercises they created.
        if ("INSTRUCTOR".equals(authenticatedRole)) {

            var exercise = exercises.findById(exerciseId)
                    .orElseThrow(() ->
                            new AccessDeniedException(
                                    "Exercise management permission required"
                            )
                    );

            var creator = exercise.getCreatedBy();

            if (creator == null
                    || creator.getId() == null
                    || creator.getId().longValue() != actorId) {

                throw new AccessDeniedException(
                        "Exercise management permission required"
                );
            }

            return SshInteractiveAccessRole.MANAGER;
        }

        if (!"STUDENT".equals(authenticatedRole)) {

            throw new AccessDeniedException(
                    "Unsupported role"
            );
        }

        var participant = participants
                .findByExercise_IdAndUser_Id(
                        exerciseId,
                        actorId
                )
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Exercise membership required"
                        )
                );

        String role = participant.getRole();

        if ("WHITE".equals(role)) {
            return SshInteractiveAccessRole.WHITE;
        }

        if (participant.getTeam() == null) {
            throw new AccessDeniedException(
                    "Team membership required"
            );
        }

        if ("BLUE".equals(role)) {
            return SshInteractiveAccessRole.BLUE;
        }

        if ("RED".equals(role)) {
            return SshInteractiveAccessRole.RED;
        }

        throw new AccessDeniedException(
                "Unsupported participant role"
        );
    }

    public void requireManager(

            long exerciseId,

            long actorId,

            String authenticatedRole

    ) {

        if (!resolve(
                exerciseId,
                actorId,
                authenticatedRole
        ).canManage()) {

            throw new AccessDeniedException(
                    "Management permission required"
            );
        }
    }

    public void requireInvestigation(

            long exerciseId,

            long actorId,

            String authenticatedRole

    ) {

        if (!resolve(
                exerciseId,
                actorId,
                authenticatedRole
        ).canInvestigate()) {

            throw new AccessDeniedException(
                    "Investigation permission required"
            );
        }
    }

    public void requireDefensiveReview(

            long exerciseId,

            long actorId,

            String authenticatedRole

    ) {

        if (!resolve(
                exerciseId,
                actorId,
                authenticatedRole
        ).canSubmitDefensiveReview()) {

            throw new AccessDeniedException(
                    "BLUE Team membership required"
            );
        }
    }
}
