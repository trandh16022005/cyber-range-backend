package com.cyberrange.backend.match.service;

import com.cyberrange.backend.exercise.entity.Exercise;
import com.cyberrange.backend.match.entity.Match;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class MatchExerciseProjectionService {

    @Transactional(propagation = Propagation.MANDATORY)
    public void synchronize(
            Match match,
            Instant now
    ) {
        Exercise exercise = match.getExercise();

        String projectedStatus =
                match.getStatus().toExerciseStatus();

        if (!projectedStatus.equals(exercise.getStatus())) {
            exercise.transitionTo(
                    projectedStatus,
                    now
            );
        }
    }
}
