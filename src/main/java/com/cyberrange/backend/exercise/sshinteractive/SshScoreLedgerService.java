package com.cyberrange.backend.exercise.sshinteractive;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional
class SshScoreLedgerService {

    private static final String INITIAL_KEY =
            "INITIAL_SCORE";

    private final SshInteractiveSessionRepository sessions;

    private final SshScoreLedgerRepository ledger;

    private final SshAssessmentRules rules;

    private final SshInteractiveAuthorization authorization;

    SshScoreLedgerService(

            SshInteractiveSessionRepository sessions,

            SshScoreLedgerRepository ledger,

            SshAssessmentRules rules,

            SshInteractiveAuthorization authorization

    ) {

        this.sessions = sessions;
        this.ledger = ledger;
        this.rules = rules;
        this.authorization = authorization;
    }

    // ==========================================
    // INITIALIZE PERSONAL SCORE
    // ==========================================

    public SshScoreWriteResult initialize(

            UUID sessionId,

            long actorId

    ) {

        requireScoringSession(
                sessionId,
                actorId
        );

        return append(

                sessionId,

                actorId,

                SshAssessmentRuleType.INITIAL_SCORE,

                INITIAL_KEY,

                null,

                "Initial assessment score"
        );
    }

    // ==========================================
    // RECORD INTERNAL ASSESSMENT RESULT
    // ==========================================

    public SshScoreWriteResult record(

            UUID sessionId,

            long actorId,

            SshAssessmentRuleType ruleType,

            String deduplicationKey,

            UUID referenceId,

            String reason

    ) {

        Objects.requireNonNull(ruleType);

        if (ruleType
                == SshAssessmentRuleType.INITIAL_SCORE) {

            throw new BusinessException(
                    "Use score initialization"
            );
        }

        if (deduplicationKey == null
                || deduplicationKey.isBlank()
                || deduplicationKey.length() > 200
                || INITIAL_KEY.equals(
                        deduplicationKey.strip()
                )) {

            throw new BusinessException(
                    "Invalid score deduplication key"
            );
        }

        if (referenceId == null) {

            throw new BusinessException(
                    "Score reference is required"
            );
        }

        requireScoringSession(
                sessionId,
                actorId
        );

        if (ledger.findByKey(

                sessionId,

                actorId,

                INITIAL_KEY

        ).isEmpty()) {

            throw new BusinessException(
                    "Score has not been initialized"
            );
        }

        return append(

                sessionId,

                actorId,

                ruleType,

                deduplicationKey.strip(),

                referenceId,

                reason
        );
    }

    // ==========================================
    // READ INTERNAL SCORE SUMMARY
    // ==========================================

    @Transactional(readOnly = true)
    public SshScoreSummary summarize(

            UUID sessionId,

            long actorId

    ) {

        return ledger.summarize(

                sessionId,

                actorId,

                rules.version(),

                Instant.now()
        );
    }

    // ==========================================
    // READ INTERNAL AUDIT HISTORY
    // ==========================================

    @Transactional(readOnly = true)
    public List<SshScoreEntry> history(

            UUID sessionId,

            long actorId,

            int page,

            int size

    ) {

        return ledger.findByActor(

                sessionId,

                actorId,

                page,

                size
        );
    }

    // ==========================================
    // SESSION AND PARTICIPANT GUARD
    // ==========================================

    private void requireScoringSession(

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
                != SshInteractiveStatus.RUNNING
                && session.status()
                != SshInteractiveStatus.FINISHED) {

            throw new BusinessException(
                    "Session is unavailable for assessment"
            );
        }
    }

    // ==========================================
    // IDEMPOTENT SCORE APPEND
    // ==========================================

    private SshScoreWriteResult append(

            UUID sessionId,

            long actorId,

            SshAssessmentRuleType ruleType,

            String deduplicationKey,

            UUID referenceId,

            String reason

    ) {

        if (reason == null
                || reason.isBlank()
                || reason.length() > 2000) {

            throw new BusinessException(
                    "Invalid score reason"
            );
        }

        int points = rules.points(ruleType);

        var entry = new SshScoreEntry(

                UUID.randomUUID(),

                sessionId,

                actorId,

                ruleType,

                points,

                deduplicationKey,

                referenceId,

                rules.version(),

                reason.strip(),

                Instant.now()
                        .truncatedTo(ChronoUnit.MICROS)
        );

        boolean created = ledger.insert(entry);

        if (created) {

            return new SshScoreWriteResult(
                    true,
                    entry
            );
        }

        var existing = ledger.findByKey(

                sessionId,

                actorId,

                deduplicationKey

        ).orElseThrow(() ->
                new IllegalStateException(
                        "Existing score entry not found"
                )
        );

        if (existing.ruleType() != ruleType
                || existing.points() != points
                || existing.rubricVersion()
                    != rules.version()
                || !Objects.equals(
                        existing.referenceId(),
                        referenceId
                )) {

            throw new BusinessException(
                    "Conflicting score deduplication key"
            );
        }

        return new SshScoreWriteResult(

                false,

                existing
        );
    }
}
