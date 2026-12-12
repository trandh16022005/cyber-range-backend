package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.common.exception.BusinessException;

import org.springframework.stereotype.Service;

@Service
public class ArenaReadinessGuard {

    private final ArenaLifecycleService lifecycle;

    public ArenaReadinessGuard(
            ArenaLifecycleService lifecycle
    ) {
        this.lifecycle = lifecycle;
    }

    public void requireReady(long matchId) {

        if (!lifecycle.isReady(matchId)) {
            throw new BusinessException(
                    "Arena is not ready or health data is stale"
            );
        }
    }

    public void requireReleased(long matchId) {

        boolean released = lifecycle.find(matchId)
                .map(ArenaSession::released)
                .orElse(false);

        if (!released) {
            throw new BusinessException(
                    "Arena release has not been verified"
            );
        }
    }

    public void requireActive(long matchId) {

        boolean active = lifecycle.find(matchId)
                .filter(ArenaSession::desiredRunning)
                .filter(session -> !session.released())
                .filter(session ->
                        session.status() !=
                        com.cyberrange.backend.arena.enums.ArenaStatus.ERROR)
                .filter(session ->
                        session.status() !=
                        com.cyberrange.backend.arena.enums.ArenaStatus.RELEASING)
                .isPresent();

        if (!active) {
            throw new BusinessException(
                    "Arena session is not active"
            );
        }
    }
}
