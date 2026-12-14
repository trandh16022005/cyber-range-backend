package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.exercise.entity.ExerciseParticipant;
import com.cyberrange.backend.exercise.repository.ExerciseParticipantRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class SshInteractiveStudentDiscoveryService {

    private static final List<String> PARTICIPANT_ROLES =
            List.of("RED", "BLUE", "WHITE");

    private final ExerciseParticipantRepository participants;

    private final SshInteractiveAuthorization authorization;

    private final SshInteractiveApplicationService sessions;

    public SshInteractiveStudentDiscoveryService(

            ExerciseParticipantRepository participants,

            SshInteractiveAuthorization authorization,

            SshInteractiveApplicationService sessions

    ) {

        this.participants = participants;
        this.authorization = authorization;
        this.sessions = sessions;
    }

    public List<SshStudentExerciseSessionsResponse> listMySessions(

            long actorId,

            String authenticatedRole

    ) {

        if (actorId <= 0
                || !"STUDENT".equals(authenticatedRole)) {

            throw new AccessDeniedException(
                    "Student authentication required"
            );
        }

        List<SshStudentExerciseSessionsResponse> result =
                new ArrayList<>();

        Set<Long> visitedExercises = new HashSet<>();

        for (String participantRole : PARTICIPANT_ROLES) {

            List<ExerciseParticipant> memberships =
                    participants
                            .findByUser_IdAndRoleOrderByJoinedAtDesc(
                                    actorId,
                                    participantRole
                            );

            for (ExerciseParticipant membership : memberships) {

                if (!participantRole.equals(membership.getRole())) {
                    throw new IllegalStateException(
                            "Participant role scope mismatch"
                    );
                }

                var exercise = membership.getExercise();

                if (exercise == null
                        || exercise.getId() == null
                        || exercise.getId() <= 0) {

                    throw new IllegalStateException(
                            "Invalid participant exercise scope"
                    );
                }

                long exerciseId = exercise.getId();

                if (!visitedExercises.add(exerciseId)) {
                    throw new IllegalStateException(
                            "Duplicate exercise membership"
                    );
                }

                SshInteractiveAccessRole accessRole;

                List<SshInteractiveSessionResponse> exerciseSessions;

                try {

                    accessRole = authorization.resolve(
                            exerciseId,
                            actorId,
                            authenticatedRole
                    );

                    if (!participantRole.equals(accessRole.name())
                            || accessRole.canManage()) {

                        continue;
                    }

                    exerciseSessions = sessions.listByExercise(
                            exerciseId,
                            actorId,
                            authenticatedRole
                    );

                } catch (AccessDeniedException exception) {

                    // Membership may have changed since discovery.
                    // Never expose an unauthorized exercise.
                    continue;
                }

                if (exerciseSessions.isEmpty()) {
                    continue;
                }

                result.add(
                        new SshStudentExerciseSessionsResponse(
                                exerciseId,
                                exercise.getName(),
                                accessRole.name(),
                                exerciseSessions
                        )
                );
            }
        }

        result.sort(
                (left, right) -> Long.compare(
                        right.exerciseId(),
                        left.exerciseId()
                )
        );

        return List.copyOf(result);
    }
}
