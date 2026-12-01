package com.cyberrange.backend.practice.challenge.rootquest.model;

import java.time.Instant;

public record TerminalHistoryEntry(
        long sequence,
        String prompt,
        String command,
        String output,
        boolean successful,
        Instant timestamp
) {
}