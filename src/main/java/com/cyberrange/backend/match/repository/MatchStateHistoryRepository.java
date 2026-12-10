package com.cyberrange.backend.match.repository;

import com.cyberrange.backend.match.entity.MatchStateHistory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MatchStateHistoryRepository
        extends JpaRepository<MatchStateHistory, Long> {

    Page<MatchStateHistory>
    findByMatch_IdOrderByMatchRevisionAsc(
            Long matchId,
            Pageable pageable
    );

    Optional<MatchStateHistory>
    findFirstByMatch_IdOrderByMatchRevisionDesc(
            Long matchId
    );

    boolean existsByMatch_IdAndMatchRevision(
            Long matchId,
            long matchRevision
    );

    long countByMatch_Id(Long matchId);
}
