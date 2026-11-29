# Cyber Range and Automated Defensive Skills Assessment System

A full-stack cybersecurity training platform for controlled laboratory exercises, independent student practice, evidence-based defensive skills assessment, and automated scoring.

**Academic project:** Xây dựng Cyber Range và hệ thống tự động đánh giá kỹ năng phòng thủ.

---

## 1. Project Overview

The platform integrates exercise management, containerized training environments, security event collection, independent Practice Labs, student practice workflows, automated assessment, and instructor review into a single application.

Its primary objective is to evaluate Blue Team defensive performance using observable evidence and scenario-specific assessment criteria rather than relying exclusively on manual grading.

The platform also provides independent Practice Labs that allow students to develop cybersecurity knowledge and investigation skills without requiring an assigned exercise.

Training activities are restricted to authorized, isolated laboratory environments. Controlled simulations and synthetic training events are distinguished from observed service activity.

### 1.1 Training Models

The platform supports two independent training models.

| Training Model | Description |
|---|---|
| Exercise-based Training | Instructor-managed exercises with assigned participants, laboratory environments, evidence collection, assessment and review |
| Independent Practice Labs | Self-directed student practice organized by cybersecurity categories and individual challenges |

Independent Practice Labs do not require Exercise, Team, Exercise Participant or Assessment initialization.

### 1.2 System Roles

| Role | Responsibility |
|---|---|
| ADMIN | System administration and management |
| INSTRUCTOR | Exercise preparation, supervision, assessment and review |
| STUDENT | Participation in assigned exercises and independent Practice Labs |

### 1.3 Exercise Roles

| Role | Responsibility |
|---|---|
| RED | Participate in approved, controlled training simulations |
| BLUE | Monitor events, investigate incidents, collect evidence and submit reports |
| WHITE | Supervise and evaluate exercise activities within assigned permissions |

System roles and exercise roles are separate concepts.

Exercise roles are not required for independent Practice Labs.

---

## 2. Core Features

| Module | Functionality |
|---|---|
| Authentication | JWT authentication and backend authorization |
| Users and Teams | User accounts, teams and team membership |
| Scenarios | Reusable training definitions, defensive tasks and assessment criteria |
| Cyber Range | Training environments, assets and managed services |
| Exercises | Exercise creation, participant assignment and lifecycle management |
| Lab Workflow | Assessment initialization, lab lifecycle, health checks and practice approval |
| Student Practice | Assigned SSH and Web training activities |
| Practice Categories | Cybersecurity topic classification |
| Practice Lab Catalog | Independent student practice discovery |
| TechStore Challenge | Reflected XSS investigation, HTTP evidence analysis, source inspection, hints and flag submission |
| Events and Evidence | Security event ingestion, evidence storage, verification and assessment linking |
| Assessment | Scenario-specific task evaluation and performance metrics |
| Scoring | Rule-based automated scoring and manual assessment |
| Submission and Review | Incident reporting, submission history, instructor review and score publication |
| Managed Runtime | Coordinated Backend, Frontend and Runner lifecycle on Windows |

Feature availability depends on the training model, scenario, exercise state, assigned role and backend authorization.

Implementation does not imply that every workflow has completed end-to-end acceptance testing.

---

## 3. System Architecture

### 3.1 Overall Architecture

```mermaid
flowchart TD
    U[ADMIN / INSTRUCTOR / STUDENT] --> F[React Frontend]

    F <-->|REST API / JWT| B[Spring Boot Backend]

    B <--> D[(PostgreSQL)]

    B --> E[Exercise Management]
    B --> P[Practice Labs]

    E <-->|Authenticated service communication| R[Python Runner]

    R --> L[Docker Lab Environments]

    L --> S[SSH Security Lab]
    L --> W[Web Security Lab]

    S --> C[Event Collection]
    W --> C

    C --> B

    P --> PC[Practice Categories]
    P --> PL[Practice Lab Catalog]
    P --> X[TechStore Challenge]

    X --> I[Investigation Evaluation]
    I --> FS[Flag Submission]
    FS --> CS[Challenge Score]
```

The Backend uses a layered architecture organized by feature.

- Controllers expose REST APIs.
- Services coordinate business logic.
- Repositories handle data persistence.
- Entities represent persistent domain models.
- DTOs define API request and response contracts.
- Security components enforce authentication and authorization.

The Frontend provides management screens, role-specific practice interfaces and independent Practice Lab workspaces.

The Runner coordinates laboratory lifecycle and service health, while laboratory components collect training observations.

The managed Windows runtime coordinates the Backend, Runner and Vite development server.

PostgreSQL and Docker Desktop are external prerequisites for the integrated application.

The TechStore challenge itself does not require a dedicated Docker environment.

### 3.2 Exercise-based Training Workflow

```mermaid
flowchart TD
    A[Prepare Exercise] --> B[Initialize Assessment]
    B --> C[Start and Validate Lab]
    C --> D[Approve Practice]
    D --> E[Controlled Simulation]
    E --> F[Collect Events]
    F --> G[Defensive Investigation]
    G --> H[Evidence and Report]
    H --> I[Assessment and Scoring]
    I --> J[Review and Publication]
```

