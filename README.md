# Cyber Range and Automated Defensive Skills Assessment System

A full-stack cybersecurity training platform for controlled laboratory exercises, independent student practice, evidence-based defensive skills assessment, and automated scoring.

**Development baseline:** `4eceacd` (Blue Team workspace), with subsequent local Competition Arena and interactive workstation changes. Seven independent challenge implementations and a 21-mission competition scenario; full product acceptance remains pending.

**Academic project:** Xây dựng Cyber Range và hệ thống tự động đánh giá kỹ năng phòng thủ.

------------------------------------------------------------------------

## 1. Project Overview

The platform integrates exercise management, containerized training environments, security event collection, independent Practice Labs, student practice workflows, automated assessment, and instructor review into a single application.

Its primary objective is to evaluate Blue Team defensive performance using observable evidence and scenario-specific assessment criteria rather than relying exclusively on manual grading.

The platform also provides independent Practice Labs that allow students to develop cybersecurity knowledge and investigation skills without requiring an assigned exercise.

Training activities are restricted to authorized, isolated laboratory environments. Controlled simulations and synthetic training events are distinguished from observed service activity.

### 1.1 Training Models

The platform supports three training models.

| Training Model            | Description                                                                                                                  |
|---------------------------|------------------------------------------------------------------------------------------------------------------------------|
| Exercise-based Training   | Instructor-managed exercises with assigned participants, laboratory environments, evidence collection, assessment and review |
| Independent Practice Labs | Self-directed student practice organized by cybersecurity categories and individual challenges                               |
| Team Competition | Exercise-backed RED/BLUE/WHITE competition using a controlled simulated arena, missions and team scoring |

Independent Practice Labs do not require Exercise, Team, Exercise Participant or Assessment initialization.

### 1.2 System Roles

| Role       | Responsibility                                                    |
|------------|-------------------------------------------------------------------|
| ADMIN      | System administration and management                              |
| INSTRUCTOR | Exercise preparation, supervision, assessment and review          |
| STUDENT    | Participation in assigned exercises and independent Practice Labs |

### 1.3 Exercise Roles

| Role  | Responsibility                                                             |
|-------|----------------------------------------------------------------------------|
| RED   | Participate in approved, controlled training simulations                   |
| BLUE  | Monitor events, investigate incidents, collect evidence and submit reports |
| WHITE | Supervise and evaluate exercise activities within assigned permissions     |

System roles and exercise roles are separate concepts.

Exercise roles are not required for independent Practice Labs.

------------------------------------------------------------------------

## 2. Core Features

| Module                         | Functionality                                                                             |
|--------------------------------|-------------------------------------------------------------------------------------------|
| Authentication                 | JWT authentication and backend authorization                                              |
| Users and Teams                | User accounts, teams and team membership                                                  |
| Scenarios                      | Reusable training definitions, defensive tasks and assessment criteria                    |
| Cyber Range                    | Training environments, assets and managed services                                        |
| Exercises                      | Exercise creation, participant assignment and lifecycle management                        |
| Lab Workflow                   | Assessment initialization, lab lifecycle, health checks and practice approval             |
| Student Practice               | Assigned SSH and Web training activities                                                  |
| Practice Categories            | Cybersecurity topic classification                                                        |
| Practice Lab Catalog           | Independent student practice discovery                                                    |
| Practice Challenge Workspaces  | TechStore, NetWatch, RootQuest, EduVault, WinWall, AESVault and OSIVault                                      |
| Practice Attempts and Progress | Persistent student sessions and backend-controlled scoring in the newer challenge modules |
| Events and Evidence            | Security event ingestion, evidence storage, verification and assessment linking           |
| Assessment                     | Scenario-specific task evaluation and performance metrics                                 |
| Scoring                        | Rule-based automated scoring and manual assessment                                        |
| Submission and Review          | Incident reporting, submission history, instructor review and score publication           |
| Managed Runtime                | Adaptive Backend and Frontend lifecycle on Windows                             |
| Competition | Exercise-backed matches, clocks, lifecycle and team scoring |
| Enterprise Arena | Session-scoped simulation, readiness, telemetry and evidence |
| Competition Missions | Sequential RED and BLUE investigation objectives and backend validation |
| Security Workstation | Shared simulated state, investigation tools and configuration validation |
| Competition Assessment | Defensive mission summaries and competency dashboards |

Feature availability depends on the training model, scenario, exercise state, assigned role and backend authorization.

Implementation does not imply that every workflow has completed end-to-end acceptance testing.

------------------------------------------------------------------------

## 3. System Architecture

### 3.1 Overall Architecture

``` mermaid
flowchart TD
    U[ADMIN / INSTRUCTOR / STUDENT] --> F[React Frontend]

    F <-->|REST API / JWT| B[Spring Boot Backend]

    B <--> D[(PostgreSQL)]

    B --> E[Exercise Management]
    B --> P[Practice Labs]
    B --> M[Competition and Match Engine]
    M --> AR[Simulated Enterprise Arena]
    M --> MI[Mission Engine]
    AR --> WS[Shared Security Workstation]
    MI --> SC[Competition Score Ledger]
    SC --> D

    E <-->|Authenticated service communication| R[Python Runner]

    R --> L[Docker Lab Environments]

    L --> S[SSH Security Lab]
    L --> W[Web Security Lab]

    S --> C[Event Collection]
    W --> C

    C --> B

    P --> PC[Practice Categories]
    P --> PL[Practice Lab Catalog]
    P --> X[Challenge Modules]
    X --> T[TechStore]
    X --> N[NetWatch]
    X --> Q[RootQuest]
    X --> V[EduVault]
    X --> WW[WinWall]
    X --> AV[AESVault]
    X --> OS[OSIVault]
    X --> I[Challenge-specific Evaluation]
    I --> FS[Flag Validation]
    FS --> CS[Score and Progress]
    CS --> D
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

The seven independent challenge workspaces use application-level simulations and training resources. Logical independence from Exercise Assessment does not imply a separate runtime process or database for each challenge. EduVault, WinWall, AESVault and OSIVault, in particular, share the main application backend and persistence infrastructure.

### 3.2 Exercise-based Training Workflow

``` mermaid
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

