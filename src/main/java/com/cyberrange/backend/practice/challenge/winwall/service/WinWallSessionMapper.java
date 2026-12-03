package com.cyberrange.backend.practice.challenge.winwall.service;

import com.cyberrange.backend.practice.challenge.winwall.data.WinWallData;
import com.cyberrange.backend.practice.challenge.winwall.dto.WinWallResponses.SessionResponse;
import com.cyberrange.backend.practice.challenge.winwall.model.WinWallSession;
import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

@Component
public class WinWallSessionMapper {

    private static final BigDecimal ZERO_SCORE =
            BigDecimal.ZERO.setScale(2);

    public SessionResponse toResponse(
            PracticeLabAttempt attempt,
            WinWallSession session
    ) {

        Objects.requireNonNull(session);

        boolean started = attempt != null;

        boolean active =
                started && attempt.isActive();

        boolean completed =
                started && attempt.isCompleted();

        String status = started
                ? attempt.getStatus()
                : "NOT_STARTED";

        BigDecimal score = started
                && attempt.getScore() != null
                ? attempt.getScore()
                : ZERO_SCORE;

        BigDecimal maxScore = started
                ? attempt.getMaxScore()
                : WinWallData.MAX_SCORE;

        return new SessionResponse(
                started ? attempt.getId() : null,
                status,
                session.revision(),
                started,
                active,
                completed,
                session.profiles(),
                session.rules(),
                session.configurationChecked(),
                session.hintRevealed(),
                session.hintRevealed()
                        ? WinWallData.HINT
                        : null,
                score,
                maxScore
        );
    }
}