BEGIN;

SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

CREATE TABLE public.arena_objective_submissions (
    id UUID PRIMARY KEY,

    match_id BIGINT NOT NULL
        REFERENCES public.matches(id),

    session_id UUID NOT NULL
        REFERENCES public.competition_arena_sessions(id),

    rule_id BIGINT NOT NULL,

    evidence_id BIGINT NOT NULL
        REFERENCES public.evidence(id),

    submitted_by BIGINT NOT NULL
        REFERENCES public.users(id),

    side VARCHAR(10) NOT NULL
        CHECK (side IN ('RED', 'BLUE')),

    report TEXT NOT NULL
        CHECK (length(btrim(report)) BETWEEN 1 AND 4000),

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),

    reviewed_by BIGINT
        REFERENCES public.users(id),

    review_comment TEXT,

    score_ledger_id BIGINT UNIQUE
        REFERENCES public.match_score_ledger(id),

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    reviewed_at TIMESTAMPTZ,

    CONSTRAINT fk_arena_objective_rule
        FOREIGN KEY (match_id, rule_id)
        REFERENCES public.match_scoring_rules(match_id, id),

    CONSTRAINT uq_arena_objective_evidence
        UNIQUE (match_id, rule_id, evidence_id),

    CONSTRAINT chk_arena_objective_review
        CHECK (
            (
                status = 'PENDING'
                AND reviewed_by IS NULL
                AND reviewed_at IS NULL
                AND review_comment IS NULL
                AND score_ledger_id IS NULL
            )
            OR
            (
                status IN ('APPROVED', 'REJECTED')
                AND reviewed_by IS NOT NULL
                AND reviewed_at IS NOT NULL
                AND length(btrim(review_comment)) BETWEEN 1 AND 1000
                AND review_comment IS NOT NULL
                AND (
                    (status = 'APPROVED' AND score_ledger_id IS NOT NULL)
                    OR
                    (status = 'REJECTED' AND score_ledger_id IS NULL)
                )
            )
        )
);

CREATE INDEX idx_arena_objective_match_status
    ON public.arena_objective_submissions(match_id, status);

COMMIT;