``` mermaid
flowchart TD
    A[Student Authentication] --> B[Practice Categories]
    B --> C[Practice Lab Catalog]
    C --> D[Select Published Lab]
    D --> E[Open Challenge Workspace]
    E --> F[Start or Resume where supported]
    F --> G[Investigate or Configure Simulated Resources]
    G --> H{Challenge Requirements Met?}
    H -->|No| G
    H -->|Yes| I[Unlock or Issue Flag]
    I --> J[Submit Flag]
    J --> K{Valid Flag?}
    K -->|No| J
    K -->|Yes| L[Record Challenge Score]
    L --> M{All Required Flags Submitted?}
    M -->|No| G
    M -->|Yes| N[Completion]
```

This is a generalized workflow, not a universal state machine. Each challenge defines its own objectives, validation, hints, flag lifecycle, reset behavior and scoring. Persistent attempts and progress are supported by the newer challenge modules. Independent practice does not require an Exercise, Team, exercise role, instructor approval or Exercise Assessment initialization.

------------------------------------------------------------------------

## 4. Technology Stack

| Layer                      | Technologies                                   |
|----------------------------|------------------------------------------------|
| Backend                    | Java 21, Spring Boot 4.1.1, Spring MVC         |
| Persistence                | Spring Data JPA, PostgreSQL                    |
| Security                   | Spring Security, OAuth2 Resource Server, JWT   |
| Validation and JSON        | Bean Validation, Jackson 3                     |
| Frontend                   | React 19, TypeScript 5.8, React Router 7       |
| UI and HTTP                | Tailwind CSS 4, Lucide React, Axios            |
| Frontend tooling           | Vite 6, npm, ESLint                            |
| Laboratory runtime         | Docker, Docker Compose, Python 3               |
| Windows process management | JNA Platform                                   |
| Build and testing          | Maven Wrapper, Spring Boot test modules, JUnit |

Dependency declarations in `pom.xml` and `frontend/package.json`, together with the frontend lockfile, determine the actual dependency versions.

------------------------------------------------------------------------

## 5. Repository Structure

``` text
cyber-range-backend/
├── src/
│   ├── main/
│   │   ├── java/com/cyberrange/backend/
│   │   │   ├── arena/
│   │   │   ├── competition/
│   │   │   ├── match/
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
│   │   │   │       ├── xss/
│   │   │   │       ├── netwatch/
│   │   │   │       ├── rootquest/
│   │   │   │       ├── eduvault/
│   │   │   │       ├── winwall/
│   │   │   │       ├── aesvault/
│   │   │   │       └── osivault/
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
│   │   │   ├── red-team/
│   │   │   ├── white-team/
│   │   │   ├── competition-arena/
│   │   │   ├── competition-assessment/
│   │   │   ├── competition-mission/
│   │   │   ├── cyber-ranges/
│   │   │   ├── dashboard/
│   │   │   ├── exercises/
│   │   │   ├── lab-workflow/
│   │   │   ├── practice-labs/
│   │   │   │   ├── xss/
│   │   │   │   ├── netwatch/
│   │   │   │   ├── rootquest/
│   │   │   │   ├── eduvault/
│   │   │   │   ├── winwall/
│   │   │   │   ├── aesvault/
│   │   │   │   └── osivault/
│   │   │   ├── teams/
│   │   │   └── users/
│   │   ├── layouts/
│   │   ├── routes/
│   │   └── services/
│   └── package.json
│
├── cyber-range-arena/
│   └── ssh/
│       ├── runtime.json
│       └── workers/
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
│   │   ├── 007_practice_labs.sql
│   │   ├── 008_match_engine.sql
│   │   ├── 009_match_clock_precision.sql
│   │   ├── 010_match_archive.sql
│   │   ├── 011_match_clock_checkpoint.sql
│   │   ├── 012_competition_scoring_engine.sql
│   │   ├── 013_competition_arena.sql
│   │   ├── 014_arena_telemetry.sql
│   │   ├── 015_arena_objective_submissions.sql
│   │   ├── 016_competition_missions.sql
│   │   ├── 017_competition_assessment.sql
│   │   ├── 018_defensive_competency.sql
│   │   └── 019_arena_shared_state.sql
│   └── seeds/
│       ├── ssh_defensive_configuration.sql
│       ├── web_defensive_configuration.sql
│       ├── practice_lab_configuration.sql
│       ├── eduvault_configuration.sql
│       ├── winwall_configuration.sql
│       ├── aesvault_configuration.sql
│       └── seed_osivault_v1.sql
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

| Package      | Responsibility                                                        |
|--------------|-----------------------------------------------------------------------|
| `assessment` | Assessment lifecycle, results, criteria, scores and submission review |
| `asset`      | Cyber Range assets and managed services                               |
| `auth`       | Authentication and token handling                                     |
| `common`     | Shared responses, exceptions and utilities                            |
| `config`     | Application and security configuration                                |
| `dashboard`  | Dashboard information                                                 |
| `event`      | Security events and training observations                             |
| `evidence`   | Evidence storage, verification and assessment linking                 |
| `exercise`   | Exercise lifecycle and participants                                   |
| `incident`   | Incident-related functionality                                        |
| `lab`        | Cyber Range environments and assigned laboratory practice             |
| `practice`   | Practice categories, lab metadata and independent challenges          |
| `report`     | Reporting functionality                                               |
| `runtime`    | Managed application process lifecycle                                 |
| `scenario`   | Scenarios, defensive tasks and configuration                          |
| `scoring`    | Shared scoring functionality                                          |
| `team`       | Teams and team membership                                             |
| `user`       | User management                                                       |

### 5.2 Challenge Backend Structure

Challenge-specific code is grouped under `practice/challenge/`. Packages vary by challenge complexity.

| Module      | Responsibility                                                                 |
|-------------|--------------------------------------------------------------------------------|
| `xss`       | TechStore investigation and flag evaluation                                    |
| `netwatch`  | Network traffic analysis workspace                                             |
| `rootquest` | Virtual Linux workspace and checkpoints                                        |
| `eduvault`  | Simulated academic database, investigation, remediation and mission evaluation |
| `winwall`   | Virtual firewall configuration and flag evaluation                             |
| `aesvault`  | AES-128 educational challenge, cryptographic operations and flag evaluation |
| `osivault` | Seven-layer synthetic evidence reconstruction, sequential missions and Final Vault evaluation |

WinWall illustrates the feature-oriented package convention:

``` text
winwall/
├── controller/WinWallController.java
├── data/WinWallData.java
├── dto/
│   ├── WinWallRequests.java
│   └── WinWallResponses.java
├── model/
│   ├── WinWallRule.java
│   └── WinWallSession.java
└── service/
    ├── WinWallFlagService.java
    ├── WinWallService.java
    ├── WinWallSessionCodec.java
    ├── WinWallSessionMapper.java
    └── WinWallValidator.java
