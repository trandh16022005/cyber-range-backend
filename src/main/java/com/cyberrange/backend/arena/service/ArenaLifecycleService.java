package com.cyberrange.backend.arena.service;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaStatus;
import com.cyberrange.backend.arena.enums.ArenaType;
import com.cyberrange.backend.arena.health.ArenaHealthSnapshot;
import com.cyberrange.backend.arena.repository.ArenaSessionRepository;
import com.cyberrange.backend.common.exception.BusinessException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;

@Service
public class ArenaLifecycleService {

    private final Duration HEALTH_MAX_AGE;

    private final ArenaSessionRepository sessions;
    private final JsonMapper json;

    @org.springframework.beans.factory.annotation.Autowired
    private ArenaResourceGuard resources;

    public ArenaLifecycleService(
            ArenaSessionRepository sessions,
            JsonMapper json,
            com.cyberrange.backend.arena.runtime.ArenaRuntimeConfiguration configuration
    ) {
        this.sessions = sessions;
        this.json = json;
        this.HEALTH_MAX_AGE =
                configuration.observationMaxAge();
    }

    @Transactional(readOnly = true)
    public Optional<ArenaSession> find(long matchId) {
        return sessions.findByMatchId(matchId);
    }

    @Transactional
    public ArenaSession prepare(
            long matchId,
            ArenaType type
    ) {
        Objects.requireNonNull(type, "type");

        resources.requireAvailableForArena();

        if (matchId <= 0) {
            throw new BusinessException(
                    "Invalid match ID");
        }

        var existing =
                sessions.findByMatchIdForUpdate(matchId);

        if (existing.isPresent()) {
            ArenaSession current = existing.get();

            if (current.arenaType() != type
                    || current.released()
                    || !current.desiredRunning()) {
                throw new BusinessException(
                        "Arena cannot be prepared");
            }

            return current;
        }

        if (sessions.findActive().isPresent()) {
            throw new BusinessException(
                    "Another arena session is active");
        }

        return sessions.create(matchId, type);
    }

    @Transactional
    public ArenaSession recordHealth(
            long matchId,
            long expectedRevision,
            ArenaHealthSnapshot snapshot
    ) {
        Objects.requireNonNull(snapshot, "snapshot");

        ArenaSession current = requireLocked(matchId);

        requireRevision(current, expectedRevision);

        if (!current.desiredRunning()
                || current.released()
                || current.status() == ArenaStatus.ERROR) {
            throw new BusinessException(
                    "Arena is not accepting health updates");
        }

        Instant now = Instant.now();

        if (snapshot.matchId() != matchId
                || snapshot.checkedAt().isAfter(now)
                || snapshot.checkedAt().isBefore(
                        now.minus(HEALTH_MAX_AGE))
                || snapshot.checkedAt().isBefore(
                        current.createdAt())) {
            throw new BusinessException(
                    "Invalid or stale health snapshot");
        }

        boolean ready = snapshot.ready(
                now,
                HEALTH_MAX_AGE,
                EnumSet.allOf(ArenaComponent.class)
        );

        ArenaStatus next;

        if (ready) {
            next = ArenaStatus.READY;
        } else if (
                current.status() == ArenaStatus.PREPARING
        ) {
            next = ArenaStatus.PREPARING;
        } else {
            next = ArenaStatus.DEGRADED;
        }

        boolean updated = sessions.updateHealth(
                matchId,
                expectedRevision,
                next,
                json.writeValueAsString(snapshot),
                snapshot.checkedAt()
        );

        requireUpdated(updated);

        return requireLocked(matchId);
    }

    @Transactional
    public ArenaSession requestRelease(
            long matchId,
            long expectedRevision
    ) {
        ArenaSession current = requireLocked(matchId);

        requireRevision(current, expectedRevision);

        if (current.released()
                || current.status()
                        == ArenaStatus.RELEASING) {
            return current;
        }

        requireUpdated(sessions.updateState(
                matchId,
                expectedRevision,
                ArenaStatus.RELEASING,
                false
        ));

        return requireLocked(matchId);
    }

    @Transactional
    public ArenaSession confirmRelease(
            long matchId,
            long expectedRevision
    ) {
        ArenaSession current = requireLocked(matchId);

        requireRevision(current, expectedRevision);

        if (current.released()) {
            return current;
        }

        if (current.status() != ArenaStatus.RELEASING
                || current.desiredRunning()) {
            throw new BusinessException(
                    "Arena is not awaiting release");
        }

        requireUpdated(sessions.updateState(
                matchId,
                expectedRevision,
                ArenaStatus.RELEASED,
                false
        ));

        return requireLocked(matchId);
    }

    @Transactional
    public ArenaSession markError(
            long matchId,
            long expectedRevision
    ) {
        ArenaSession current = requireLocked(matchId);

        requireRevision(current, expectedRevision);

        if (current.released()) {
            throw new BusinessException(
                    "Arena has already been released");
        }

        requireUpdated(sessions.updateState(
                matchId,
                expectedRevision,
                ArenaStatus.ERROR,
                current.desiredRunning()
        ));

        return requireLocked(matchId);
    }

    @Transactional(readOnly = true)
    public boolean isReady(long matchId) {

        return sessions.findByMatchId(matchId)
                .filter(ArenaSession::desiredRunning)
                .filter(session -> !session.released())
                .filter(session ->
                        session.status() == ArenaStatus.READY)
                .filter(this::hasValidHealth)
                .isPresent();
    }

    private boolean hasValidHealth(ArenaSession session) {

        if (session.heartbeatAt() == null
                || session.health() == null) {
            return false;
        }

        Instant now = Instant.now();

        if (session.heartbeatAt().isAfter(now)
                || session.heartbeatAt().isBefore(
                        now.minus(HEALTH_MAX_AGE))
                || session.heartbeatAt().isBefore(
                        session.createdAt())) {
            return false;
        }

        try {
            ArenaHealthSnapshot snapshot =
                    json.readValue(
                            session.health().toString(),
                            ArenaHealthSnapshot.class
                    );

            if (snapshot == null
                    || snapshot.matchId() != session.matchId()
                    || snapshot.checkedAt() == null
                    || snapshot.checkedAt().isAfter(now)
                    || snapshot.checkedAt().isBefore(
                            now.minus(HEALTH_MAX_AGE))
                    || snapshot.checkedAt().isBefore(
                            session.createdAt())) {
                return false;
            }

            return snapshot.ready(
                    now,
                    HEALTH_MAX_AGE,
                    EnumSet.allOf(ArenaComponent.class)
            );

        } catch (Exception exception) {
            return false;
        }
    }

    private ArenaSession requireLocked(long matchId) {
        return sessions.findByMatchIdForUpdate(matchId)
                .orElseThrow(() ->
                        new BusinessException(
                                "Arena session not found"));
    }

    private void requireRevision(
            ArenaSession current,
            long expectedRevision
    ) {
        if (current.revision() != expectedRevision) {
            throw new BusinessException(
                    "Arena revision changed. Refresh and retry.");
        }
    }

    private void requireUpdated(boolean updated) {
        if (!updated) {
            throw new BusinessException(
                    "Arena state changed. Refresh and retry.");
        }
    }
}
