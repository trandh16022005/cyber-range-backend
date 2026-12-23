# Cyber Range

**Cybersecurity Training, Practice and Skills Assessment Platform**

A full-stack academic platform for instructor-managed cybersecurity exercises, independent Practice Labs, simulated team competitions and evidence-based skills assessment.

**Academic project:** Xây dựng nền tảng Cyber Range phục vụ đào tạo, thực hành và đánh giá kỹ năng an toàn thông tin  
**Author:** Trần Duy Hòa  
**Documented baseline:** `90d960a` — SSH interactive security training and assessment (15 December 2026)  
**Status:** Academic project under development and acceptance testing.

[Overview](#1-project-overview) · [Architecture](#4-system-architecture) · [Practice Labs](#7-independent-practice-labs) · [Team Competition](#8-team-competition) · [SSH Interactive](#9-ssh-interactive-training) · [Getting Started](#14-getting-started) · [Project Status](#17-project-status)

## 1. Project Overview

Cyber Range provides a unified environment for cybersecurity education, hands-on learning and structured assessment. It brings together exercise management, simulated security workspaces, training data, evidence collection, scoring and instructor review.

The project focuses on the ability to assess observable learning outcomes, particularly defensive investigation, evidence quality, incident response reasoning and the application of security knowledge.

The platform is intended for authorized educational use. Application-level simulations use fictional resources and synthetic datasets; they are not live adversarial networks. Container-based training environments, where applicable, are separate from these simulations and must be appropriately isolated.

## 2. Training Models

| Training model | Purpose | Assessment approach |
| --- | --- | --- |
| Exercise-based Training | Instructor-managed training with assigned participants and defined tasks | Scenario criteria, evidence and review |
| Independent Practice Labs | Self-directed practice across seven cybersecurity categories | Challenge-specific validation, progress and scoring |
| Team Competition | Structured RED, BLUE and WHITE team activities in a simulated enterprise arena | Missions, team scoring and competency summaries |

SSH Interactive is a specialized exercise-based learning workflow, not a fourth independent training model.

Independent Practice Labs do not require an exercise, team assignment or exercise-assessment initialization. Availability depends on publication status and backend authorization.

## 3. Roles and Core Features

### System roles

| Role | Responsibility |
| --- | --- |
| ADMIN | System administration and authorized management operations |
| INSTRUCTOR | Training preparation, supervision, review and assessment |
| STUDENT | Assigned exercises, practice labs and eligible team activities |

### Exercise and competition roles

| Role | Responsibility |
| --- | --- |
| RED | Review controlled security scenarios and complete assigned learning objectives |
| BLUE | Analyze observations, investigate incidents and evaluate defensive decisions |
| WHITE | Supervise progress, review work and evaluate results within assigned permissions |

System roles and exercise roles are separate concepts. A user's permissions also depend on participation, session state and server-side authorization.

### Core modules

| Functional area | Capabilities |
| --- | --- |
| Identity and access | Authentication, JWT authorization, users and teams |
| Training management | Scenarios, cyber ranges, assets, exercises and participants |
| Learning | Exercise workflows, Practice Labs and SSH Interactive |
| Competition | Match lifecycle, arena, mission workspaces and team scoring |
| Assessment | Events, evidence, criteria, scoring, reviews and reports |
| Runtime | Application lifecycle management and training-environment readiness |
| Dashboards | Role-specific monitoring, progress and assessment views |

## 4. System Architecture

```mermaid
flowchart TD
    U["ADMIN / INSTRUCTOR / STUDENT"] --> F["React + TypeScript Frontend"]
    F <-->|"REST API / JWT"| B["Spring Boot Backend"]
    B <--> DB[("PostgreSQL")]
    B --> A["Authentication and Authorization"]
    B --> E["Exercise Management"]
    B --> P["Independent Practice Labs"]
    B --> C["Competition and Match Engine"]
    E --> S["SSH Interactive"]
    E -.-> L["Optional Container-based Labs"]
    C --> R["Simulated Enterprise Arena"]
    S --> V["Assessment and Scoring"]
    E --> V
    P --> V
    R --> V
    V --> DB
```

The backend follows a feature-oriented layered architecture:

- **Controllers:** REST interfaces and request handling.
- **Services:** Business rules, workflows and authorization checks.
- **Repositories:** Persistence and database access.
- **Entities:** Persistent domain models.
- **DTOs:** API input and output contracts.

The frontend provides role-specific navigation, training interfaces, dashboards and review workspaces. PostgreSQL stores application data and assessment records. The Windows managed runtime coordinates core application processes.

The assessment block in the diagram represents related evaluation capabilities, not a single universal scoring engine. Exercise Assessment, Practice Labs, Competition Assessment and SSH Interactive retain their own evaluation logic.

## 5. Technology Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1.1, Spring Web MVC |
| Persistence | Spring Data JPA, PostgreSQL |
| Authentication and authorization | Spring Security, OAuth2 Resource Server, JOSE, JWT |
| Validation and serialization | Bean Validation, Jackson 3 |
| Frontend | React 19, TypeScript 5.8, React Router 7 |
| UI and HTTP client | Tailwind CSS 4, Lucide React, Axios |
| Frontend tooling | Vite 6, npm, ESLint |
| Optional laboratory runtime | Docker, Docker Compose, Python |
| Windows process management | JNA Platform 5.17.0 |
| Build and tests | Maven Wrapper, Spring Boot testing modules |

Exact dependency versions are defined by the project's `pom.xml`, `frontend/package.json` and lockfile. The supplied working-tree export includes uncommitted frontend dependency and runtime changes; these are not treated as part of the documented Git commit.

## 6. Exercise-based Training

Exercise-based Training supports controlled learning sessions organized around a scenario, assigned participants and defined assessment criteria.

A typical exercise includes preparation, participant assignment, learning activities, observation and evidence review, assessment and result reporting. Available actions vary according to scenario configuration and exercise state.

The project includes SSH and Web security training workflows and related assessment components. The historical container-based workflow has separate runtime requirements; SSH Interactive provides an additional application-level simulated workflow.

## 7. Independent Practice Labs

Practice Labs enables students to learn independently through categorized challenges. Each published lab has its own objectives, workspace, validation rules and completion conditions.

| Practice Lab | Category | Learning focus |
| --- | --- | --- |
| TechStore | Web Security | Input handling and web application security concepts |
| NetWatch | Network Security | Network traffic and observation analysis |
| RootQuest | Linux Security | Linux permissions and access-control concepts |
| EduVault | Database Security | Data protection and access-control concepts |
| WinWall | Windows Security | Virtual firewall policy and configuration reasoning |
| AESVault | Cryptography | AES-128 and cryptographic reasoning |
| OSIVault – The Last Signal | Security Fundamentals | Integrated understanding of the seven OSI layers |

The seven challenge implementations are distinct application modules sharing the core backend and persistence infrastructure. A lab's actual publication status, difficulty, duration and score are determined by database configuration. The original Web Input Validation Lab was documented as a draft.

### OSIVault

OSIVault is an advanced learning experience organized around the seven layers of the OSI reference model. It contains 21 linked missions, with three missions per layer, seven layer keys and a final challenge.

It combines synthetic learning resources, sequential progress, challenge-specific validation and a multi-level hint system. Persistent attempts, progress tracking and scoring support the learning experience. The complete student journey, including final completion and reset behavior, remains an end-to-end acceptance target.

### Practice evaluation

Where supported by each challenge, the platform records attempts, progress, validated submissions and scores. The backend determines evaluation outcomes rather than trusting client-provided scores.

Not all challenges share an identical state machine or reset policy. Implementation and complete end-to-end validation are separate milestones.

## 8. Team Competition

The Team Competition module extends exercise management with an exercise-backed match engine and simulated enterprise arena.

It is based on the educational Attack–Defense CTF format, with distinct RED, BLUE and WHITE responsibilities. Activities use controlled fictional datasets and simulated state; the module does not represent a production adversarial network.

### Main components

| Component | Responsibility |
| --- | --- |
| Match Engine | Match state, timing, reservation and archived results |
| Enterprise Arena | Simulated environment readiness, telemetry and evidence |
| Competition Missions | Role-specific objectives, progress and review history |
| RED Workspace | Assigned scenario-review and security evaluation activities |
| BLUE Workspace | Defensive investigation, evidence review and simulated policy analysis |
| WHITE Control Center | Supervision, progress monitoring and result review |
| Scoring Engine | Rule-based score recording and team summaries |
| Competition Assessment | Defensive competency and performance summaries |

The documented Enterprise Cyber Defense Championship campaign contains 21 missions: 11 RED and 10 BLUE. Interactive workspaces include shared simulated state; the configured missions vary in their practical validation coverage.

Team scoring and defensive competency assessment are separate from the original Exercise Assessment engine. Full student workflows, scoring regression and authorization verification remain pending.

## 9. SSH Interactive Training

SSH Interactive was integrated in commit `90d960a`. It provides a dedicated simulated exercise environment for authentication-security education and structured assessment using synthetic observations.

Unlike a live SSH service, the interactive workflow models authentication observations and scenario-specific learning activities at the application level.

### Workspaces

| Workspace | Responsibilities |
| --- | --- |
| Manager | Participant oversight, session lifecycle, assessment context, review and result controls |
| RED | Review assigned fictional security cases, maintain drafts and submit evaluations |
| BLUE | Examine authentication observations, classify findings, document investigations and assess simulated defensive decisions |
| WHITE | Track participant progress and assessment summaries |

### Assessment architecture

```mermaid
flowchart TD
    M["Manager"] --> L["Session Lifecycle"]
    D["Synthetic Authentication Dataset"] --> S["Shared Session Context"]
    L --> S
    S --> R["RED Case Reviews"]
    S --> B["BLUE Investigation and Analysis"]
    R --> G["Review and Grading"]
    B --> E["Rule-based Defensive Evaluation"]
    G --> C["Score Ledger"]
    E --> C
    S --> W["WHITE Progress Monitoring"]
    C --> F["Aggregated Results"]
    W --> F
```

The backend includes dataset generation and integrity validation, access-role authorization, session timing, classification evaluation, defensive decision and service-impact models, RED grading, score ledger handling and result aggregation.

The frontend provides manager and participant pages, session status, progress displays, investigation panels, review forms and result panels.

The assessment truth and score ledger are modeled separately from student-facing observations and submissions. This design is intended to support consistent evaluation and review; complete authorization and assessment-integrity acceptance has not yet been established.

### Implementation baseline

- Backend: `src/main/java/com/cyberrange/backend/exercise/sshinteractive/`
- Frontend: `frontend/src/features/ssh-interactive/`
- Database extensions: migrations 020–026.

The commit reports successful compilation, database migration and application startup. Full E2E validation was explicitly deferred.

## 10. Assessment and Scoring

The project supports several complementary evaluation models:

| Evaluation subsystem | Primary input | Output |
| --- | --- | --- |
| Exercise Assessment | Scenario tasks, assessment criteria and verified evidence | Task-level and overall assessment results |
| Practice Labs | Challenge-defined validation and progress | Practice score and completion status |
| Competition | Mission validation, team activities and review | Score ledger, team summary and competency views |
| SSH Interactive | Synthetic observations, participant evaluations and review decisions | RED and BLUE performance summaries and session results |

Rule-based evaluation supports repeatable assessment of structured tasks. Instructor review remains important where human judgment is needed.

Score calculations, access to assessment data and result finalization belong to the backend. A displayed score or completed interface is not by itself proof that assessment correctness has been verified.

## 11. Database Design

PostgreSQL stores user identity, exercises, scenarios, assets, participant assignments, events, evidence, assessments, practice attempts, competition state and SSH Interactive results.

The project uses SQL migrations and seed configuration. The supplied repository inventory contains 26 migration files and eight seed files.

| Migration range | Scope |
| --- | --- |
| 001–006 | SSH, training lab and Web student workflows |
| 007 | Independent Practice Labs |
| 008–011 | Match engine, timing and archiving |
| 012–019 | Competition scoring, arena, telemetry, missions, assessment and shared state |
| 020–026 | SSH Interactive sessions, RED reviews, defensive decisions, assessment truth, score ledger, RED grades and results |

The seed directory contains configuration for SSH and Web training, Practice Labs, EduVault, WinWall, AESVault, OSIVault and official competition content.

Database setup must preserve existing data. Review script dependencies, back up the database and verify which migrations have already been applied. The exact clean-install sequence and repeatable seed execution still require verification; do not replay all SQL files indiscriminately.

## 12. Security and Data Integrity

Security mechanisms and design considerations include:

- JWT-based authentication and backend authorization using Spring Security.
- Separation of system roles, assigned exercise roles and session participation.
- Server-side validation of submitted data, state changes and assessment results.
- Ownership checks and revision control where implemented in persistent simulated workspaces.
- Separation of synthetic training resources from real sensitive data.
- Isolation of optional container-based training environments.
- External configuration of database credentials, signing secrets and service tokens.

Keep training activities within authorized environments. Do not connect simulated exercises to external targets or use real credentials as practice data.

The presence of these controls in the design or source code does not establish complete security assurance. Cross-user authorization, session isolation, input validation, score integrity and persistence should be verified through dedicated regression tests.

## 13. Repository Structure

```text
cyber-range-backend/
├── src/
│   ├── main/
│   │   ├── java/com/cyberrange/backend/
│   │   │   ├── arena/
│   │   │   ├── assessment/
│   │   │   ├── asset/
│   │   │   ├── auth/
│   │   │   ├── common/
│   │   │   ├── competition/
│   │   │   ├── config/
│   │   │   ├── dashboard/
│   │   │   ├── event/
│   │   │   ├── evidence/
│   │   │   ├── exercise/
│   │   │   │   └── sshinteractive/
│   │   │   ├── incident/
│   │   │   ├── lab/
│   │   │   ├── match/
│   │   │   ├── practice/
│   │   │   ├── report/
│   │   │   ├── runtime/
│   │   │   ├── scenario/
│   │   │   ├── scoring/
│   │   │   ├── team/
│   │   │   └── user/
│   │   └── resources/
│   └── test/
├── frontend/
│   ├── src/features/
│   │   ├── assessments/
│   │   ├── auth/
│   │   ├── blue-team/
│   │   ├── competition-arena/
│   │   ├── competition-assessment/
│   │   ├── competition-mission/
│   │   ├── cyber-ranges/
│   │   ├── dashboard/
│   │   ├── exercises/
│   │   ├── lab-workflow/
│   │   ├── practice-labs/
│   │   ├── red-team/
│   │   ├── runtime/
│   │   ├── ssh-interactive/
│   │   ├── teams/
│   │   ├── users/
│   │   └── white-team/
│   └── package.json
├── database/
│   ├── migrations/
│   └── seeds/
├── cyber-range-arena/
├── cyber-range-lab/
├── docs/
├── postman/
├── pom.xml
├── mvnw.cmd
├── Start-CyberRange.ps1
└── README.md
```

Selected source directories are shown; IDE files, generated build artifacts and other root entries are omitted.

## 14. Getting Started

### Prerequisites

- Java Development Kit 21
- PostgreSQL with an initialized project database
- Node.js and npm
- Git
- Docker Desktop and Python only for training features that require the optional laboratory runtime

The documented local environment uses Windows and PowerShell. A clean installation requires confirmation of the current database initialization sequence.

### Local application configuration

Configure database credentials and the JWT signing secret through approved environment variables or the project's external configuration mechanism. The previously documented Windows location is:

```text
%LOCALAPPDATA%\CyberRange\application.properties
```

Configuration names include `DATABASE_USERNAME`, `DATABASE_PASSWORD` and `JWT_SECRET`. Use private local values and check the current application configuration for additional settings. Never commit secrets.

### Start the existing configured application

Ensure PostgreSQL is running on the configured address before starting the application. The default local PostgreSQL address is `127.0.0.1:5432`.

From the repository root in PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The repository also contains the Windows launcher `Start-CyberRange.ps1`. The adaptive managed runtime coordinates the backend and frontend; avoid starting duplicate frontend processes.

If the runtime reports that PostgreSQL is unavailable, verify the database service and connection configuration before retrying.

| Component | Default local address |
| --- | --- |
| Frontend | `http://127.0.0.1:5173` |
| Backend API | `http://127.0.0.1:8080/api/v1` |
| PostgreSQL | `127.0.0.1:5432` |

Docker and Python availability is handled independently of the core application. The legacy Runner is not automatically started by the current managed runtime. Optional training environments require their own readiness checks.

## 15. Testing and Development

Recommended standard build checks from the repository root:

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd test

Set-Location frontend
npm run build
npm run lint
Set-Location ..
```

These commands are documented development checks, not a new test execution result.

Testing should cover authentication, role authorization, exercise and session state, assessment correctness, practice persistence, match results and runtime behavior. Verify that unauthorized users cannot access another participant's data or change their results.

Before applying database changes, inspect migration dependencies and preserve existing assessment and practice history.

## 16. Documentation

| Document | Scope |
| --- | --- |
| [Project overview](docs/01-overview.md) | Project scope |
| [Architecture](docs/02-architecture.md) | System design |
| [Database](docs/03-database.md) | Persistence design |
| [Security](docs/04-security.md) | Security design |
| [API](docs/05-api.md) | API documentation |
| [Assessment and scoring](docs/06-assessment-and-scoring.md) | Evaluation design |
| [Project structure and conventions](docs/07-project-structure-coding-convention.md) | Development conventions |
| [Implementation progress](docs/IMPLEMENTATION_PROGRESS.md) | Development checkpoints |
| [Assessment engine](docs/assessment/assessment-engine.md) | Assessment model |
| [Assessment metrics](docs/assessment/metrics.md) | Evaluation metrics |
| [Scoring](docs/assessment/scoring.md) | Scoring design |
| [Blue Team overview](docs/blue-team/overview.md) | Defensive learning |
| [Blue Team assessment](docs/blue-team/assessment.md) | Defensive assessment |
| [Incident response](docs/blue-team/incident-response.md) | Response concepts |

Some documents describe historical or intended behavior. Current source code and verified runtime results take precedence when a specification is outdated.

## 17. Project Status

### Source snapshot

| Metric | Count |
| --- | ---: |
| Backend Java source files | 672 |
| Backend Java test files | 16 |
| Frontend TypeScript/TSX files | 222 |
| Database migration files | 26 |
| Database seed files | 8 |
| Implemented independent challenges | 7 |

Counts reflect the supplied working-tree export, not an independently reproduced Git checkout or a measure of test coverage.

### Reported acceptance

| Area | Status |
| --- | --- |
| Core backend and frontend | Previously compiled and started during development |
| Independent Practice Labs | Seven challenge implementations; deferred student acceptance remains |
| Match Engine and Competition Arena | Implemented; prior match and arena readiness checkpoints reported |
| RED, BLUE and WHITE team workspaces | Implemented; full team workflow acceptance pending |
| SSH Interactive | Compilation, database migration and startup accepted in commit `90d960a` |
| SSH Interactive E2E | Deferred |
| Full product, security and persistence regression | Pending |
| Clean database installation and repeatable seeds | Require verification |

No production-readiness or comprehensive security-audit claim is made.

### Selected development milestones

| Commit | Milestone |
| --- | --- |
| `5378ae6` | Adaptive managed runtime |
| `1d7ed59` | Exercise-backed match engine |
| `f615353` | Competition scoring engine |
| `3c9a6b3` | WHITE Team control center |
| `2eaa04c` | RED Team workspace |
| `4eceacd` | BLUE Team workspace |
| `cfc84d3` | Enterprise competition arena and interactive workspaces |
| `90d960a` | SSH Interactive training and assessment |

### Future work

- Complete deferred student end-to-end acceptance for Practice Labs, Team Competition and SSH Interactive.
- Verify authorization, session and attempt isolation, persistent progress, scoring and result finalization.
- Validate clean-install database preparation and migration procedures.
- Improve deployment documentation, runtime reliability and performance.
- Synchronize historical specifications with verified current behavior.

## 18. Academic Project and License

**Project:** Xây dựng nền tảng Cyber Range phục vụ đào tạo, thực hành và đánh giá kỹ năng an toàn thông tin

**Author:** Trần Duy Hòa (trandh12022005)

**Repository:** [trandh16022005/cyber-range-backend](https://github.com/trandh16022005/cyber-range-backend)

This software is developed for academic and educational purposes. A formal software license has not been specified in the supplied repository inventory; consult the repository owner regarding permissions to reuse or redistribute the project.