```

Shared Practice Lab metadata, attempt and progress persistence should be reused rather than duplicated in each challenge.

AESVault backend structure (as committed in `db1dbe3`):

```text
aesvault/
├── controller/AESVaultController.java
├── data/AESVaultData.java
├── dto/
│   ├── AESVaultRequests.java
│   └── AESVaultResponses.java
├── model/AESVaultSession.java
└── service/
    ├── AESVaultCryptoService.java
    ├── AESVaultFlagService.java
    ├── AESVaultService.java
    └── AESVaultSessionCodec.java
```

OSIVault backend follows the same feature-oriented convention, with `controller/`, `data/`, `dto/`, `model/` and `service/` packages. Its dedicated services coordinate attempts, session state, mission evaluation, artifacts, hints, final phases and completion.

### 5.3 Challenge Frontend Structure

The catalog, detail page and protected routes connect students to dedicated workspaces. Each workspace maintains its own presentation and challenge interactions. WinWall, for example, contains:

``` text
practice-labs/winwall/
├── WinWallPage.tsx
├── winwall.types.ts
├── winwallService.ts
└── components/
    ├── WinWallWorkspace.tsx
    ├── FirewallOverview.tsx
    ├── InboundRules.tsx
    ├── RuleDialog.tsx
    └── ChallengePanel.tsx
```

------------------------------------------------------------------------

AESVault frontend structure:

```text
practice-labs/aesvault/
├── AESVaultPage.tsx
├── aesvault.types.ts
├── aesvaultService.ts
└── components/
    ├── ChallengePanel.tsx
    ├── ChallengeResources.tsx
    └── DecryptionTool.tsx
```

OSIVault frontend structure (selected files):

```text
practice-labs/osivault/
├── OSIVaultPage.tsx
├── osivault.types.ts
├── osivault.api.ts
├── hooks/useOSIVaultSession.ts
└── components/final-vault/
    ├── OSIVaultFinalDashboard.tsx
    ├── OSIVaultArtifactCorrelation.tsx
    ├── OSIVaultRecoveryManifest.tsx
    ├── OSIVaultVaultAuthorization.tsx
    ├── OSIVaultFinalFlag.tsx
    └── OSIVaultFinalDebrief.tsx
```

The integration also updates `PracticeLabCatalogPage.tsx`, `PracticeLabDetailPage.tsx` and `AppRoutes.tsx`.

## 6. Training Scenarios

### 6.1 Exercise Scenario Status

| Scenario                       | Defensive Focus                                                                                                                    | Implementation Status                                                       |
|--------------------------------|------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------|
| SSH Security Incident Response | Authentication log analysis, suspicious activity detection, incident investigation, containment and recovery assessment, reporting | Implemented workflow; regression and acceptance testing remain necessary    |
| Web Attack Scenario            | Web activity monitoring, suspicious event detection, affected application identification, evidence and incident reporting          | V1 integrated; student experience and end-to-end acceptance are in progress |
| Port Scanning                  | Network activity detection and analysis                                                                                            | Documented scenario; runtime implementation not confirmed                   |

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

------------------------------------------------------------------------

## 7. Independent Practice Labs

### 7.1 Overview

Practice Labs provides independent cybersecurity training activities for authenticated students.

The module organizes practice activities into cybersecurity categories and individual Practice Labs.

Practice Lab availability is determined by backend authorization, category status and lab publication status.

The module is independent of the Exercise-based training workflow.

### 7.2 Practice Categories

| Order | Category              | Slug                    | Status |
|------:|-----------------------|-------------------------|--------|
|     1 | Web Security          | `web-security`          | ACTIVE |
|     2 | Network Security      | `network-security`      | ACTIVE |
|     3 | Linux Security        | `linux-security`        | ACTIVE |
|     4 | Database Security     | `database-security`     | ACTIVE |
|     5 | Windows Security      | `windows-security`      | ACTIVE |
|     6 | Cryptography          | `cryptography`          | ACTIVE |
|     7 | Security Fundamentals | `security-fundamentals` | ACTIVE |

An active category does not necessarily contain a published Practice Lab.

Additional Practice Labs can be introduced independently without modifying existing Exercise scenarios.

### 7.3 Practice Lab Catalog

| Practice Lab                          | Category          | Publication status |
|---------------------------------------|-------------------|--------------------|
| Web Input Validation Lab              | Web Security      | DRAFT              |
| TechStore - Reflected XSS             | Web Security      | PUBLISHED          |
| NetWatch                              | Network Security  | PUBLISHED          |
| RootQuest                             | Linux Security    | PUBLISHED          |
| EduVault - Academic Database Security | Database Security | PUBLISHED          |
| WinWall - Windows Firewall Challenge  | Windows Security  | PUBLISHED          |
| AESVault - The Encrypted Secret | Cryptography | PUBLISHED |
| OSIVault - The Last Signal | Security Fundamentals | PUBLISHED (reported) |

All seven categories now have an implemented challenge. OSIVault publication and startup were reported successful; full student acceptance remains deferred. The catalog exposes published labs in active categories. Draft and archived labs are excluded. Database metadata is authoritative for titles, difficulty, duration and maximum scores.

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

``` text
BEGINNER
INTERMEDIATE
ADVANCED
```

Supported Practice Lab types:

``` text
QUIZ
SIMULATION
ANALYSIS
```

Supported publication statuses:

``` text
DRAFT
PUBLISHED
ARCHIVED
```

### 7.5 TechStore - Reflected XSS

A simulated e-commerce incident investigation using historical HTTP records, source inspection, incident reports, hints, investigation evaluation, flag submission and completion write-up. Training resources are displayed as text rather than executed as arbitrary scripts.

### 7.6 NetWatch - Network Traffic Analysis

A dedicated network investigation workspace for reviewing simulated traffic, assets, connections, packets, alerts and security policies. Students use challenge-specific investigation and evaluation features.

### 7.7 RootQuest - Linux Security

A virtual Linux workspace for exploring simulated filesystem resources and completing challenge checkpoints. The workspace supports persistent practice sessions and challenge evaluation. It is not a general-purpose host shell.

### 7.8 EduVault - Academic Database Security

An intermediate, approximately 45-minute simulated academic database challenge. It contains 16 virtual tables, 543 synthetic records, three missions, three flags, three hints and 12 remediation actions. The three missions address student data privacy, academic grade integrity and database access control. Mission maxima are 35, 35 and 30 points. The database explorer is read-only; access restrictions and masking are applied by the backend. Remediation changes simulated state rather than a real university database.

### 7.9 WinWall - Windows Firewall Challenge

A beginner, approximately 10-minute virtual firewall exercise. Students manage three firewall profiles and inbound rules, validate the required configuration, obtain a flag and submit it for 100 points. The workspace provides one challenge, four objectives, one flag and one hint. Configuration validation alone does not award points. Sessions support persistence and reset. The simulation does not modify the host Windows Firewall and does not reproduce every Windows Firewall behavior.

### 7.10 AESVault - AES-128 Cryptography Challenge

An independent educational cryptography workspace focused on AES-128 and controlled decryption exercises using challenge-provided resources. The implementation includes a dedicated challenge panel, resource viewer and decryption tool, together with backend cryptographic processing, session representation, flag evaluation and configuration seed data.

The challenge is integrated into the Practice Lab catalog, detail page and protected routing. It is intended for synthetic training material, not for accessing third-party encrypted data. Publication was confirmed in the inspected main database; detailed scoring, persistence and reset behavior remain acceptance targets. Full student end-to-end acceptance is deferred.

### 7.11 OSIVault - The Last Signal

An advanced, individual educational simulation based on the seven-layer OSI model. The fictional NEXUS-07 research station provides a connected investigation in which each recovered layer artifact becomes input to the next layer. All records are synthetic; the workspace does not require live network access, a host shell or a separate Docker lab.

| Layer | Chapter | Missions | Maximum points |
|---|---|---:|---:|
| Physical | Echoes in the Noise | 3 | 100 |
| Data Link | The Shattered Frames | 3 | 100 |
| Network | The Lost Route | 3 | 100 |
| Transport | Fragments of a Conversation | 3 | 100 |
| Session | The Forgotten Connection | 3 | 100 |
| Presentation | Behind the Cipher | 3 | 100 |
| Application | The Last Transmission | 3 | 100 |
| Final Vault | Beyond the Seven Layers | 3 phases | 300 |
| **Total** | | **21 missions + 3 phases** | **1,000** |

Each layer contains investigation, analysis and reconstruction missions worth 20, 30 and 50 points respectively. Completion recovers a layer key and a verified artifact. The Final Vault requires all 21 missions and seven recovered layer keys and artifacts.

```mermaid
flowchart TD
    L1[Physical] --> L2[Data Link] --> L3[Network] --> L4[Transport]
    L4 --> L5[Session] --> L6[Presentation] --> L7[Application]
    L7 --> F1[Artifact Correlation: 75 points]
    F1 --> F2[Recovery Manifest: 100 points]
    F2 --> F3[Vault Authorization: 125 points]
    F3 --> F4[Final Flag Verification]
    F4 --> D[Debrief and Write-up]
