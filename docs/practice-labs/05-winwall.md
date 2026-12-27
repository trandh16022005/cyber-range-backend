# WinWall - Windows Firewall Challenge

> Cyber Range | Practice Labs | Windows Security

## 1. Overview

WinWall is an interactive Windows security practice lab inspired by Windows Defender Firewall with Advanced Security.

The lab introduces students to firewall configuration, network access control, firewall profiles, inbound rules, and defensive security policies through a lightweight web-based simulation.

Students review an existing firewall configuration, identify security weaknesses, apply appropriate defensive controls, and validate the resulting configuration against predefined challenge objectives.

All firewall operations are simulated within the Cyber Range platform. No actual operating system settings, Windows Firewall configurations, or external network resources are modified.

---

## 2. Lab Information

| Property | Description |
|---|---|
| Lab Name | WinWall - Windows Firewall Challenge |
| Lab Slug | `windows-security-winwall` |
| Category | Windows Security |
| Difficulty | BEGINNER |
| Estimated Duration | 10 minutes |
| Maximum Score | 100 points |
| Lab Type | SIMULATION |
| Workspace Type | WINDOWS_FIREWALL |
| Workspace Version | 1 |
| Total Challenges | 1 |
| Total Objectives | 4 |
| Total Firewall Profiles | 3 |
| Initial Firewall Rules | 3 |
| Maximum Firewall Rules | 30 |
| Total Flags | 1 |
| Total Hints | 1 |
| Scoring Mode | FLAG_ONLY |
| Interface Theme | LIGHT |
| Session Persistence | Supported |
| Session Reset | Supported |
| Publication Status | PUBLISHED |
| Target Audience | Cybersecurity students and beginners |

---

## 3. Scenario Background

Enterprise Windows systems frequently provide network services that must remain accessible to authorized users while restricting unnecessary or unauthorized communication.

An improperly configured firewall may expose sensitive services, permit unnecessary inbound connections, or provide inconsistent protection across different network environments.

WinWall presents a simulated Windows firewall environment containing predefined firewall profiles and inbound rules.

The student is responsible for reviewing the existing configuration and improving its defensive security posture according to the provided challenge requirements.

The investigation emphasizes maintaining legitimate service availability while restricting unauthorized network access.

### Student Role

The student assumes the role of a Windows Security Administrator responsible for:

- Reviewing firewall protection status.
- Examining existing inbound rules.
- Identifying inappropriate security configurations.
- Applying defensive network access controls.
- Maintaining legitimate service availability.
- Validating compliance with security requirements.

---

## 4. Learning Objectives

After completing WinWall, students should be able to:

- Explain the purpose of a host-based firewall.
- Understand Windows Firewall architecture at a conceptual level.
- Distinguish Domain, Private, and Public firewall profiles.
- Interpret inbound firewall rules.
- Understand the relationship between protocols, ports, and network services.
- Distinguish Allow and Block rule actions.
- Recognize security risks associated with unnecessary network exposure.
- Apply the principle of least privilege to network access.
- Understand the importance of reviewing legacy firewall configurations.
- Validate firewall configurations against defined security requirements.

---

## 5. Prerequisite Knowledge

WinWall is designed for beginner-level students.

Basic familiarity with the following concepts is recommended:

- Windows operating system fundamentals.
- TCP/IP networking.
- TCP and UDP protocols.
- Network ports and services.
- Inbound and outbound communication.
- Firewall fundamentals.
- Authentication and access control.
- Basic defensive cybersecurity principles.

Administrative access to a real Windows operating system is not required.

---

## 6. Lab Architecture

WinWall is integrated into the independent Practice Labs module of the Cyber Range platform.

The frontend provides an interactive firewall management interface, while the backend manages simulated firewall state, challenge validation, session persistence, and scoring.

