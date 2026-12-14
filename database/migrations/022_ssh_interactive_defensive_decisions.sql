BEGIN;

SET LOCAL search_path TO public, pg_catalog;
SET LOCAL lock_timeout = '5s';

CREATE TABLE ssh_interactive_defensive_decisions (

    id UUID PRIMARY KEY,

    session_id UUID NOT NULL
        REFERENCES ssh_interactive_sessions(id),

    actor_id BIGINT NOT NULL
        REFERENCES users(id),

    target_type VARCHAR(20) NOT NULL
        CHECK (target_type IN ('ACCOUNT', 'SOURCE')),

    target_label VARCHAR(100) NOT NULL
        CHECK (char_length(btrim(target_label)) > 0),

    decision VARCHAR(20) NOT NULL
        CHECK (decision IN ('RESTRICT', 'RESTORE')),

    evidence_key UUID NOT NULL,

    reasoning TEXT NOT NULL
        CHECK (
            char_length(btrim(reasoning))
                BETWEEN 1 AND 4000
        ),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    FOREIGN KEY (session_id, evidence_key)
        REFERENCES ssh_interactive_observations(
            session_id,
            record_key
        )
);

CREATE INDEX idx_ssh_defensive_decisions_session
    ON ssh_interactive_defensive_decisions(
        session_id,
        created_at DESC,
        id DESC
    );

COMMENT ON TABLE ssh_interactive_defensive_decisions IS
    'Defensive decision records for educational simulations only';

COMMIT;
