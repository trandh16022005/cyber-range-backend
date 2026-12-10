package com.cyberrange.backend.match.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.match.repository.MatchRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchIntegrationGuard {

    private final MatchRepository matches;

    public MatchIntegrationGuard(
            MatchRepository matches
    ) {
        this.matches = matches;
    }

    /**
     * Caller must hold the Exercise write lock.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void requireLegacyExercise(Long exerciseId) {

        if (matches.existsByExercise_Id(exerciseId)) {
            throw new BusinessException(
                    "This exercise is managed by Match Engine"
            );
        }
    }

    /**
     * Caller must hold the Exercise write lock.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void requireParticipantChangesAllowed(
            Long exerciseId
    ) {
        matches.findByExerciseIdForUpdate(exerciseId)
                .ifPresent(match -> {
                    if (!match.getStatus()
                            .allowsParticipantChanges()) {

                        throw new BusinessException(
                                "Match participants are locked "
                                        + "after CREATED status"
                        );
                    }
                });
    }
}
