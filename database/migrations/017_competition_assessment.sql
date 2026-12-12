BEGIN;

CREATE OR REPLACE VIEW public.competition_defensive_summary AS
SELECT
    m.id AS match_id,
    m.exercise_id,
    COUNT(mm.id) AS total_missions,

    COUNT(mm.id) FILTER (
        WHERE p.status = 'COMPLETED'
        AND EXISTS (
            SELECT 1
            FROM match_mission_attempts a
            WHERE a.match_mission_id = mm.id
              AND a.status = 'APPROVED'
        )
    ) AS completed_missions,

    AVG(
        EXTRACT(EPOCH FROM (
            p.completed_at - p.started_at
        ))
    ) FILTER (
        WHERE p.status = 'COMPLETED'
          AND p.completed_at >= p.started_at
          AND EXISTS (
              SELECT 1
              FROM match_mission_attempts a
              WHERE a.match_mission_id = mm.id
                AND a.status = 'APPROVED'
          )
    ) AS average_completion_seconds

FROM matches m
LEFT JOIN match_missions mm
    ON mm.match_id = m.id
   AND mm.side = 'BLUE'
LEFT JOIN match_mission_progress p
    ON p.match_mission_id = mm.id
GROUP BY m.id, m.exercise_id;

COMMIT;