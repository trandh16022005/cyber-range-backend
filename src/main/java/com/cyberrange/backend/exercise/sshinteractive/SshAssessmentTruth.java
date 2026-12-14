package com.cyberrange.backend.exercise.sshinteractive;

import java.util.Objects;
import java.util.UUID;

record SshAssessmentTruth(

        UUID sessionId,

        UUID recordKey,

        SshBlueClassification expectedClassification,

        int rubricVersion

) {

    SshAssessmentTruth {

        Objects.requireNonNull(sessionId);

        Objects.requireNonNull(recordKey);

        Objects.requireNonNull(expectedClassification);

        if (rubricVersion < 1) {

            throw new IllegalArgumentException(
                    "Invalid rubric version"
            );
        }
    }
}
