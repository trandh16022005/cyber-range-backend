# RootQuest — Linux Security Practice Lab

## 1. Overview

RootQuest is an interactive Linux security practice lab developed as part of the Cyber Range platform.

The lab introduces learners to Linux filesystem structures, user identities, access permissions, administrative privileges, and security policy analysis through an isolated virtual workspace.

Unlike a traditional theoretical exercise, RootQuest allows students to interact with a simulated Linux environment and complete structured security challenges.

## 2. Lab Information

| Property | Description |
|---|---|
| Lab Name | RootQuest |
| Category | Linux Security |
| Environment | Simulated Linux Workspace |
| Training Format | Interactive Challenge |
| Target Audience | Cybersecurity Students |
| Execution Mode | Web-based |
| External Target | Not Required |
| Session Persistence | Supported |
| Platform | Cyber Range |

## 3. Scenario Background

The learner assumes the role of a student working within a simulated Linux environment maintained by a fictional organization named NovaTech.

The organization requires a review of its Linux security policies, user permissions, and administrative access controls.

Students investigate the virtual environment, examine security-related information, complete challenge checkpoints, and demonstrate their understanding of Linux privilege management.

The entire scenario operates within the Cyber Range simulation environment.

## 4. Learning Objectives

After completing RootQuest, students should be able to:

- Understand the Linux filesystem hierarchy.
- Distinguish standard users from administrative users.
- Interpret Linux file and directory permissions.
- Understand user and group ownership.
- Explain the purpose of administrative access policies.
- Recognize security risks associated with excessive privileges.
- Apply the principle of least privilege.
- Understand the importance of appropriate access control configuration.

## 5. Prerequisite Knowledge

Students are recommended to have basic knowledge of:

- Linux operating systems.
- Command-line interfaces.
- Files and directories.
- Linux users and groups.
- File ownership and permissions.
- Authentication and authorization.
- Fundamental information security concepts.

## 6. Lab Architecture

```mermaid
flowchart TD
    A[Student] --> B[RootQuest Web Interface]
    B --> C[Simulated Linux Terminal]
    C --> D[Practice Lab Backend]
    D --> E[Virtual Linux Workspace]
    D --> F[Challenge Evaluation]
    D --> G[Session Management]
    G --> H[(PostgreSQL Database)]
    F --> I[Progress and Completion]
    I --> B
```

RootQuest uses an application-level simulation rather than providing unrestricted access to the operating system hosting the Cyber Range platform.

### Architecture Components

| Component | Responsibility |
|---|---|
| Web Interface | Provides the interactive learning environment |
| Simulated Terminal | Displays virtual Linux interactions |
| Virtual Workspace | Represents simulated files, directories, and user identities |
| Challenge Engine | Evaluates predefined learning checkpoints |
| Session Management | Maintains student attempt state |
| Database | Stores persistent practice information |

## 7. Challenge Structure

RootQuest organizes the learning experience around structured security challenges.

The general learning workflow includes:

1. Initializing a virtual workspace.
2. Reviewing the simulated Linux environment.
3. Examining security policies and access permissions.
4. Completing educational checkpoints.
5. Validating challenge progress.
6. Reviewing the simulated completion state.

Challenge-specific solutions and validation conditions are intentionally excluded from this documentation.

## 8. Interactive Linux Workspace

The RootQuest interface provides a simulated terminal designed to resemble a Linux command-line environment.

The virtual workspace represents concepts including:

- Filesystem navigation.
- File and directory information.
- User home directories.
- File ownership.
- Access permissions.
- User identity.
- Administrative workspace states.
- Challenge progress.

The terminal processes supported simulation interactions within the boundaries of the application.

It is not a general-purpose system shell and does not grant administrative access to the physical host.

## 9. Challenge Evaluation

Student progress is evaluated through application-controlled checkpoints.

The evaluation process may include:

- Reviewing the current challenge state.
- Checking completed learning objectives.
- Validating required checkpoints.
- Recording challenge progress.
- Registering successful completion.

The backend is responsible for maintaining and evaluating the authoritative challenge state.

## 10. Session Lifecycle and Data Persistence

RootQuest supports persistent practice sessions.

A typical session lifecycle consists of the following stages:

```mermaid
flowchart LR
    A[Start Lab] --> B[Initialize Workspace]
    B --> C[Active Session]
    C --> D[Challenge Checkpoints]
    D --> E[Validation]
    E --> F[Completion]
```

Session persistence allows the platform to associate practice activity with individual student attempts and restore supported workspace information.

## 11. How to Access

1. Start the Cyber Range platform.
2. Sign in using a Student account.
3. Select **Practice Labs** from the navigation menu.
4. Open the **Linux Security** category.
5. Select **RootQuest**.
6. Start or continue the practice session.

### Category URL

```text
http://localhost:5173/practice-labs/categories/linux-security
```

### Lab URL

```text
http://localhost:5173/practice-labs/linux-security/rootquest
```

Replace `localhost` with the appropriate server address when accessing the platform through a local network deployment.

## 12. Technical Implementation

### Technology Stack

| Technology | Purpose |
|---|---|
| React | Interactive frontend |
| TypeScript | Frontend application logic |
| Java 21 | Backend application logic |
| Spring Boot | Backend services |
| REST API | Frontend-backend communication |
| PostgreSQL | Persistent data storage |
| JWT | Authentication and access control |

### Frontend Source Location

```text
frontend/src/features/practice-labs/rootquest/
```

### Security Boundaries

RootQuest is designed for controlled educational use.

The virtual Linux workspace must remain independent of the actual host filesystem, operating system accounts, and administrative privileges.

Students interact with simulated application resources rather than external systems.

### Limitations

- The environment represents selected Linux security concepts.
- The simulated terminal does not implement every Linux command or operating system capability.
- Challenge completion does not demonstrate unrestricted administrative access to a real Linux system.
- The lab complements, rather than replaces, supervised Linux system administration training.

## 13. Conclusion

RootQuest provides an interactive environment for learning Linux security fundamentals, access control, filesystem permissions, and privilege management.

Through a structured virtual workspace and checkpoint-based evaluation, the lab helps students develop a practical understanding of Linux security within the Cyber Range platform.

---

[Back to Practice Labs Documentation](./README.md)
