BEGIN;

SET LOCAL search_path TO public, pg_catalog;
SET LOCAL lock_timeout = '5s';

CREATE TABLE ssh_interactive_red_grades (

    id UUID PRIMARY KEY,

    review_id UUID NOT NULL UNIQUE
        REFERENCES ssh_interactive_red_reviews(id),

    reviewer_id BIGINT NOT NULL
        REFERENCES users(id),

    findings_points INTEGER NOT NULL
        CHECK (findings_points BETWEEN 0 AND 30),

    risk_points INTEGER NOT NULL
        CHECK (risk_points BETWEEN 0 AND 25),

    recommendation_points INTEGER NOT NULL
        CHECK (recommendation_points BETWEEN 0 AND 25),

    completion_points INTEGER NOT NULL DEFAULT 20
        CHECK (completion_points = 20),

    total_points INTEGER GENERATED ALWAYS AS (
        completion_points
        + findings_points
        + risk_points
        + recommendation_points
    ) STORED,

    rubric_version INTEGER NOT NULL DEFAULT 1
        CHECK (rubric_version > 0),

    reviewer_comment TEXT NOT NULL
        CHECK (
            char_length(btrim(reviewer_comment))
                BETWEEN 1 AND 4000
        ),

    reviewed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ssh_red_grade_reviewer
    ON ssh_interactive_red_grades(
        reviewer_id,
        reviewed_at DESC
    );

COMMENT ON TABLE ssh_interactive_red_grades IS
    'Instructor assessment of educational security review reports';

COMMIT;
