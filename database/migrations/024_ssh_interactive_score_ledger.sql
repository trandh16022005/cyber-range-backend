BEGIN;

SET LOCAL search_path TO public, pg_catalog;
SET LOCAL lock_timeout = '5s';

CREATE TABLE ssh_interactive_score_ledger (

    id UUID PRIMARY KEY,

    session_id UUID NOT NULL
        REFERENCES ssh_interactive_sessions(id),

    actor_id BIGINT NOT NULL
        REFERENCES users(id),

    rule_type VARCHAR(50) NOT NULL
        CHECK (
            rule_type IN (
                'INITIAL_SCORE',
                'CORRECT_CLASSIFICATION',
                'CORRECT_DEFENSIVE_DECISION',
                'RELEVANT_EVIDENCE',
                'INCORRECT_CLASSIFICATION',
                'INCORRECT_SOURCE_RESTRICTION',
                'INCORRECT_ACCOUNT_RESTRICTION',
                'INAPPROPRIATE_SERVICE_IMPACT',
                'LEGITIMATE_ACCESS_RESTORATION'
            )
        ),

    points INTEGER NOT NULL
        CHECK (points BETWEEN -1000 AND 1000),

    deduplication_key VARCHAR(200) NOT NULL
        CHECK (
            char_length(btrim(deduplication_key)) > 0
        ),

    reference_id UUID,

    rubric_version INTEGER NOT NULL
        CHECK (rubric_version > 0),

    reason TEXT NOT NULL
        CHECK (
            char_length(btrim(reason))
                BETWEEN 1 AND 2000
        ),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_ssh_score_deduplication
        UNIQUE (
            session_id,
            actor_id,
            deduplication_key
        )
);

CREATE UNIQUE INDEX uq_ssh_score_initial
    ON ssh_interactive_score_ledger(
        session_id,
        actor_id
    )
    WHERE rule_type = 'INITIAL_SCORE';

CREATE INDEX idx_ssh_score_actor_history
    ON ssh_interactive_score_ledger(
        session_id,
        actor_id,
        created_at DESC,
        id DESC
    );

COMMENT ON TABLE ssh_interactive_score_ledger IS
    'Internal assessment ledger for educational simulations';

COMMIT;
