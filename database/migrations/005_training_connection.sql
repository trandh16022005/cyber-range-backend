BEGIN;
SET LOCAL search_path TO public, pg_catalog;
ALTER TABLE training_practice_runs
    ADD COLUMN connection_request UUID,
    ADD COLUMN connection_actor BIGINT REFERENCES users(id),
    ADD COLUMN connection_checked_at TIMESTAMPTZ,
    ADD COLUMN connection_success BOOLEAN;
COMMIT;
