BEGIN;

SET LOCAL search_path TO public, pg_catalog;
SET LOCAL lock_timeout = '5s';

CREATE TABLE ssh_interactive_assessment_truth (

    session_id UUID NOT NULL,

    record_key UUID NOT NULL,

    expected_classification VARCHAR(24) NOT NULL
        CHECK (
            expected_classification IN (
                'NORMAL',
                'SUSPICIOUS',
                'INSUFFICIENT_EVIDENCE'
            )
        ),

    rubric_version INTEGER NOT NULL DEFAULT 1
        CHECK (rubric_version > 0),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (
        session_id,
        record_key
    ),

    FOREIGN KEY (
        session_id,
        record_key
    )
        REFERENCES ssh_interactive_observations (
            session_id,
            record_key
        )
);

COMMENT ON TABLE ssh_interactive_assessment_truth IS
    'Internal answer labels for synthetic educational observations';

COMMIT;
