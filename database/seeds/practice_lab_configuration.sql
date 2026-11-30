BEGIN;

SET LOCAL search_path TO public, pg_catalog;

SELECT pg_advisory_xact_lock(84120724);

DO $seed$
    DECLARE
        category_config RECORD;
        web_category_key BIGINT;
        network_category_key BIGINT;
    BEGIN

        -- ==================================================
        -- PRACTICE CATEGORIES
        -- ==================================================

        FOR category_config IN
            SELECT *
            FROM (
                     VALUES
                         (
                             'Web Security',
                             'web-security',
                             'Web application security and input validation.',
                             'Globe',
                             1
                         ),
                         (
                             'Network Security',
                             'network-security',
                             'Network protocols and traffic analysis.',
                             'Network',
                             2
                         ),
                         (
                             'Linux Security',
                             'linux-security',
                             'Linux system security and administration.',
                             'Terminal',
                             3
                         ),
                         (
                             'Database Security',
                             'database-security',
                             'Database security and access control.',
                             'Database',
                             4
                         ),
                         (
                             'Windows Security',
                             'windows-security',
                             'Windows system security and event analysis.',
                             'Monitor',
                             5
                         ),
                         (
                             'Cryptography',
                             'cryptography',
                             'Encryption, hashing and data protection.',
                             'LockKeyhole',
                             6
                         ),
                         (
                             'Security Fundamentals',
                             'security-fundamentals',
                             'Fundamental cybersecurity concepts and principles.',
                             'Shield',
                             7
                         )
                 ) AS categories(
                                 name,
                                 slug,
                                 description,
                                 icon,
                                 display_order
                )
            LOOP

                INSERT INTO practice_categories (
                    name,
                    slug,
                    description,
                    icon,
                    display_order,
                    status
                )
                VALUES (
                           category_config.name,
                           category_config.slug,
                           category_config.description,
                           category_config.icon,
                           category_config.display_order,
                           'ACTIVE'
                       )
                ON CONFLICT (slug) DO NOTHING;

                IF NOT EXISTS (
                    SELECT 1
                    FROM practice_categories
                    WHERE slug = category_config.slug
                      AND name = category_config.name
                ) THEN
                    RAISE EXCEPTION
                        'Practice category conflict: %',
                        category_config.slug;
                END IF;

            END LOOP;


        -- ==================================================
        -- RESOLVE WEB SECURITY CATEGORY
        -- ==================================================

        SELECT id
        INTO STRICT web_category_key
        FROM practice_categories
        WHERE slug = 'web-security';


        -- ==================================================
        -- RESOLVE NETWORK SECURITY CATEGORY
        -- ==================================================

        SELECT id
        INTO STRICT network_category_key
        FROM practice_categories
        WHERE slug = 'network-security';


        -- ==================================================
        -- WEB INPUT VALIDATION LAB
        -- ==================================================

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
        VALUES (
                   web_category_key,
                   'Web Input Validation Lab',
                   'web-input-validation',

                   'Practice interacting with a web application and observing input validation behavior.',

                   'Understand input validation and distinguish accepted from rejected input.',

                   'Input validation ensures that application data conforms to expected formats and constraints.',

                   'Enter sample search terms, observe validation results and compare application responses.',

                   'BEGINNER',
                   15,
                   100.00,
                   'SIMULATION',

                   '{
                     "version": 1,
                     "workspaceType": "WEB_INPUT_VALIDATION"
                   }'::jsonb,

                   1,
                   'DRAFT'
               )
        ON CONFLICT (slug) DO NOTHING;

        IF NOT EXISTS (
            SELECT 1
            FROM practice_labs
            WHERE slug = 'web-input-validation'
              AND category_id = web_category_key
              AND configuration ->> 'workspaceType'
                = 'WEB_INPUT_VALIDATION'
        ) THEN
            RAISE EXCEPTION
                'Web Input Validation Lab configuration conflict';
        END IF;


        -- ==================================================
        -- TECHSTORE - REFLECTED XSS
        -- ==================================================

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
        VALUES (
                   web_category_key,
                   'TechStore - Reflected XSS',
                   'xss-techstore',

                   'Investigate a historical reflected XSS incident in the TechStore e-commerce application using HTTP records, source code and incident reports.',

                   'Identify the relevant security incident, analyze HTTP evidence, locate the affected source component, determine the root cause and understand appropriate remediation.',

                   'Reflected Cross-Site Scripting occurs when untrusted input is reflected in a web response without appropriate output encoding. Context-aware output encoding and safe rendering help prevent this vulnerability.',

                   'Explore the TechStore application, review HTTP records, inspect source files and analyze incident reports. Submit your investigation, unlock the flag and complete the challenge.',

                   'BEGINNER',
                   20,
                   100.00,
                   'SIMULATION',

                   '{
                     "version": 1,
                     "workspaceType": "XSS",
                     "topic": "XSS",
                     "challenge": "TECHSTORE",
                     "vulnerabilityType": "REFLECTED_XSS"
                   }'::jsonb,

                   1,
                   'PUBLISHED'
               )
        ON CONFLICT (slug) DO NOTHING;


        -- ==================================================
        -- VALIDATE TECHSTORE CONFIGURATION
        -- ==================================================

        IF NOT EXISTS (
            SELECT 1
            FROM practice_labs
            WHERE slug = 'xss-techstore'
              AND category_id = web_category_key
              AND title = 'TechStore - Reflected XSS'
              AND difficulty = 'BEGINNER'
              AND estimated_minutes = 20
              AND max_score = 100.00
              AND lab_type = 'SIMULATION'
              AND configuration = '{
              "version": 1,
              "workspaceType": "XSS",
              "topic": "XSS",
              "challenge": "TECHSTORE",
              "vulnerabilityType": "REFLECTED_XSS"
            }'::jsonb
        ) THEN
            RAISE EXCEPTION
                'TechStore configuration conflict';
        END IF;


        -- ==================================================
        -- VALIDATE SINGLE XSS CHALLENGE
        -- ==================================================

        IF (
               SELECT COUNT(*)
               FROM practice_labs
               WHERE category_id = web_category_key
                 AND configuration ->> 'topic' = 'XSS'
                 AND status <> 'ARCHIVED'
           ) <> 1 THEN
            RAISE EXCEPTION
                'Expected exactly one non-archived XSS challenge';
        END IF;


        -- ==================================================
        -- NETWATCH - NETWORK TRAFFIC ANALYSIS
        -- ==================================================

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
        VALUES (
                   network_category_key,
                   'NetWatch - Network Traffic Analysis',
                   'network-traffic-netwatch',

                   'Investigate suspicious outbound network activity within the NovaTech enterprise network using simulated packet records, connection summaries, asset inventory, security alerts and corporate network policies.',

                   'Identify the affected network asset, analyze suspicious connections, examine relevant packet evidence, correlate security alerts and classify the incident using corporate network policies.',

                   'Network traffic analysis involves examining communication between network endpoints, understanding protocol behavior and correlating network evidence. Ethernet addresses describe local network delivery, while IP addresses identify network endpoints. Common service ports and encrypted protocols do not necessarily indicate authorized activity. Security conclusions must be supported by available evidence and applicable network policies.',

                   'Review the mission briefing and network overview. Explore the network topology, inspect assets, analyze packet records and network connections, review security alerts and compare the observed activity with corporate network policies. Submit your investigation, unlock the flag and complete the challenge.',

                   'BEGINNER',
                   30,
                   100.00,
                   'SIMULATION',

                   '{
                     "version": 1,
                     "workspaceType": "NETWORK_TRAFFIC_ANALYSIS",
                     "topic": "NETWORK_TRAFFIC_ANALYSIS",
                     "challenge": "NETWATCH",
                     "incidentType": "UNAUTHORIZED_OUTBOUND_CONNECTION"
                   }'::jsonb,

                   1,
                   'PUBLISHED'
               )
        ON CONFLICT (slug) DO NOTHING;


        -- ==================================================
        -- VALIDATE NETWATCH CONFIGURATION
        -- ==================================================

        IF NOT EXISTS (
            SELECT 1
            FROM practice_labs
            WHERE slug = 'network-traffic-netwatch'
              AND category_id = network_category_key
              AND title = 'NetWatch - Network Traffic Analysis'
              AND difficulty = 'BEGINNER'
              AND estimated_minutes = 30
              AND max_score = 100.00
              AND lab_type = 'SIMULATION'
              AND display_order = 1
              AND configuration = '{
              "version": 1,
              "workspaceType": "NETWORK_TRAFFIC_ANALYSIS",
              "topic": "NETWORK_TRAFFIC_ANALYSIS",
              "challenge": "NETWATCH",
              "incidentType": "UNAUTHORIZED_OUTBOUND_CONNECTION"
            }'::jsonb
        ) THEN
            RAISE EXCEPTION
                'NetWatch configuration conflict';
        END IF;

    END
$seed$;

COMMIT;