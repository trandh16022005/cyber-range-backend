-- ============================================================
-- CYBER RANGE - TRAINING LEGACY CLEANUP
-- Phase 1: Data cleanup only
-- Default execution mode: ROLLBACK
-- ============================================================

\set ON_ERROR_STOP on

BEGIN;

SET LOCAL TIME ZONE 'UTC';
SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '120s';
SET LOCAL search_path = public, pg_catalog;

-- ============================================================
-- 1. DATABASE SAFETY CHECK
-- ============================================================

DO $$
    BEGIN
        IF current_database() NOT IN (
                                      'cyber_range_db',
                                      'cyber_range_restore_check_20261210_225929'
            ) THEN
            RAISE EXCEPTION 'Unexpected database: %',
                current_database();
        END IF;

        IF EXISTS (
            SELECT 1
            FROM pg_stat_activity
            WHERE datname = current_database()
              AND pid <> pg_backend_pid()
              AND backend_type = 'client backend'
        ) THEN
            RAISE EXCEPTION 'Other database connections detected';
        END IF;
    END;
$$;

-- Prevent concurrent changes during cleanup.

SELECT format(
               'LOCK TABLE %I.%I IN ACCESS EXCLUSIVE MODE;',
               schemaname,
               tablename
       )
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY tablename
\gexec

-- ============================================================
-- 2. EXPECTED BASELINE
-- ============================================================

CREATE TEMP TABLE cleanup_expected (
                                       table_name text PRIMARY KEY,
                                       before_count bigint NOT NULL,
                                       after_count bigint NOT NULL
) ON COMMIT DROP;

INSERT INTO cleanup_expected VALUES
                                 ('assessment_criteria',       33, 0),
                                 ('assessment_results',        18, 0),
                                 ('assessment_score_evidence',  2, 0),
                                 ('assessment_scores',         33, 0),
                                 ('assessments',                3, 0),
                                 ('assets',                     2, 0),
                                 ('audit_logs',                 0, 0),
                                 ('cyber_ranges',               3, 0),
                                 ('defensive_tasks',           18, 0),
                                 ('events',                   183, 0),
                                 ('evidence',                   6, 0),
                                 ('exercise_participants',     16, 0),
                                 ('exercises',                  4, 0),
                                 ('incident_reports',           0, 0),
                                 ('practice_categories',        7, 7),
                                 ('practice_lab_attempts',     24, 24),
                                 ('practice_lab_progress',      6, 6),
                                 ('practice_labs',              8, 8),
                                 ('practice_submissions',       0, 0),
                                 ('roles',                      3, 3),
                                 ('scenarios',                  5, 2),
                                 ('security_alert_events',     10, 0),
                                 ('security_alerts',            2, 0),
                                 ('services',                   2, 0),
                                 ('ssh_lab_sessions',           8, 0),
                                 ('ssh_practice_history',      13, 0),
                                 ('ssh_practice_runs',          3, 0),
                                 ('ssh_response_actions',      0, 0),
                                 ('team_members',               8, 8),
                                 ('teams',                      2, 2),
                                 ('training_lab_sessions',      1, 0),
                                 ('training_practice_runs',     0, 0),
                                 ('users',                     13, 13),
                                 ('web_observation_notes',      0, 0),
                                 ('web_red_reads',              0, 0);

DO $$
    DECLARE
        r record;
        actual_count bigint;
    BEGIN
        IF (
               SELECT count(*)
               FROM pg_tables
               WHERE schemaname = 'public'
           ) <> 35 THEN
            RAISE EXCEPTION 'Unexpected table count';
        END IF;

        FOR r IN SELECT * FROM cleanup_expected LOOP
                EXECUTE format(
                        'SELECT count(*) FROM public.%I',
                        r.table_name
                        ) INTO actual_count;

                IF actual_count <> r.before_count THEN
                    RAISE EXCEPTION
                        'Baseline mismatch: %, expected %, actual %',
                        r.table_name,
                        r.before_count,
                        actual_count;
                END IF;
            END LOOP;

        IF (
            SELECT array_agg(id::bigint ORDER BY id)
            FROM exercises
        ) IS DISTINCT FROM ARRAY[1,2,3,4]::bigint[] THEN
            RAISE EXCEPTION 'Exercise scope mismatch';
        END IF;

        IF (
            SELECT array_agg(id::bigint ORDER BY id)
            FROM scenarios
        ) IS DISTINCT FROM ARRAY[1,3,4,5,6]::bigint[] THEN
            RAISE EXCEPTION 'Scenario scope mismatch';
        END IF;

        IF (
            SELECT array_agg(id::bigint ORDER BY id)
            FROM cyber_ranges
        ) IS DISTINCT FROM ARRAY[1,2,3]::bigint[] THEN
            RAISE EXCEPTION 'Cyber Range scope mismatch';
        END IF;

        IF (
            SELECT array_agg(id::bigint ORDER BY id)
            FROM assessments
        ) IS DISTINCT FROM ARRAY[2,3,4]::bigint[] THEN
            RAISE EXCEPTION 'Assessment scope mismatch';
        END IF;

        IF EXISTS (
            SELECT 1
            FROM defensive_tasks
            WHERE scenario_id IS NULL
               OR scenario_id NOT IN (3,5,6)
        ) THEN
            RAISE EXCEPTION 'Defensive task outside cleanup scope';
        END IF;

        IF EXISTS (
            SELECT 1
            FROM exercises
            WHERE (id, scenario_id, cyber_range_id) NOT IN (
                                                            (1,3,1),
                                                            (2,3,1),
                                                            (3,5,2),
                                                            (4,6,3)
                )
        ) THEN
            RAISE EXCEPTION 'Exercise configuration mismatch';
        END IF;

        RAISE NOTICE 'BASELINE VERIFICATION: PASS';
    END;
