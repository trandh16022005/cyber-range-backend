package com.cyberrange.backend.exercise.sshinteractive;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

record SshBluePerformanceSummary(

        UUID sessionId,

        long actorId,

        int totalInvestigations,

        int evaluatedInvestigations,

        int correctInvestigations,

        int incorrectInvestigations,

        int missingTruthInvestigations,

        int mixedEvidenceInvestigations,

        int duplicateEvidenceInvestigations,

        int createdScoreEntries,

        boolean classificationEvaluationComplete,

        SshScoreSummary score,

        int rubricVersion,

        Instant evaluatedAt

) {

    BigDecimal normalizedScore() {

        if (totalInvestigations < 0
                || correctInvestigations < 0
                || correctInvestigations > totalInvestigations) {

            throw new IllegalStateException(
                    "Invalid investigation counters"
            );
        }

        if (totalInvestigations == 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return BigDecimal.valueOf(correctInvestigations)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(totalInvestigations),
                        2,
                        RoundingMode.HALF_UP
                );
    }
}
