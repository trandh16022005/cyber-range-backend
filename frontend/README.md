# Cyber Range Frontend

The frontend application of the Cyber Range and Automated Defensive Skills Assessment System.

Built with React, TypeScript and Vite, the application provides role-based interfaces for system administration, exercise management, laboratory orchestration, student practice and defensive skills assessment.

For the overall system architecture and installation instructions, see the [Project README](../README.md).

---

## 1. Technology Stack

| Technology | Declared Version | Purpose |
|---|---|---|
| React | ^19.1.0 | User interface |
| TypeScript | ~5.8.3 | Static typing |
| Vite | ^6.3.5 | Development server and build tooling |
| Tailwind CSS | ^4.3.5 | Styling and responsive layouts |
| React Router | ^7.18.5 | Application routing |
| Axios | ^1.21.1 | Backend API communication |
| Lucide React | ^1.72.0 | Interface icons |
| ESLint | ^9.25.0 | Static code analysis |

The actual installed dependency versions are determined by `package-lock.json`.

---

## 2. Application Features

| Feature | Description |
|---|---|
| Authentication | Login, JWT session management and protected routes |
| Dashboard | System and exercise information |
| User Management | User administration |
| Team Management | Team and member management |
| Exercise Management | Exercise creation, participants and lifecycle controls |
| Lab Workflow | Scenario selection, assessment initialization, laboratory operations and practice approval |
| Student Practice | Assigned SSH and Web training exercises |
| Defensive Investigation | Scenario-specific alerts, logs and evidence analysis |
| Assessment | Defensive task results and assessment information |
| Incident Reporting | Student report preparation and submission |
| Review and Scoring | Instructor review, scoring and result publication |

Feature availability depends on system role, exercise assignment, scenario configuration and backend state.

---

## 3. Frontend Architecture

The application follows a feature-based architecture.

```mermaid
flowchart TD
    U[User] --> R[React Router]
    R --> A[Authentication and Route Protection]
    A --> L[Application Layout]
    L --> F[Feature Pages]
    F --> C[Feature Components]
    F --> S[API Services]
    C --> S
    S --> H[Axios API Client]
    H <-->|REST API / JWT| B[Spring Boot Backend]
    B <--> D[(PostgreSQL)]
```

### Responsibilities

| Layer | Responsibility |
|---|---|
| Routes | Application navigation and route protection |
| Layouts | Shared application structure and navigation |
| Feature Pages | Feature-level user workflows |
| Components | Focused and reusable interface elements |
| Services | Backend API communication |
| Types | TypeScript models and API contracts |
| Authentication Context | Authentication state and session management |

The Backend remains authoritative for business rules, authorization, laboratory state, assessment and scoring.

---

## 4. Project Structure

```text
frontend/
├── src/
│   ├── features/
│   │   ├── assessments/
│   │   ├── auth/
│   │   ├── blue-team/
│   │   ├── cyber-ranges/
│   │   ├── dashboard/
│   │   ├── exercises/
│   │   ├── lab-workflow/
│   │   ├── teams/
│   │   └── users/
│   │
│   ├── layouts/
│   ├── routes/
│   └── services/
│
├── package.json
├── package-lock.json
└── README.md
```

This is a selected source tree.

Inspect the actual repository when locating specific components or configuration files.

### Feature Responsibilities

| Directory | Responsibility |
|---|---|
| `features/assessments/` | Assessment lists, details and evaluation interfaces |
| `features/auth/` | Authentication and session management |
| `features/blue-team/` | Blue Team feature organization |
| `features/cyber-ranges/` | Cyber Range feature organization |
| `features/dashboard/` | Application dashboard |
| `features/exercises/` | Exercise management and lifecycle controls |
| `features/lab-workflow/` | Laboratory management and student practice |
| `features/teams/` | Team and membership management |
| `features/users/` | User management |
| `layouts/` | Authentication and dashboard layouts |
| `routes/` | Application routes and route protection |
| `services/` | Shared API client and services |

The presence of a feature directory does not necessarily indicate a completed user-facing module.

---

## 5. Authentication and Authorization

### System Roles

```text
ADMIN
INSTRUCTOR
STUDENT
```

### Exercise Roles

```text
RED
BLUE
WHITE
```

System roles and exercise roles are separate concepts.

The frontend uses authentication state and route protection to control navigation and interface availability.

The Backend must independently validate every restricted operation.

Frontend visibility rules are not a security boundary.

Do not expose sensitive information merely because a component or route is hidden.

---

## 6. Application Routes

The application routes are defined in:

```text
src/routes/AppRoutes.tsx
```

