package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;

@Component
public class SshDatasetIntegrityValidator {

    private final SshAuthenticationObservationRepository observations;
    private final SshAuthenticationDatasetGenerator generator;
    private final SshAssessmentTruthRepository truth;

    public SshDatasetIntegrityValidator(
            SshAuthenticationObservationRepository observations,
            SshAuthenticationDatasetGenerator generator,
            SshAssessmentTruthRepository truth
    ) {
        this.observations = observations;
        this.generator = generator;
        this.truth = truth;
    }

    public boolean isBaselineValid(
            SshInteractiveSession session
    ) {
        Objects.requireNonNull(session);

        var expected = generator.generateBaseline(
                session.id(),
                session.createdAt()
        );

        var actual = observations.findBaseline(
                session.id(),
                session.createdAt()
        );

        int required =
                SshInteractiveConstants.INITIAL_OBSERVATION_COUNT;

        if (!session.id().equals(expected.sessionId())
                || expected.observations().size() != required
                || actual.size() != required) {
            return false;
        }

        var expectedRecords =
                new HashSet<>(expected.observations());

        var actualRecords =
                new HashSet<>(actual);

        if (expectedRecords.size() != required
                || actualRecords.size() != required) {
            return false;
        }

        return expectedRecords.equals(actualRecords)
                && truth.hasCompleteNormalBaseline(session.id());
    }

    public void requireValidBaseline(
            SshInteractiveSession session
    ) {
        if (!isBaselineValid(session)) {
            throw new BusinessException(
                    "Baseline dataset integrity validation failed"
            );
        }
    }
}