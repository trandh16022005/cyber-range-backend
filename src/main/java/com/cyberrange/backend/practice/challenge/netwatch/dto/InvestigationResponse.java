package com.cyberrange.backend.practice.challenge.netwatch.dto;

public record InvestigationResponse(

        boolean correct,

        String status,

        String message,

        String flag

) {
}