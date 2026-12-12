package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaComponentStatus;
import com.cyberrange.backend.arena.runtime.BusinessActivityGenerator;

import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class BusinessActivityHealthProbe
        implements ArenaHealthProbe {

    private final BusinessActivityGenerator generator;

    public BusinessActivityHealthProbe(
            BusinessActivityGenerator generator
    ) {
        this.generator = generator;
    }

    @Override
    public ArenaComponent component() {
        return ArenaComponent.BUSINESS_ACTIVITY;
    }

    @Override
    public ArenaComponentHealth check(
            ArenaSession session
    ) {
        Instant now = Instant.now();

        var records = generator.generate(
                session, 0L, now);

        boolean available = !records.isEmpty()
                && records.stream().allMatch(record ->
                        record.simulated()
                        && record.matchId() == session.matchId()
                        && session.id().equals(record.sessionId()));

        return new ArenaComponentHealth(
                component(),
                available
                        ? ArenaComponentStatus.AVAILABLE
                        : ArenaComponentStatus.UNAVAILABLE,
                true,
                Instant.now(),
                available
                        ? "Synthetic business generator validated"
                        : "Business generator validation failed"
        );
    }
}
