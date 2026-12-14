package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;

public record SshRedCaseProgressResponse(

        String caseCode,

        String title,

        String category,

        String status,

        boolean initialized,

        boolean submitted,

        long revision,

        Instant updatedAt,

        Instant submittedAt

) {
}