The precise steps and available actions depend on the scenario.

Response and recovery activities are evaluated only where supported by the scenario and its evidence.

### 3.3 Independent Practice Labs Workflow

```mermaid
flowchart TD
    A[Student Authentication] --> B[Practice Categories]
    B --> C[Practice Lab Catalog]
    C --> D[Select Published Practice Lab]
    D --> E[Open Challenge Workspace]
    E --> F[Explore Training Resources]
    F --> G[Submit Investigation]
    G --> H{Investigation Correct?}
    H -->|No| F
    H -->|Yes| I[Unlock Flag]
    I --> J[Submit Flag]
    J --> K{Flag Correct?}
    K -->|No| J
    K -->|Yes| L[Challenge Completion]
    L --> M[Challenge Score and Write-up]
```

Independent Practice Labs are accessible to authorized students without requiring:

- Exercise assignment.
- Team membership.
- Exercise role assignment.
- Instructor practice approval.
- Exercise Assessment initialization.

The current TechStore challenge uses a dedicated evaluation service rather than the Exercise Assessment engine.

---

## 4. Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4.1.1, Spring MVC |
| Persistence | Spring Data JPA, PostgreSQL |
| Security | Spring Security, OAuth2 Resource Server, JWT |
| Validation and JSON | Bean Validation, Jackson 3 |
| Frontend | React 19, TypeScript 5.8, React Router 7 |
| UI and HTTP | Tailwind CSS 4, Lucide React, Axios |
| Frontend tooling | Vite 6, npm, ESLint |
| Laboratory runtime | Docker, Docker Compose, Python 3 |
| Windows process management | JNA Platform |
| Build and testing | Maven Wrapper, Spring Boot test modules, JUnit |

Dependency declarations in `pom.xml` and `frontend/package.json`, together with the frontend lockfile, determine the actual dependency versions.

---

## 5. Repository Structure

```text
cyber-range-backend/
├── src/
│   ├── main/
│   │   ├── java/com/cyberrange/backend/
│   │   │   ├── assessment/
│   │   │   ├── asset/
│   │   │   ├── auth/
│   │   │   ├── common/
│   │   │   ├── config/
│   │   │   ├── dashboard/
│   │   │   ├── event/
│   │   │   ├── evidence/
│   │   │   ├── exercise/
│   │   │   ├── incident/
│   │   │   ├── lab/
│   │   │   ├── practice/
│   │   │   │   └── challenge/
│   │   │   │       └── xss/
│   │   │   │           ├── controller/
│   │   │   │           ├── data/
│   │   │   │           ├── dto/
│   │   │   │           └── service/
│   │   │   ├── report/
│   │   │   ├── runtime/
│   │   │   ├── scenario/
│   │   │   ├── scoring/
│   │   │   ├── team/
│   │   │   └── user/
│   │   └── resources/
│   └── test/
│
├── frontend/
│   ├── src/
│   │   ├── features/
│   │   │   ├── assessments/
│   │   │   ├── auth/
│   │   │   ├── blue-team/
│   │   │   ├── cyber-ranges/
│   │   │   ├── dashboard/
│   │   │   ├── exercises/
│   │   │   ├── lab-workflow/
│   │   │   ├── practice-labs/
│   │   │   │   └── xss/
│   │   │   │       ├── components/
│   │   │   │       ├── XssPracticePage.tsx
│   │   │   │       └── xss.types.ts
│   │   │   ├── teams/
│   │   │   └── users/
│   │   ├── layouts/
│   │   ├── routes/
│   │   └── services/
│   └── package.json
│
├── cyber-range-lab/
│   ├── compose.yaml
│   ├── Dockerfile
│   ├── collector.py
│   ├── runner.py
│   ├── probe.sh
│   ├── start.sh
│   ├── rsyslog-lab.conf
│   ├── web_runner.py
│   └── web/
│       ├── Dockerfile
│       ├── compose.yaml
│       └── web_lab.py
│
├── database/
│   ├── database.sql
│   ├── migrations/
│   │   ├── 001_ssh_defensive_workflow.sql
│   │   ├── 002_ssh_practice.sql
│   │   ├── 003_ssh_practice_assessment.sql
│   │   ├── 004_training_lab.sql
│   │   ├── 005_training_connection.sql
│   │   ├── 006_web_student_work.sql
│   │   └── 007_practice_labs.sql
│   └── seeds/
│       ├── ssh_defensive_configuration.sql
│       ├── web_defensive_configuration.sql
│       └── practice_lab_configuration.sql
│
├── docs/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── CLAUDE.md
└── README.md
```

This is a selected source tree, excluding generated files, local IDE configuration and some implementation-specific files.

### 5.1 Backend Package Responsibilities

