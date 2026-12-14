BEGIN;

SET LOCAL search_path TO public, pg_catalog;
SET LOCAL lock_timeout = '5s';

CREATE TABLE ssh_interactive_results (

    id UUID PRIMARY KEY,

    session_id UUID NOT NULL
        REFERENCES ssh_interactive_sessions(id),

    actor_id BIGINT NOT NULL
        REFERENCES users(id),

    participant_role VARCHAR(10) NOT NULL
        CHECK (participant_role IN ('RED', 'BLUE')),

    status VARCHAR(20) NOT NULL
        CHECK (
            status IN (
                'PENDING',
                'PROVISIONAL',
                'PENDING_REVIEW',
                'READY',
                'FINALIZED'
            )
        ),

    score NUMERIC(12, 2) NOT NULL
        CHECK (score >= 0),

    max_score NUMERIC(12, 2)
        CHECK (max_score > 0),

    rubric_version INTEGER NOT NULL
        CHECK (rubric_version > 0),

    revision BIGINT NOT NULL DEFAULT 0
        CHECK (revision >= 0),

    evaluated_at TIMESTAMPTZ NOT NULL,

    finalized_at TIMESTAMPTZ,

    finalized_by BIGINT
        REFERENCES users(id),

    UNIQUE (session_id, actor_id),

    CHECK (
        max_score IS NULL
        OR score <= max_score
    ),

    CHECK (
        (status = 'FINALIZED')
        = (finalized_at IS NOT NULL)
    ),

    CHECK (
        (status = 'FINALIZED')
        = (finalized_by IS NOT NULL)
    ),

    CHECK (
        finalized_at IS NULL
        OR finalized_at >= evaluated_at
    )
);

CREATE INDEX idx_ssh_interactive_result_session
    ON ssh_interactive_results(
        session_id,
        participant_role,
        status
    );

COMMENT ON TABLE ssh_interactive_results IS
    'Assessment results for educational simulations';

COMMIT;
