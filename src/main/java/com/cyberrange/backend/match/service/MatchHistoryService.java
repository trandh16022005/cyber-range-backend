package com.cyberrange.backend.match.service;

import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.entity.MatchStateHistory;
import com.cyberrange.backend.match.enums.MatchAction;
import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchStateHistoryRepository;
import com.cyberrange.backend.user.entity.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class MatchHistoryService {

    private final MatchStateHistoryRepository repository;

    public MatchHistoryService(
            MatchStateHistoryRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(
            Match match,
            MatchStatus previousStatus,
            MatchAction action,
            User actor,
            String reason,
            Instant now
    ) {
        MatchStateHistory history =
                new MatchStateHistory(
                        match,
                        previousStatus,
                        match.getStatus(),
                        action,
                        actor,
                        reason,
                        match.getRevision(),
                        now
                );

        repository.save(history);
    }
}