| Package | Responsibility |
|---|---|
| `assessment` | Assessment lifecycle, results, criteria, scores and submission review |
| `asset` | Cyber Range assets and managed services |
| `auth` | Authentication and token handling |
| `common` | Shared responses, exceptions and utilities |
| `config` | Application and security configuration |
| `dashboard` | Dashboard information |
| `event` | Security events and training observations |
| `evidence` | Evidence storage, verification and assessment linking |
| `exercise` | Exercise lifecycle and participants |
| `incident` | Incident-related functionality |
| `lab` | Cyber Range environments and assigned laboratory practice |
| `practice` | Practice categories, lab metadata and independent challenges |
| `report` | Reporting functionality |
| `runtime` | Managed application process lifecycle |
| `scenario` | Scenarios, defensive tasks and configuration |
| `scoring` | Shared scoring functionality |
| `team` | Teams and team membership |
| `user` | User management |

### 5.2 TechStore Backend Structure

```text
practice/challenge/xss/
├── controller/
│   └── TechStoreController.java
├── data/
│   └── TechStoreData.java
├── dto/
│   ├── TechStoreResponse.java
│   ├── InvestigationRequest.java
│   ├── InvestigationResponse.java
│   ├── FlagSubmissionRequest.java
│   └── FlagSubmissionResponse.java
└── service/
    └── TechStoreService.java
```

| Component | Responsibility |
|---|---|
| TechStoreController | Challenge REST API endpoints |
| TechStoreService | Challenge availability, investigation evaluation, hints and flag validation |
| TechStoreData | Synthetic training resources and challenge configuration |
| DTOs | Challenge request and response contracts |

### 5.3 TechStore Frontend Structure

```text
practice-labs/xss/
├── components/
│   ├── TechStoreWorkspace.tsx
│   ├── ProductSearch.tsx
│   ├── ProductCard.tsx
│   ├── ProductDetails.tsx
│   ├── HttpInspector.tsx
│   ├── SourceViewer.tsx
│   ├── IncidentReports.tsx
│   ├── InvestigationPanel.tsx
│   ├── ChallengeHints.tsx
│   ├── FlagSubmission.tsx
│   └── ChallengeWriteup.tsx
├── XssPracticePage.tsx
└── xss.types.ts
```

The TechStore workspace is integrated with the existing Practice Lab Catalog and application routing.

---

## 6. Training Scenarios

### 6.1 Exercise Scenario Status

| Scenario | Defensive Focus | Implementation Status |
|---|---|---|
| SSH Security Incident Response | Authentication log analysis, suspicious activity detection, incident investigation, containment and recovery assessment, reporting | Implemented workflow; regression and acceptance testing remain necessary |
| Web Attack Scenario | Web activity monitoring, suspicious event detection, affected application identification, evidence and incident reporting | V1 integrated; student experience and end-to-end acceptance are in progress |
| Port Scanning | Network activity detection and analysis | Documented scenario; runtime implementation not confirmed |

### 6.2 Laboratory Design

SSH and Web laboratories have separate runtime components while sharing the platform's management, evidence, assessment and scoring capabilities.

Laboratory activities are restricted to controlled training environments.

The platform distinguishes between:

- Observed service activity.
- Synthetic training events.
- Student-submitted evidence.
- Instructor-verified evidence.

Synthetic training events must not be represented as observed real-world incidents.

Laboratory lifecycle operations must preserve assessment history and relevant evidence.

---

## 7. Independent Practice Labs

### 7.1 Overview

Practice Labs provides independent cybersecurity training activities for authenticated students.

The module organizes practice activities into cybersecurity categories and individual Practice Labs.

Practice Lab availability is determined by backend authorization, category status and lab publication status.

The module is independent of the Exercise-based training workflow.

### 7.2 Practice Categories

| Order | Category | Slug | Status |
|---:|---|---|---|
| 1 | Web Security | `web-security` | ACTIVE |
| 2 | Network Security | `network-security` | ACTIVE |
| 3 | Linux Security | `linux-security` | ACTIVE |
| 4 | Database Security | `database-security` | ACTIVE |
| 5 | Windows Security | `windows-security` | ACTIVE |
| 6 | Cryptography | `cryptography` | ACTIVE |
| 7 | Security Fundamentals | `security-fundamentals` | ACTIVE |

An active category does not necessarily contain a published Practice Lab.

Additional Practice Labs can be introduced independently without modifying existing Exercise scenarios.

### 7.3 Practice Lab Catalog

| Practice Lab | Category | Difficulty | Duration | Status |
|---|---|---|---|---|
| Web Input Validation Lab | Web Security | BEGINNER | 15 minutes | DRAFT |
| TechStore - Reflected XSS | Web Security | BEGINNER | 20 minutes | PUBLISHED |

The student catalog exposes published Practice Labs associated with active categories.

Draft and archived Practice Labs are not available through the normal student catalog.

### 7.4 Practice Lab Metadata

Each Practice Lab supports metadata including:

- Category.
- Title.
- Unique slug.
- Description.
- Learning objectives.
- Theory.
- Instructions.
- Difficulty.
- Estimated duration.
- Maximum score.
- Lab type.
- Workspace configuration.
- Display order.
- Publication status.

Supported difficulty values:

```text
BEGINNER
INTERMEDIATE
ADVANCED
```

Supported Practice Lab types:

```text
QUIZ
SIMULATION
ANALYSIS
```

Supported publication statuses:

