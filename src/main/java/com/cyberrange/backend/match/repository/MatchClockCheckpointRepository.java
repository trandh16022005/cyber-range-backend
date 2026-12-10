package com.cyberrange.backend.match.repository;

import com.cyberrange.backend.match.entity.MatchClockCheckpoint;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchClockCheckpointRepository
        extends JpaRepository<MatchClockCheckpoint, Long> {
}
