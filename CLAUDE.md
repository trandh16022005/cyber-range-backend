# CLAUDE.md

Development instructions for AI coding agents working on the Cyber Range and Automated Defensive Skills Assessment System.

## 1. Project Context

This repository contains an integrated full-stack Cyber Range platform for controlled cybersecurity training and evidence-based defensive skills assessment.

Technology stack:

- Backend: Java 21, Spring Boot 4.1.1, Maven, Spring Security, Spring Data JPA.
- Frontend: React 19, TypeScript, Vite, Tailwind CSS, React Router, Axios.
- Database: PostgreSQL.
- Laboratory runtime: Docker Compose and Python.
- Authentication: JWT.
- Development environment: Windows, PowerShell, IntelliJ IDEA.

Main application:

- Frontend: http://127.0.0.1:5173
- Backend: http://127.0.0.1:8080
- API prefix: /api/v1
- Database: cyber_range_db
- Database schema: public

Current scenario implementations:

- SSH Security Incident Response.
- Web Attack Scenario V1.

Both scenarios use shared management, evidence, assessment and scoring functionality.

Do not assume that implemented functionality has completed acceptance testing.

## 2. Working Principles

- Focus on the user's current request.
- Inspect only the source files and dependencies relevant to the task.
- Do not read the entire repository or documentation directory unnecessarily.
- Do not produce lengthy implementation plans unless requested.
- Start implementation directly when requirements are sufficiently clear.
- Prefer small, complete and maintainable changes.
- Reuse existing components, services, APIs and database structures.
- Do not rebuild functionality that already exists.
- Do not perform unrelated refactoring.
- Do not introduce unnecessary frameworks, dependencies or architectural patterns.
- Ask for clarification only when an important requirement cannot be safely determined.
- Respect the user's requested implementation scope and stopping point.

Current source code, configuration, database migrations and verified runtime behavior establish the implemented state.

Documentation describes intended behavior and may be outdated.

Consult relevant documentation only when needed to resolve business rules, architectural constraints or API requirements.

Do not silently change important business rules when documentation and implementation conflict.

## 3. Repository Structure

```text
src/main/java/com/cyberrange/backend/
src/main/resources/
src/test/

frontend/src/features/
frontend/src/layouts/
frontend/src/routes/

cyber-range-lab/
cyber-range-lab/web/

database/database.sql
database/migrations/
database/seeds/

docs/
```

Use the actual repository structure when locating files.

Backend dependencies are defined in `pom.xml`.

Frontend dependencies are defined in `frontend/package.json` and its lockfile.

## 4. Backend Rules

Preserve the existing package-by-feature architecture.

- Controllers handle HTTP requests and responses.
- Services handle business logic, authorization and transactions.
- Repositories handle persistence and database queries.
- Entities represent persistent state.
- DTOs define API contracts.
- Mappers handle data conversion.

Use constructor injection, Bean Validation and existing centralized exception handling.

Reuse the existing API response format and HTTP status conventions.

Keep business logic out of controllers and mappers.

Avoid oversized classes, duplicated logic and unnecessary abstractions.

Use transactions for operations that must succeed or fail together.

Do not hard-code database IDs, exercise IDs, team IDs, scenario IDs or assessment IDs.

Do not change existing API contracts unnecessarily.

When an API contract changes, update its actual consumers and relevant tests.

## 5. Frontend Rules

Use the existing React, TypeScript and Tailwind CSS architecture.

Preserve existing authentication, routing, layouts and API client configuration.

- Reuse existing components and services.
- Organize components by feature and responsibility.
- Keep TypeScript types consistent with backend DTOs.
- Separate API communication from presentation where appropriate.
- Avoid excessively large page components.
- Prefer readable formatting over compressed one-line implementations.
- Use consistent naming, spacing, typography and interaction patterns.
- Preserve existing application navigation.

All functional UI elements must use actual backend data and supported API operations.

Do not introduce mock APIs, hard-coded results, fake progress, fake alerts or fake scores into the main product.

Provide appropriate loading, empty, error and disabled states.

Explain why an action is unavailable when necessary.

Preserve unsaved student input during polling and refresh operations.

Prevent duplicate submissions and conflicting requests.

Frontend authorization improves usability but does not replace backend authorization.