| Route | Purpose |
|---|---|
| `/login` | Login |
| `/dashboard` | Application dashboard |
| `/users` | User management |
| `/teams` | Team management |
| `/exercises` | Exercise list |
| `/exercises/:id` | Exercise details |
| `/lab-workflow` | Laboratory workflow management |
| `/my-labs` | Student practice assignments |
| `/assessments/:id/ssh-lab` | Student SSH laboratory page |
| `/web-practice/:id` | Web practice workspace |
| `/assessments` | Assessment list |
| `/assessments/:id` | Assessment details |

Explicit route restrictions include:

- `/lab-workflow`: ADMIN and INSTRUCTOR.
- `/my-labs`: STUDENT.
- `/assessments/:id/ssh-lab`: STUDENT.

Other authenticated routes remain subject to applicable Backend authorization and resource access rules.

Users should reach normal application workflows through the interface rather than manually entering internal routes.

---

## 7. Laboratory and Student Practice

### 7.1 Laboratory Management

The Lab Workflow interface supports authorized instructors and administrators in preparing training exercises.

The general workflow is:

```mermaid
flowchart TD
    A[Select Exercise] --> B[Confirm Scenario]
    B --> C[Initialize Assessment]
    C --> D[Start Lab]
    D --> E[Verify Lab Readiness]
    E --> F[Approve Student Practice]
    F --> G[Monitor Exercise]
    G --> H[Review Results]
```

The frontend displays laboratory status obtained from the Backend.

Laboratory readiness, connection status and service health must not be fabricated by the frontend.

### 7.2 Student Practice

Students access assigned training activities through:

```text
/my-labs
```

The current application contains SSH and Web practice implementations.

Student access depends on:

- Exercise participation.
- Assigned exercise role.
- Laboratory readiness.
- Exercise lifecycle state.
- Practice approval.
- Backend authorization.

### 7.3 SSH Security Incident Response

The SSH practice interface supports defensive training activities associated with authentication security.

The workflow includes scenario-specific functionality for:

- Authentication event monitoring.
- Suspicious activity investigation.
- Evidence analysis.
- Defensive response assessment.
- Recovery verification.
- Incident reporting.
- Assessment results.

### 7.4 Web Attack Scenario V1

The Web practice interface supports controlled Web security training.

The workflow includes:

- Student assignment visibility.
- Approved training simulation.
- Alert monitoring.
- Web log analysis.
- Evidence selection.
- Defensive investigation.
- Incident report preparation.
- Submission and review.
- Assessment results.

The current Web V1 implementation is integrated into the application.

Student workspace usability and complete end-to-end acceptance remain under development.

### 7.5 Practice Interface Principles

Student-facing interfaces should provide:

- Clear exercise, scenario, team and role information.
- Laboratory and practice status.
- Accessible defensive tasks.
- Relevant alerts and security observations.
- Evidence selection and investigation tools.
- Report preparation and submission.
- Assessment results and instructor feedback.

Only display functionality supported by the actual Backend contract.

Do not introduce mock events, fabricated progress or fake assessment results into the main application.

---

## 8. Backend Integration

The frontend communicates with the Spring Boot Backend through REST APIs.

### Local Addresses

| Component | Address |
|---|---|
| Frontend | http://127.0.0.1:5173 |
| Backend | http://127.0.0.1:8080 |
| API prefix | /api/v1 |

### Shared API Client

The shared API client is located at:

```text
src/services/api.ts
```

Use the existing API client for Backend requests.

Preserve its authentication and error-handling configuration.

Do not create separate HTTP clients unnecessarily.

### API Integration Rules

- Use existing Backend endpoints where possible.
- Keep TypeScript types consistent with Backend DTOs.
- Handle authentication and authorization failures.
- Handle validation errors and state conflicts.
- Do not hard-code database identifiers.
- Do not calculate authoritative assessment scores on the client.
- Do not bypass Backend validation.
- Preserve compatibility with existing SSH and Web workflows.

For detailed API specifications, see:

[Backend API Documentation](../docs/05-api.md)

Current Backend controllers and DTOs determine the implemented API contract.

---

## 9. Getting Started

### 9.1 Requirements

- Node.js
- npm
- Java 21 for the Backend
- PostgreSQL
- Docker Desktop for laboratory workflows
- Python 3 for the laboratory Runner

Use a Node.js version compatible with the project's installed dependencies.

### 9.2 Install Dependencies

From the repository root:

```powershell
npm.cmd --prefix frontend ci
```

Alternatively:

```powershell
cd frontend

npm.cmd ci
```

### 9.3 Start the Integrated Product

The recommended development workflow uses the managed Windows runtime.

From the repository root:

```powershell
.\mvnw.cmd spring-boot:run
```

The managed runtime coordinates the Backend, Frontend and Runner.

Open:

