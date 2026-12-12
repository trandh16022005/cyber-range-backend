BEGIN;

SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

CREATE TABLE public.competition_arena_sessions (
    id UUID PRIMARY KEY,

    match_id BIGINT NOT NULL UNIQUE,

    arena_type VARCHAR(20) NOT NULL,

    status VARCHAR(30) NOT NULL
        DEFAULT 'PREPARING',

    desired_running BOOLEAN NOT NULL
        DEFAULT TRUE,

    health JSONB,

    heartbeat_at TIMESTAMPTZ,

    revision BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    released_at TIMESTAMPTZ,

    CONSTRAINT fk_competition_arena_match
        FOREIGN KEY (match_id)
        REFERENCES public.matches(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_competition_arena_type
        CHECK (arena_type IN ('SSH', 'WEB')),

    CONSTRAINT chk_competition_arena_status
        CHECK (status IN (
            'PREPARING',
            'READY',
            'DEGRADED',
            'RELEASING',
            'RELEASED',
            'ERROR'
        )),

    CONSTRAINT chk_competition_arena_revision
        CHECK (revision >= 0),

    CONSTRAINT chk_competition_arena_health
        CHECK (
            health IS NULL
            OR jsonb_typeof(health) = 'object'
        ),

    CONSTRAINT chk_competition_arena_release
        CHECK (
            (
                status = 'RELEASED'
                AND desired_running = FALSE
                AND released_at IS NOT NULL
            )
            OR (
                status <> 'RELEASED'
                AND released_at IS NULL
            )
        ),

    CONSTRAINT chk_competition_arena_desired
        CHECK (
            status NOT IN ('RELEASING', 'RELEASED')
            OR desired_running = FALSE
        ),

    CONSTRAINT chk_competition_arena_ready
        CHECK (
            status NOT IN ('READY', 'DEGRADED')
            OR (
                desired_running = TRUE
                AND health IS NOT NULL
                AND heartbeat_at IS NOT NULL
            )
        ),

    CONSTRAINT chk_competition_arena_timestamps
        CHECK (
            updated_at >= created_at
            AND (
                heartbeat_at IS NULL
                OR heartbeat_at >= created_at
            )
            AND (
                released_at IS NULL
                OR released_at >= created_at
            )
        )
);

CREATE UNIQUE INDEX uq_competition_arena_active
    ON public.competition_arena_sessions ((1))
    WHERE status <> 'RELEASED';

CREATE INDEX idx_competition_arena_status
    ON public.competition_arena_sessions(status);

COMMENT ON TABLE public.competition_arena_sessions IS
    'Persistent lifecycle of competition environments';

COMMENT ON COLUMN public.competition_arena_sessions.health IS
    'Latest server-observed component health snapshot';

COMMIT;
