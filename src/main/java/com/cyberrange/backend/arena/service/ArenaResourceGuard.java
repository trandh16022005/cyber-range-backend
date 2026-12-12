package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.lab.repository.SshLabRepository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArenaResourceGuard {

    private final JdbcClient db;
    private final SshLabRepository labs;

    public ArenaResourceGuard(
            JdbcClient db,
            SshLabRepository labs
    ) {
        this.db = db;
        this.labs = labs;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void requireAvailableForArena() {

        labs.lockLifecycle();

        if (labs.active().isPresent()) {
            throw new BusinessException(
                    "An SSH Lab is already active");
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void requireAvailableForLegacyLab() {

        labs.lockLifecycle();

        boolean installed = db.sql("""
                SELECT to_regclass(
                    'public.competition_arena_sessions'
                ) IS NOT NULL
                """)
                .query(Boolean.class)
                .single();

        if (!installed) {
            return;
        }

        boolean active = db.sql("""
                SELECT EXISTS (
                    SELECT 1
                    FROM public.competition_arena_sessions
                    WHERE status <> 'RELEASED'
                )
                """)
                .query(Boolean.class)
                .single();

        if (active) {
            throw new BusinessException(
                    "A competition Arena is already active");
        }
    }
}
