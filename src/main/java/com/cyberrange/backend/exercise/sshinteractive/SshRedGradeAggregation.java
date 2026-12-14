package com.cyberrange.backend.exercise.sshinteractive;

import java.math.BigDecimal;
import java.util.UUID;

record SshRedGradeAggregation(

        UUID sessionId,

        long actorId,

        int totalCases,

        int submittedCases,

        int gradedCases,

        int pendingReviewCases,

        int completionPoints,

        int manualPoints,

        int totalPoints,

        int maxPoints,

        BigDecimal normalizedScore,

        boolean readyForFinalization,

        int rubricVersion

) {
}
