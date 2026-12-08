package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultData;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class OSIVaultScoringEngine {

    private static final BigDecimal ONE_HUNDRED =
            new BigDecimal("100");

    public BigDecimal calculatePenalty(
            int maxScore,
            int hintsUsed
    ) {

        if (maxScore <= 0) {
            throw new IllegalArgumentException(
                    "Maximum score must be positive."
            );
        }

        int penaltyPercent =
                OSIVaultData.cumulativeHintPenaltyPercent(
                        hintsUsed
                );

        return BigDecimal.valueOf(maxScore)
                .multiply(BigDecimal.valueOf(penaltyPercent))
                .divide(
                        ONE_HUNDRED,
                        2,
                        RoundingMode.HALF_UP
                );
    }

    public BigDecimal calculateAwardedScore(
            int maxScore,
            int hintsUsed
    ) {

        BigDecimal penalty =
                calculatePenalty(maxScore, hintsUsed);

        return BigDecimal.valueOf(maxScore)
                .subtract(penalty)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal maximumScore() {

        return OSIVaultData.MAX_SCORE;
    }
}
