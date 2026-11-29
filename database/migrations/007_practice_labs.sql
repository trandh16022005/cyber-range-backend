BEGIN;

SET LOCAL search_path TO public, pg_catalog;

-- ==================================================
-- PRACTICE CATEGORIES
-- ==================================================

CREATE TABLE practice_categories (
                                     id BIGSERIAL PRIMARY KEY,

                                     name VARCHAR(100) NOT NULL UNIQUE,
                                     slug VARCHAR(100) NOT NULL UNIQUE,

                                     description TEXT,
                                     icon VARCHAR(50),

                                     display_order INTEGER NOT NULL DEFAULT 0,
                                     status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                                     created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     CONSTRAINT practice_categories_display_order_check
                                         CHECK (display_order >= 0),

                                     CONSTRAINT practice_categories_status_check
                                         CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_practice_categories_status_order
    ON practice_categories(status, display_order);


-- ==================================================
-- PRACTICE LABS
-- ==================================================

CREATE TABLE practice_labs (
                               id BIGSERIAL PRIMARY KEY,

                               category_id BIGINT NOT NULL,

                               title VARCHAR(150) NOT NULL,
                               slug VARCHAR(150) NOT NULL UNIQUE,

                               description TEXT NOT NULL,
                               objectives TEXT,
                               theory TEXT,
                               instructions TEXT,

                               difficulty VARCHAR(20) NOT NULL DEFAULT 'BEGINNER',

                               estimated_minutes INTEGER NOT NULL DEFAULT 15,

                               max_score NUMERIC(8, 2) NOT NULL DEFAULT 100.00,

                               lab_type VARCHAR(30) NOT NULL DEFAULT 'SIMULATION',

                               configuration JSONB NOT NULL DEFAULT '{}'::jsonb,

                               display_order INTEGER NOT NULL DEFAULT 0,

                               status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT practice_labs_category_id_fkey
                                   FOREIGN KEY (category_id)
                                       REFERENCES practice_categories(id)
                                       ON DELETE RESTRICT,

                               CONSTRAINT practice_labs_configuration_check
                                   CHECK (jsonb_typeof(configuration) = 'object'),

                               CONSTRAINT practice_labs_difficulty_check
                                   CHECK (
                                       difficulty IN (
                                                      'BEGINNER',
                                                      'INTERMEDIATE',
                                                      'ADVANCED'
                                           )
                                       ),

                               CONSTRAINT practice_labs_display_order_check
                                   CHECK (display_order >= 0),

                               CONSTRAINT practice_labs_estimated_minutes_check
                                   CHECK (estimated_minutes > 0),

                               CONSTRAINT practice_labs_lab_type_check
                                   CHECK (
                                       lab_type IN (
                                                    'QUIZ',
                                                    'SIMULATION',
                                                    'ANALYSIS'
                                           )
                                       ),

                               CONSTRAINT practice_labs_max_score_check
                                   CHECK (max_score > 0),

                               CONSTRAINT practice_labs_status_check
                                   CHECK (
                                       status IN (
                                                  'DRAFT',
                                                  'PUBLISHED',
                                                  'ARCHIVED'
                                           )
                                       )
);

CREATE INDEX idx_practice_labs_category_status_order
    ON practice_labs(category_id, status, display_order);

CREATE INDEX idx_practice_labs_difficulty
    ON practice_labs(difficulty);


-- ==================================================
-- PRACTICE LAB ATTEMPTS
-- ==================================================

CREATE TABLE practice_lab_attempts (
                                       id BIGSERIAL PRIMARY KEY,

                                       lab_id BIGINT NOT NULL,
                                       user_id BIGINT NOT NULL,

                                       status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',

                                       max_score NUMERIC(8, 2) NOT NULL,
                                       score NUMERIC(8, 2),

                                       result_data JSONB NOT NULL DEFAULT '{}'::jsonb,

                                       started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       completed_at TIMESTAMPTZ,

                                       CONSTRAINT practice_lab_attempts_lab_id_fkey
                                           FOREIGN KEY (lab_id)
                                               REFERENCES practice_labs(id)
                                               ON DELETE RESTRICT,

                                       CONSTRAINT practice_lab_attempts_user_id_fkey
                                           FOREIGN KEY (user_id)
                                               REFERENCES users(id)
                                               ON DELETE RESTRICT,

                                       CONSTRAINT practice_lab_attempts_check
                                           CHECK (
                                               score >= 0
                                                   AND score <= max_score
                                               ),

                                       CONSTRAINT practice_lab_attempts_check1
                                           CHECK (
                                               (
                                                   status = 'IN_PROGRESS'
                                                       AND completed_at IS NULL
                                                   )
                                                   OR
                                               (
                                                   status <> 'IN_PROGRESS'
                                                       AND completed_at IS NOT NULL
                                                   )
                                               ),

                                       CONSTRAINT practice_lab_attempts_check2
                                           CHECK (
                                               completed_at IS NULL
                                                   OR completed_at >= started_at
                                               ),

                                       CONSTRAINT practice_lab_attempts_max_score_check
                                           CHECK (max_score > 0),

                                       CONSTRAINT practice_lab_attempts_result_data_check
                                           CHECK (jsonb_typeof(result_data) = 'object'),

                                       CONSTRAINT practice_lab_attempts_status_check
                                           CHECK (
                                               status IN (
                                                          'IN_PROGRESS',
                                                          'COMPLETED',
                                                          'FAILED',
                                                          'ABANDONED'
                                                   )
                                               )
);

CREATE INDEX idx_practice_lab_attempts_lab
    ON practice_lab_attempts(lab_id);

CREATE INDEX idx_practice_lab_attempts_user_lab
    ON practice_lab_attempts(user_id, lab_id);

CREATE INDEX idx_practice_lab_attempts_user_started
    ON practice_lab_attempts(user_id, started_at DESC);

CREATE UNIQUE INDEX uq_practice_lab_active_attempt
    ON practice_lab_attempts(user_id, lab_id)
    WHERE status = 'IN_PROGRESS';


-- ==================================================
-- PRACTICE LAB PROGRESS
-- ==================================================

CREATE TABLE practice_lab_progress (
                                       id BIGSERIAL PRIMARY KEY,

                                       lab_id BIGINT NOT NULL,
                                       user_id BIGINT NOT NULL,

                                       status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',

                                       best_score NUMERIC(8, 2) NOT NULL DEFAULT 0.00,

                                       attempt_count INTEGER NOT NULL DEFAULT 0,

                                       first_started_at TIMESTAMPTZ,
                                       last_attempt_at TIMESTAMPTZ,
                                       completed_at TIMESTAMPTZ,

                                       CONSTRAINT practice_lab_progress_lab_id_fkey
                                           FOREIGN KEY (lab_id)
                                               REFERENCES practice_labs(id)
                                               ON DELETE RESTRICT,

                                       CONSTRAINT practice_lab_progress_user_id_fkey
                                           FOREIGN KEY (user_id)
                                               REFERENCES users(id)
                                               ON DELETE RESTRICT,

                                       CONSTRAINT practice_lab_progress_user_id_lab_id_key
                                           UNIQUE (user_id, lab_id),

                                       CONSTRAINT practice_lab_progress_attempt_count_check
                                           CHECK (attempt_count >= 0),

                                       CONSTRAINT practice_lab_progress_best_score_check
                                           CHECK (best_score >= 0),

                                       CONSTRAINT practice_lab_progress_check
                                           CHECK (
                                               (
                                                   status = 'COMPLETED'
                                                       AND completed_at IS NOT NULL
                                                   )
                                                   OR
                                               (
                                                   status <> 'COMPLETED'
                                                       AND completed_at IS NULL
                                                   )
                                               ),

                                       CONSTRAINT practice_lab_progress_check1
                                           CHECK (
                                               last_attempt_at IS NULL
                                                   OR (
                                                   first_started_at IS NOT NULL
                                                       AND last_attempt_at >= first_started_at
                                                   )
                                               ),

                                       CONSTRAINT practice_lab_progress_check2
                                           CHECK (
                                               completed_at IS NULL
                                                   OR (
                                                   first_started_at IS NOT NULL
                                                       AND completed_at >= first_started_at
                                                   )
                                               ),

                                       CONSTRAINT practice_lab_progress_status_check
                                           CHECK (
                                               status IN (
                                                          'NOT_STARTED',
                                                          'IN_PROGRESS',
                                                          'COMPLETED'
                                                   )
                                               )
);

CREATE INDEX idx_practice_lab_progress_lab
    ON practice_lab_progress(lab_id);

CREATE INDEX idx_practice_lab_progress_user_status
    ON practice_lab_progress(user_id, status);

COMMIT;