```mermaid
flowchart TD
    A[Student] --> B[WinWall Workspace]

    B --> C[Firewall Profile Management]
    B --> D[Inbound Rule Management]
    B --> E[Configuration Validator]

    C --> F[Simulated Firewall State]
    D --> F

    F --> G[Backend Challenge Service]
    E --> G

    G --> H[Objective Evaluation]
    G --> I[Session Management]

    I --> J[(PostgreSQL)]

    H --> K[Flag Unlock]
    K --> L[Flag Validation]
    L --> M[Challenge Completion]
```

### Architectural Components

| Component | Responsibility |
|---|---|
| React Frontend | Interactive firewall management workspace |
| Spring Boot Backend | Challenge logic and simulated firewall operations |
| Firewall Simulation | Represents firewall profiles and inbound rules |
| Configuration Validator | Evaluates challenge requirements |
| Session Management | Maintains individual practice attempts |
| PostgreSQL | Stores practice metadata and persistent session information |
| REST API | Frontend-backend communication |
| Scoring Service | Determines challenge completion and awarded points |

The simulated firewall state is independent of the actual Windows operating system hosting the Cyber Range platform.

---

## 7. Firewall Security Concepts

### 7.1. Windows Firewall Profiles

Windows Firewall uses different profiles to represent different network environments.

| Profile | Description |
|---|---|
| Domain | Associated with authenticated organizational domain networks |
| Private | Intended for trusted private network environments |
| Public | Intended for public or less-trusted network environments |

Each profile allows firewall protection to be adapted to its associated network environment.

WinWall represents all three profiles within its simulated firewall configuration.

### 7.2. Inbound Firewall Rules

Inbound firewall rules determine how incoming network connections are handled.

A firewall rule may contain several configuration properties.

| Property | Description |
|---|---|
| Rule Name | Human-readable rule identifier |
| Protocol | Network communication protocol |
| Port | Associated network service port |
| Action | Determines whether matching traffic is allowed or blocked |
| Profile | Network environment associated with the rule |
| Status | Indicates whether the rule is enabled or disabled |

The lab introduces students to the relationship between firewall rules, network services, and security policies.

### 7.3. Network Access Control

Network access control aims to restrict communication according to organizational security requirements.

An effective firewall configuration should balance security and operational requirements by permitting necessary communication while restricting unnecessary exposure.

### 7.4. Principle of Least Privilege

The principle of least privilege requires systems and services to receive only the access necessary to perform their intended functions.

Within firewall management, this principle encourages administrators to minimize unnecessary network access and regularly review existing rules.

### 7.5. Firewall Configuration Review

Firewall configurations should be reviewed periodically to identify outdated rules, unnecessary service exposure, and inconsistencies with organizational security policies.

WinWall introduces this review process through a controlled educational scenario.

---

## 8. Interactive Workspace

The WinWall workspace is inspired by the organization and functionality of Windows Defender Firewall with Advanced Security.

### Workspace Components

| Component | Functionality |
|---|---|
| Challenge Briefing | Introduces the scenario and security objectives |
| Firewall Overview | Presents the current simulated firewall configuration |
| Firewall Profiles | Displays Domain, Private, and Public profile information |
| Inbound Rules | Provides access to simulated firewall rules |
| Rule Management | Supports permitted firewall configuration changes |
| Objective Checklist | Presents challenge requirements |
| Configuration Validator | Evaluates the current firewall configuration |
| Challenge Hint | Provides additional educational guidance |
| Flag Submission | Supports final challenge validation |
| Session Reset | Restarts the practice challenge |

### Workspace Configuration

The initial WinWall environment contains:

| Resource | Quantity |
|---|---:|
| Firewall Profiles | 3 |
| Initial Inbound Rules | 3 |
| Challenge Objectives | 4 |
| Challenges | 1 |
| Flags | 1 |
| Hints | 1 |
| Maximum Supported Rules | 30 |

### Simulated Firewall Management

Students interact with application-controlled firewall resources through the web interface.

