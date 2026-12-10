BEGIN;

SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '60s';

-- ==========================================
-- MATCH ARCHIVE METADATA
-- ==========================================

ALTER TABLE public.matches

    ADD COLUMN archived_at TIMESTAMPTZ,

    ADD COLUMN archived_by BIGINT,

    ADD COLUMN archive_reason TEXT;

-- ==========================================
-- ARCHIVE ACTOR
-- ==========================================

ALTER TABLE public.matches

    ADD CONSTRAINT fk_matches_archived_by

        FOREIGN KEY (archived_by)

        REFERENCES public.users(id)

        ON DELETE RESTRICT;

-- ==========================================
-- ARCHIVE METADATA CONSISTENCY
-- ==========================================

ALTER TABLE public.matches

    ADD CONSTRAINT chk_matches_archive_metadata

        CHECK (

            (
                archived_at IS NULL

                AND archived_by IS NULL

                AND archive_reason IS NULL
            )

            OR

            (
                archived_at IS NOT NULL

                AND archived_by IS NOT NULL

                AND archive_reason IS NOT NULL

                AND char_length(
                    btrim(archive_reason)
                ) BETWEEN 1 AND 1000
            )
        );

-- ==========================================
-- ARCHIVE ELIGIBILITY
-- ==========================================

ALTER TABLE public.matches

    ADD CONSTRAINT chk_matches_archive_status

        CHECK (

            archived_at IS NULL

            OR

            (
                status IN (
                    'FINISHED',
                    'REVIEWED',
                    'CANCELLED'
                )

                AND arena_reserved = FALSE

                AND finished_at IS NOT NULL
            )
        );

-- ==========================================
-- ARCHIVE TIMESTAMP CONSISTENCY
-- ==========================================

ALTER TABLE public.matches

    ADD CONSTRAINT chk_matches_archive_time

        CHECK (

            archived_at IS NULL

            OR

            (
                archived_at >= created_at

                AND archived_at >= finished_at

                AND archived_at <= updated_at

                AND (
                    reviewed_at IS NULL

                    OR archived_at >= reviewed_at
                )
            )
        );

-- ==========================================
-- ACTIVE AND ARCHIVED MATCH LISTS
-- ==========================================

CREATE INDEX idx_matches_unarchived_created_at

    ON public.matches (
        created_at DESC,
        id DESC
    )

    WHERE archived_at IS NULL;

CREATE INDEX idx_matches_archived_at

    ON public.matches (
        archived_at DESC,
        id DESC
    )

    WHERE archived_at IS NOT NULL;

CREATE INDEX idx_matches_archived_by

    ON public.matches (archived_by)

    WHERE archived_by IS NOT NULL;

-- ==========================================
-- DATABASE DOCUMENTATION
-- ==========================================

COMMENT ON COLUMN public.matches.archived_at IS

    'Archive timestamp; NULL means not archived';

COMMENT ON COLUMN public.matches.archived_by IS

    'User responsible for the current archive state';

COMMENT ON COLUMN public.matches.archive_reason IS

    'Administrative reason for the current archive state';

COMMIT;
