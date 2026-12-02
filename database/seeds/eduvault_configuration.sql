BEGIN;

SET LOCAL search_path TO public, pg_catalog;

-- ============================================================
-- EDUVAULT - ACADEMIC DATABASE SECURITY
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
    'Database Security',
    'database-security',
    'Practice database protection, data privacy, academic integrity and access control in simulated enterprise environments.',
    'database',
    4,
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

    'EduVault - Academic Database Security',

    'database-security-eduvault',

    $description$
EduVault is a simulated academic database security workspace
representing the academic management system of EduVault University.

Learners investigate data privacy, academic grade integrity and
database access control using synthetic academic records,
security alerts, audit logs and permission policies.

The lab provides a read-only virtual database explorer,
evidence collection, defensive remediation, validation,
mission flags and automated assessment.

All academic records are synthetic. No real student information
or external database is accessed.
$description$,

    $objectives$
1. Identify sensitive student information and evaluate data protection.
2. Investigate academic grade integrity and approval controls.
3. Evaluate role-based access control and permission scopes.
4. Collect relevant evidence from security alerts and audit logs.
5. Apply appropriate defensive remediation measures.
6. Validate security controls and complete mission assessments.
$objectives$,

    $theory$
Academic database security protects the confidentiality,
integrity and availability of educational information.

Sensitive personal data requires classification, masking
and appropriate access restrictions.

Academic grade integrity depends on consistent calculation,
authorized approval, protected historical records and
accountable change management.

Role-based access control, least privilege and separation
of duties reduce unauthorized access and modification.

Security auditing supports investigation, accountability
and validation of defensive controls.
$theory$,

    $instructions$
1. Start an EduVault practice session.
2. Review the academic database workspace.
3. Select one of the three security missions.
4. Investigate relevant security alerts and audit records.
5. Collect supporting evidence.
6. Apply the appropriate defensive controls.
7. Validate the remediation results.
8. Obtain and submit the mission flag when eligible.
9. Complete all three missions.
10. Review the automated assessment and final score.
$instructions$,

    'INTERMEDIATE',

    45,

    100.00,

    'SIMULATION',

    jsonb_build_object(
        'workspaceType', 'ACADEMIC_DATABASE_SECURITY',
        'version', 1,
        'challengeName', 'EduVault',
        'universityName', 'EduVault University',
        'systemName', 'EduVault Academic Management System',
        'databaseName', 'eduvault_academic_db',
        'databaseEngine', 'PostgreSQL (Virtual Simulation)',
        'academicYear', '2026-2027',
        'currentSemester', 'Semester 1',
        'totalMissions', 3,
        'totalHints', 3,
        'totalTables', 16,
        'totalRecords', 543,
        'totalRemediationActions', 12,
        'simulated', true,
        'readOnlyDatabase', true,
        'theme', 'LIGHT'
    ),

    1,

    'PUBLISHED'

FROM practice_categories category

WHERE category.slug = 'database-security'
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
        WHERE slug = 'database-security'
          AND status = 'ACTIVE'
    ) THEN

        RAISE EXCEPTION
            'EduVault category validation failed';

    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM practice_labs lab
        JOIN practice_categories category
          ON category.id = lab.category_id
        WHERE lab.slug = 'database-security-eduvault'
          AND category.slug = 'database-security'
          AND lab.status = 'PUBLISHED'
          AND lab.difficulty = 'INTERMEDIATE'
          AND lab.estimated_minutes = 45
          AND lab.lab_type = 'SIMULATION'
          AND lab.max_score = 100.00
          AND lab.configuration ->> 'workspaceType'
              = 'ACADEMIC_DATABASE_SECURITY'
          AND lab.configuration -> 'version'
              = '1'::jsonb
          AND lab.configuration -> 'totalMissions'
              = '3'::jsonb
          AND lab.configuration -> 'totalTables'
              = '16'::jsonb
          AND lab.configuration -> 'totalRecords'
              = '543'::jsonb
    ) THEN

        RAISE EXCEPTION
            'EduVault lab configuration validation failed';

    END IF;

    RAISE NOTICE
        'EduVault configuration validation passed';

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
WHERE lab.slug = 'database-security-eduvault';

COMMIT;