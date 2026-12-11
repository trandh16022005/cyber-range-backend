package com.cyberrange.backend.competition.repository;

import com.cyberrange.backend.competition.entity.MatchScore;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MatchScoreRepository
        extends JpaRepository<MatchScore, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select s
        from MatchScore s
        where s.matchId = :matchId
        """)
    Optional<MatchScore> findByMatchIdForUpdate(
        @Param("matchId") Long matchId
    );
}