```

The backend implements attempt-specific datasets, sequential unlocking, artifact validation, persistent sessions, revision checks and server-controlled scoring. Three hint levels per mission or final phase reduce the available points by cumulative percentages of 10%, 30% and 60%. Incorrect submissions do not deduct points. Final flag verification completes the attempt without awarding additional points. The debrief includes score and progress summaries; the write-up is a local draft and is not backend-graded.

The canonical lab slug is `osivault`, workspace type is `OSIVAULT`, workspace version is numeric `1`, and lab type is `SIMULATION`. The design targets approximately 90–180 minutes without a time limit. The official seed uses the shared Practice Labs schema; no additional OSIVault-specific tables are required by the implementation.

Backend and frontend compilation succeeded at the reported development checkpoint. Database seeding and startup were reported successful by the project owner. Full student E2E, persistence and security acceptance remain deferred.

### 7.12 Practice Attempts, Progress and Scoring

The shared Practice Labs schema stores individual attempts and aggregated student progress. Newer challenge services use these records for session lifecycle, results and scoring. Persistence, reset and flag behavior are challenge-specific; do not assume identical behavior across all seven modules. The original TechStore README described a stateless implementation; its current persistence contract should be checked against its latest service before making stronger claims.

OSIVault uses a 1,000-point challenge-specific maximum (700 mission points and 300 Final Vault points), rather than the 100-point maximum of the earlier published labs.

The backend determines awarded scores. Practice Lab scoring is separate from Exercise Assessment. EduVault awards mission-specific points; WinWall uses flag-only scoring (0 before successful submission, 100 after successful submission). No client-provided score is authoritative.

### 7.13 Practice Labs API and Workspace Routes

| Challenge | Canonical slug                         | Frontend workspace                          |
|-----------|----------------------------------------|---------------------------------------------|
| TechStore | `xss-techstore`                        | `/practice-labs/web-security/xss`           |
| NetWatch  | `network-traffic-netwatch`             | `/practice-labs/network-security/netwatch`  |
| RootQuest | `linux-privilege-escalation-rootquest` | `/practice-labs/linux-security/rootquest`   |
| EduVault  | `database-security-eduvault`           | `/practice-labs/database-security/eduvault` |
| WinWall   | `windows-security-winwall`             | `/practice-labs/windows-security/winwall`   |
| AESVault | `cryptography-aesvault` | See `AppRoutes.tsx` (AESVault route) |
| OSIVault | `osivault` | See `AppRoutes.tsx` (OSIVault route) |

Shared student-facing endpoints:

| Method | Endpoint                                  |
|--------|-------------------------------------------|
| GET    | `/api/v1/practice/categories`             |
| GET    | `/api/v1/practice/categories/{slug}/labs` |
| GET    | `/api/v1/practice/labs/{slug}`            |

OSIVault exposes the following endpoints under `/api/v1/practice/security-fundamentals/osivault`. Read operations use the current owned attempt where applicable; mutation requests use attempt and revision validation as defined by the DTOs.

| Method | Relative endpoint |
|---|---|
| GET | `/workspace` |
| GET | `/session` |
| POST | `/start` |
| POST | `/reset` |
| GET | `/missions/{missionId}/content` |
| POST | `/missions/{missionId}/submit` |
| POST | `/missions/{missionId}/hint` |
| GET | `/artifacts` |
| GET | `/layer-keys` |
| GET | `/final/status` |
| GET | `/final/phases/{phase}/content` |
| POST | `/final/phases/{phase}/submit` |
| POST | `/final/phases/{phase}/hint` |
| GET | `/final/artifacts` |
| POST | `/final/flag/issue` |
| POST | `/final/flag/submit` |

Challenge APIs are grouped under `/api/v1/practice`. Refer to current controllers and DTOs for exact request and response contracts. Confirm authorization on the backend; route visibility alone is not an access-control mechanism.

------------------------------------------------------------------------

## 8. Assessment and Scoring

### 8.1 Assessment Model

Exercise Assessment is scenario-based.

Each scenario defines:

- Defensive Tasks.
- Assessment Criteria.
- Maximum Points.
- Applicable Scoring Rules.

An exercise assessment evaluates the assigned Blue Team against those definitions.

``` mermaid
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