```text
DRAFT
PUBLISHED
ARCHIVED
```

### 7.5 TechStore - Reflected XSS

TechStore is an investigation-based cybersecurity challenge built around a simulated e-commerce application.

The challenge introduces reflected Cross-Site Scripting concepts through historical HTTP records, source code inspection and incident investigation.

| Property | Value |
|---|---|
| Challenge Name | TechStore - Reflected XSS |
| Canonical Slug | `xss-techstore` |
| Category | Web Security |
| Vulnerability Type | Reflected XSS |
| Difficulty | BEGINNER |
| Estimated Duration | 20 minutes |
| Maximum Score | 100 |
| Lab Type | SIMULATION |
| Backend | Spring Boot |
| Frontend | React |
| Workspace Type | XSS |
| Configuration Version | 1 |
| Publication Status | PUBLISHED |

TechStore is the single XSS challenge in the current Practice Lab Catalog.

It is not divided into multiple levels.

### 7.6 TechStore Workspace

The workspace includes the following components.

| Component | Functionality |
|---|---|
| Store | Simulated product catalog |
| Product Search | Search and filter product information |
| Product Details | Inspect individual product information |
| HTTP Inspector | Review historical HTTP requests and responses |
| Source Viewer | Inspect application source files |
| Incident Reports | Review security incident descriptions and related evidence |
| Investigation Panel | Submit the selected incident, HTTP record, source file and root cause |
| Challenge Hints | Request progressive investigation guidance |
| Flag Submission | Submit the challenge flag for backend validation |
| Challenge Write-up | Review the explanation after successful completion |
| Reset Challenge | Reset the current frontend challenge state |

The workspace presents synthetic training resources using safe text rendering.

Historical vulnerability evidence is provided for investigation rather than executing arbitrary scripts.

### 7.7 TechStore Training Resources

| Resource | Quantity |
|---|---:|
| Products | 6 |
| HTTP Records | 12 |
| Source Files | 4 |
| Incident Reports | 3 |
| Progressive Hints | 3 |

Training resources are defined by the Backend.

The challenge response does not include the expected investigation answer, flag or completion write-up before the relevant evaluation step.

### 7.8 Challenge Evaluation

The student investigates the available resources and submits:

- Incident report identifier.
- HTTP record identifier.
- Source file identifier.
- Identified root cause.

The Backend evaluates the submitted investigation.

A correct investigation unlocks the challenge flag.

The student then submits the flag for backend validation.

Successful flag validation returns the challenge score and completion write-up.

### 7.9 Challenge State

The Frontend tracks the following challenge states:

```text
NOT_STARTED
IN_PROGRESS
FLAG_UNLOCKED
COMPLETED
```

The current implementation uses frontend state for the interactive challenge lifecycle.

The Backend challenge service is currently stateless.

The current implementation does not yet persist TechStore attempts, hint usage, investigation state or completion progress.

Backend enforcement of a persistent investigation-before-submission lifecycle remains a future improvement.

### 7.10 Practice Lab Scoring

TechStore uses dedicated challenge scoring.

| Result | Score |
|---|---:|
| Successful flag validation | 100 |
| Incorrect flag submission | 0 |

The Backend determines the challenge score.

Practice Lab scoring is independent of the Exercise Assessment scoring engine.

Persistent attempt history and aggregated student progress are planned extensions.

### 7.11 Practice Labs API

Student-facing Practice Lab endpoints include:

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/practice/categories` | Retrieve available practice categories |
| GET | `/api/v1/practice/categories/{slug}/labs` | Retrieve published labs for a category |
| GET | `/api/v1/practice/labs/{slug}` | Retrieve Practice Lab details |
| GET | `/api/v1/practice/xss/techstore` | Retrieve TechStore challenge resources |
| GET | `/api/v1/practice/xss/techstore/hints/{number}` | Retrieve a challenge hint |
| POST | `/api/v1/practice/xss/techstore/investigate` | Evaluate an investigation |
| POST | `/api/v1/practice/xss/techstore/submit` | Validate a flag submission |

These endpoints require appropriate student authorization.

The current controllers and security configuration determine the actual API contract.

---

## 8. Assessment and Scoring

### 8.1 Assessment Model

Exercise Assessment is scenario-based.

Each scenario defines:

- Defensive Tasks.
- Assessment Criteria.
- Maximum Points.
- Applicable Scoring Rules.

An exercise assessment evaluates the assigned Blue Team against those definitions.

```mermaid
flowchart TD
    S[Scenario] --> T[Defensive Tasks]
    T --> C[Assessment Criteria]
    X[Exercise] --> A[Assessment]
    A --> R[Assessment Results]
    T --> R
    R --> P[Assessment Scores]
    C --> P
    E[Security Events] --> V[Evidence]
    V --> P
    P --> N[Normalized Score]
    N --> I[Instructor Review]
    I --> F[Published Result]
