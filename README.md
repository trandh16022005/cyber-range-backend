# Cyber Range and Automated Defensive Skills Assessment System

A full-stack cybersecurity training platform for controlled laboratory exercises, evidence-based defensive skills assessment, and automated scoring.

**Academic project:** Xây dựng Cyber Range và hệ thống tự động đánh giá kỹ năng phòng thủ.

---

## 1. Project Overview

The platform integrates exercise management, containerized training environments, security event collection, student practice workflows, and instructor review into a single application.

Its primary objective is to evaluate Blue Team defensive performance using observable evidence and scenario-specific assessment criteria rather than relying exclusively on manual grading.

Training activities are restricted to authorized, isolated laboratory environments. Controlled simulations and synthetic training events are distinguished from observed service activity.

### System Roles

| Role | Responsibility |
|---|---|
| ADMIN | System administration and management |
| INSTRUCTOR | Exercise preparation, supervision, assessment and review |
| STUDENT | Participation in assigned training exercises |

### Exercise Roles

| Role | Responsibility |
|---|---|
| RED | Participate in approved, controlled training simulations |
| BLUE | Monitor events, investigate incidents, collect evidence and submit reports |
| WHITE | Supervise and evaluate exercise activities within assigned permissions |

System roles and exercise roles are separate concepts.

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
| Events and Evidence | Security event ingestion, evidence storage, verification and assessment linking |
| Assessment | Scenario-specific task evaluation and performance metrics |
| Scoring | Rule-based automated scoring and manual assessment |
| Submission and Review | Incident reporting, submission history, instructor review and score publication |
| Managed Runtime | Coordinated Backend, Frontend and Runner lifecycle on Windows |

Feature availability depends on the scenario, exercise state, assigned role and backend authorization.

Implementation does not imply that every workflow has completed end-to-end acceptance testing.

---

## 3. System Architecture

### 3.1 Overall Architecture

```mermaid
flowchart TD
    U[ADMIN / INSTRUCTOR / STUDENT] --> F[React Frontend]
    F <-->|REST API / JWT| B[Spring Boot Backend]
    B <--> D[(PostgreSQL)]
    B <-->|Authenticated service communication| R[Python Runner]
    R --> L[Docker Lab Environments]
    L --> S[SSH Security Lab]
    L --> W[Web Security Lab]
    S --> C[Event Collection]
    W --> C
    C --> B
```

The Backend uses a layered architecture organized by feature.

- Controllers expose REST APIs.
- Services coordinate business logic.
- Repositories handle data persistence.
- DTOs define API request and response contracts.
- Security components enforce authentication and authorization.

The Frontend provides management screens and role-specific practice interfaces.

The Runner coordinates laboratory lifecycle and service health, while laboratory components collect training observations.

The managed Windows runtime coordinates the Backend, Runner and Vite development server.

PostgreSQL and Docker Desktop are external prerequisites.

### 3.2 Training Workflow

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
│   │   │   ├── teams/
│   │   │   └── users/
│   │   ├── layouts/
│   │   └── routes/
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
│   │   └── 005_training_connection.sql
│   └── seeds/
│       ├── ssh_defensive_configuration.sql
│       └── web_defensive_configuration.sql
│
├── docs/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── CLAUDE.md
└── README.md
```

This is a selected source tree, excluding generated files and local IDE configuration.

### Backend Package Responsibilities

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
| `lab` | Cyber Range environments and laboratory practice |
| `report` | Reporting functionality |
| `runtime` | Managed application process lifecycle |
| `scenario` | Scenarios, defensive tasks and configuration |
| `scoring` | Shared scoring functionality |
| `team` | Teams and team membership |
| `user` | User management |

---

## 6. Training Scenarios

### 6.1 Scenario Status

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

## 7. Assessment and Scoring

### 7.1 Assessment Model

Assessment is scenario-based.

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

### 7.2 Assessment Result Statuses

```text
PENDING
IN_PROGRESS
COMPLETED
FAILED
NOT_APPLICABLE
```

Tasks marked `NOT_APPLICABLE` are excluded from applicable points.

Unresolved applicable tasks must not be treated as finalized results.

### 7.3 Scoring Engine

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

### 7.4 Web V1 Scoring Configuration

| Assessment Category | Maximum Points |
|---|---:|
| Detect Web Attack | 15 |
| Incident Report | 10 |
| **Total Raw Score** | **25** |

The raw score is normalized to a 100-point scale.

### 7.5 Submission and Review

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

---

## 8. Getting Started

### 8.1 Prerequisites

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

### 8.2 Clone the Repository

```powershell
git clone https://github.com/trandh16022005/cyber-range-backend.git

cd cyber-range-backend
```

### 8.3 Install Frontend Dependencies

From the repository root:

```powershell
npm.cmd --prefix frontend ci
```

### 8.4 Database Preparation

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

Scenario configuration:

```text
database/seeds/ssh_defensive_configuration.sql
database/seeds/web_defensive_configuration.sql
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

### 8.5 Local Configuration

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

### 8.6 Start the Integrated Application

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

### 8.7 Local Service Addresses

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

### 8.8 Application Navigation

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

Routes do not grant access by themselves.

Backend authorization and assignment checks determine which resources and actions are available.

### 8.9 Stop the Application

Stop active laboratories through the application where possible.

Use `Ctrl+C` or a graceful IDE stop and allow the managed runtime to close its child processes.

Preserve laboratory volumes and assessment history.

Do not remove laboratory volumes as a routine shutdown operation.

### 8.10 Backend-only Development

For Backend-only development, set the following environment variable in the Java process environment:

```text
CYBER_RANGE_MANAGED=false
```

Avoid starting duplicate managed and manual Runner or Frontend processes.

### 8.11 Troubleshooting

| Symptom | Check |
|---|---|
| Port 8080 or 5173 already in use | `Get-NetTCPConnection -State Listen -LocalPort 8080,5173` |
| Missing Frontend dependencies | `npm.cmd --prefix frontend ci` |
| Docker preflight failure | Docker Desktop, local context and Linux container mode |
| Database authentication failure | Local configuration and PostgreSQL service |
| Missing database tables or columns | Schema and approved migration history |
| Runner authentication or readiness failure | Runtime logs and duplicate processes |
| Lab not ready | Runner heartbeat, service health and Lab Workflow status |

---

## 9. Testing and Development

### 9.1 Backend Compilation

From the repository root:

```powershell
.\mvnw.cmd clean compile
```

### 9.2 Backend Tests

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

### 9.3 Frontend Validation

```powershell
cd frontend

npx tsc --noEmit

npm.cmd run build

npm.cmd run lint
```

### 9.4 Product Acceptance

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

Record skipped tests and unverified behavior explicitly.

See [CLAUDE.md](CLAUDE.md) for development and coding-agent guidelines.

---

## 10. Documentation and Project Status

### 10.1 Project Documentation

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

### 10.2 API Documentation

The Backend exposes REST APIs under:

```text
/api/v1
```

See [API Documentation](docs/05-api.md) for endpoint specifications.

Current controllers, DTOs and security configuration determine the implemented API contract.

### 10.3 Current Project Status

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

Student workspace usability and complete end-to-end acceptance remain active development priorities.

Specifications describe intended behavior.

Current source code, configuration, migrations and verified runtime behavior determine implementation status.

**Documentation baseline:** commit `f32c697` (Web V1 integration).

---

## License

This project is developed for academic and educational purposes.

A formal software license has not been specified in this README.