package com.cyberrange.backend.exercise.sshinteractive;

import java.util.List;
import java.util.UUID;

public record SshObservationPageResponse(

        UUID sessionId,

        List<SshAuthenticationObservation> observations,

        int page,

        int size,

        long totalElements,

        long totalPages,

        boolean hasNext,

        boolean simulated

) {

    public SshObservationPageResponse {

        observations = List.copyOf(observations);
    }
}