A feature is not integrated if users must manually enter hidden URLs, execute browser console scripts, use Postman or modify database records to complete normal application workflows.

## 6. Database Rules

Use PostgreSQL and preserve the existing database architecture.

Inspect the actual schema, entities and relevant migrations before changing persistence logic.

- Do not assume that tables, columns or relationships exist.
- Do not redesign the database to simplify a feature.
- Do not duplicate shared entities for individual scenarios.
- Do not hard-code primary keys.
- Preserve foreign keys, uniqueness constraints and data integrity.
- Keep Hibernate automatic schema creation and updates disabled.

Database changes must use versioned SQL migrations.

Scenario configuration belongs in appropriate seed or configuration scripts.

Before modifying the main `cyber_range_db`:

1. Inspect the current schema and migration state.
2. Create and verify a database backup.
3. Obtain user approval for the migration.
4. Apply only the required migration.
5. Validate schema compatibility and application behavior.

Never reset, truncate, recreate or delete existing application data without explicit authorization.

Use an isolated database for destructive or integration tests.

Do not treat isolated database testing as a replacement for main product integration.

## 7. Security Rules

System roles:

- ADMIN
- INSTRUCTOR
- STUDENT

Exercise roles:

- RED
- BLUE
- WHITE

System roles and exercise roles are separate concepts.

WHITE is not a system-level RBAC role.

Enforce authorization on the backend.

Validate resource ownership, exercise participation, assigned team, exercise role and applicable state before allowing restricted operations.

Prevent unauthorized access to another exercise or team's events, evidence, reports, submissions and assessment results.

Do not trust client-provided ownership, roles, scores, task completion or performance metrics.

Keep user authentication separate from trusted Runner and laboratory service authentication.

Never expose or commit:

- Passwords.
- JWT signing keys.
- Access tokens.
- Service tokens.
- Database credentials.
- API keys.
- Sensitive configuration.

Do not log secrets or expose internal exception details through API responses.

Preserve auditability for sensitive operations.

Do not weaken authorization, validation or isolation to make a test pass.

## 8. Exercise and Laboratory Rules

A Scenario defines reusable training requirements.

An Exercise represents an execution of a Scenario.

Exercise lifecycle, laboratory lifecycle, practice state and assessment state are separate concepts.

Use existing state transitions and validate their prerequisites.

Do not introduce new states without a clear requirement.

Preserve the integrated workflow:

```text
Exercise preparation
    -> Assessment initialization
    -> Lab startup and readiness
    -> Practice approval
    -> Controlled training simulation
    -> Event collection
    -> Defensive investigation
    -> Evidence and incident report
    -> Assessment and scoring
    -> Instructor review
    -> Score publication
```

Use the existing Runner and Docker laboratory architecture.

Keep training environments isolated.

Only support authorized, controlled simulations and benign laboratory validation.

Do not introduce arbitrary offensive execution, external targeting or unrestricted command interfaces.

Distinguish synthetic training events from observed service activity.

Do not fabricate laboratory readiness, heartbeat, connection status or event observations.

Preserve evidence, submissions and assessment history when stopping or restarting laboratories.

Do not remove Docker volumes or historical data without explicit authorization.

Reuse shared laboratory functionality where appropriate.

## 9. Assessment and Scoring Rules

Assessment and Scoring have different responsibilities.

- Assessment evaluates defensive task outcomes.
- Scoring determines awarded points.
- Events represent training observations.
- Evidence supports assessment decisions.

Use scenario-specific Defensive Tasks, Assessment Criteria and Scoring Rules.

Do not apply one fixed task list or scoring configuration to every scenario.

Reuse the existing assessment and scoring engine.

Do not create a separate scoring engine for each scenario.

Preserve existing rule-based scoring and evidence verification requirements.

Assessment Result statuses:

```text
PENDING
IN_PROGRESS
COMPLETED
FAILED
NOT_APPLICABLE
```

Rules:

- PENDING and IN_PROGRESS must not automatically become FAILED.
- NOT_APPLICABLE is excluded from earned and applicable maximum points.
- Awarded points must not exceed configured maximum points.
- Do not award the same points more than once.
- Support partial scoring according to configured criteria.
- Preserve valid manual scores during automated recalculation.
- Keep scores traceable to their supporting evidence.
- Do not accept student-provided scores as authoritative.