Supported educational activities include:

- Reviewing firewall profile status.
- Examining existing inbound rules.
- Managing simulated firewall rules.
- Reviewing rule actions and associated profiles.
- Evaluating firewall configuration requirements.
- Checking configuration compliance.

All interactions modify the simulated workspace rather than the actual host firewall.

---

## 9. Challenge Structure and Scoring

WinWall consists of one challenge containing four configuration objectives.

### Challenge Objectives

The objectives evaluate the student's understanding of:

- Firewall profile protection.
- Unauthorized service restrictions.
- Legitimate service availability.
- Unsafe legacy rule management.

The exact rule identifiers, validation conditions, and challenge flag are intentionally excluded from this documentation.

### Challenge Workflow

```mermaid
flowchart TD
    A[Start Challenge] --> B[Review Firewall Overview]
    B --> C[Review Profiles and Rules]
    C --> D[Apply Defensive Configuration]
    D --> E[Validate Configuration]

    E --> F{Requirements Satisfied?}

    F -->|No| G[Review Configuration Feedback]
    G --> C

    F -->|Yes| H[Flag Unlocked]
    H --> I[Submit Flag]
    I --> J{Flag Valid?}

    J -->|No| I
    J -->|Yes| K[Challenge Completed]
    K --> L[100 Points Awarded]
```

### Scoring Model

WinWall uses a flag-only scoring model.

| Challenge Result | Awarded Score |
|---|---:|
| Challenge Started | 0 |
| Configuration In Progress | 0 |
| Configuration Validated | 0 |
| Flag Unlocked | 0 |
| Successful Flag Submission | 100 |
| Maximum Score | 100 |

Successful firewall configuration validation does not immediately award points.

The student must complete the flag submission stage before receiving the final challenge score.

The backend determines the authoritative challenge result.

### Hint System

WinWall provides one challenge hint.

The hint is intended to support students who encounter difficulties while reviewing firewall configurations and interpreting challenge requirements.

Students are encouraged to review the available objectives and configuration feedback before requesting additional guidance.

---

## 10. Session Lifecycle and Data Persistence

WinWall supports persistent individual practice sessions.

The session represents the student's current simulated firewall environment and challenge progress.

### Conceptual Session Lifecycle

```mermaid
stateDiagram-v2
    [*] --> NotStarted

    NotStarted --> InProgress: Start Session
    InProgress --> ConfigurationValidated: Successful Validation
    ConfigurationValidated --> Completed: Valid Flag Submission

    InProgress --> NotStarted: Reset
    ConfigurationValidated --> NotStarted: Reset
    Completed --> NotStarted: Reset
```

The diagram represents the conceptual educational lifecycle rather than exact backend status enumeration values.

### Data Persistence

The shared Practice Labs persistence architecture supports:

- Individual practice attempts.
- Student-associated practice sessions.
- Challenge result information.
- Aggregated practice progress.
- Recorded completion scores.

WinWall uses persistent session management to maintain its supported challenge state.

### Session Reset

The reset functionality allows students to restart the simulated firewall challenge.

Resetting the workspace does not modify the host operating system or its actual firewall configuration.

Historical attempt retention and progress aggregation follow the implemented backend persistence contract.

---

## 11. How to Access the Lab

### Requirements

- A running Cyber Range backend.
- A running Cyber Range frontend.
- An authenticated STUDENT account.
- An active Windows Security category.
- A published WinWall Practice Lab.

### Access Procedure

1. Open the Cyber Range application.
2. Sign in using a STUDENT account.
3. Navigate to the Practice Labs section.
4. Select the Windows Security category.
5. Locate WinWall - Windows Firewall Challenge.
6. Open the lab details.
7. Start or continue the practice session.
8. Review the challenge objectives.
9. Complete the simulated firewall configuration exercise.
10. Validate the configuration and complete the challenge.

### Category URL

```text
http://localhost:5173/practice-labs/categories/windows-security
```

