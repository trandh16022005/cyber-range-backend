BEGIN;

SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

-- ============================================
-- MATCH CLOCK PRECISION
-- Persistent millisecond remainder
-- ============================================

ALTER TABLE public.matches
    ADD COLUMN elapsed_millis_remainder
        SMALLINT NOT NULL DEFAULT 0;

ALTER TABLE public.matches
    ADD CONSTRAINT chk_matches_millis_remainder
        CHECK (
            elapsed_millis_remainder
                BETWEEN 0 AND 999
        );

ALTER TABLE public.matches
    ADD CONSTRAINT chk_matches_prestart_millis
        CHECK (
            status NOT IN (
                'CREATED',
                'PREPARING',
                'READY',
                'CANCELLED'
            )
            OR elapsed_millis_remainder = 0
        );

ALTER TABLE public.matches
    ADD CONSTRAINT chk_matches_duration_millis
        CHECK (
            duration_seconds IS NULL
            OR elapsed_seconds < duration_seconds
            OR (
                elapsed_seconds = duration_seconds
                AND elapsed_millis_remainder = 0
            )
        );

ALTER TABLE public.matches
    ADD CONSTRAINT chk_matches_expiration_millis
        CHECK (
            finish_reason IS DISTINCT FROM 'TIME_EXPIRED'
            OR elapsed_millis_remainder = 0
        );

COMMENT ON COLUMN
    public.matches.elapsed_millis_remainder
IS
    'Persistent fractional active match time in milliseconds, between 0 and 999';

COMMIT;