BEGIN;

SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

-- ==========================================
-- MATCH CLOCK CHECKPOINT
-- ==========================================

CREATE TABLE public.match_clock_checkpoints (

    match_id BIGINT PRIMARY KEY,

    match_revision BIGINT NOT NULL,

    running_since TIMESTAMPTZ NOT NULL,

    elapsed_millis BIGINT NOT NULL,

    checkpoint_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_match_clock_checkpoints_match

        FOREIGN KEY (match_id)

        REFERENCES public.matches(id)

        ON DELETE CASCADE,

    CONSTRAINT chk_match_checkpoint_revision

        CHECK (match_revision >= 0),

    CONSTRAINT chk_match_checkpoint_elapsed

        CHECK (elapsed_millis >= 0),

    CONSTRAINT chk_match_checkpoint_time

        CHECK (checkpoint_at >= running_since)

);

-- ==========================================
-- DATABASE DOCUMENTATION
-- ==========================================

COMMENT ON TABLE public.match_clock_checkpoints IS
    'Persistent clock recovery state independent of lifecycle revision';

COMMENT ON COLUMN public.match_clock_checkpoints.match_id IS
    'One current checkpoint per match';

COMMENT ON COLUMN public.match_clock_checkpoints.match_revision IS
    'Lifecycle revision associated with the current running segment';

COMMENT ON COLUMN public.match_clock_checkpoints.running_since IS
    'Running segment anchor used to reject stale checkpoints';

COMMENT ON COLUMN public.match_clock_checkpoints.elapsed_millis IS
    'Total accumulated competition time at checkpoint';

COMMENT ON COLUMN public.match_clock_checkpoints.checkpoint_at IS
    'Server timestamp of the persisted clock checkpoint';

COMMIT;
