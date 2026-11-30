package com.cyberrange.backend.practice.challenge.netwatch.dto;

import java.math.BigDecimal;

public record FlagSubmissionResponse(

        boolean correct,

        String status,

        String message,

        BigDecimal score,

        BigDecimal maxScore,

        String writeup

) {
}