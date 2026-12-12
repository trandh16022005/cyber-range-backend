BEGIN;

SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

CREATE TABLE public.competition_arena_telemetry (
    telemetry_id UUID PRIMARY KEY,

    session_id UUID NOT NULL
        REFERENCES public.competition_arena_sessions(id)
        ON DELETE RESTRICT,

    event_id BIGINT NOT NULL UNIQUE
        REFERENCES public.events(id)
        ON DELETE RESTRICT,

    evidence_id BIGINT UNIQUE
        REFERENCES public.evidence(id)
        ON DELETE RESTRICT,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_arena_telemetry_session
    ON public.competition_arena_telemetry(session_id);

COMMENT ON TABLE public.competition_arena_telemetry IS
    'Correlation between Arena telemetry and persisted Event/Evidence records.';

COMMIT;
