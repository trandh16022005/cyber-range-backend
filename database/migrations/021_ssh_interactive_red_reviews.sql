BEGIN;

SET LOCAL search_path TO public, pg_catalog;
SET LOCAL lock_timeout = '5s';

CREATE TABLE ssh_interactive_red_reviews (

    id UUID PRIMARY KEY,

    session_id UUID NOT NULL
        REFERENCES ssh_interactive_sessions(id),

    actor_id BIGINT NOT NULL
        REFERENCES users(id),

    case_code VARCHAR(20) NOT NULL,

    status VARCHAR(20) NOT NULL
        DEFAULT 'NOT_STARTED',

    findings TEXT,

    recommendation TEXT,

    revision BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    submitted_at TIMESTAMPTZ,

    CONSTRAINT uq_ssh_red_review
        UNIQUE (session_id, actor_id, case_code),

    CONSTRAINT ck_ssh_red_case_code
        CHECK (
            case_code IN (
                'SSH-01',
                'SSH-02',
                'SSH-03',
                'SSH-04',
                'SSH-05',
                'SSH-06'
            )
        ),

    CONSTRAINT ck_ssh_red_review_status
        CHECK (
            status IN (
                'NOT_STARTED',
                'IN_REVIEW',
                'SUBMITTED',
                'REVIEWED'
            )
        ),

    CONSTRAINT ck_ssh_red_review_revision
        CHECK (revision >= 0),

    CONSTRAINT ck_ssh_red_review_findings
        CHECK (
            findings IS NULL
            OR char_length(btrim(findings))
                BETWEEN 1 AND 4000
        ),

    CONSTRAINT ck_ssh_red_review_recommendation
        CHECK (
            recommendation IS NULL
            OR char_length(btrim(recommendation))
                BETWEEN 1 AND 4000
        ),

    CONSTRAINT ck_ssh_red_review_submission
        CHECK (
            (
                status IN ('NOT_STARTED', 'IN_REVIEW')
                AND submitted_at IS NULL
            )
            OR
            (
                status IN ('SUBMITTED', 'REVIEWED')
                AND submitted_at IS NOT NULL
                AND findings IS NOT NULL
                AND recommendation IS NOT NULL
            )
        ),

    CONSTRAINT ck_ssh_red_review_timestamps
        CHECK (
            updated_at >= created_at
            AND (
                submitted_at IS NULL
                OR (
                    submitted_at >= created_at
                    AND submitted_at <= updated_at
                )
            )
        )
);

CREATE INDEX idx_ssh_red_reviews_session_status
    ON ssh_interactive_red_reviews(session_id, status);

COMMENT ON TABLE ssh_interactive_red_reviews IS
    'Educational security control reviews for synthetic SSH exercises';

COMMIT;
