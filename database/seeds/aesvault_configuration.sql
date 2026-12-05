BEGIN;

SET LOCAL search_path TO public, pg_catalog;

-- ============================================================
-- AESVAULT - THE ENCRYPTED SECRET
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
           'Cryptography',
           'cryptography',
           'Encryption, hashing and data protection.',
           'LockKeyhole',
           6,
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

    'AESVault - The Encrypted Secret',

    'cryptography-aesvault',

    $description$
AESVault is an interactive cryptography challenge
designed to introduce learners to AES-128 symmetric
encryption through a lightweight CTF workspace.

Learners investigate an encrypted training archive,
analyze cryptographic resources, identify the recovery
key from provided clues and recover the original message.

Each practice attempt generates its own encrypted
message, initialization vector, recovery clue and flag.

All cryptographic artifacts are generated specifically
for this educational challenge. No external systems
or third-party encrypted data are involved.
$description$,

    $objectives$
1. Understand AES-128 symmetric encryption.
2. Identify the cipher mode and padding scheme.
3. Understand the role of an initialization vector.
4. Analyze the provided cryptographic artifacts.
5. Recover and submit the challenge flag.
$objectives$,

    $theory$
The Advanced Encryption Standard (AES) is a symmetric
block cipher widely used to protect digital information.

AES operates on 128-bit blocks and supports key sizes
of 128, 192 and 256 bits.

AES-128 uses a 128-bit secret key, equivalent to
16 bytes.

Cipher Block Chaining (CBC) is a block cipher mode
that uses an initialization vector and chains
successive plaintext blocks during encryption.

PKCS#7 padding allows messages whose lengths are
not exact multiples of the cipher block size
to be processed correctly.

Base64 represents binary ciphertext using printable
characters. It is an encoding scheme, not an
encryption algorithm.

The initialization vector used by AES-CBC must
be 16 bytes long.

AES-CBC does not provide authentication or integrity
protection by itself. Modern applications should
prefer authenticated encryption modes such as AES-GCM.

This challenge intentionally provides recovery clues
for an educational key. Recovering that key does not
constitute breaking the AES algorithm.
$theory$,

    $instructions$
1. Start an AESVault practice session.
2. Review the challenge briefing.
3. Inspect the encrypted message resource.
4. Review the cryptographic configuration.
5. Analyze the archive recovery note.
6. Determine the recovery key from the provided clues.
7. Use the integrated decryption workspace to recover
   the original training message.
8. Identify and submit the challenge flag.
9. Complete the challenge and receive 100 points.

A hint is available if additional guidance is needed.

Resetting the challenge generates a new practice
attempt with new cryptographic artifacts.
$instructions$,

    'BEGINNER',

    15,

    100.00,

    'SIMULATION',

    jsonb_build_object(
            'workspaceType', 'AESVAULT',
            'version', 1,
            'challengeName', 'AESVault - The Encrypted Secret',
            'totalChallenges', 1,
            'totalObjectives', 5,
            'totalFlags', 1,
            'totalHints', 1,
            'totalResources', 3,
            'algorithm', 'AES-128',
            'mode', 'CBC',
            'padding', 'PKCS#7',
            'encoding', 'Base64',
            'keyEncoding', 'UTF-8',
            'ivEncoding', 'HEX',
            'keyLengthBytes', 16,
            'ivLengthBytes', 16,
            'dynamicChallenge', true,
            'resetSupported', true,
            'simulated', true,
            'scoringMode', 'FLAG_ONLY',
            'theme', 'LIGHT'
    ),

    1,

    'PUBLISHED'

FROM practice_categories category

WHERE category.slug = 'cryptography'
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
            WHERE slug = 'cryptography'
              AND status = 'ACTIVE'
        ) THEN

            RAISE EXCEPTION
                'AESVault category validation failed';

        END IF;

        IF NOT EXISTS (
            SELECT 1
            FROM practice_labs lab
                     JOIN practice_categories category
                          ON category.id = lab.category_id

            WHERE lab.slug = 'cryptography-aesvault'
              AND category.slug = 'cryptography'
              AND category.status = 'ACTIVE'
              AND lab.status = 'PUBLISHED'
              AND lab.difficulty = 'BEGINNER'
              AND lab.estimated_minutes = 15
              AND lab.lab_type = 'SIMULATION'
              AND lab.max_score = 100.00

              AND lab.configuration ->> 'workspaceType'
                = 'AESVAULT'

              AND lab.configuration -> 'version'
                = '1'::jsonb

              AND lab.configuration -> 'totalChallenges'
                = '1'::jsonb

              AND lab.configuration -> 'totalObjectives'
                = '5'::jsonb

              AND lab.configuration -> 'totalFlags'
                = '1'::jsonb

              AND lab.configuration -> 'totalHints'
                = '1'::jsonb

              AND lab.configuration -> 'totalResources'
                = '3'::jsonb

              AND lab.configuration ->> 'algorithm'
                = 'AES-128'

              AND lab.configuration ->> 'mode'
                = 'CBC'

              AND lab.configuration ->> 'padding'
                = 'PKCS#7'

              AND lab.configuration ->> 'encoding'
                = 'Base64'

              AND lab.configuration ->> 'keyEncoding'
                = 'UTF-8'

              AND lab.configuration ->> 'ivEncoding'
                = 'HEX'

              AND lab.configuration -> 'keyLengthBytes'
                = '16'::jsonb

              AND lab.configuration -> 'ivLengthBytes'
                = '16'::jsonb

              AND lab.configuration -> 'dynamicChallenge'
                = 'true'::jsonb

              AND lab.configuration -> 'resetSupported'
                = 'true'::jsonb

              AND lab.configuration -> 'simulated'
                = 'true'::jsonb

              AND lab.configuration ->> 'scoringMode'
                = 'FLAG_ONLY'
        ) THEN

            RAISE EXCEPTION
                'AESVault lab configuration validation failed';

        END IF;

        RAISE NOTICE
            'AESVault configuration validation passed';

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
    jsonb_pretty(lab.configuration) AS configuration

FROM practice_labs lab

         JOIN practice_categories category
              ON category.id = lab.category_id

WHERE lab.slug = 'cryptography-aesvault';

COMMIT;