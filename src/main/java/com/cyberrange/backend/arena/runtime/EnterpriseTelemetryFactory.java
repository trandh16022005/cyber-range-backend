package com.cyberrange.backend.arena.runtime;

import com.cyberrange.backend.arena.entity.ArenaSession;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class EnterpriseTelemetryFactory {

    public ArenaTelemetryRecord create(
            ArenaSession session,
            String recordKey,
            ArenaTelemetryType type,
            ArenaTelemetrySeverity severity,
            String source,
            String message,
            Instant timestamp,
            Map<String, Object> attributes
    ) {
        String identity = session.id()
                + ":" + recordKey;

        UUID recordId = UUID.nameUUIDFromBytes(
                identity.getBytes(StandardCharsets.UTF_8)
        );

        return new ArenaTelemetryRecord(
                recordId,
                session.id(),
                session.matchId(),
                type,
                severity,
                source,
                message,
                timestamp,
                true,
                attributes
        );
    }
}
