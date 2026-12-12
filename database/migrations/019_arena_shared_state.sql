BEGIN;

SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

CREATE TABLE public.arena_shared_states (
    session_id UUID PRIMARY KEY
        REFERENCES public.competition_arena_sessions(id)
        ON DELETE RESTRICT,

    state JSONB NOT NULL,

    revision BIGINT NOT NULL DEFAULT 0
        CHECK (revision >= 0),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_arena_shared_state_object
        CHECK (jsonb_typeof(state) = 'object'),

    CONSTRAINT chk_arena_shared_state_time
        CHECK (updated_at >= created_at)
);

COMMENT ON TABLE public.arena_shared_states IS
    'Persistent fictional workstation state isolated by Arena session';

COMMIT;