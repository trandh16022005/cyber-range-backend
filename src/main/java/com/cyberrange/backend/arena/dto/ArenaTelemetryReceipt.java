package com.cyberrange.backend.arena.dto;

import java.util.UUID;

public record ArenaTelemetryReceipt(
        UUID telemetryId,
        Long eventId,
        Long evidenceId,
        boolean duplicate
) {
}
