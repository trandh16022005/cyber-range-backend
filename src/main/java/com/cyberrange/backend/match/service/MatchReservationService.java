package com.cyberrange.backend.match.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.match.entity.Match;
import com.cyberrange.backend.match.repository.MatchRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchReservationService {

    private final MatchRepository repository;

    public MatchReservationService(
            MatchRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void requireAvailable(Match candidate) {

        repository.findByArenaReservedTrue()
                .ifPresent(current -> {
                    if (!current.getId().equals(candidate.getId())) {
                        throw new BusinessException(
                                "Another match reserves the arena"
                        );
                    }
                });
    }

    public void requireReserved(Match match) {
        if (!match.isArenaReserved()) {
            throw new BusinessException(
                    "Match has no arena reservation"
            );
        }
    }

    public void requireReleased(Match match) {
        if (match.isArenaReserved()) {
            throw new BusinessException(
                    "Arena release has not been confirmed"
            );
        }
    }
}
