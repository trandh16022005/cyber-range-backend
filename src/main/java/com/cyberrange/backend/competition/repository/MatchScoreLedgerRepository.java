package com.cyberrange.backend.competition.repository;

import com.cyberrange.backend.competition.entity.MatchScoreLedger;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface MatchScoreLedgerRepository
        extends Repository<MatchScoreLedger, Long> {

    <S extends MatchScoreLedger> S save(S entity);

    Optional<MatchScoreLedger>
        findByMatchIdAndIdempotencyKey(
            Long matchId,
            String idempotencyKey
        );

    Optional<MatchScoreLedger>
        findByMatchIdAndMatchRuleIdAndSourceEventId(
            Long matchId,
            Long matchRuleId,
            String sourceEventId
        );

    Optional<MatchScoreLedger>
        findFirstByMatchIdOrderBySequenceNumberDesc(
            Long matchId
        );

    Page<MatchScoreLedger>
        findByMatchIdOrderBySequenceNumberAsc(
            Long matchId,
            Pageable pageable
        );

    long countByMatchId(Long matchId);

    long countByMatchIdAndMatchRuleId(
        Long matchId,
        Long matchRuleId
    );
}