```

### 8.2 Assessment Result Statuses

```text
PENDING
IN_PROGRESS
COMPLETED
FAILED
NOT_APPLICABLE
```

Tasks marked `NOT_APPLICABLE` are excluded from applicable points.

Unresolved applicable tasks must not be treated as finalized results.

### 8.3 Scoring Engine

Automated scoring evaluates configured rules against eligible evidence.

Manual scoring supports instructor judgment and must not be silently overwritten by automated evaluation.

Scores and assessment outcomes are determined by the Backend, not trusted from client input.

Score sources include:

```text
UNASSESSED
AUTOMATED
MANUAL
```

The normalized score is calculated as:

```text
Normalized Score =
    (Earned Points / Applicable Maximum Points) × 100
```

A zero applicable maximum must be handled without division by zero.

Scenario-specific configuration determines the applicable maximum rather than a universal fixed task list.

### 8.4 Web V1 Scoring Configuration

| Assessment Category | Maximum Points |
|---|---:|
| Detect Web Attack | 15 |
| Incident Report | 10 |
| **Total Raw Score** | **25** |

The raw score is normalized to a 100-point scale.

### 8.5 Submission and Review

The platform distinguishes provisional scores from reviewed and published results.

Submission and review functionality includes:

- Incident report submission.
- Submission history and versioning.
- Evidence associated with assessment criteria.
- Automated score calculation.
- Instructor review and manual evaluation.
- Return for revision where supported.
- Score publication.

Detection and response metrics are recorded when supported by reliable scenario evidence.

Unavailable metrics must not be fabricated.

### 8.6 Exercise Assessment vs Practice Lab Evaluation

| Property | Exercise Assessment | Practice Labs |
|---|---|---|
| Training Model | Instructor-managed | Independent student practice |
| Exercise Required | Yes | No |
| Team Required | Applicable to team-based assessment | No |
| Instructor Approval | Scenario-dependent | No |
| Evaluation | Defensive tasks and criteria | Challenge-specific rules |
| Evidence | Events, verified evidence and reports | Challenge-specific resources |
| Scoring | Automated and manual scoring | Dedicated challenge scoring |
| Instructor Review | Supported | Not required by TechStore |
| Persistent History | Exercise Assessment records | Schema prepared; TechStore integration pending |

The two evaluation models must remain logically independent.

---

## 9. Getting Started

### 9.1 Prerequisites

| Requirement | Purpose |
|---|---|
| Java JDK 21 | Backend runtime |
| PostgreSQL | Application database |
| Node.js and npm | Frontend runtime and dependencies |
| Python 3 | Laboratory Runner |
| Docker Desktop | Containerized laboratory environments |
| Docker Compose | Laboratory orchestration |
| Git | Version control |
| Windows PowerShell 5.1 | Documented managed runtime |
| IntelliJ IDEA | Optional development environment |

Ensure `python.exe`, `node.exe` and `docker.exe` are available on PATH.

Docker Desktop must use Linux containers.

Maven Wrapper is included, so a separate Maven installation is not required.

### 9.2 Clone the Repository

```powershell
git clone https://github.com/trandh16022005/cyber-range-backend.git

