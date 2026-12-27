# TechStore - Reflected XSS

> Cyber Range | Practice Labs | Web Security

## 1. Overview

TechStore is an investigation-based cybersecurity practice lab designed to introduce Reflected Cross-Site Scripting (XSS) through a simulated e-commerce application.

The lab places students in the role of a security analyst responsible for investigating a historical web security incident. Students examine application resources, historical HTTP records, source files, and incident reports to identify the vulnerability and understand its underlying cause.

Rather than executing attacks against a live application, TechStore emphasizes evidence-based investigation, secure coding awareness, and vulnerability analysis within a controlled educational environment.

---

## 2. Lab Information

| Property | Description |
|---|---|
| Lab Name | TechStore - Reflected XSS |
| Lab Slug | `xss-techstore` |
| Category | Web Security |
| Difficulty | BEGINNER |
| Estimated Duration | 20 minutes |
| Maximum Score | 100 points |
| Lab Type | SIMULATION |
| Vulnerability | Reflected Cross-Site Scripting |
| CWE Reference | CWE-79 |
| Workspace Type | XSS |
| Workspace Version | 1 |
| Publication Status | PUBLISHED |
| Target Audience | Cybersecurity students and beginners |

---

## 3. Scenario Background

TechStore is a fictional e-commerce platform that allows customers to browse products, search the product catalog, and view product information.

A historical security incident involving the application has been recorded. The available training resources contain HTTP communication records, application source files, and security incident reports.

The student is assigned to investigate the incident, correlate relevant evidence, identify the affected application component, and determine the underlying security weakness.

The investigation must be supported by the provided evidence rather than assumptions or unrelated security findings.

### Student Role

The student assumes the role of a Web Security Analyst responsible for:

- Reviewing application behavior.
- Examining historical HTTP communication.
- Analyzing application source files.
- Correlating security incident evidence.
- Identifying the root cause of the vulnerability.
- Understanding appropriate remediation measures.

---

## 4. Learning Objectives

After completing TechStore, students should be able to:

- Explain the fundamental concepts of Cross-Site Scripting.
- Distinguish reflected XSS from stored and DOM-based XSS.
- Understand the security risks associated with untrusted input.
- Interpret historical HTTP requests and responses.
- Recognize unsafe handling of user-controlled data.
- Correlate application source code with security incident evidence.
- Identify the importance of context-aware output encoding.
- Explain appropriate web application security controls.
- Develop structured, evidence-based investigation skills.

---

## 5. Prerequisite Knowledge

TechStore is designed for beginner-level students.

Basic familiarity with the following concepts is recommended:

- Client-server architecture.
- HTTP requests and responses.
- HTML document structure.
- Basic JavaScript concepts.
- URL parameters and user input.
- Web application security fundamentals.

Advanced programming knowledge is not required.

---

## 6. Lab Architecture

TechStore is integrated into the independent Practice Labs module of the Cyber Range platform.

The frontend provides an interactive investigation workspace, while the backend supplies synthetic training resources and evaluates student submissions.

```mermaid
flowchart TD
    A[Student] --> B[TechStore Workspace]
    B --> C[Training Resources]
    B --> D[Investigation Panel]
    C --> E[Product Catalog]
    C --> F[HTTP Inspector]
    C --> G[Source Viewer]
    C --> H[Incident Reports]
    D --> I[Backend Evaluation]
    I --> J[Challenge Completion]
    J --> K[Score and Write-up]
```

### Architectural Components

| Component | Responsibility |
|---|---|
| React Frontend | Interactive investigation workspace |
| Spring Boot Backend | Training resources and challenge evaluation |
| PostgreSQL | Practice Lab metadata and configuration |
| REST API | Frontend-backend communication |
| Authentication | Access through the Cyber Range platform |
| Evaluation Service | Investigation and flag validation |

The workspace uses synthetic training resources instead of interacting with external websites or live vulnerable services.

---

## 7. Investigation Structure

TechStore is organized as a single investigation challenge rather than a collection of independent missions.

### Phase 1 - Application Exploration

Students explore the simulated e-commerce application and become familiar with its available functionality and resources.

### Phase 2 - Evidence Analysis

Students review historical HTTP records, application source files, and incident reports to establish an evidence-based understanding of the incident.

### Phase 3 - Root Cause Identification

Students correlate the available evidence and determine the security weakness responsible for the incident.

### Phase 4 - Investigation Submission

Students submit their investigation findings through the Investigation Panel.

The backend evaluates the submitted findings and determines whether the investigation is correct.

### Phase 5 - Challenge Completion

After a successful investigation, students proceed to the challenge completion stage.

Successful flag validation returns the final score and unlocks the educational challenge write-up.

---

## 8. Interactive Workspace

The TechStore workspace provides several integrated tools for security investigation.

| Workspace Component | Functionality |
|---|---|
| Store | Simulated e-commerce application |
| Product Search | Browse and filter product information |
| Product Details | Inspect individual product information |
| HTTP Inspector | Review historical HTTP communication |
| Source Viewer | Examine application source files |
| Incident Reports | Review recorded security incidents |
| Investigation Panel | Submit investigation findings |
| Challenge Hints | Access progressive guidance |
| Flag Submission | Complete backend challenge validation |
| Challenge Write-up | Review educational explanations |
| Reset Challenge | Reset the frontend challenge state |

