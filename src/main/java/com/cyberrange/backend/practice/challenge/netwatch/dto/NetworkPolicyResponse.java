package com.cyberrange.backend.practice.challenge.netwatch.dto;

import java.util.List;

public record NetworkPolicyResponse(

        String id,

        String name,

        String description,

        String scope,

        List<String> rules,

        List<String> approvedServices,

        String status

) {
}