``` text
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

``` text
UNASSESSED
AUTOMATED
MANUAL
```

The normalized score is calculated as:

``` text
Normalized Score =
    (Earned Points / Applicable Maximum Points) × 100
```

A zero applicable maximum must be handled without division by zero.

Scenario-specific configuration determines the applicable maximum rather than a universal fixed task list.

### 8.4 Web V1 Scoring Configuration

| Assessment Category | Maximum Points |
|---------------------|---------------:|
| Detect Web Attack   |             15 |
| Incident Report     |             10 |
| **Total Raw Score** |         **25** |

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

| Property            | Exercise Assessment                   | Practice Labs                                            |
|---------------------|---------------------------------------|----------------------------------------------------------|
| Training Model      | Instructor-managed                    | Independent student practice                             |
| Exercise Required   | Yes                                   | No                                                       |
| Team Required       | Applicable to team-based assessment   | No                                                       |
| Instructor Approval | Scenario-dependent                    | No                                                       |
| Evaluation          | Defensive tasks and criteria          | Challenge-specific rules                                 |
| Evidence            | Events, verified evidence and reports | Challenge-specific resources                             |
| Scoring             | Automated and manual scoring          | Dedicated challenge scoring                              |
| Instructor Review   | Supported                             | Not required for independent practice                    |
| Persistent History  | Exercise Assessment records           | Persistent attempts and progress in supported challenges |

Exercise Assessment, independent Practice Lab evaluation and competition scoring remain logically distinct.

------------------------------------------------------------------------

## 9. Getting Started

### 9.1 Prerequisites

| Requirement            | Purpose                               |
|------------------------|---------------------------------------|
| Java JDK 21            | Backend runtime                       |
| PostgreSQL             | Application database                  |
| Node.js and npm        | Frontend runtime and dependencies     |
| Python 3               | Laboratory Runner                     |
| Docker Desktop         | Containerized laboratory environments |
| Docker Compose         | Laboratory orchestration              |
| Git                    | Version control                       |
| Windows PowerShell 5.1 | Documented managed runtime            |
| IntelliJ IDEA          | Optional development environment      |

Ensure `node.exe` is available on PATH for managed startup.

Python and Docker Desktop are optional prerequisites for the
container-based Training environment.

Docker Desktop must use Linux containers.

Maven Wrapper is included, so a separate Maven installation is not required.

### 9.2 Clone the Repository

``` powershell
git clone https://github.com/trandh16022005/cyber-range-backend.git

cd cyber-range-backend
```

### 9.3 Install Frontend Dependencies

From the repository root:

``` powershell
npm.cmd --prefix frontend ci
```

### 9.4 Database Preparation

The local application uses the following database configuration:

| Property        | Value          |
|-----------------|----------------|
| Database Engine | PostgreSQL     |
| Host            | 127.0.0.1      |
| Port            | 5432           |
| Database        | cyber_range_db |
| Schema          | public         |

The repository contains the base SQL schema:

``` text
database/database.sql
```

Database migrations:

| Migration | File                              |
|-----------|-----------------------------------|
| 001       | `001_ssh_defensive_workflow.sql`  |
| 002       | `002_ssh_practice.sql`            |
| 003       | `003_ssh_practice_assessment.sql` |
| 004       | `004_training_lab.sql`            |
| 005       | `005_training_connection.sql`     |
| 006       | `006_web_student_work.sql`        |
| 007       | `007_practice_labs.sql`           |
| 008 | `008_match_engine.sql` |
| 009 | `009_match_clock_precision.sql` |
| 010 | `010_match_archive.sql` |
| 011 | `011_match_clock_checkpoint.sql` |
| 012 | `012_competition_scoring_engine.sql` |
| 013 | `013_competition_arena.sql` |
| 014 | `014_arena_telemetry.sql` |
| 015 | `015_arena_objective_submissions.sql` |
| 016 | `016_competition_missions.sql` |
| 017 | `017_competition_assessment.sql` |
| 018 | `018_defensive_competency.sql` |
| 019 | `019_arena_shared_state.sql` |

Scenario and Practice Lab configuration:

``` text
database/seeds/ssh_defensive_configuration.sql
database/seeds/web_defensive_configuration.sql
database/seeds/practice_lab_configuration.sql
database/seeds/eduvault_configuration.sql
database/seeds/winwall_configuration.sql
database/seeds/aesvault_configuration.sql
database/seeds/seed_osivault_v1.sql
```

For a new installation, inspect the base schema, migration prerequisites and seed requirements before initializing the database.

For an existing installation:

1.  Back up the database.
2.  Determine which migrations are already applied.
3.  Review outstanding schema changes.
4.  Apply only approved migrations.
5.  Validate the resulting schema and application behavior.

Do not blindly replay schema or seed scripts against an existing database.

The exact clean-install SQL execution sequence requires verification against the current scripts.

Hibernate must not be used to recreate or automatically update the existing schema.

### 9.5 Practice Labs Database Schema

The Practice Labs database extension is maintained in:

``` text
database/migrations/007_practice_labs.sql
```

The original migration defines four tables.

| Table                   | Responsibility                          |
|-------------------------|-----------------------------------------|
| `practice_categories`   | Practice topic classification           |
| `practice_labs`         | Practice Lab metadata and configuration |
| `practice_lab_attempts` | Individual student practice attempts    |
| `practice_lab_progress` | Aggregated student practice progress    |

The migration requires the existing `users` table.

``` mermaid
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