cd cyber-range-backend
```

### 9.3 Install Frontend Dependencies

From the repository root:

```powershell
npm.cmd --prefix frontend ci
```

### 9.4 Database Preparation

The local application uses the following database configuration:

| Property | Value |
|---|---|
| Database Engine | PostgreSQL |
| Host | 127.0.0.1 |
| Port | 5432 |
| Database | cyber_range_db |
| Schema | public |

The repository contains the base SQL schema:

```text
database/database.sql
```

Database migrations:

| Migration | File |
|---|---|
| 001 | `001_ssh_defensive_workflow.sql` |
| 002 | `002_ssh_practice.sql` |
| 003 | `003_ssh_practice_assessment.sql` |
| 004 | `004_training_lab.sql` |
| 005 | `005_training_connection.sql` |
| 006 | `006_web_student_work.sql` |
| 007 | `007_practice_labs.sql` |

Scenario and Practice Lab configuration:

```text
database/seeds/ssh_defensive_configuration.sql
database/seeds/web_defensive_configuration.sql
database/seeds/practice_lab_configuration.sql
```

For a new installation, inspect the base schema, migration prerequisites and seed requirements before initializing the database.

For an existing installation:

1. Back up the database.
2. Determine which migrations are already applied.
3. Review outstanding schema changes.
4. Apply only approved migrations.
5. Validate the resulting schema and application behavior.

Do not blindly replay schema or seed scripts against an existing database.

The exact clean-install SQL execution sequence requires verification against the current scripts.

Hibernate must not be used to recreate or automatically update the existing schema.

### 9.5 Practice Labs Database Schema

The Practice Labs database extension is maintained in:

```text
database/migrations/007_practice_labs.sql
```

The migration defines four tables.

| Table | Responsibility |
|---|---|
| `practice_categories` | Practice topic classification |
| `practice_labs` | Practice Lab metadata and configuration |
| `practice_lab_attempts` | Individual student practice attempts |
| `practice_lab_progress` | Aggregated student practice progress |

The migration requires the existing `users` table.

```mermaid
erDiagram
    PRACTICE_CATEGORIES ||--o{ PRACTICE_LABS : contains
    PRACTICE_LABS ||--o{ PRACTICE_LAB_ATTEMPTS : records
    PRACTICE_LABS ||--o{ PRACTICE_LAB_PROGRESS : tracks
    USERS ||--o{ PRACTICE_LAB_ATTEMPTS : performs
    USERS ||--o{ PRACTICE_LAB_PROGRESS : owns
```

Database constraints include:

- Unique category names and slugs.
- Unique Practice Lab slugs.
- Restricted foreign key deletion.
- Valid category, lab, attempt and progress statuses.
- Positive maximum scores.
- Positive estimated durations.
- Attempt score range validation.
- JSON object configuration validation.
- Attempt and progress timestamp validation.
- One active attempt per student and Practice Lab.
- One progress record per student and Practice Lab.

Do not execute migration 007 again if the Practice Labs tables already exist.

The existence of attempt and progress tables does not imply that every challenge has integrated persistent tracking.

### 9.6 Practice Labs Seed Configuration

The Practice Labs seed is maintained in:

```text
database/seeds/practice_lab_configuration.sql
```

The seed provides:

- Seven active cybersecurity categories.
- Web Input Validation Lab in DRAFT status.
- TechStore - Reflected XSS in PUBLISHED status.

TechStore uses the following configuration:

```json
{
    "version": 1,
    "workspaceType": "XSS",
    "topic": "XSS",
    "challenge": "TECHSTORE",
    "vulnerabilityType": "REFLECTED_XSS"
}
```

The seed resolves category references by slug instead of fixed database identifiers.

It uses transactional configuration validation and conflict-safe inserts.

Existing records are not silently overwritten.

Existing student attempts and progress are preserved.

After confirming that the required schema exists, execute the approved seed using PostgreSQL:

```powershell
psql `
    -h 127.0.0.1 `
    -p 5432 `
    -U postgres `
    -W `
    -d cyber_range_db `
    -v ON_ERROR_STOP=1 `
    -f .\database\seeds\practice_lab_configuration.sql
```

Ensure `psql.exe` is available on PATH, or use its full installation path.

The seed has been successfully executed against the existing development database.

Repeated seed execution and clean-install migration verification remain pending.

### 9.7 Local Configuration

Set the following configuration values using environment variables:

```text
DATABASE_USERNAME
DATABASE_PASSWORD
JWT_SECRET
```

Alternatively, use the external Windows properties file:

```text
%LOCALAPPDATA%\CyberRange\application.properties
```

Example:

```properties
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=<local-database-password>
JWT_SECRET=<local-base64-signing-key>
```

Replace placeholders with your own values.

Important:

- Keep the configuration file outside the repository.
- Restrict file read permissions.
- Environment variables override values in the file.
- Preserve the existing JWT signing key where applicable.
- The decoded JWT signing key must contain at least 32 bytes.
- Never commit credentials, signing keys or service tokens.

### 9.8 Start the Integrated Application

Start PostgreSQL and Docker Desktop.

From the repository root, run:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, open the project in IntelliJ IDEA and run:

```text
com.cyberrange.backend.CyberRangeBackendApplication
```

Use:

```text
JDK: Java 21
Working directory: Repository root
```

Wait for the Runner authentication and Frontend readiness messages.

The managed runtime coordinates the Backend, Runner and Frontend processes.

### 9.9 Local Service Addresses

| Service | Address |
|---|---|
| Frontend | http://127.0.0.1:5173 |
| Backend API | http://127.0.0.1:8080/api/v1 |
| PostgreSQL | 127.0.0.1:5432 |

Open the application:

[http://127.0.0.1:5173](http://127.0.0.1:5173)

The managed runtime supplies service authentication to the Runner.

Runtime logs are stored under:

```text
target/runtime-logs/
```

### 9.10 Application Navigation

| Route | Purpose |
|---|---|
| `/login` | Authentication |
| `/dashboard` | Dashboard |
| `/users` | User management |
| `/teams` | Team management |
| `/exercises` | Exercise management |
| `/exercises/:id` | Exercise details |
| `/lab-workflow` | ADMIN / INSTRUCTOR laboratory management |
| `/my-labs` | STUDENT SSH and Web assignments |
| `/assessments/:id/ssh-lab` | STUDENT SSH laboratory page |
| `/web-practice/:id` | Authorized Web practice workspace |
| `/assessments` | Assessment list |
| `/assessments/:id` | Assessment details |
| `/practice-labs` | Independent Practice Labs |
| `/practice-labs/categories/:slug` | Practice Lab category catalog |
| `/practice-labs/labs/:slug` | Practice Lab details |
| `/practice-labs/web-security/xss` | TechStore Reflected XSS workspace |

Routes do not grant access by themselves.

Backend authorization and assignment checks determine which resources and actions are available.

### 9.11 Access TechStore

1. Start the integrated application.
2. Sign in using an authorized STUDENT account.
3. Open Practice Labs.
4. Select Web Security.
5. Select TechStore - Reflected XSS.
6. Start the challenge.
7. Explore the available training resources.
8. Submit an investigation.
9. Submit the unlocked flag.
10. Review the challenge score and write-up.

No Exercise assignment or Instructor approval is required.

### 9.12 Stop the Application

Stop active laboratories through the application where possible.

Use `Ctrl+C` or a graceful IDE stop and allow the managed runtime to close its child processes.

Preserve laboratory volumes and assessment history.

Do not remove laboratory volumes as a routine shutdown operation.

### 9.13 Backend-only Development

For Backend-only development, set the following environment variable in the Java process environment:

```text
CYBER_RANGE_MANAGED=false
```

Avoid starting duplicate managed and manual Runner or Frontend processes.

### 9.14 Troubleshooting

| Symptom | Check |
|---|---|
| Port 8080 or 5173 already in use | `Get-NetTCPConnection -State Listen -LocalPort 8080,5173` |
| Missing Frontend dependencies | `npm.cmd --prefix frontend ci` |
| Docker preflight failure | Docker Desktop, local context and Linux container mode |
| Database authentication failure | Local configuration and PostgreSQL service |
| Missing database tables or columns | Schema and approved migration history |
| Runner authentication or readiness failure | Runtime logs and duplicate processes |
| Lab not ready | Runner heartbeat, service health and Lab Workflow status |
| Practice Categories unavailable | Practice Labs schema, seed and category status |
| TechStore unavailable | Lab publication status, canonical slug and backend authorization |
| Practice Lab API returns 401 | Authentication session and JWT |
| Practice Lab API returns 403 | Student authorization |
| Practice Lab API returns 404 | Published lab availability and active category |
| Seed configuration conflict | Existing database records and expected configuration |

---

## 10. Testing and Development

### 10.1 Backend Compilation

From the repository root:

```powershell
.\mvnw.cmd compile
```

For a clean compilation when the application is stopped:

```powershell
.\mvnw.cmd clean compile
```

### 10.2 Backend Tests

```powershell
.\mvnw.cmd test
```

Scenario integration test classes include:

```text
SshPracticeIntegrationTest
SshWorkflowIntegrationTest
WebPracticeIntegrationTest
```

Configure database-backed tests according to their test configuration.

Use an isolated test database, not the main application database.

### 10.3 Frontend Validation

```powershell
cd frontend

npx tsc -b

npm.cmd run build

npm.cmd run lint
```

### 10.4 Database Verification

Verify Practice Categories:

```sql
SELECT
    id,
    name,
    slug,
    display_order,
    status
FROM practice_categories
ORDER BY display_order, id;
```

Verify Practice Labs:

```sql
SELECT
    id,
    category_id,
    title,
    slug,
    difficulty,
    estimated_minutes,
    max_score,
    status
FROM practice_labs
ORDER BY category_id, display_order, id;
```

Verify TechStore configuration:

```sql
SELECT
    title,
    slug,
    configuration,
    status
FROM practice_labs
WHERE slug = 'xss-techstore';
```

The initial configuration is expected to contain seven categories and two Practice Labs.

Only TechStore is published in the current seed configuration.

Database identifiers may differ between installations.

### 10.5 Exercise-based Product Acceptance

A successful build or isolated integration test is not sufficient to establish product readiness.

Changes must also be integrated into the main application and verified through the relevant authorized user workflow.

Validation should cover applicable areas such as:

- Authentication and authorization.
- Exercise and participant management.
- Laboratory lifecycle and readiness.
- Student assignment visibility.
- Role-specific practice workflows.
- Event and evidence persistence.
- Assessment and scoring.
- Submission, review and publication.
- Data persistence after application reload.
- Regression of existing functionality.

### 10.6 Practice Labs Product Acceptance

Practice Labs acceptance should verify:

- Student access to Practice Categories.
- Published Practice Lab visibility.
- Draft and archived lab exclusion.
- Practice Lab detail retrieval.
- TechStore catalog navigation.
- TechStore workspace loading.
- Product search and filtering.
- HTTP Inspector functionality.
- Source Viewer functionality.
- Incident Report selection.
- Investigation validation.
- Progressive hint retrieval.
- Flag submission validation.
- Backend challenge score calculation.
- Completion write-up visibility.
- Frontend challenge reset.
- Authentication and authorization restrictions.
- Existing Exercise workflow regression.

Persistent challenge state must be tested separately when attempt and progress integration is implemented.

### 10.7 Development Guidelines

Before modifying existing functionality:

1. Inspect relevant source files.
2. Understand the current implementation.
3. Identify dependencies and integration points.
4. Define the implementation scope.
5. Implement the required changes.
6. Compile and validate the affected modules.
7. Verify the complete authorized user workflow.

Avoid replacing working modules without reviewing their existing responsibilities.

Do not introduce unnecessary dependencies or duplicate existing business logic.

Record skipped tests and unverified behavior explicitly.

See [CLAUDE.md](CLAUDE.md) for development and coding-agent guidelines.

---

## 11. Security and Data Integrity

### 11.1 Authentication and Authorization

The platform uses JWT-based authentication and Spring Security authorization.

Backend authorization remains the authoritative access-control mechanism.

Frontend route protection and conditional interface rendering provide usability but do not replace backend authorization.

### 11.2 Laboratory Isolation

Containerized laboratory activities must remain within authorized training environments.

Laboratory lifecycle operations must preserve relevant evidence and assessment history.

Training environments must not be exposed to unauthorized external targets.

### 11.3 Practice Lab Security

Independent Practice Labs must enforce appropriate student authorization.

Practice Lab configuration and challenge evaluation are controlled by the Backend.

The TechStore workspace uses synthetic training resources and safe rendering of HTTP records and source code.

The current challenge uses a stateless evaluation model suitable for the initial educational implementation.

It is not designed as a production-grade competitive CTF platform with protected per-user flags or persistent challenge sessions.

### 11.4 Data Integrity

Database migrations must be reviewed before execution.

Seed scripts must avoid unintended duplication or destructive updates.

Existing assessment history, evidence, Practice Lab attempts and student progress must be preserved.

Backend services must validate submitted identifiers and determine scores independently of client-provided values.

### 11.5 Sensitive Configuration

The following information must not be committed to the repository:

- Database passwords.
- JWT signing secrets.
- Service authentication tokens.
- Private credentials.
- Local environment secrets.

Use external configuration and environment variables for sensitive application settings.

---

## 12. Documentation and Project Status

### 12.1 Project Documentation

| Document | Purpose |
|---|---|
| [Overview](docs/01-overview.md) | Project scope |
| [Architecture](docs/02-architecture.md) | Architecture specification |
| [Database](docs/03-database.md) | Database design |
| [Security](docs/04-security.md) | Security specification |
| [API](docs/05-api.md) | REST API documentation |
| [Assessment and Scoring](docs/06-assessment-and-scoring.md) | Assessment rules |
| [Coding Convention](docs/07-project-structure-coding-convention.md) | Development conventions |
| [SSH Scenario](docs/scenarios/ssh-brute-force.md) | SSH scenario specification |
| [Web Scenario](docs/scenarios/web-attack.md) | Web scenario specification |
| [Implementation Progress](docs/IMPLEMENTATION_PROGRESS.md) | Development progress |

### 12.2 API Documentation

The Backend exposes REST APIs under:

```text
/api/v1
```

Independent Practice Labs APIs are grouped under:

```text
/api/v1/practice
```

TechStore challenge APIs are grouped under:

```text
/api/v1/practice/xss/techstore
```

See [API Documentation](docs/05-api.md) for endpoint specifications.

Current controllers, DTOs and security configuration determine the implemented API contract.

### 12.3 Current Project Status

The current development baseline includes:

- Integrated Backend and Frontend.
- User and team management.
- Scenario and Cyber Range management.
- Exercise lifecycle management.
- Docker-based laboratory environments.
- Managed laboratory runtime.
- SSH defensive practice workflow.
- Web V1 practice workflow.
- Security event and evidence collection.
- Scenario-based assessment.
- Automated and manual scoring.
- Submission and instructor review.
- Score publication.
- Independent Practice Categories.
- Practice Lab Catalog.
- Practice Lab detail interface.
- TechStore Reflected XSS challenge implementation.
- TechStore investigation evaluation.
- TechStore hint system.
- TechStore flag validation.
- TechStore challenge scoring and write-up.
- Practice Labs database migration.
- Practice Labs seed configuration.

### 12.4 Practice Labs Implementation Status

| Component | Status |
|---|---|
| Practice Categories | Implemented |
| Practice Lab Catalog | Implemented |
| Practice Lab Details | Implemented |
| TechStore Backend | Implemented; final compilation and runtime verification pending |
| TechStore Frontend | Implemented; final build and runtime verification pending |
| TechStore Investigation Evaluation | Implemented; acceptance pending |
| TechStore Hints | Implemented; acceptance pending |
| TechStore Flag Submission | Implemented; acceptance pending |
| TechStore Challenge Scoring | Implemented; acceptance pending |
| TechStore Write-up | Implemented; acceptance pending |
| TechStore Frontend Reset | Implemented; acceptance pending |
| Practice Labs Migration 007 | Created; clean-install verification pending |
| Practice Labs Seed | Successfully executed against existing development database |
| Category and Lab Record Verification | Verified |
| Repeated Seed Execution | Verification pending |
| Persistent Practice Attempts | Database schema prepared; challenge integration pending |
| Persistent Practice Progress | Database schema prepared; challenge integration pending |
| Complete End-to-End Acceptance | Pending |

### 12.5 Development Priorities

Current development priorities include:

- Complete Backend compilation and Frontend build verification.
- Verify TechStore through the integrated student workflow.
- Verify Practice Labs authentication and authorization.
- Verify repeated seed execution.
- Verify clean-install database migrations.
- Integrate persistent Practice Lab attempts.
- Integrate persistent student progress.
- Maintain existing SSH and Web exercise functionality.
- Expand independent Practice Labs incrementally.
- Keep technical documentation synchronized with verified implementation.

Additional Practice Labs should be introduced as independent challenges with clearly defined learning objectives, implementation scope and acceptance criteria.

Specifications describe intended behavior.

Current source code, configuration, migrations and verified runtime behavior determine implementation status.

---

## License

This project is developed for academic and educational purposes.

A formal software license has not been specified in this README.