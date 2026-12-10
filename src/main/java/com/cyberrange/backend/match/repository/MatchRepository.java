package com.cyberrange.backend.match.repository;

import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.enums.MatchStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MatchRepository
        extends JpaRepository<Match, Long> {

    Optional<Match> findByExercise_Id(Long exerciseId);

    boolean existsByExercise_Id(Long exerciseId);

    Optional<Match> findByArenaReservedTrue();

    boolean existsByArenaReservedTrue();

    Page<Match> findByStatus(
            MatchStatus status,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select m
            from Match m
            where m.id = :id
            """)
    Optional<Match> findByIdForUpdate(
            @Param("id") Long id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select m
            from Match m
            where m.exercise.id = :exerciseId
            """)
    Optional<Match> findByExerciseIdForUpdate(
            @Param("exerciseId") Long exerciseId
    );

    @Query("""
            select m.id
            from Match m
            where m.status = :status
            order by m.id
            """)
    List<Long> findIdsByStatus(
            @Param("status") MatchStatus status
    );

    @Query("""
            select m.exercise.id
            from Match m
            where m.id = :matchId
            """)
    Optional<Long> findExerciseIdByMatchId(
            @Param("matchId") Long matchId
    );


    @Query("""
            select m
            from Match m
            where exists (
                select p.id
                from ExerciseParticipant p
                where p.exercise.id = m.exercise.id
                  and p.user.id = :userId
                  and p.role in ('RED', 'BLUE', 'WHITE')
            )
            """)
    Page<Match> findMyMatches(
            @Param("userId") Long userId,
            Pageable pageable
    );


    Page<Match> findByArchivedAtIsNull(
            Pageable pageable
    );

    Page<Match> findByArchivedAtIsNotNull(
            Pageable pageable
    );

    Page<Match> findByStatusAndArchivedAtIsNull(
            MatchStatus status,
            Pageable pageable
    );

    Page<Match> findByStatusAndArchivedAtIsNotNull(
            MatchStatus status,
            Pageable pageable
    );

}
