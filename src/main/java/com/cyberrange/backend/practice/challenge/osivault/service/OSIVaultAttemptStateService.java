package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultAttemptState;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultDataset;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultSession;
import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
public class OSIVaultAttemptStateService {

    private final OSIVaultDatasetEngine datasetEngine;

    private final OSIVaultAttemptStateCodec stateCodec;

    public OSIVaultAttemptStateService(
            OSIVaultDatasetEngine datasetEngine,
            OSIVaultAttemptStateCodec stateCodec
    ) {

        this.datasetEngine = datasetEngine;
        this.stateCodec = stateCodec;
    }

    public OSIVaultAttemptState createInitialState() {

        OSIVaultDataset dataset =
                datasetEngine.generate();

        return OSIVaultAttemptState.initial(dataset);
    }

    public Map<String, Object> createInitialResultData() {

        return stateCodec.encode(
                createInitialState()
        );
    }

    public OSIVaultAttemptState readState(
            PracticeLabAttempt attempt
    ) {

        Objects.requireNonNull(attempt);

        return stateCodec.decode(
                attempt.getResultData()
        );
    }

    public OSIVaultAttemptState updateSession(
            PracticeLabAttempt attempt,
            long expectedRevision,
            OSIVaultSession updatedSession
    ) {

        Objects.requireNonNull(attempt);
        Objects.requireNonNull(updatedSession);

        if (!attempt.isActive()) {

            throw new IllegalStateException(
                    "OSIVault attempt is not active."
            );
        }

        OSIVaultAttemptState currentState =
                readState(attempt);

        requireRevision(
                currentState,
                expectedRevision
        );

        OSIVaultAttemptState updatedState =
                currentState.withSession(updatedSession);

        attempt.updateResultData(
                stateCodec.encode(updatedState)
        );

        return updatedState;
    }

    public void requireRevision(
            OSIVaultAttemptState state,
            long expectedRevision
    ) {

        Objects.requireNonNull(state);

        if (expectedRevision < 0) {

            throw new IllegalArgumentException(
                    "Invalid expected revision."
            );
        }

        if (state.session().revision()
                != expectedRevision) {

            throw new IllegalStateException(
                    "OSIVault attempt revision conflict."
            );
        }
    }

    public Map<String, Object> encodeState(
            OSIVaultAttemptState state
    ) {

        return stateCodec.encode(state);
    }
}
