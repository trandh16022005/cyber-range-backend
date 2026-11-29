BEGIN;
CREATE TABLE web_red_reads (
    id uuid PRIMARY KEY,
    run_id uuid NOT NULL REFERENCES training_practice_runs(id),
    actor_id bigint NOT NULL REFERENCES users(id),
    requested_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    http_status integer CHECK (http_status BETWEEN 0 AND 599),
    finished_at timestamptz,
    UNIQUE (run_id, actor_id)
);
CREATE TABLE web_observation_notes (
    run_id uuid NOT NULL REFERENCES training_practice_runs(id),
    actor_id bigint NOT NULL REFERENCES users(id),
    milestone varchar(24) NOT NULL,
    note text NOT NULL CHECK (char_length(note) <= 4000),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    submitted_at timestamptz,
    PRIMARY KEY (run_id, actor_id)
);
COMMIT;
