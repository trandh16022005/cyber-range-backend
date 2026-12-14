package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.UUID;

record SshScoreSummary(

        UUID sessionId,

        long actorId,

        boolean initialized,

        long initialScore,

        long earnedPoints,

        long deductedPoints,

        long rawScore,

        long totalScore,

        long entryCount,

        int rubricVersion,

        Instant evaluatedAt

) {
}
