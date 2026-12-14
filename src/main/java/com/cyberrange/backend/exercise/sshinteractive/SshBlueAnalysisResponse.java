package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SshBlueAnalysisResponse(

        UUID sessionId,

        SshBlueAnalysisDimension dimension,

        String search,

        int page,

        int size,

        long totalElements,

        long totalPages,

        boolean hasNext,

        boolean simulated,

        Instant serverTime,

        List<SshBlueAnalysisItem> items

) {

    public SshBlueAnalysisResponse {

        items = List.copyOf(items);
    }
}
