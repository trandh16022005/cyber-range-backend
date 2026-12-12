package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaStatus;
import com.cyberrange.backend.arena.health.ArenaHealthService;
import com.cyberrange.backend.common.exception.BusinessException;

import org.springframework.stereotype.Service;

@Service
public class ArenaRuntimeCoordinator {

    private final ArenaLifecycleService lifecycle;
    private final ArenaHealthService health;

    public ArenaRuntimeCoordinator(
            ArenaLifecycleService lifecycle,
            ArenaHealthService health
    ) {
        this.lifecycle = lifecycle;
        this.health = health;
    }

    public ArenaSession refreshHealth(long matchId) {

        ArenaSession session = lifecycle.find(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Arena session not found"));

        if (!session.desiredRunning()
                || session.released()
                || session.status() == ArenaStatus.ERROR
                || session.status() == ArenaStatus.RELEASING) {
            return session;
        }

        var snapshot = health.inspect(session);

        return lifecycle.recordHealth(
                matchId,
                session.revision(),
                snapshot
        );
    }

    public boolean isReady(long matchId) {
        return lifecycle.isReady(matchId);
    }
}