The original `database/seeds/practice_lab_configuration.sql` establishes the category catalog and initial lab configuration. Additional challenge configuration has been introduced during development, including `eduvault_configuration.sql`, `winwall_configuration.sql`, `aesvault_configuration.sql` and `seed_osivault_v1.sql`.

Inspect all current SQL files before preparing a new installation:

``` powershell
Get-ChildItem .\database\migrations -File
Get-ChildItem .\database\seeds -File
```

The selected file lists in this README are not a verified complete clean-install sequence. Review dependencies, back up existing data and apply only approved outstanding scripts. Preserve student attempts and progress. Workspace configuration uses a numeric `version` field; API detail responses may expose it as `workspaceVersion`.

The current development catalog contains seven active categories, seven implemented challenges and the original draft lab. Verify the actual database rather than relying on fixed identifiers.

### 9.7 Local Configuration

Set the following configuration values using environment variables:

``` text
DATABASE_USERNAME
DATABASE_PASSWORD
JWT_SECRET
```

Alternatively, use the external Windows properties file:

``` text
%LOCALAPPDATA%\CyberRange\application.properties
```

Example:

``` properties
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=<local-database-password>
JWT_SECRET=<local-base64-signing-key>
```

Replace placeholders with your own values. EduVault also requires its challenge flag secret (`CYBER_RANGE_PRACTICE_EDUVAULT_FLAG_SECRET`) in the backend process environment; preserve the configured value across restarts and never commit it. Verify current application configuration for other challenge-specific requirements.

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

``` powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, open the project in IntelliJ IDEA and run:

``` text
com.cyberrange.backend.CyberRangeBackendApplication
```

Use:

``` text
JDK: Java 21
Working directory: Repository root
```

Wait for the Backend startup and Frontend readiness messages.

The adaptive managed runtime coordinates the Backend and Frontend
processes. PostgreSQL must already be running.

Docker and Python availability is monitored independently.
The core application can remain available when the Training
environment is unavailable.

The legacy Runner and Training arenas are not started automatically. Competition Arena has a separate managed simulation lifecycle. Its readiness must be checked before starting a competition.

The optional PowerShell launcher uses the same Maven entry point:

```powershell
.\Start-CyberRange.ps1
```

### 9.9 Local Service Addresses

| Service     | Address                        |
|-------------|--------------------------------|
| Frontend    | <http://127.0.0.1:5173>        |
| Backend API | <http://127.0.0.1:8080/api/v1> |
| PostgreSQL  | 127.0.0.1:5432                 |

Open the application:

<http://127.0.0.1:5173>

Training environment availability is displayed in the System Runtime panel.

Runtime logs are stored under:

``` text
target/runtime-logs/
```

### 9.10 Application Navigation

| Route                                       | Purpose                                  |
|---------------------------------------------|------------------------------------------|
| `/login`                                    | Authentication                           |
| `/dashboard`                                | Dashboard                                |
| `/users`                                    | User management                          |
| `/teams`                                    | Team management                          |
| `/exercises`                                | Exercise management                      |
| `/exercises/:id`                            | Exercise details                         |
| `/lab-workflow`                             | ADMIN / INSTRUCTOR laboratory management |
| `/my-labs`                                  | STUDENT SSH and Web assignments          |
| `/assessments/:id/ssh-lab`                  | STUDENT SSH laboratory page              |
| `/web-practice/:id`                         | Authorized Web practice workspace        |
| `/assessments`                              | Assessment list                          |
| `/assessments/:id`                          | Assessment details                       |
| `/practice-labs`                            | Independent Practice Labs                |
| `/practice-labs/categories/:slug`           | Practice Lab category catalog            |
| `/practice-labs/labs/:slug`                 | Practice Lab details                     |
| `/practice-labs/web-security/xss`           | TechStore Reflected XSS workspace        |
| `/practice-labs/network-security/netwatch`  | NetWatch workspace                       |
| `/practice-labs/linux-security/rootquest`   | RootQuest workspace                      |
| `/practice-labs/database-security/eduvault` | EduVault workspace                       |
| `/practice-labs/windows-security/winwall`   | WinWall workspace                        |
| AESVault route (see `AppRoutes.tsx`) | AESVault workspace |
| OSIVault route (see `AppRoutes.tsx`) | OSIVault workspace |

Routes do not grant access by themselves.

Backend authorization and assignment checks determine which resources and actions are available.

### 9.11 Access Independent Practice Labs

1.  Start the integrated application and sign in with an authorized STUDENT account.
2.  Open Practice Labs and select the desired category.
3.  Select a published challenge and open its workspace.
4.  Start or resume the attempt where supported.
5.  Complete the challenge objectives and submit the required flag or flags.
6.  Review the score and completion information.

No Exercise assignment or instructor approval is required. Use the workspace reset function where available rather than editing database records.

### 9.12 Stop the Application

Stop active laboratories through the application where possible.

Use `Ctrl+C` or a graceful IDE stop and allow the managed runtime to close its child processes.

Preserve laboratory volumes and assessment history.

Do not remove laboratory volumes as a routine shutdown operation.

### 9.13 Backend-only Development

For Backend-only development, set the following environment variable in the Java process environment:

``` text
CYBER_RANGE_MANAGED=false
```

In non-managed mode, configure the database connection and
application credentials explicitly, then start the Frontend separately.

Avoid starting duplicate managed and manual Frontend processes.

### 9.14 Troubleshooting

| Symptom                                    | Check                                                                                    |
|--------------------------------------------|------------------------------------------------------------------------------------------|
| Port 8080 or 5173 already in use           | `Get-NetTCPConnection -State Listen -LocalPort 8080,5173`                                |
| Missing Frontend dependencies              | `npm.cmd --prefix frontend ci`                                                           |
| Docker preflight failure                   | Docker Desktop, local context and Linux container mode                                   |
| Database authentication failure            | Local configuration and PostgreSQL service                                               |
| Missing database tables or columns         | Schema and approved migration history                                                    |
| Runner authentication or readiness failure | Runtime logs and duplicate processes                                                     |
| Lab not ready                              | Runner heartbeat, service health and Lab Workflow status                                 |
| Practice Categories unavailable            | Practice Labs schema, seed and category status                                           |
| Challenge unavailable                      | Lab publication status, canonical slug, workspace type/version and backend authorization |
| Practice Lab API returns 401               | Authentication session and JWT                                                           |
| Practice Lab API returns 403               | Student authorization                                                                    |
| Practice Lab API returns 404               | Published lab availability and active category                                           |
| Seed configuration conflict                | Existing database records and expected configuration                                     |

------------------------------------------------------------------------

## 10. Testing and Development

### 10.1 Backend Compilation

From the repository root:

``` powershell
.\mvnw.cmd compile
```

For a clean compilation when the application is stopped:

``` powershell
.\mvnw.cmd clean compile
```

### 10.2 Backend Tests

``` powershell
.\mvnw.cmd test
```

Scenario integration test classes include:

``` text
SshPracticeIntegrationTest
SshWorkflowIntegrationTest
WebPracticeIntegrationTest
```

Configure database-backed tests according to their test configuration.

Use an isolated test database, not the main application database.

### 10.3 Frontend Validation

``` powershell
cd frontend