Score sources:

```text
UNASSESSED
AUTOMATED
MANUAL
```

Normalized score:

```text
(Earned Points / Applicable Maximum Points) * 100
```

When applicable maximum points equal zero, the normalized score is unavailable.

Preserve the distinction between provisional, reviewed and published results.

Do not finalize unresolved applicable tasks.

Preserve submission versions, review history, instructor feedback and published results.

Calculate detection and response metrics from reliable timestamps and scenario evidence.

Do not fabricate unavailable metrics.

Do not change scenario weights or scoring rules without explicit authorization.

## 10. Scenario-Specific Constraints

### SSH Security Incident Response

Preserve the existing SSH defensive workflow, laboratory integration, evidence collection, assessment and review behavior.

Do not introduce regressions when modifying shared components.

### Web Attack Scenario V1

Preserve the existing Web practice workflow:

- Assigned student exercises.
- Laboratory readiness and practice approval.
- Controlled training simulation.
- Alert and log monitoring.
- Defensive investigation.
- Evidence selection.
- Incident report submission.
- Assessment, instructor review and publication.

Current Web V1 scoring configuration:

| Category | Maximum Points |
|---|---:|
| Detect Web Attack | 15 |
| Incident Report | 10 |
| Total Raw Score | 25 |

Normalize the raw score to a 100-point scale.

Affected application identification supports the configured assessment criteria and must not introduce an additional scoring category without approval.

Do not expose Blue Team private investigation data to Red Team participants.

Do not assume Web V1 has completed end-to-end acceptance.

## 11. Testing and Product Integration

Run validation appropriate to the changed scope.

Backend compilation:

```powershell
.\mvnw.cmd clean compile
```

Backend tests:

```powershell
.\mvnw.cmd test
```

Frontend validation:

```powershell
cd frontend
npx tsc --noEmit
npm.cmd run build
```

Run targeted integration and regression tests when changing business logic, authorization, persistence, laboratory behavior or scoring.

Use isolated test environments where necessary.

After isolated testing, integrate the implementation into the main repository and application.

Verify the affected workflow using the actual Backend, Frontend and approved main database configuration.

For UI changes, verify the relevant user-facing behavior through the application.

Do not stop after creating an isolated prototype, temporary implementation or test-only solution.

Do not claim that tests or runtime verification passed unless they were actually executed successfully.

If verification is blocked, report the exact blocker and mark the affected behavior as NOT_VERIFIED.

## 12. Git and Collaboration

Inspect the working tree before modifying files.

```powershell
git status
```

Preserve existing changes made by the user or another developer.

Do not overwrite, discard or revert unrelated work.

Do not commit or push unless explicitly requested.

Do not use destructive Git commands without authorization.

Review the final diff:

```powershell
git diff --check
git status
```

Only include intended changes.

Never commit temporary logs, database backups, generated artifacts or secrets.

## 13. Documentation

README.md provides the product overview, architecture and startup instructions.

CLAUDE.md provides development rules.

The docs directory contains detailed specifications.

Update documentation only when the implementation changes a relevant contract, configuration, architecture or user workflow.

Do not duplicate entire specifications in this file.

Do not read or rewrite unrelated documentation as part of routine implementation.

## 14. Definition of Done

A task is complete when:

- The requested functionality is implemented.
- Existing architecture and security constraints are preserved.
- The implementation is integrated into the main product.
- Relevant API consumers are updated.
- Required database migrations are approved and applied.
- Relevant tests and build checks pass.
- The affected application workflow is verified.
- Existing functionality is not unnecessarily broken.
- No unrelated changes or secrets are introduced.

Apply only the checks relevant to the requested task.

If any required verification remains incomplete, report it explicitly instead of declaring the task complete.

## 15. Agent Response Style

Keep responses concise and focused.

Do not repeat the entire task description.

Do not produce lengthy plans, architecture proposals or documentation summaries unless requested.

When implementation is requested, prioritize implementation over explanation.

After completing a task, report only:

- Changes made.
- Relevant files.
- Validation results.
- Remaining issues or blockers.

When a task is interrupted, resume from the existing implementation state instead of restarting completed work.

The objective is a working, integrated, secure and maintainable Cyber Range product.