[http://127.0.0.1:5173](http://127.0.0.1:5173)

See the [Project README](../README.md) for database and runtime configuration.

### 9.4 Start the Frontend Independently

For standalone frontend development:

```powershell
cd frontend

npm.cmd run dev
```

The Backend must be available for functional application workflows.

Do not start a second Vite process while the managed runtime is already running the Frontend.

---

## 10. Available Commands

Run these commands from the `frontend/` directory.

| Command | Purpose |
|---|---|
| `npm.cmd ci` | Install locked dependencies |
| `npm.cmd run dev` | Start Vite development server |
| `npm.cmd run build` | Compile TypeScript and build the application |
| `npm.cmd run lint` | Run ESLint |
| `npm.cmd run preview` | Preview the production build |
| `npx tsc --noEmit` | Run TypeScript validation |

### Production Build

```powershell
npm.cmd run build
```

The generated build output is stored in:

```text
dist/
```

Do not commit generated build artifacts unless explicitly required by the deployment workflow.

---

## 11. Frontend Development Guidelines

### Component Organization

- Organize components by feature and responsibility.
- Reuse existing components before creating new ones.
- Separate presentation, API communication and state management where appropriate.
- Avoid oversized page components.
- Avoid duplicated business logic.
- Prefer readable formatting and meaningful names.
- Do not introduce unnecessary dependencies.

### TypeScript

- Define meaningful interfaces and types.
- Keep API models consistent with Backend DTOs.
- Avoid unnecessary use of `any`.
- Handle nullable and optional values explicitly.
- Do not suppress TypeScript errors merely to pass compilation.

### User Interface

- Maintain consistent application layouts.
- Use existing Tailwind CSS styling conventions.
- Use Lucide React for consistent interface icons.
- Provide clear labels and meaningful action buttons.
- Support responsive layouts.
- Provide accessible form controls and keyboard navigation.
- Preserve existing Vietnamese interface terminology where applicable.

### Application State

- Display loading, empty and error states.
- Disable unavailable actions with meaningful explanations.
- Prevent duplicate requests and submissions.
- Preserve unsaved form input.
- Preserve user selections during background refresh.
- Clean up polling and subscriptions when components unmount.
- Avoid stale data when switching exercises or practice sessions.

### Data Integrity

- Use actual Backend responses.
- Do not fabricate alerts, events, evidence or scores.
- Distinguish synthetic training observations from observed service activity.
- Preserve assessment and submission history.
- Do not expose private data belonging to another exercise or team.

For repository-wide development rules, see:

[CLAUDE.md](../CLAUDE.md)

---

## 12. Validation and Acceptance

Before considering a frontend change complete, run:

```powershell
npx tsc --noEmit

npm.cmd run build

npm.cmd run lint
```

A successful build does not guarantee correct application behavior.

Verify the affected workflow through the actual application and Backend.

Relevant acceptance checks include:

- Login and session handling.
- Role-based navigation.
- Exercise and assignment visibility.
- Laboratory readiness display.
- Student practice access.
- API request and response handling.
- Alert and log rendering.
- Evidence selection.
- Report preparation and submission.
- Instructor review.
- Assessment result display.
- Persistence after page reload.
- Regression of existing functionality.

Report failed, skipped or unverified checks explicitly.

Do not claim successful integration based only on isolated components or mock data.

---

## 13. Current Development Status

| Area | Status |
|---|---|
| Authentication and Routing | Implemented |
| Dashboard Layout | Implemented |
| User and Team Management | Implemented |
| Exercise Management | Implemented |
| Assessment Interfaces | Implemented |
| Laboratory Workflow | Implemented |
| SSH Practice | Implemented; regression verification required |
| Web Practice V1 | Integrated; acceptance in progress |
| Student Workspace Experience | Active development |
| Shared Practice Components | Improvement area |

Current development priorities include improving student navigation, workspace organization, defensive investigation interfaces and reusable practice components.

Implementation status must be verified against current source code and runtime behavior.

---

## 14. Reference Documentation

### Frontend Technologies

- [React](https://react.dev/)
- [TypeScript](https://www.typescriptlang.org/docs/)
- [Vite](https://vite.dev/guide/)
- [Tailwind CSS](https://tailwindcss.com/docs)
- [React Router](https://reactrouter.com/)
- [Axios](https://axios-http.com/docs/intro)
- [Lucide](https://lucide.dev/)
- [ESLint](https://eslint.org/docs/latest/)
- [npm](https://docs.npmjs.com/)

### Project Documentation

- [Project README](../README.md)
- [Developer Help](../HELP.md)
- [Development Rules](../CLAUDE.md)
- [System Architecture](../docs/02-architecture.md)
- [Security](../docs/04-security.md)
- [API Documentation](../docs/05-api.md)
- [Assessment and Scoring](../docs/06-assessment-and-scoring.md)
- [SSH Scenario](../docs/scenarios/ssh-brute-force.md)
- [Web Scenario](../docs/scenarios/web-attack.md)
- [Implementation Progress](../docs/IMPLEMENTATION_PROGRESS.md)

---

The frontend is developed as an integrated part of the Cyber Range platform, not as an independent demonstration application.