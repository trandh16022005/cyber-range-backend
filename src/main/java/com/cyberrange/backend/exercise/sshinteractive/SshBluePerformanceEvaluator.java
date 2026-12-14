package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
class SshBluePerformanceEvaluator {

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveAuthorization authorization;

    private final SshBluePerformanceRepository performance;

    private final SshAssessmentTruthRepository truthRepository;

    private final SshAssessmentRules rules;

    private final SshScoreLedgerService ledger;

    private final SshDatasetIntegrityValidator integrity;

    SshBluePerformanceEvaluator(

            SshInteractiveSessionRepository sessions,

            SshInteractiveAuthorization authorization,

            SshBluePerformanceRepository performance,

            SshAssessmentTruthRepository truthRepository,

            SshAssessmentRules rules,

            SshScoreLedgerService ledger,
            SshDatasetIntegrityValidator integrity

    ) {

        this.sessions = sessions;
        this.authorization = authorization;
        this.performance = performance;
        this.truthRepository = truthRepository;
        this.rules = rules;
        this.ledger = ledger;
        this.integrity = integrity;
    }

    // ==========================================
    // EVALUATE FINISHED SESSION
    // ==========================================

    public SshBluePerformanceSummary evaluate(

            UUID sessionId,

            long actorId

    ) {

        var session = sessions
                .findByIdForUpdate(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Interactive session not found"
                        )
                );

        authorization.requireDefensiveReview(

                session.exerciseId(),

                actorId,

                "STUDENT"
        );

        if (session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Performance evaluation requires a finished session"
            );
        }

        integrity.requireValidBaseline(session);

        var investigations =
                performance.findInvestigations(
                        sessionId,
                        actorId
                );

        // ======================================
        // EVALUATION COUNTERS
        // ======================================

        for (var investigation : investigations) {

            if (investigation.evidenceKeys().isEmpty()) {
                throw new BusinessException(
                        "Investigation evidence is incomplete"
                );
            }

            for (UUID key : investigation.evidenceKeys()) {

                var truth = truthRepository.find(
                        sessionId,
                        key
                ).orElseThrow(() ->
                        new BusinessException(
                                "Assessment truth is incomplete"
                        )
                );

                if (truth.rubricVersion() != rules.version()) {
                    throw new BusinessException(
                            "Assessment rubric version mismatch"
                    );
                }
            }
        }

        int evaluated = 0;

        int correct = 0;

        int incorrect = 0;

        int missingTruth = 0;

        int mixedEvidence = 0;

        int duplicateEvidence = 0;

        int createdEntries = 0;

        Set<UUID> consumedEvidence =
                new HashSet<>();

        // ======================================
        // INITIALIZE SCORE
        // ======================================

        var initial = ledger.initialize(

                sessionId,

                actorId
        );

        if (initial.created()) {

            createdEntries++;
        }

        // ======================================
        // EVALUATE PERSISTED SUBMISSIONS
        // ======================================

        for (var investigation : investigations) {

            var evidenceKeys =
                    investigation.evidenceKeys();

            if (evidenceKeys.isEmpty()) {

                missingTruth++;

                continue;
            }

            Set<UUID> uniqueEvidence =
                    new HashSet<>(evidenceKeys);

            if (uniqueEvidence.size()
                    != evidenceKeys.size()) {

                duplicateEvidence++;

                continue;
            }

            boolean alreadyConsumed =
                    uniqueEvidence.stream()
                            .anyMatch(
                                    consumedEvidence::contains
                            );

            if (alreadyConsumed) {

                duplicateEvidence++;

                continue;
            }

            // ==================================
            // VALIDATE INTERNAL ANSWER LABELS
            // ==================================

            Set<SshBlueClassification> expectedLabels =
                    new HashSet<>();

            boolean incomplete = false;

            for (UUID evidenceKey : evidenceKeys) {

                var truth = truthRepository.find(

                        sessionId,

                        evidenceKey
                );

                if (truth.isEmpty()) {

                    incomplete = true;

                    break;
                }

                if (truth.get().rubricVersion()
                        != rules.version()) {

                    throw new IllegalStateException(
                            "Assessment rubric version mismatch"
                    );
                }

                expectedLabels.add(
                        truth.get()
                                .expectedClassification()
                );
            }

            if (incomplete) {

                throw new BusinessException(
                        "Assessment truth is incomplete"
                );
            }

            if (expectedLabels.size() != 1) {

                mixedEvidence++;

                continue;
            }

            // ==================================
            // EVALUATE CLASSIFICATION
            // ==================================

            var expected =
                    expectedLabels.iterator().next();

            boolean classificationCorrect =
                    expected
                        == investigation.classification();

            SshAssessmentRuleType rule;

            String reason;

            if (classificationCorrect) {

                rule = SshAssessmentRuleType
                        .CORRECT_CLASSIFICATION;

                reason =
                        "Classification matched assessment criteria";

                correct++;

            } else {

                rule = SshAssessmentRuleType
                        .INCORRECT_CLASSIFICATION;

                reason =
                        "Classification did not match assessment criteria";

                incorrect++;
            }

            // ==================================
            // PERSIST IDEMPOTENT SCORE ENTRY
            // ==================================

            String deduplicationKey =
                    "CLASSIFICATION:"
                        + investigation.id();

            var result = ledger.record(

                    sessionId,

                    actorId,

                    rule,

                    deduplicationKey,

                    investigation.id(),

                    reason
            );

            if (result.created()) {

                createdEntries++;
            }

            consumedEvidence.addAll(
                    uniqueEvidence
            );

            evaluated++;
        }

        // ======================================
        // FINAL INTERNAL SUMMARY
        // ======================================

        boolean classificationComplete =
                missingTruth == 0
                    && mixedEvidence == 0;

        return new SshBluePerformanceSummary(

                sessionId,

                actorId,

                investigations.size(),

                evaluated,

                correct,

                incorrect,

                missingTruth,

                mixedEvidence,

                duplicateEvidence,

                createdEntries,

                classificationComplete,

                ledger.summarize(
                        sessionId,
                        actorId
                ),

                rules.version(),

                Instant.now()
        );
    }
}
