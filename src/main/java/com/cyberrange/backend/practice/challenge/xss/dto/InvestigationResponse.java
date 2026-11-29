package com.cyberrange.backend.practice.challenge.xss.dto;

public record InvestigationResponse(

        boolean correct,
        String status,
        String message,
        String flag

) {
}