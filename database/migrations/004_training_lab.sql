BEGIN;
SET LOCAL search_path TO public, pg_catalog;

CREATE TABLE training_lab_sessions (
    id UUID PRIMARY KEY,
    assessment_id BIGINT NOT NULL REFERENCES assessments(id),
    asset_id BIGINT NOT NULL REFERENCES assets(id),
    service_id BIGINT NOT NULL REFERENCES services(id),
    desired_running BOOLEAN NOT NULL DEFAULT true,
    status TEXT NOT NULL DEFAULT 'STARTING' CHECK (status IN ('STARTING','RUNNING','STOPPED','ERROR')),
    health JSONB,
    heartbeat_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uq_training_lab_active ON training_lab_sessions(assessment_id) WHERE status <> 'STOPPED';

CREATE TABLE training_practice_runs (
    id UUID PRIMARY KEY,
    session_id UUID NOT NULL UNIQUE REFERENCES training_lab_sessions(id),
    red_team_id BIGINT NOT NULL REFERENCES teams(id),
    approved_by BIGINT NOT NULL REFERENCES users(id),
    approved_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    activated_by BIGINT REFERENCES users(id),
    activated_at TIMESTAMPTZ,
    acknowledged_by BIGINT REFERENCES users(id),
    acknowledged_at TIMESTAMPTZ,
    draft JSONB NOT NULL DEFAULT '{}',
    state TEXT NOT NULL DEFAULT 'APPROVED' CHECK (state IN ('APPROVED','ACTIVE','SUBMITTED','RETURNED','CONFIRMED','PUBLISHED')),
    feedback TEXT
);
CREATE TABLE practice_submissions (
    id BIGSERIAL PRIMARY KEY,
    run_id UUID NOT NULL REFERENCES training_practice_runs(id),
    version INTEGER NOT NULL CHECK (version > 0),
    report_id BIGINT NOT NULL UNIQUE REFERENCES incident_reports(id),
    submitted_by BIGINT NOT NULL REFERENCES users(id),
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    snapshot JSONB NOT NULL,
    UNIQUE(run_id,version)
);
ALTER TABLE events ADD COLUMN training_session_id UUID REFERENCES training_lab_sessions(id),
    ADD COLUMN practice_run_id UUID REFERENCES training_practice_runs(id);
CREATE UNIQUE INDEX uq_training_collector_record ON events(training_session_id,collector_record_key)
    WHERE training_session_id IS NOT NULL;

ALTER TABLE security_alerts ALTER COLUMN lab_session_id DROP NOT NULL,
    ALTER COLUMN account DROP NOT NULL,
    ADD COLUMN practice_run_id UUID REFERENCES training_practice_runs(id),
    ADD COLUMN detection_reason TEXT,
    ADD CONSTRAINT chk_alert_lab_scope CHECK (
        (lab_session_id IS NOT NULL AND practice_run_id IS NULL AND account IS NOT NULL)
        OR (lab_session_id IS NULL AND practice_run_id IS NOT NULL AND assessment_id IS NOT NULL));
CREATE UNIQUE INDEX uq_training_alert ON security_alerts(practice_run_id,source_ip,service_id)
    WHERE practice_run_id IS NOT NULL;
ALTER TABLE evidence ADD COLUMN submission_id BIGINT REFERENCES practice_submissions(id);
CREATE UNIQUE INDEX uq_submission_evidence_kind ON evidence(submission_id,evidence_type) WHERE submission_id IS NOT NULL;
COMMIT;
