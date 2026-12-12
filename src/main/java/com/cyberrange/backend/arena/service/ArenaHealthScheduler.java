package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.enums.ArenaStatus;
import com.cyberrange.backend.arena.repository.ArenaSessionRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ArenaHealthScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    ArenaHealthScheduler.class);

    private final ArenaSessionRepository sessions;
    private final ArenaRuntimeManager manager;
    private final long sshExerciseId;

    public ArenaHealthScheduler(
            ArenaSessionRepository sessions,
            ArenaRuntimeManager manager,
            @Value("${cyberrange.arena.ssh-exercise-id:0}")
            long sshExerciseId
    ) {
        this.sessions = sessions;
        this.manager = manager;
        this.sshExerciseId = sshExerciseId;
    }

    @Scheduled(
            fixedDelayString =
                    "${cyberrange.arena.health-interval-ms:5000}",
            initialDelay = 10000
    )
    public void refresh() {

        if (sshExerciseId <= 0) {
            return;
        }

        try {
            var active = sessions.findActive();

            if (active.isEmpty()) {
                return;
            }

            var session = active.get();

            if (session.released()) {
                return;
            }

            manager.reconcile(session);

        } catch (RuntimeException exception) {

            log.warn(
                    "Arena health refresh failed: {}",
                    exception.getClass().getSimpleName()
            );
        }
    }
}
