BEGIN;

SET LOCAL search_path TO public, pg_catalog;

INSERT INTO practice_labs (
    category_id,
    title,
    slug,
    description,
    objectives,
    theory,
    instructions,
    difficulty,
    estimated_minutes,
    max_score,
    lab_type,
    configuration,
    display_order,
    status
)
SELECT
    category.id,
    'TLSVault - The Broken Handshake',
    'cryptography-tlsvault',

    'An interactive cryptography training workspace covering HTTPS security, RSA, AES-GCM and certificate validation using synthetic educational data.',

    'Analyze connection records, understand cryptographic primitives, verify message integrity and evaluate secure TLS policies.',

    'TLS protects communication through authentication, encryption and integrity. RSA can support signatures and historical key transport. TLS 1.3 uses authenticated encryption and does not support RSA key transport.',

    'Complete three sequential missions in the simulated cryptography workbench.',

    'INTERMEDIATE',
    30,
    100.00,
    'SIMULATION',

    jsonb_build_object(
        'workspaceType', 'TLSVAULT',
        'version', 1,
        'challengeName', 'TLSVault - The Broken Handshake',
        'totalMissions', 3,
        'totalChallenges', 3,
        'totalFlags', 1,
        'totalMissionKeys', 3,
        'totalHints', 9,
        'dynamicChallenge', true,
        'resetSupported', true,
        'sequentialMissions', true,
        'timeLimitEnabled', false,
        'simulated', true,
        'externalAccess', false,
        'scoringMode', 'MISSION_BASED',
        'theme', 'LIGHT',
        'missionScores', jsonb_build_array(25, 45, 30),
        'hintPenalties', jsonb_build_array(1, 2, 3)
    ),

    2,
    'DRAFT'

FROM practice_categories category
WHERE category.slug = 'cryptography'
  AND category.status = 'ACTIVE'

ON CONFLICT (slug) DO NOTHING;

DO $validation$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM practice_labs lab
        JOIN practice_categories category
          ON category.id = lab.category_id
        WHERE lab.slug = 'cryptography-tlsvault'
          AND category.slug = 'cryptography'
          AND category.status = 'ACTIVE'
          AND lab.status = 'DRAFT'
          AND lab.max_score = 100
          AND lab.configuration->>'workspaceType' = 'TLSVAULT'
          AND lab.configuration->>'theme' = 'LIGHT'
          AND (lab.configuration->>'totalMissions')::int = 3
    ) THEN
        RAISE EXCEPTION 'TLSVault configuration validation failed';
    END IF;
END;
$validation$;

COMMIT;