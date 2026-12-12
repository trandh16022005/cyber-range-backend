package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaComponentStatus;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class BackendConnectionProbe
        implements ArenaHealthProbe {

    private final JdbcClient db;

    public BackendConnectionProbe(JdbcClient db) {
        this.db = db;
    }

    @Override
    public ArenaComponent component() {
        return ArenaComponent.BACKEND_CONNECTION;
    }

    @Override
    public ArenaComponentHealth check(
            ArenaSession session
    ) {
        boolean available = db.sql("SELECT 1")
                .query(Integer.class)
                .single() == 1;

        return new ArenaComponentHealth(
                component(),
                available
                        ? ArenaComponentStatus.AVAILABLE
                        : ArenaComponentStatus.UNAVAILABLE,
                true,
                Instant.now(),
                available
                        ? "Backend database connection available"
                        : "Backend database connection unavailable"
        );
    }
}
