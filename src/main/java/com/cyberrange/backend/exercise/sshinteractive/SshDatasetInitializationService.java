package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.UUID;

@Service
@Transactional
public class SshDatasetInitializationService {

    private final SshInteractiveSessionRepository sessions;

    private final SshAuthenticationObservationRepository observations;

    private final SshAuthenticationDatasetGenerator generator;

    private final SshInteractiveAuthorization authorization;

    private final SshDatasetIntegrityValidator integrity;
    private final SshAssessmentTruthRepository truth;

    public SshDatasetInitializationService(

            SshInteractiveSessionRepository sessions,

            SshAuthenticationObservationRepository observations,

            SshAuthenticationDatasetGenerator generator,

            SshInteractiveAuthorization authorization,

            SshDatasetIntegrityValidator integrity,

            SshAssessmentTruthRepository truth

    ) {

        this.sessions = sessions;
        this.observations = observations;
        this.generator = generator;
        this.authorization = authorization;
        this.integrity = integrity;
        this.truth = truth;
    }

    // ==========================================
    // INITIALIZE DATASET
    // ==========================================

    public SshDatasetInitializationResponse initialize(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        SshInteractiveSession session =
                sessions.findByIdForUpdate(sessionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Interactive session not found"
                                )
                        );

        authorization.requireManager(
                session.exerciseId(),
                actorId,
                authenticatedRole
        );

        if (session.status() != SshInteractiveStatus.CREATED) {

            throw new BusinessException(
                    "Dataset initialization requires CREATED status"
            );
        }

        int expectedCount =
                SshInteractiveConstants.INITIAL_OBSERVATION_COUNT;

        long existingCount =
                observations.countBySessionId(sessionId);

        // ======================================
        // IDEMPOTENT INITIALIZATION
        // ======================================

        if (existingCount == expectedCount) {

            integrity.requireValidBaseline(session);

            return response(
                    session,
                    existingCount,
                    true,
                    true
            );
        }

        if (existingCount != 0
                || truth.countBySessionId(sessionId) != 0) {

            throw new BusinessException(
                    "Unexpected existing dataset. "
                            + "Administrative review required."
            );
        }

        // ======================================
        // GENERATE SYNTHETIC DATASET
        // ======================================

        SshAuthenticationDataset dataset =
                generator.generateBaseline(
                        session.id(),
                        session.createdAt()
                );

        validateDataset(session, dataset);

        // ======================================
        // PERSIST DATASET
        // ======================================

        observations.insertAll(
                session.id(),
                dataset.observations()
        );

        truth.insertBaseline(
                session.id(),
                dataset.observations()
        );

        long persistedCount =
                observations.countBySessionId(session.id());

        if (persistedCount != expectedCount) {

            throw new BusinessException(
                    "Dataset persistence verification failed"
            );
        }

        integrity.requireValidBaseline(session);

        return response(
                session,
                persistedCount,
                true,
                false
        );
    }

    // ==========================================
    // DATASET VALIDATION
    // ==========================================

    private void validateDataset(

            SshInteractiveSession session,

            SshAuthenticationDataset dataset

    ) {

        if (!session.id().equals(dataset.sessionId())) {

            throw new BusinessException(
                    "Dataset session mismatch"
            );
        }

        if (dataset.accounts().size()
                != SshInteractiveConstants.NORMAL_ACCOUNT_COUNT) {

            throw new BusinessException(
                    "Invalid account count"
            );
        }

        if (dataset.sources().size()
                != SshInteractiveConstants.NORMAL_SOURCE_COUNT) {

            throw new BusinessException(
                    "Invalid source count"
            );
        }

        if (dataset.observations().size()
                != SshInteractiveConstants.INITIAL_OBSERVATION_COUNT) {

            throw new BusinessException(
                    "Invalid observation count"
            );
        }

        var accounts = new HashSet<>(dataset.accounts());

        var sources = new HashSet<>(dataset.sources());

        var keys = new HashSet<UUID>();

        if (accounts.size() != dataset.accounts().size()
                || sources.size() != dataset.sources().size()) {

            throw new BusinessException(
                    "Duplicate dataset labels"
            );
        }

        var earliest =
                session.createdAt().minusSeconds(86400);

        for (var item : dataset.observations()) {

            if (!session.id().equals(item.sessionId())) {

                throw new BusinessException(
                        "Observation session mismatch"
                );
            }

            if (!keys.add(item.recordKey())) {

                throw new BusinessException(
                        "Duplicate observation record key"
                );
            }

            if (!accounts.contains(item.accountLabel())
                    || !sources.contains(item.sourceLabel())) {

                throw new BusinessException(
                        "Unknown observation identity"
                );
            }

            if (item.observedAt().isBefore(earliest)
                    || !item.observedAt().isBefore(
                            session.createdAt()
                    )) {

                throw new BusinessException(
                        "Invalid historical observation timestamp"
                );
            }
        }
    }

    // ==========================================
    // DATASET STATUS
    // ==========================================

    @Transactional(readOnly = true)
    public SshDatasetInitializationResponse getStatus(

            UUID sessionId,

            long actorId,

            String authenticatedRole

    ) {

        SshInteractiveSession session =
                sessions.findById(sessionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Interactive session not found"
                                )
                        );

        authorization.requireManager(
                session.exerciseId(),
                actorId,
                authenticatedRole
        );

        long count =
                observations.countBySessionId(sessionId);

        return response(
                session,
                count,
                count >= SshInteractiveConstants
                        .INITIAL_OBSERVATION_COUNT
                        && integrity.isBaselineValid(session),
                false
        );
    }

    // ==========================================
    // RESPONSE MAPPER
    // ==========================================

    private SshDatasetInitializationResponse response(

            SshInteractiveSession session,

            long observationCount,

            boolean initialized,

            boolean alreadyInitialized

    ) {

        return new SshDatasetInitializationResponse(

                session.id(),

                session.status().name(),

                observationCount,

                SshInteractiveConstants
                        .INITIAL_OBSERVATION_COUNT,

                initialized,

                alreadyInitialized,

                true,

                session.revision()
        );
    }
}
