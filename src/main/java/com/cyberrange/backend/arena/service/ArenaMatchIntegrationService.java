package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.enums.ArenaType;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchAction;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArenaMatchIntegrationService {

    private final ArenaLifecycleService lifecycle;
    private final ArenaReadinessGuard readiness;
    private final long sshExerciseId;

    public ArenaMatchIntegrationService(
            ArenaLifecycleService lifecycle,
            ArenaReadinessGuard readiness,
            @Value("${cyberrange.arena.ssh-exercise-id:0}")
            long sshExerciseId
    ) {
        this.lifecycle = lifecycle;
        this.readiness = readiness;
        this.sshExerciseId = sshExerciseId;
    }

    public boolean supports(Match match) {
        return sshExerciseId > 0
                && match.getExercise() != null
                && Long.valueOf(sshExerciseId).equals(
                        match.getExercise().getId()
                );
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void beforeTransition(
            Match match,
            MatchAction action
    ) {
        if (!supports(match)) {
            return;
        }

        long matchId = match.getId();

        switch (action) {

            case PREPARE ->
                    lifecycle.prepare(
                            matchId,
                            ArenaType.SSH
                    );

            case MARK_READY, START, RESUME ->
                    readiness.requireReady(matchId);

            case FINISH, TIME_EXPIRED, CANCEL ->
                    lifecycle.find(matchId)
                            .filter(session ->
                                    !session.released())
                            .ifPresent(session ->
                                    lifecycle.requestRelease(
                                            matchId,
                                            session.revision()
                                    )
                            );

            case RELEASE_ARENA ->
                    readiness.requireReleased(matchId);

            case CREATE, PAUSE, REVIEW -> {
                // No Arena resource transition.
            }
        }
    }
}
