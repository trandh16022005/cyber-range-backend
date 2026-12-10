package com.cyberrange.backend.match.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.exercise.repository.ExerciseRepository;

import com.cyberrange.backend.match.dto.MatchManagementRequest;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class MatchManagementService {

    private final MatchRepository matches;
    private final ExerciseRepository exercises;

    private final MatchAuthorizationService authorization;
    private final MatchClockService clock;
    private final MatchAuditService audit;
    private final MatchSchedulerGate schedulerGate;

    private final EntityManager entityManager;

    public MatchManagementService(
            MatchRepository matches,
            ExerciseRepository exercises,
            MatchAuthorizationService authorization,
            MatchClockService clock,
            MatchAuditService audit,
            MatchSchedulerGate schedulerGate,
            EntityManager entityManager
    ) {
        this.matches = matches;
        this.exercises = exercises;
        this.authorization = authorization;
        this.clock = clock;
        this.audit = audit;
        this.schedulerGate = schedulerGate;
        this.entityManager = entityManager;
    }

    // ====================================
    // ARCHIVE
    // ====================================

    @Transactional
    public Match archive(
            Long matchId,
            MatchManagementRequest request
    ) {
        schedulerGate.requireReady();
        var actor = authorization.requireAdmin();

        String reason = validateRequest(request);

        Match match = lockMatch(matchId);

        requireRevision(
                match,
                request.expectedRevision()
        );

        if (match.isArchived()) {
            throw new BusinessException(
                    "Match is already archived"
            );
        }

        MatchStatus status = match.getStatus();

        if (status != MatchStatus.FINISHED
                && status != MatchStatus.REVIEWED
                && status != MatchStatus.CANCELLED) {
            throw new BusinessException(
                    "Match status does not allow archiving"
            );
        }

        if (match.isArenaReserved()) {
            throw new BusinessException(
                    "Release the arena before archiving"
            );
        }

        long previousRevision = match.getRevision();
        Instant now = clock.nowFor(match);

        match.archive(
                actor.getId(),
                reason,
                now
        );

        matches.saveAndFlush(match);

        audit.record(
                "MATCH_ARCHIVE",
                match,
                actor,
                reason,
                previousRevision,
                now
        );

        return match;
    }

    // ====================================
    // RESTORE
    // ====================================

    @Transactional
    public Match restore(
            Long matchId,
            MatchManagementRequest request
    ) {
        schedulerGate.requireReady();
        var actor = authorization.requireAdmin();

        String reason = validateRequest(request);

        Match match = lockMatch(matchId);

        requireRevision(
                match,
                request.expectedRevision()
        );

        if (!match.isArchived()) {
            throw new BusinessException(
                    "Match is not archived"
            );
        }

        long previousRevision = match.getRevision();
        Instant now = clock.nowFor(match);

        match.restore(now);

        matches.saveAndFlush(match);

        audit.record(
                "MATCH_RESTORE",
                match,
                actor,
                reason,
                previousRevision,
                now
        );

        return match;
    }

    // ====================================
    // DELETE
    // ====================================

    @Transactional
    public void delete(
            Long matchId,
            MatchManagementRequest request
    ) {
        schedulerGate.requireReady();
        var actor = authorization.requireAdmin();

        String reason = validateRequest(request);

        Match match = lockMatch(matchId);

        requireRevision(
                match,
                request.expectedRevision()
        );

        validateDeletion(match);

        Long exerciseId = match.getExercise().getId();

        /*
         * Serialize dependency checks against concurrent
         * foreign-key inserts.
         */
        entityManager.createNativeQuery("""
                SELECT id
                FROM public.exercises
                WHERE id = :id
                FOR UPDATE
                """)
                .setParameter("id", exerciseId)
                .getSingleResult();

        entityManager.createNativeQuery("""
                SELECT id
                FROM public.matches
                WHERE id = :id
                FOR UPDATE
                """)
                .setParameter("id", matchId)
                .getSingleResult();

        assertNoDependencies(
                "exercises",
                exerciseId
        );

        assertNoDependencies(
                "matches",
                matchId
        );

        audit.record(
                "MATCH_DELETE",
                match,
                actor,
                reason,
                match.getRevision(),
                clock.nowFor(match)
        );

        /*
         * Match lifecycle history is removed by the
         * existing ON DELETE CASCADE constraint.
         *
         * Business dependencies must already be empty.
         */
        matches.delete(match);
        matches.flush();

        exercises.deleteById(exerciseId);
        exercises.flush();
    }

    // ====================================
    // DELETION POLICY
    // ====================================

    private void validateDeletion(Match match) {

        MatchStatus status = match.getStatus();

        if (status != MatchStatus.CREATED
                && status != MatchStatus.CANCELLED) {
            throw new BusinessException(
                    "Only CREATED or CANCELLED matches "
                            + "can be deleted"
            );
        }

        if (match.isArchived()) {
            throw new BusinessException(
                    "Restore archived match before deletion"
            );
        }

        if (match.isArenaReserved()) {
            throw new BusinessException(
                    "Match still reserves the arena"
            );
        }

        if (match.getStartedAt() != null
                || match.getStoredElapsedMillis() != 0
                || match.getExercise().getStartedAt() != null) {
            throw new BusinessException(
                    "A previously started match cannot be deleted"
            );
        }

        if (!status.toExerciseStatus().equals(
                match.getExercise().getStatus()
        )) {
            throw new BusinessException(
                    "Exercise and Match lifecycle states differ"
            );
        }
    }

    // ====================================
    // FOREIGN KEY DEPENDENCY VALIDATION
    // ====================================

    private void assertNoDependencies(
            String parentTable,
            Long parentId
    ) {
        if (!"exercises".equals(parentTable)
                && !"matches".equals(parentTable)) {
            throw new IllegalArgumentException(
                    "Unsupported dependency parent"
            );
        }

        List<?> dependencies =
                entityManager.createNativeQuery("""
                        SELECT
                            ns.nspname,
                            child.relname,
                            child_column.attname,
                            parent_column.attname,
                            cardinality(fk.conkey)
                        FROM pg_constraint fk
                        JOIN pg_class child
                            ON child.oid = fk.conrelid
                        JOIN pg_namespace ns
                            ON ns.oid = child.relnamespace
                        JOIN pg_attribute child_column
                            ON child_column.attrelid = fk.conrelid
                           AND child_column.attnum = fk.conkey[1]
                        JOIN pg_attribute parent_column
                            ON parent_column.attrelid = fk.confrelid
                           AND parent_column.attnum = fk.confkey[1]
                        WHERE fk.contype = 'f'
                          AND fk.confrelid = to_regclass(
                              CAST(:parent AS text)
                          )
                        ORDER BY ns.nspname, child.relname
                        """)
                        .setParameter(
                                "parent",
                                "public." + parentTable
                        )
                        .getResultList();

        for (Object item : dependencies) {

            Object[] row = (Object[]) item;

            String schema = (String) row[0];
            String table = (String) row[1];
            String column = (String) row[2];
            String parentColumn = (String) row[3];

            int columnCount =
                    ((Number) row[4]).intValue();

            if (columnCount != 1
                    || !"id".equals(parentColumn)) {
                throw new BusinessException(
                        "Unsupported dependency constraint; "
                                + "deletion blocked"
                );
            }

            if ("public".equals(schema)) {

                if ("exercises".equals(parentTable)
                        && "matches".equals(table)
                        && "exercise_id".equals(column)) {
                    continue;
                }

                if ("matches".equals(parentTable)
                        && "match_state_history".equals(table)
                        && "match_id".equals(column)) {
                    continue;
                }
            }

            String qualifiedTable =
                    quoteIdentifier(schema)
                            + "."
                            + quoteIdentifier(table);

            String sql = "SELECT EXISTS (SELECT 1 FROM "
                    + qualifiedTable
                    + " WHERE "
                    + quoteIdentifier(column)
                    + " = :parentId)";

            Object exists =
                    entityManager.createNativeQuery(sql)
                            .setParameter(
                                    "parentId",
                                    parentId
                            )
                            .getSingleResult();

            if (Boolean.TRUE.equals(exists)) {
                throw new BusinessException(
                        "Deletion blocked by existing "
                                + schema + "." + table
                                + " data"
                );
            }
        }
    }

    private String quoteIdentifier(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // ====================================
    // LOCKING
    // ====================================

    private Match lockMatch(Long matchId) {

        if (matchId == null || matchId <= 0) {
            throw new BusinessException(
                    "Invalid match ID"
            );
        }

        Long exerciseId =
                matches.findExerciseIdByMatchId(matchId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Match not found"
                                )
                        );

        exercises.findByIdForUpdate(exerciseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Exercise not found"
                        )
                );

        return matches.findByIdForUpdate(matchId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match not found"
                        )
                );
    }

    // ====================================
    // REQUEST VALIDATION
    // ====================================

    private String validateRequest(
            MatchManagementRequest request
    ) {
        if (request == null
                || request.expectedRevision() == null
                || request.expectedRevision() < 0) {
            throw new BusinessException(
                    "Valid expected revision is required"
            );
        }

        if (request.reason() == null
                || request.reason().isBlank()
                || request.reason().length() > 1000) {
            throw new BusinessException(
                    "Management reason is required "
                            + "and must not exceed 1000 characters"
            );
        }

        return request.reason().strip();
    }

    private void requireRevision(
            Match match,
            long expectedRevision
    ) {
        if (match.getRevision() != expectedRevision) {
            throw new BusinessException(
                    "Match revision changed. Refresh and retry."
            );
        }
    }
}
