package com.cyberrange.backend.competition.repository;

import com.cyberrange.backend.competition.entity.MatchResult;

import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface MatchResultRepository
        extends Repository<MatchResult, Long> {

    <S extends MatchResult> S save(S entity);

    Optional<MatchResult> findById(Long matchId);

    boolean existsById(Long matchId);
}