npx tsc -b

npm.cmd run build

npm.cmd run lint
```

### 10.4 Database Verification

Verify Practice Categories:

``` sql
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

``` sql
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

Verify challenge configuration:

``` sql
SELECT
    title,
    slug,
    configuration,
    status
FROM practice_labs
WHERE slug IN ('xss-techstore', 'network-traffic-netwatch',
               'linux-privilege-escalation-rootquest',
               'database-security-eduvault', 'windows-security-winwall',
               'cryptography-aesvault', 'osivault');
```

The current development baseline contains seven categories and seven implemented challenges plus the original draft lab, subject to applied seed configuration. Verify actual publication and configuration values in the target database.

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

Verify student authorization, catalog visibility, detail retrieval, workspace loading, challenge-specific objectives, incorrect and correct submissions, hints, scoring, completion, persistence and reset where supported. Check regression of existing Exercise workflows. Perform acceptance through the actual student interface without consulting answer keys or altering database scores.

For WinWall, verify profile and rule interactions, failed and successful configuration checks, flag issuance and submission, completion, reload persistence and reset. For EduVault, verify all three missions, access restrictions, masking, remediation, mission scoring and resets.

For AESVault, verify catalog and workspace access, challenge resources, invalid and valid decryption inputs, flag validation, awarded score, completion and session lifecycle where supported.

For OSIVault, verify all seven layers and 21 missions, artifact continuity, hint penalties, three final phases, flag completion, debrief, reload, reset and attempt ownership through the student interface. These checks remain pending.

Build success and isolated unit tests do not establish complete end-to-end acceptance.

### 10.7 Development Guidelines

Before modifying existing functionality:

1.  Inspect relevant source files.
2.  Understand the current implementation.
3.  Identify dependencies and integration points.
4.  Define the implementation scope.
5.  Implement the required changes.
6.  Compile and validate the affected modules.
7.  Verify the complete authorized user workflow.

Avoid replacing working modules without reviewing their existing responsibilities.

Do not introduce unnecessary dependencies or duplicate existing business logic.

Record skipped tests and unverified behavior explicitly.

See [CLAUDE.md](CLAUDE.md) for development and coding-agent guidelines.

------------------------------------------------------------------------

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

Independent challenges require student authorization. The backend controls configuration, evaluation and scoring. Synthetic resources must be rendered safely. Challenge services must enforce ownership of persistent attempts and validate submitted state. EduVault uses synthetic academic records with backend access restrictions and masking. WinWall uses virtual rules and backend validation; it never changes the host firewall. AESVault uses challenge-provided cryptographic resources; keep training data separate from real credentials and sensitive information.

OSIVault uses synthetic evidence, server-side attempt ownership and revision validation. Cross-attempt isolation, generic API data exposure and concurrency behavior remain acceptance targets.

These educational simulations are not production-grade competitive CTF infrastructure. Logical module separation is not equivalent to independent runtime isolation. Security and persistence claims remain subject to challenge-specific verification.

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

------------------------------------------------------------------------

## 12. Documentation and Project Status

### 12.1 Project Documentation

| Document                                                            | Purpose                    |
|---------------------------------------------------------------------|----------------------------|
| [Overview](docs/01-overview.md)                                     | Project scope              |
| [Architecture](docs/02-architecture.md)                             | Architecture specification |
| [Database](docs/03-database.md)                                     | Database design            |
| [Security](docs/04-security.md)                                     | Security specification     |
| [API](docs/05-api.md)                                               | REST API documentation     |
| [Assessment and Scoring](docs/06-assessment-and-scoring.md)         | Assessment rules           |
| [Coding Convention](docs/07-project-structure-coding-convention.md) | Development conventions    |
| [SSH Scenario](docs/scenarios/ssh-brute-force.md)                   | SSH scenario specification |
| [Web Scenario](docs/scenarios/web-attack.md)                        | Web scenario specification |
| [Implementation Progress](docs/IMPLEMENTATION_PROGRESS.md)          | Development progress       |

### 12.2 API Documentation

REST APIs are exposed under `/api/v1`, with independent Practice Labs grouped under `/api/v1/practice`. See [API Documentation](docs/05-api.md). Current controllers, DTOs and security configuration take precedence over older documentation.

### 12.3 Current Project Status

The development baseline includes integrated Backend and Frontend, user/team management, scenarios, Cyber Range assets, Exercise lifecycle, managed runtime, SSH and Web practice workflows, events, evidence, assessment, automated/manual scoring, instructor review and publication, plus seven independent Practice Lab challenge implementations and the team competition extension described in Section 13.

### 12.4 Practice Labs Implementation Status

| Challenge | Development                                                                                      | Acceptance                     |
|-----------|--------------------------------------------------------------------------------------------------|--------------------------------|
| TechStore | Implemented                                                                                      | Full student E2E not confirmed |
| NetWatch  | Implemented; compilation/build reported successful                                               | Full E2E not confirmed         |
| RootQuest | Implemented                                                                                      | Full E2E not confirmed         |
| EduVault  | Implemented; backend checks and frontend build reported successful                               | Full E2E deferred              |
| WinWall   | Implemented and pushed in `c8e537f`; 42 core unit tests passed; frontend production build passed | Full E2E deferred              |
| AESVault | Implemented and pushed in `db1dbe3`; TypeScript, targeted ESLint and frontend production build passed | Full student E2E deferred |
| OSIVault | Backend `d76c766`, frontend `8f43993`; compilation and production build passed; official seed and startup reported successful | Full student E2E deferred |

OSIVault checkpoint (2026-12-10): Maven compiled 411 Java source files successfully. TypeScript checks and Vite production build passed; Vite transformed 2,305 modules in 4.38 seconds. Targeted ESLint reported zero errors and one hook cleanup warning. The JavaScript bundle was 1,315.51 kB (284.28 kB gzip), with a non-blocking chunk-size warning. Both implementation commits were pushed to `origin/main`. These are historical reported results, not fresh verification. The official seed was applied after a verified nonempty backup; the seed Git commit is not confirmed in this checkpoint.

AESVault baseline: 19 changed files, 5,078 insertions and 5 deletions. Vite 6.4.6 transformed 2,278 modules and completed the production build in 4.33 seconds. The JavaScript bundle was 1,083.69 kB (243.39 kB gzip). The chunk-size warning was non-blocking. The push to `origin/main` succeeded and the working tree was clean. B5 was closed by project-owner decision with manual student acceptance deferred. These results are historical, not a fresh build.

WinWall baseline: 24 changed files, 5,010 insertions and 3 deletions. The integrated frontend production build completed in 3.98 seconds. Bundle-size warnings are non-blocking but remain a potential optimization opportunity. These are reported development results, not a fresh verification run.

Practice Lab attempts and progress are integrated in newer challenges. Clean-install migration order, repeated seed execution, complete runtime acceptance and cross-module regression remain verification priorities.

### 12.5 Development Priorities

- Complete competition student acceptance, scoring, authorization and persistence regression.
- Complete deferred student end-to-end acceptance, including WinWall, EduVault, AESVault and OSIVault.
- Verify authorization, persistence, reset and scoring across challenges.
- Verify clean-install migrations and repeatable seed behavior.
- Maintain existing SSH and Web exercise functionality.
- Complete deferred OSIVault student acceptance, including all missions, Final Vault, scoring, resume and reset.
- Keep documentation synchronized with verified source and runtime behavior.

Specifications describe intended behavior. Current source code, configuration, migrations and verified runtime behavior determine implementation status.

------------------------------------------------------------------------

## 13. Team Competition (Attack–Defense CTF)

### 13.1 Scope and architecture

The competition extends the exercise-backed match engine with role-specific workspaces, a session-scoped fictional enterprise environment, sequential missions, telemetry, evidence, scoring and defensive competency summaries. RED activities are controlled security assessment puzzles using synthetic resources; BLUE activities focus on defensive investigation and configuration review. This is an educational simulation, not a live adversarial network or a production CTF service.

| Component | Responsibility |
|---|---|
| `match/` | Match lifecycle, reservation and clock |
| `competition/` | Competition scoring, missions and assessment |
| `arena/` | Runtime readiness, telemetry, evidence and objectives |
| `arena/workstation/` | Persistent simulated state and revision-checked actions |
| `competition-mission/` (frontend) | Mission workspace, investigation and configuration tools |
| `competition-assessment/` (frontend) | Defensive assessment and competency dashboards |

### 13.2 Competition workflow

```mermaid
flowchart TD
    A[Prepare exercise and participants] --> B[Create match]
    B --> C[Prepare and verify Arena]
    C --> D[Confirm readiness and start]
    D --> E[Initialize missions and workstation]
    E --> R[RED assessment workspace]
    E --> BL[BLUE defensive workspace]
    R --> V[Backend mission validation]
    BL --> V
    V --> W[WHITE supervision and review]
    W --> S[Competition scoring and assessment]
    S --> F[Finish and review match]
