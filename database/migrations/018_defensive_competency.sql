BEGIN;

CREATE TABLE IF NOT EXISTS public.competition_mission_competencies (
    mission_id BIGINT PRIMARY KEY
        REFERENCES public.competition_missions(id),
    competency VARCHAR(30) NOT NULL
        CHECK (competency IN (
            'DETECTION',
            'INVESTIGATION',
            'CONTAINMENT',
            'RECOVERY',
            'REPORTING'
        )),
    max_score NUMERIC(8,2) NOT NULL
        CHECK (max_score > 0)
);

INSERT INTO public.competition_mission_competencies (
    mission_id,
    competency,
    max_score
)
SELECT
    id,
    CASE
        WHEN mission_code IN ('B01','B03','B06')
            THEN 'DETECTION'
        WHEN mission_code IN ('B02','B04','B07')
            THEN 'INVESTIGATION'
        WHEN mission_code IN ('B05','B08')
            THEN 'CONTAINMENT'
        WHEN mission_code = 'B09'
            THEN 'RECOVERY'
        WHEN mission_code = 'B10'
            THEN 'REPORTING'
    END,
    10.00
FROM public.competition_missions
WHERE scenario_id = 7
  AND side = 'BLUE'
  AND mission_code IN (
      'B01','B02','B03','B04','B05',
      'B06','B07','B08','B09','B10'
  )
ON CONFLICT (mission_id) DO NOTHING;

CREATE OR REPLACE VIEW public.competition_competency_results AS
SELECT
    mm.match_id,
    mm.id AS match_mission_id,
    mm.mission_code,
    c.competency,
    c.max_score,
    p.status,
    CASE
        WHEN p.status = 'COMPLETED'
         AND EXISTS (
            SELECT 1
            FROM public.match_mission_attempts a
            WHERE a.match_mission_id = mm.id
              AND a.status = 'APPROVED'
         )
        THEN c.max_score
        ELSE 0::numeric
    END AS awarded_score,
    CASE
        WHEN p.status = 'COMPLETED'
         AND p.completed_at >= p.started_at
         AND EXISTS (
            SELECT 1
            FROM public.match_mission_attempts a
            WHERE a.match_mission_id = mm.id
              AND a.status = 'APPROVED'
         )
        THEN EXTRACT(EPOCH FROM (
            p.completed_at - p.started_at
        ))
        ELSE NULL
    END AS completion_seconds
FROM public.match_missions mm
JOIN public.competition_mission_competencies c
    ON c.mission_id = mm.mission_id
LEFT JOIN public.match_mission_progress p
    ON p.match_mission_id = mm.id
WHERE mm.side = 'BLUE';

CREATE OR REPLACE VIEW public.competition_competency_summary AS
SELECT
    match_id,
    competency,
    COUNT(*) AS total_missions,
    SUM(max_score) AS max_score,
    SUM(awarded_score) AS awarded_score,
    ROUND(
        SUM(awarded_score) * 100.0
        / NULLIF(SUM(max_score), 0),
        2
    ) AS score_percentage,
    AVG(completion_seconds) AS average_completion_seconds
FROM public.competition_competency_results
GROUP BY match_id, competency;

COMMIT;