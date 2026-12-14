BEGIN;

SET LOCAL search_path TO public, pg_catalog;
SET LOCAL lock_timeout = '5s';

CREATE TABLE ssh_interactive_sessions (
    id UUID PRIMARY KEY,

    exercise_id BIGINT NOT NULL
        REFERENCES exercises(id),

    created_by BIGINT NOT NULL
        REFERENCES users(id),

    status VARCHAR(20) NOT NULL DEFAULT 'CREATED'
        CHECK (status IN (
            'CREATED',
            'READY',
            'RUNNING',
            'FINISHED',
            'CANCELLED'
        )),

    duration_seconds INTEGER NOT NULL DEFAULT 1200
        CHECK (duration_seconds = 1200),

    started_at TIMESTAMPTZ,
    deadline_at TIMESTAMPTZ,
    finished_at TIMESTAMPTZ,

    revision BIGINT NOT NULL DEFAULT 0
        CHECK (revision >= 0),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CHECK (
        (started_at IS NULL AND deadline_at IS NULL)
        OR
        (
            started_at IS NOT NULL
            AND deadline_at IS NOT NULL
            AND deadline_at = started_at + INTERVAL '20 minutes'
        )
    ),

    CHECK (
        status NOT IN ('RUNNING', 'FINISHED')
        OR started_at IS NOT NULL
    ),

    CHECK (
        (status IN ('FINISHED', 'CANCELLED'))
        = (finished_at IS NOT NULL)
    )
);

CREATE UNIQUE INDEX uq_ssh_interactive_active_exercise
    ON ssh_interactive_sessions(exercise_id)
    WHERE status IN ('CREATED', 'READY', 'RUNNING');

CREATE TABLE ssh_interactive_observations (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    session_id UUID NOT NULL
        REFERENCES ssh_interactive_sessions(id),

    record_key UUID NOT NULL,

    observed_at TIMESTAMPTZ NOT NULL,

    source_label VARCHAR(100) NOT NULL,

    account_label VARCHAR(100) NOT NULL,

    outcome VARCHAR(20) NOT NULL
        CHECK (outcome IN (
            'ACCEPTED',
            'FAILED',
            'DISCONNECTED',
            'DENIED'
        )),

    details JSONB NOT NULL DEFAULT '{}'::jsonb
        CHECK (jsonb_typeof(details) = 'object'),

    UNIQUE (session_id, record_key)
);

CREATE INDEX idx_ssh_interactive_observation_time
    ON ssh_interactive_observations(
        session_id, observed_at DESC, id DESC
    );

CREATE INDEX idx_ssh_interactive_observation_source
    ON ssh_interactive_observations(
        session_id, source_label
    );

CREATE INDEX idx_ssh_interactive_observation_account
    ON ssh_interactive_observations(
        session_id, account_label
    );

CREATE TABLE ssh_interactive_reviews (
    id UUID PRIMARY KEY,

    session_id UUID NOT NULL
        REFERENCES ssh_interactive_sessions(id),

    actor_id BIGINT NOT NULL
        REFERENCES users(id),

    classification VARCHAR(24) NOT NULL
        CHECK (classification IN (
            'NORMAL',
            'SUSPICIOUS',
            'INSUFFICIENT_EVIDENCE'
        )),

    evidence_keys JSONB NOT NULL
        CHECK (jsonb_typeof(evidence_keys) = 'array'),

    reasoning TEXT NOT NULL
        CHECK (
            char_length(btrim(reasoning))
            BETWEEN 1 AND 4000
        ),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE ssh_interactive_sessions IS
    'Isolated educational SSH observation simulation';

COMMENT ON TABLE ssh_interactive_observations IS
    'Synthetic authentication records, not network traffic';

COMMIT;
