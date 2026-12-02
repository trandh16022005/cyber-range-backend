package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.util.List;

public record EduVaultFinding(
        String findingCode,
        String title,
        String description,
        boolean satisfied,
        List<String> evidenceIds
) {

    public EduVaultFinding {
        evidenceIds = List.copyOf(evidenceIds);
    }
}