### Training Resources

| Resource | Quantity |
|---|---:|
| Products | 6 |
| HTTP Records | 12 |
| Source Files | 4 |
| Incident Reports | 3 |
| Progressive Hints | 3 |

Training resources are supplied by the backend and presented through the interactive frontend workspace.

Historical vulnerability evidence is displayed as educational content rather than executed as active scripts.

---

## 9. Scoring and Hint System

### Scoring

TechStore uses a challenge-based scoring model.

| Evaluation Result | Score |
|---|---:|
| Successful Flag Validation | 100 |
| Incorrect Flag Submission | 0 |
| Maximum Score | 100 |

The backend determines the challenge result and awarded score.

Practice Lab scoring operates independently of the Exercise Assessment scoring engine.

### Hint System

The workspace provides three progressive hints to support students during the investigation.

The hints are intended to:

- Reduce unnecessary investigation difficulties.
- Encourage structured evidence analysis.
- Support independent problem-solving.
- Reinforce relevant web security concepts.

Students are encouraged to investigate the available resources before requesting additional guidance.

---

## 10. Challenge Lifecycle and Data Persistence

The documented TechStore implementation uses the following frontend challenge states:

```mermaid
stateDiagram-v2
    [*] --> NOT_STARTED
    NOT_STARTED --> IN_PROGRESS: Start Challenge
    IN_PROGRESS --> FLAG_UNLOCKED: Correct Investigation
    FLAG_UNLOCKED --> COMPLETED: Successful Flag Validation
    COMPLETED --> NOT_STARTED: Reset Challenge
```

| State | Description |
|---|---|
| NOT_STARTED | The challenge has not been initialized |
| IN_PROGRESS | The student is investigating the incident |
| FLAG_UNLOCKED | The investigation has been validated |
| COMPLETED | The challenge has been successfully completed |

### Data Persistence

Practice Lab metadata and configuration are stored in PostgreSQL.

The documented initial TechStore implementation manages interactive challenge state on the frontend and uses a stateless backend challenge service.

Persistent attempt history, hint usage, and investigation progress should not be assumed unless explicitly supported by the current implementation.

---

## 11. How to Access the Lab

### Requirements

- A running Cyber Range backend.
- A running Cyber Range frontend.
- An authenticated STUDENT account.
- An active Web Security category.
- A published TechStore Practice Lab.

### Access Procedure

1. Open the Cyber Range application.
2. Sign in using a STUDENT account.
3. Navigate to the independent Practice Labs section.
4. Select the Web Security category.
5. Locate TechStore - Reflected XSS.
6. Open the lab details.
7. Launch the interactive workspace.
8. Complete the investigation using the available training resources.

### Category URL

```text
http://localhost:5173/practice-labs/categories/web-security
```

The application must be running locally for the default localhost URL to be accessible.

---

## 12. Technical Implementation and Limitations

### Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend application development |
| Spring Boot | REST API and challenge services |
| React | Interactive workspace |
| TypeScript | Frontend application logic |
| PostgreSQL | Lab metadata and configuration |
| JSONB | Workspace configuration storage |

### Frontend Structure

```text
frontend/src/features/practice-labs/xss/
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

### Backend Responsibilities

The backend challenge implementation is responsible for:

- Providing synthetic training resources.
- Managing challenge configuration.
- Evaluating investigation submissions.
- Providing progressive hints.
- Validating challenge flags.
- Determining the awarded score.
- Returning educational completion explanations.

### Security and Educational Boundaries

TechStore is designed exclusively for cybersecurity education within the Cyber Range platform.

The lab does not require:

- Attacking external websites.
- Executing arbitrary scripts.
- Accessing real customer information.
- Connecting to unauthorized systems.
- Deploying a live vulnerable e-commerce application.

All incident records and application resources are synthetic training materials.

### Current Limitations

- The challenge focuses specifically on reflected XSS.
- Stored XSS and DOM-based XSS are not separate playable challenges within TechStore.
- Training evidence represents a predefined educational scenario.
- The workspace is not a complete production penetration testing environment.
- Persistent challenge state requires verification against the current implementation.
- Full end-to-end regression testing should be performed after significant platform updates.

### Future Improvements

Potential improvements include:

- Additional investigation scenarios.
- Dynamic training datasets.
- Enhanced attempt and progress persistence.
- More detailed investigation feedback.
- Expanded secure coding exercises.
- Additional web application vulnerability categories.

### Security References

- [CWE-79 - Improper Neutralization of Input During Web Page Generation](https://cwe.mitre.org/data/definitions/79.html)
- [OWASP Cross Site Scripting Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Scripting_Prevention_Cheat_Sheet.html)
- [OWASP Web Security Testing Guide](https://owasp.org/www-project-web-security-testing-guide/)

---

## Conclusion

TechStore introduces students to web application security through a structured, evidence-based investigation of a simulated reflected XSS incident.

By combining application exploration, HTTP analysis, source code inspection, and backend challenge evaluation, the lab provides an accessible foundation for developing web security investigation skills.

TechStore serves as an introductory Web Security Practice Lab within the Cyber Range platform and prepares students for more advanced cybersecurity training activities.

---

> This document intentionally excludes challenge answers, flags, and complete solutions to preserve the educational value of the Practice Lab.

[Back to Practice Labs Documentation](./README.md)
