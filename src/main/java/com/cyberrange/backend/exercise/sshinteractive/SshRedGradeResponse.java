package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Instant;
import java.util.UUID;

public record SshRedGradeResponse(

        UUID id,

        UUID sessionId,

        UUID reviewId,

        long actorId,

        long reviewerId,

        String caseCode,

        int completionPoints,

        int findingsPoints,

        int riskPoints,

        int recommendationPoints,

        int totalPoints,

        int rubricVersion,

        String comment,

        Instant reviewedAt

) {
}
