package com.cyberrange.backend.match.service;

import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.user.entity.User;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;

@Service
public class MatchAuditService {

    private static final Set<String> ACTIONS = Set.of(
            "MATCH_ARCHIVE",
            "MATCH_RESTORE",
            "MATCH_DELETE"
    );

    private final EntityManager entityManager;

    public MatchAuditService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(
            String action,
            Match match,
            User actor,
            String reason,
            long previousRevision,
            Instant now
    ) {
        if (!ACTIONS.contains(action)) {
            throw new IllegalArgumentException(
                    "Unsupported match audit action"
            );
        }

        entityManager.createNativeQuery("""
                INSERT INTO public.audit_logs (
                    user_id,
                    action,
                    entity_type,
                    entity_id,
                    created_at,
                    metadata
                )
                VALUES (
                    :actorId,
                    :action,
                    'MATCH',
                    :matchId,
                    :createdAt,
                    jsonb_build_object(
                        'exerciseId', CAST(:exerciseId AS bigint),
                        'status', CAST(:status AS text),
                        'reason', CAST(:reason AS text),
                        'previousRevision',
                            CAST(:previousRevision AS bigint),
                        'revision',
                            CAST(:revision AS bigint),
                        'archived',
                            CAST(:archived AS boolean)
                    )
                )
                """)
                .setParameter("actorId", actor.getId())
                .setParameter("action", action)
                .setParameter("matchId", match.getId())
                .setParameter("createdAt", now)
                .setParameter(
                        "exerciseId",
                        match.getExercise().getId()
                )
                .setParameter(
                        "status",
                        match.getStatus().name()
                )
                .setParameter("reason", reason)
                .setParameter(
                        "previousRevision",
                        previousRevision
                )
                .setParameter(
                        "revision",
                        match.getRevision()
                )
                .setParameter(
                        "archived",
                        match.isArchived()
                )
                .executeUpdate();
    }
}