```

WHITE manages the match, monitors readiness, reviews submissions and evidence, and supervises scoring. RED and BLUE use their assigned workspaces. The backend enforces role, match state and readiness requirements. Match clocks support timed and unlimited modes.

### 13.3 Mission campaign

The Enterprise Cyber Defense Championship scenario defines 11 RED and 10 BLUE missions with sequential dependencies. Missions use generated training datasets, answer validation, submission history and progress. The Investigation Workbench provides record exploration, filtering and inspection. The BLUE Configuration Editor supports editing a fictional policy configuration, saving it atomically and validating its baseline on the server. Mission B08 includes a persisted practical-completion requirement. Other missions primarily use dataset-based investigation; full interactive practical validation across all 21 missions has not been established.

### 13.4 Shared state and evaluation

Migration 019 introduces `arena_shared_states`, keyed by Arena session, with JSONB state and a revision counter. Workstation operations are exposed under `/api/v1/matches/{matchId}/workstation` (GET, POST `/initialize`, POST `/actions`). Manager initialization and student actions are subject to backend authorization. Configuration edits affect only simulated state, not host services. Observation and recovery-plan entries are not independently verified merely because they are recorded. Baseline validation does not itself award competition points.

Competition scoring uses the existing match score ledger and configured rules. Defensive assessment and competency summaries are separate from the original Exercise Assessment engine; automatic mapping of competition missions to Exercise Assessment criteria is outside the current scope.

### 13.5 Development acceptance checkpoint

| Check | Reported status |
|---|---|
| Backend compilation | PASS (556 Java source files) |
| Frontend TypeScript and production build | PASS (2333 modules; non-blocking bundle-size warning) |
| Migration 019 | Applied after database backup |
| Match creation, preparation and start | PASS in main environment |
| Arena readiness | READY reported in main environment |
| Mission and workstation initialization | Requires explicit runtime confirmation |
| Student RED/BLUE end-to-end workflow | Deferred |
| Competition scoring and review end-to-end | Pending |
| Full authorization, isolation and persistence regression | Pending |

These are reported development checkpoints, not a fresh verification run. The latest local changes are not yet committed at the documented baseline. Complete student acceptance and scoring verification before declaring a final release. The pre-commit screening found no unwanted or oversized changed files; two configuration candidates were confirmed to use environment variables. Pattern screening is not a comprehensive security audit.

------------------------------------------------------------------------

## License

This project is developed for academic and educational purposes.

A formal software license has not been specified in this README.