### Workspace URL

```text
http://localhost:5173/practice-labs/windows-security/winwall
```

For local network deployments, replace `localhost` with the appropriate Cyber Range server address.

---

## 12. Technical Implementation and Limitations

### Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend application development |
| Spring Boot | REST API and challenge services |
| React | Interactive firewall management workspace |
| TypeScript | Frontend application logic |
| PostgreSQL | Practice metadata and persistent session storage |
| JSONB | Structured workspace configuration |
| JWT | Platform authentication and authorization |

### Workspace Configuration

WinWall is registered through the shared Practice Labs configuration mechanism.

| Configuration Property | Value |
|---|---|
| workspaceType | WINDOWS_FIREWALL |
| version | 1 |
| totalChallenges | 1 |
| totalObjectives | 4 |
| totalFlags | 1 |
| totalHints | 1 |
| totalProfiles | 3 |
| initialRuleCount | 3 |
| maxRules | 30 |
| simulated | true |
| scoringMode | FLAG_ONLY |
| theme | LIGHT |

### Backend Responsibilities

The WinWall backend is responsible for:

- Initializing simulated firewall environments.
- Managing supported firewall profile information.
- Processing simulated firewall rule operations.
- Maintaining practice session state.
- Evaluating challenge objectives.
- Validating firewall configurations.
- Managing challenge flag validation.
- Determining awarded scores.
- Supporting session reset.

### Frontend Responsibilities

The frontend provides:

- Firewall configuration visualization.
- Firewall profile management interfaces.
- Inbound rule management interfaces.
- Challenge objective presentation.
- Configuration validation feedback.
- Challenge hint presentation.
- Flag submission interfaces.
- Session lifecycle controls.

### Security and Educational Boundaries

WinWall is designed exclusively for controlled cybersecurity education.

The lab does not:

- Modify the host Windows Firewall.
- Change actual operating system security policies.
- Modify Windows services.
- Require Windows administrator privileges.
- Establish unauthorized external network connections.
- Apply firewall rules to physical network infrastructure.
- Provide unrestricted access to the host operating system.

All firewall operations are represented through application-level simulation.

### Current Limitations

- The simulation represents selected Windows Firewall capabilities.
- The workspace focuses primarily on firewall profiles and inbound rules.
- The lab contains one predefined configuration challenge.
- The simulation does not reproduce every Windows Firewall rule evaluation behavior.
- Advanced Group Policy integration is outside the documented scope.
- Live network traffic enforcement is not part of the simulation.
- Challenge completion does not replace supervised Windows system administration experience.
- Full student end-to-end acceptance remains a separate verification activity.

### Future Improvements

Potential improvements include:

- Additional firewall configuration scenarios.
- Dynamic initial firewall configurations.
- Expanded outbound rule management.
- More advanced rule conflict analysis.
- Simulated enterprise security policies.
- Enhanced configuration auditing.
- Detailed defensive configuration reports.
- Additional Windows security training modules.

### Security References

- [Microsoft Learn - Windows Firewall](https://learn.microsoft.com/en-us/windows/security/operating-system-security/network-security/windows-firewall/)
- [NIST SP 800-41 Rev. 1 - Guidelines on Firewalls and Firewall Policy](https://csrc.nist.gov/pubs/sp/800/41/r1/final)

---

## Conclusion

WinWall provides an interactive environment for learning Windows Firewall configuration and defensive network access control.

By combining firewall profile management, inbound rule management, configuration validation, persistent practice sessions, and backend challenge evaluation, the lab introduces students to practical Windows security administration concepts.

WinWall serves as an introductory Windows Security Practice Lab within the Cyber Range platform and prepares students for more advanced defensive security configuration and system hardening activities.

---

> This document intentionally excludes challenge answers, flags, and complete solutions to preserve the educational value of the Practice Lab.

[Back to Practice Labs Documentation](./README.md)
