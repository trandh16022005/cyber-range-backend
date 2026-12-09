-- ============================================================
-- CYBER RANGE PLATFORM
-- OFFICIAL PRACTICE LAB SEED
--
-- Challenge : OSIVault - The Last Signal
-- Subtitle  : Beyond the Seven Layers
-- Category  : Security Fundamentals
-- Version   : 1.0
-- Difficulty: ADVANCED
-- ============================================================

BEGIN;

SET LOCAL lock_timeout = '10s';
SET LOCAL statement_timeout = '60s';

-- ============================================================
-- 1. VALIDATE TARGET CATEGORY
-- ============================================================

DO $$
    DECLARE
        category_count INTEGER;
    BEGIN
        SELECT COUNT(*)
        INTO category_count
        FROM public.practice_categories
        WHERE slug = 'security-fundamentals'
          AND status = 'ACTIVE';

        IF category_count <> 1 THEN
            RAISE EXCEPTION
                'Expected exactly one active Security Fundamentals category.';
        END IF;
    END
$$;

-- ============================================================
-- 2. INSERT OFFICIAL OSIVAULT PRACTICE LAB
-- ============================================================

INSERT INTO public.practice_labs (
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
    c.id,

    'OSIVault - The Last Signal',

    'osivault',

    $description$
In the year 2048, the remote NEXUS-07 research station,
operated by AETHER Research Corporation, experiences
a critical communication failure.

Its final transmission has been fragmented across
the seven layers of the OSI reference model.

As a Network Recovery Specialist assigned to
Operation Last Signal, you must investigate,
analyze and reconstruct the fictional transmission.

Each recovered layer produces verified evidence
and a unique Layer Key required to continue
the investigation.

After completing all seven layers, you must enter
the Final Vault, correlate the recovered evidence,
reconstruct the original message and complete
the final authorization process.

OSIVault is an advanced interactive educational
simulation combining network fundamentals,
logical reasoning, evidence correlation and
data integrity verification.

All environments, records and transmissions
are fictional and simulated.
    $description$,

    $objectives$
1. Understand the responsibilities of all seven
   layers of the OSI reference model.

2. Distinguish signals, frames, packets, segments,
   sessions, encoded data and application messages.

3. Investigate simulated communication records
   and identify relevant evidence.

4. Reconstruct fragmented fictional data through
   a sequential seven-layer investigation.

5. Understand the relationship between adjacent
   communication layers.

6. Verify data integrity and maintain a consistent
   chain of recovered evidence.

7. Correlate artifacts recovered from multiple
   layers of the OSI model.

8. Complete a structured recovery manifest
   using verified evidence.

9. Apply logical reasoning to the fictional
   Final Vault authorization process.

10. Document investigation methodology,
    findings and lessons learned.
    $objectives$,

    $theory$
The Open Systems Interconnection (OSI) model
describes network communication through seven
conceptual layers.

Layer 1 - Physical:
Represents the transmission of raw bits through
physical communication media.

Layer 2 - Data Link:
Organizes data into frames and supports local
delivery and frame integrity.

Layer 3 - Network:
Provides logical addressing and routing between
different networks.

Layer 4 - Transport:
Supports communication between endpoints,
including segmentation and reliable delivery
where provided by the transport protocol.

Layer 5 - Session:
Describes the establishment, management and
termination of communication sessions.

Layer 6 - Presentation:
Addresses data representation, encoding,
format conversion and related transformations.

Layer 7 - Application:
Provides communication services used by
application-level protocols.

OSIVault uses fictional records to demonstrate
these concepts through a linked investigation.

The result of each completed layer becomes
part of the evidence required by subsequent
layers.

The Final Vault emphasizes cross-layer
correlation, consistency and data integrity.

The simulation is an educational abstraction,
not a literal implementation of a complete
OSI protocol stack.
    $theory$,

    $instructions$
1. Open the OSIVault investigation workspace.

2. Read the Operation Last Signal briefing.

3. Start a new investigation attempt.

4. Begin with Layer 1 - Physical.

5. Complete the three missions in each layer:
   Investigation, Analysis and Reconstruction.

6. Examine the fictional evidence provided
   by the interactive workspace.

7. Submit your findings for validation.

8. Recover the Layer Key and verified artifact
   after completing each layer.

9. Continue through all seven OSI layers.

10. Unlock the Final Vault after completing
    all 21 recovery missions.

11. Complete the three Final Vault phases:
    - Cross-Layer Integrity Verification.
    - Final Message Reconstruction.
    - Vault Authorization.

12. Obtain and submit the final challenge flag.

13. Review the investigation results and
    prepare your final write-up.

Scoring:
- Seven OSI layers: 700 points.
- Final Vault: 300 points.
- Maximum total score: 1000 points.

Each mission and final phase provides up to
three optional hint levels.

Using hints reduces the available score
for the corresponding mission or phase.

Incorrect submissions do not directly
deduct points.

Progress can be resumed between sessions.

There is no mandatory time limit.

All activities take place inside the
fictional educational simulation.
    $instructions$,

    'ADVANCED',

    150,

    1000.00,

    'SIMULATION',

    jsonb_build_object(
            'workspaceType', 'OSIVAULT',
            'version', 1,
            'datasetVersion', 1,

            'challengeName', 'OSIVault - The Last Signal',
            'subtitle', 'Beyond the Seven Layers',
            'topic', 'OSI Reference Model',

            'theme', 'NETWORK_RECOVERY',
            'operationName', 'Operation Last Signal',
            'stationName', 'NEXUS-07',
            'organizationName', 'AETHER Research Corporation',
            'storyYear', 2048,

            'simulated', true,
            'dynamicChallenge', true,
            'resetSupported', true,
            'resumeSupported', true,
            'timeLimitEnabled', false,

            'totalLayers', 7,
            'totalMissions', 21,
            'totalLayerKeys', 7,
            'totalFinalPhases', 3,
            'totalFlags', 1,

            'missionHints', 63,
            'finalHints', 9,
            'totalHints', 72,
            'maxHintsPerMission', 3,
            'maxHintsPerFinalPhase', 3,

            'missionMaxScore', 700,
            'finalMaxScore', 300,
            'maxScore', 1000,

            'scoringMode', 'HINT_ADJUSTED',
            'writeUpSupported', true
    ),

    COALESCE(
            (
                SELECT MAX(existing.display_order)
                FROM public.practice_labs existing
                WHERE existing.category_id = c.id
            ),
            0
    ) + 1,

    'PUBLISHED'

FROM public.practice_categories c
WHERE c.slug = 'security-fundamentals'
  AND c.status = 'ACTIVE'

ON CONFLICT (slug) DO NOTHING;

-- ============================================================
-- 3. VALIDATE OFFICIAL LAB CONTRACT
-- ============================================================

DO $$
    DECLARE
        valid_lab_count INTEGER;
    BEGIN
        SELECT COUNT(*)
        INTO valid_lab_count
        FROM public.practice_labs l
                 JOIN public.practice_categories c
                      ON c.id = l.category_id
        WHERE l.slug = 'osivault'
          AND c.slug = 'security-fundamentals'
          AND c.status = 'ACTIVE'
          AND l.status = 'PUBLISHED'
          AND l.difficulty = 'ADVANCED'
          AND l.lab_type = 'SIMULATION'
          AND l.max_score = 1000.00
          AND l.configuration @>
              '{"workspaceType":"OSIVAULT","version":1}'::jsonb;

        IF valid_lab_count <> 1 THEN
            RAISE EXCEPTION
                'OSIVault official lab configuration validation failed.';
        END IF;
    END
$$;

-- ============================================================
-- 4. DISPLAY OFFICIAL LAB
-- ============================================================

SELECT
    l.id,
    c.name AS category,
    l.title,
    l.slug,
    l.difficulty,
    l.lab_type,
    l.estimated_minutes,
    l.max_score,
    l.display_order,
    l.status,
    l.configuration ->> 'workspaceType' AS workspace_type,
    l.configuration -> 'version' AS workspace_version
FROM public.practice_labs l
         JOIN public.practice_categories c
              ON c.id = l.category_id
WHERE l.slug = 'osivault';

COMMIT;

-- ============================================================
-- END OF OFFICIAL OSIVAULT SEED
-- ============================================================
