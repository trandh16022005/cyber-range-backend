-- Official Competition Configuration
-- Requires migration 012.
-- Execute inside a guarded transaction.

DO $seed$
DECLARE
    v_scenario_id bigint;
    v_range_id bigint;
    v_exercise_id bigint;
    v_red_team_id bigint;
    v_blue_team_id bigint;
BEGIN
    IF current_database() NOT IN (
        'cyber_range_db',
        'cyber_range_official_seed_check_20261211_214312'
    ) THEN
        RAISE EXCEPTION 'Unexpected target database';
    END IF;

    IF EXISTS (
        SELECT 1 FROM scenarios
        WHERE name = 'Enterprise Cyber Defense Arena'
    ) OR EXISTS (
        SELECT 1 FROM cyber_ranges
        WHERE name = 'Enterprise Competition Range'
    ) OR EXISTS (
        SELECT 1 FROM exercises
        WHERE name = 'Enterprise Cyber Defense Championship'
    ) THEN
        RAISE EXCEPTION 'Official configuration already exists';
    END IF;

    IF EXISTS (SELECT 1 FROM competition_scoring_rules)
       OR EXISTS (SELECT 1 FROM matches)
       OR EXISTS (SELECT 1 FROM events)
       OR EXISTS (SELECT 1 FROM match_scores)
       OR EXISTS (SELECT 1 FROM match_scoring_rules)
       OR EXISTS (SELECT 1 FROM match_score_ledger)
       OR EXISTS (SELECT 1 FROM match_results)
    THEN
        RAISE EXCEPTION 'Unexpected competition baseline';
    END IF;

    IF (
        SELECT count(*)
        FROM users u
        JOIN roles r ON r.id = u.role_id
        WHERE u.status = 'ACTIVE'
        AND (
            (u.id = 1 AND r.name = 'ADMIN')
            OR
            (u.id = 2 AND r.name = 'INSTRUCTOR')
            OR
            (u.id IN (7,8,10,13) AND r.name = 'STUDENT')
        )
    ) <> 6 THEN
        RAISE EXCEPTION 'Invalid participant configuration';
    END IF;

    SELECT id INTO STRICT v_red_team_id
    FROM teams
    WHERE name = 'Red Team Alpha';

    SELECT id INTO STRICT v_blue_team_id
    FROM teams
    WHERE name = 'Blue Team Alpha';

    IF v_red_team_id = v_blue_team_id THEN
        RAISE EXCEPTION 'Competition teams must be distinct';
    END IF;

    IF (
        SELECT count(*)
        FROM team_members
        WHERE
            (team_id = v_red_team_id AND user_id IN (10,13))
            OR
            (team_id = v_blue_team_id AND user_id IN (7,8))
    ) <> 4 THEN
        RAISE EXCEPTION 'Invalid team membership';
    END IF;

    INSERT INTO scenarios (
        name, description, type, difficulty,
        status, created_by, created_at, updated_at
    )
    VALUES (
        'Enterprise Cyber Defense Arena',
        'Official simulated cybersecurity competition with staff-verified objectives and zero-sum scoring.',
        'NETWORK_SECURITY',
        'ADVANCED',
        'PUBLISHED',
        1,
        now(),
        now()
    )
    RETURNING id INTO v_scenario_id;

    INSERT INTO cyber_ranges (
        name, description, environment_type,
        status, created_at
    )
    VALUES (
        'Enterprise Competition Range',
        'Logical simulation environment for official competition exercises.',
        'SIMULATION',
        'ACTIVE',
        now()
    )
    RETURNING id INTO v_range_id;

    INSERT INTO exercises (
        scenario_id, cyber_range_id, name,
        status, created_by, created_at
    )
    VALUES (
        v_scenario_id,
        v_range_id,
        'Enterprise Cyber Defense Championship',
        'CREATED',
        1,
        now()
    )
    RETURNING id INTO v_exercise_id;

    INSERT INTO exercise_participants (
        exercise_id, user_id, team_id,
        role, joined_at
    )
    VALUES
        (v_exercise_id, 10, v_red_team_id, 'RED', now()),
        (v_exercise_id, 13, v_red_team_id, 'RED', now()),
        (v_exercise_id, 7, v_blue_team_id, 'BLUE', now()),
        (v_exercise_id, 8, v_blue_team_id, 'BLUE', now()),
        (v_exercise_id, 2, NULL, 'WHITE', now());

    INSERT INTO competition_scoring_rules (
        scenario_id,
        rule_code,
        name,
        description,
        event_type,
        beneficiary_side,
        points,
        max_awards,
        enabled,
        revision,
        created_at,
        updated_at
    )
    SELECT
        v_scenario_id,
        r.code,
        r.title,
        'Staff-verified simulated competition objective.',
        r.code,
        r.side,
        r.points,
        r.max_awards,
        true,
        0,
        now(),
        now()
    FROM (
        VALUES
        ('RED_OBJECTIVE_COMPLETED',
         'Red Objective Completed', 'RED', 50, 5),

        ('RED_CHALLENGE_COMPLETED',
         'Red Challenge Completed', 'RED', 75, 3),

        ('RED_MISSION_COMPLETED',
         'Red Mission Completed', 'RED', 100, 2),

        ('RED_FINAL_OBJECTIVE',
         'Red Final Objective', 'RED', 150, 1),

        ('BLUE_INCIDENT_DETECTED',
         'Blue Incident Detected', 'BLUE', 50, 3),

        ('BLUE_INCIDENT_ANALYZED',
         'Blue Incident Analyzed', 'BLUE', 75, 3),

        ('BLUE_INCIDENT_CONTAINED',
         'Blue Incident Contained', 'BLUE', 100, 2),

        ('BLUE_SERVICE_RECOVERED',
         'Blue Service Recovered', 'BLUE', 100, 1),

        ('BLUE_FINAL_OBJECTIVE',
         'Blue Final Objective', 'BLUE', 150, 1)
    ) AS r(code, title, side, points, max_awards);

    IF (
        SELECT count(*)
        FROM exercise_participants
        WHERE exercise_id = v_exercise_id
    ) <> 5 THEN
        RAISE EXCEPTION 'Participant count mismatch';
    END IF;

    IF (
        SELECT count(*)
        FROM competition_scoring_rules
        WHERE scenario_id = v_scenario_id
          AND enabled = true
    ) <> 9 THEN
        RAISE EXCEPTION 'Scoring rule count mismatch';
    END IF;

    IF (
        SELECT sum(points * max_awards)
        FROM competition_scoring_rules
        WHERE scenario_id = v_scenario_id
          AND beneficiary_side = 'RED'
    ) IS DISTINCT FROM 825::bigint THEN
        RAISE EXCEPTION 'RED budget mismatch';
    END IF;

    IF (
        SELECT sum(points * max_awards)
        FROM competition_scoring_rules
        WHERE scenario_id = v_scenario_id
          AND beneficiary_side = 'BLUE'
    ) IS DISTINCT FROM 825::bigint THEN
        RAISE EXCEPTION 'BLUE budget mismatch';
    END IF;

    RAISE NOTICE 'Official Scenario ID: %', v_scenario_id;
    RAISE NOTICE 'Official Cyber Range ID: %', v_range_id;
    RAISE NOTICE 'Official Exercise ID: %', v_exercise_id;
END
$seed$;