package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Component
class SshClassificationEvaluator {

    private final SshAssessmentTruthRepository truthRepository;

    private final SshAssessmentRules rules;

    SshClassificationEvaluator(

            SshAssessmentTruthRepository truthRepository,

            SshAssessmentRules rules

    ) {

        this.truthRepository = truthRepository;
        this.rules = rules;
    }

    @Transactional(readOnly = true)
    public SshClassificationEvaluation evaluate(

            UUID sessionId,

            UUID recordKey,

            SshBlueClassification submittedClassification

    ) {

        Objects.requireNonNull(sessionId);

        Objects.requireNonNull(recordKey);

        Objects.requireNonNull(submittedClassification);

        var truth = truthRepository.find(
                sessionId,
                recordKey
        );

        if (truth.isEmpty()) {

            return new SshClassificationEvaluation(

                    false,

                    false,

                    0,

                    rules.version()
            );
        }

        var expected = truth.get();

        if (expected.rubricVersion() != rules.version()) {

            throw new IllegalStateException(
                    "Assessment rubric version mismatch"
            );
        }

        boolean correct =
                expected.expectedClassification()
                        == submittedClassification;

        int points = rules.points(

                correct

                        ? SshAssessmentRuleType
                            .CORRECT_CLASSIFICATION

                        : SshAssessmentRuleType
                            .INCORRECT_CLASSIFICATION
        );

        return new SshClassificationEvaluation(

                true,

                correct,

                points,

                rules.version()
        );
    }
}
