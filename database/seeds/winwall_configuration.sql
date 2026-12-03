BEGIN;

SET LOCAL search_path TO public, pg_catalog;

-- ============================================================
-- WINWALL - WINDOWS FIREWALL CHALLENGE
-- ============================================================

INSERT INTO practice_categories (
    name,
    slug,
    description,
    icon,
    display_order,
    status
)
VALUES (
    'Windows Security',
    'windows-security',
    'Practice Windows security configuration and defensive controls in simulated environments.',
    'shield',
    5,
    'ACTIVE'
)
ON CONFLICT (slug) DO NOTHING;


-- ============================================================
-- PRACTICE LAB CONFIGURATION
-- ============================================================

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

    'WinWall - Windows Firewall Challenge',

    'windows-security-winwall',

    $description$
WinWall is an interactive Windows Firewall simulation
inspired by Windows Defender Firewall with Advanced Security.

Learners review firewall profiles, manage inbound rules,
identify unsafe configurations and apply defensive
network access controls.

The challenge focuses on practical firewall configuration
through a lightweight web-based workspace.

All firewall operations are simulated. No actual Windows
Firewall settings, operating system services or external
network resources are modified.
$description$,

    $objectives$
1. Enable all three firewall profiles.
2. Block the unauthorized legacy service.
3. Allow the legitimate internal web service.
4. Disable the unsafe legacy remote access rule.
$objectives$,

    $theory$
Windows Firewall helps protect systems by controlling
network traffic according to configured security rules.

Firewall profiles represent different network environments:
Domain, Private and Public.

Inbound rules determine how incoming connections are
handled according to protocol, port, action and profile.

Effective firewall configuration follows the principle
of least privilege, allowing necessary services while
restricting unauthorized access.

Conflicting or unnecessary rules should be reviewed
and corrected to maintain an appropriate security posture.
$theory$,

    $instructions$
1. Start a WinWall practice session.
2. Review the firewall overview and profile status.
3. Inspect the existing inbound rules.
4. Configure the firewall according to the challenge objectives.
5. Check the configuration using the built-in validator.
6. Correct any remaining configuration issues.
7. Obtain the challenge flag when all requirements are satisfied.
8. Submit the flag to complete the lab and receive 100 points.

A hint is available if additional guidance is needed.
$instructions$,

    'BEGINNER',

    10,

    100.00,

    'SIMULATION',

    jsonb_build_object(
        'workspaceType', 'WINDOWS_FIREWALL',
        'version', 1,
        'challengeName', 'WinWall - Windows Firewall Challenge',
        'totalChallenges', 1,
        'totalObjectives', 4,
        'totalFlags', 1,
        'totalHints', 1,
        'totalProfiles', 3,
        'initialRuleCount', 3,
        'maxRules', 30,
        'simulated', true,
        'scoringMode', 'FLAG_ONLY',
        'theme', 'LIGHT'
    ),

    1,

    'PUBLISHED'

FROM practice_categories category

WHERE category.slug = 'windows-security'
  AND category.status = 'ACTIVE'

ON CONFLICT (slug) DO NOTHING;


-- ============================================================
-- CONFIGURATION VALIDATION
-- ============================================================

DO $validation$
BEGIN

    IF NOT EXISTS (
        SELECT 1
        FROM practice_categories
        WHERE slug = 'windows-security'
          AND status = 'ACTIVE'
    ) THEN

        RAISE EXCEPTION
            'WinWall category validation failed';

    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM practice_labs lab
        JOIN practice_categories category
          ON category.id = lab.category_id
        WHERE lab.slug = 'windows-security-winwall'
          AND category.slug = 'windows-security'
          AND category.status = 'ACTIVE'
          AND lab.status = 'PUBLISHED'
          AND lab.difficulty = 'BEGINNER'
          AND lab.estimated_minutes = 10
          AND lab.lab_type = 'SIMULATION'
          AND lab.max_score = 100.00
          AND lab.configuration ->> 'workspaceType'
              = 'WINDOWS_FIREWALL'
          AND lab.configuration -> 'version'
              = '1'::jsonb
          AND lab.configuration -> 'totalObjectives'
              = '4'::jsonb
          AND lab.configuration -> 'totalFlags'
              = '1'::jsonb
          AND lab.configuration -> 'totalHints'
              = '1'::jsonb
          AND lab.configuration -> 'simulated'
              = 'true'::jsonb
          AND lab.configuration ->> 'scoringMode'
              = 'FLAG_ONLY'
    ) THEN

        RAISE EXCEPTION
            'WinWall lab configuration validation failed';

    END IF;

    RAISE NOTICE
        'WinWall configuration validation passed';

END;
$validation$;


-- ============================================================
-- VERIFICATION OUTPUT
-- ============================================================

SELECT
    category.id AS category_id,
    category.name AS category_name,
    category.slug AS category_slug,
    lab.id AS lab_id,
    lab.title,
    lab.slug,
    lab.difficulty,
    lab.estimated_minutes,
    lab.max_score,
    lab.lab_type,
    lab.status,
    lab.configuration
FROM practice_labs lab
JOIN practice_categories category
    ON category.id = lab.category_id
WHERE lab.slug = 'windows-security-winwall';

COMMIT;