$$;

-- ============================================================
-- 3. PROTECTED DATA SNAPSHOT
-- ============================================================

CREATE TEMP TABLE protected_before (
                                       table_name text PRIMARY KEY,
                                       row_count bigint NOT NULL,
                                       fingerprint text NOT NULL
) ON COMMIT DROP;

DO $$
    DECLARE
        t text;
    BEGIN
        FOREACH t IN ARRAY ARRAY[
            'users',
            'roles',
            'teams',
            'team_members',
            'practice_categories',
            'practice_labs',
            'practice_lab_attempts',
            'practice_lab_progress',
            'audit_logs'
            ]
            LOOP
                EXECUTE format(
                        'INSERT INTO protected_before
                         SELECT %L, count(*),
                         md5(COALESCE(
                             string_agg(
                                 md5(to_jsonb(x)::text),
                                 '''' ORDER BY md5(to_jsonb(x)::text)
                             ), ''''
                         ))
                         FROM public.%I x',
                        t, t
                        );
            END LOOP;
    END;
$$;

CREATE TEMP TABLE retained_scenarios
    ON COMMIT DROP AS
SELECT *
FROM scenarios
WHERE id IN (1,4);

CREATE TEMP TABLE schema_before
    ON COMMIT DROP AS
SELECT
    count(*) AS column_count,
    md5(string_agg(
            to_jsonb(c)::text,
            '' ORDER BY table_name, ordinal_position
        )) AS fingerprint
FROM information_schema.columns c
WHERE table_schema = 'public';

-- ============================================================
-- 4. CLEANUP LEGACY CHILD RECORDS
-- ============================================================

\echo ========== LEGACY CHILD RECORDS ==========

DELETE FROM security_alert_events;
DELETE FROM ssh_response_actions;
DELETE FROM ssh_practice_history;
DELETE FROM web_observation_notes;
DELETE FROM web_red_reads;

-- ============================================================
-- 5. CLEANUP ASSESSMENT CHILD RECORDS
-- ============================================================

\echo ========== ASSESSMENT CHILD RECORDS ==========

DELETE FROM assessment_score_evidence;
DELETE FROM assessment_scores;
DELETE FROM assessment_results;

-- Evidence must be removed before submissions and events.

DELETE FROM evidence
WHERE exercise_id IN (1,2,3,4);

-- ============================================================
-- 6. CLEANUP EVENTS, ALERTS AND SUBMISSIONS
-- ============================================================

\echo ========== EVENTS AND ALERTS ==========

DELETE FROM security_alerts
WHERE exercise_id IN (1,2,3,4);

DELETE FROM events
WHERE exercise_id IN (1,2,3,4);

DELETE FROM practice_submissions;

-- ============================================================
-- 7. CLEANUP LEGACY RUNTIME
-- ============================================================

\echo ========== LEGACY RUNTIME ==========

DELETE FROM ssh_practice_runs
WHERE exercise_id IN (1,2,3,4);

DELETE FROM training_practice_runs;

DELETE FROM ssh_lab_sessions
WHERE exercise_id IN (1,2,3,4);

DELETE FROM training_lab_sessions
WHERE assessment_id IN (2,3,4);

-- ============================================================
-- 8. CLEANUP EXERCISES AND ASSESSMENTS
-- ============================================================

\echo ========== EXERCISES AND ASSESSMENTS ==========

DELETE FROM assessments
WHERE id IN (2,3,4);

DELETE FROM exercise_participants
WHERE exercise_id IN (1,2,3,4);

DELETE FROM incident_reports
WHERE exercise_id IN (1,2,3,4);

DELETE FROM exercises
WHERE id IN (1,2,3,4);

-- ============================================================
-- 9. CLEANUP LEGACY CONFIGURATION
-- ============================================================

\echo ========== LEGACY CONFIGURATION ==========

DELETE FROM assessment_criteria
WHERE defensive_task_id IN (
    SELECT id
    FROM defensive_tasks
    WHERE scenario_id IN (3,5,6)
);

DELETE FROM defensive_tasks
WHERE scenario_id IN (3,5,6);

DELETE FROM services
WHERE asset_id IN (
    SELECT id
    FROM assets
    WHERE cyber_range_id IN (1,2,3)
);

DELETE FROM assets
WHERE cyber_range_id IN (1,2,3);

DELETE FROM scenarios
WHERE id IN (3,5,6);

DELETE FROM cyber_ranges
WHERE id IN (1,2,3);

-- ============================================================
-- 10. POST-CLEANUP ROW COUNT VERIFICATION
-- ============================================================

CREATE TEMP TABLE cleanup_results (
                                      table_name text,
                                      before_count bigint,
                                      expected_count bigint,
                                      actual_count bigint,
                                      status text
) ON COMMIT DROP;

DO $$
    DECLARE
        r record;
        actual bigint;
    BEGIN
        FOR r IN SELECT * FROM cleanup_expected LOOP
                EXECUTE format(
                        'SELECT count(*) FROM public.%I',
                        r.table_name
                        ) INTO actual;

                INSERT INTO cleanup_results VALUES (
                                                       r.table_name,
                                                       r.before_count,
                                                       r.after_count,
                                                       actual,
                                                       CASE
                                                           WHEN actual = r.after_count THEN 'PASS'
                                                           ELSE 'FAIL'
                                                           END
                                                   );

                IF actual <> r.after_count THEN
                    RAISE EXCEPTION
                        'Post-cleanup mismatch: %, expected %, actual %',
                        r.table_name,
                        r.after_count,
                        actual;
                END IF;
            END LOOP;
    END;
$$;

SELECT *
FROM cleanup_results
ORDER BY table_name;

-- ============================================================
-- 11. PROTECTED DATA VERIFICATION
-- ============================================================

DO $$
    DECLARE
        r record;
        actual_count bigint;
        actual_fingerprint text;
    BEGIN
        FOR r IN SELECT * FROM protected_before LOOP
                EXECUTE format(
                        'SELECT count(*),
                         md5(COALESCE(
                             string_agg(
                                 md5(to_jsonb(x)::text),
                                 '''' ORDER BY md5(to_jsonb(x)::text)
                             ), ''''
                         ))
                         FROM public.%I x',
                        r.table_name
                        )
                    INTO actual_count, actual_fingerprint;

                IF actual_count <> r.row_count
                    OR actual_fingerprint <> r.fingerprint THEN
                    RAISE EXCEPTION
                        'Protected data changed: %',
                        r.table_name;
                END IF;

                RAISE NOTICE
                    'PROTECTED DATA: % - PASS',
                    r.table_name;
            END LOOP;

        IF EXISTS (
            SELECT to_jsonb(s)
            FROM scenarios s
            EXCEPT
            SELECT to_jsonb(s)
            FROM retained_scenarios s
        ) OR EXISTS (
            SELECT to_jsonb(s)
            FROM retained_scenarios s
            EXCEPT
            SELECT to_jsonb(s)
            FROM scenarios s
        ) THEN
            RAISE EXCEPTION 'Retained scenarios changed';
        END IF;

        RAISE NOTICE 'RETAINED SCENARIOS: PASS';
    END;
$$;

-- ============================================================
-- 12. SCHEMA VERIFICATION
-- ============================================================

DO $$
    DECLARE
        actual_columns bigint;
        actual_fingerprint text;
        expected_fingerprint text;
    BEGIN
        SELECT
            count(*),
            md5(string_agg(
                    to_jsonb(c)::text,
                    '' ORDER BY table_name, ordinal_position
                ))
        INTO actual_columns, actual_fingerprint
        FROM information_schema.columns c
        WHERE table_schema = 'public';

        SELECT fingerprint
        INTO expected_fingerprint
        FROM schema_before;

        IF actual_columns <> 300
            OR actual_fingerprint <> expected_fingerprint THEN
            RAISE EXCEPTION 'Schema column definition changed';
        END IF;

        IF (
               SELECT count(*)
               FROM pg_tables
               WHERE schemaname = 'public'
           ) <> 35 THEN
            RAISE EXCEPTION 'Table count changed';
        END IF;

        IF (
               SELECT count(*)
               FROM pg_constraint
               WHERE contype = 'f'
           ) <> 81 THEN
            RAISE EXCEPTION 'Foreign key count changed';
        END IF;

        RAISE NOTICE 'SCHEMA VERIFICATION: PASS';
    END;
$$;

-- ============================================================
-- 13. FINAL SUMMARY
-- ============================================================

SELECT
    count(*) AS verified_tables,
    sum(before_count) AS total_before,
    sum(actual_count) AS total_after,
    sum(before_count - actual_count) AS removed_records,
    count(*) FILTER (
        WHERE status = 'PASS'
        ) AS passed_checks
FROM cleanup_results;

\echo ========== RETAINED SCENARIOS ==========

SELECT id, name, status
FROM scenarios
ORDER BY id;

-- ============================================================
-- 14. DRY RUN ONLY
-- ============================================================

ROLLBACK;

\echo TRAINING LEGACY CLEANUP DRY RUN: PASS
\echo ALL CHANGES ROLLED BACK
