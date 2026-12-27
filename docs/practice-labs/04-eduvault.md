# EduVault — Database Security Practice Lab

## 1. Overview

EduVault is an interactive database security practice lab developed as part of the Cyber Range platform.

The lab introduces students to database security fundamentals, application-level data protection, access control, and security risks associated with improper database interactions.

Through a simulated educational information system, students develop their understanding of database vulnerabilities and appropriate defensive measures.

## 2. Lab Information

| Property | Description |
|---|---|
| Lab Name | EduVault |
| Category | Database Security |
| Environment | Simulated Educational Information System |
| Training Format | Interactive Security Challenge |
| Target Audience | Cybersecurity Students |
| Execution Mode | Web-based |
| External Target | Not Required |
| Platform | Cyber Range |

## 3. Scenario Background

Educational institutions frequently manage sensitive information, including student profiles, academic records, and institutional data.

EduVault represents a fictional educational information system designed to demonstrate the importance of protecting these resources.

Students are introduced to security weaknesses that may arise when applications fail to properly validate input, enforce authorization, or protect database operations.

The objective is to develop an understanding of database security risks and the importance of secure application development.

All educational records within the lab are simulated.

## 4. Learning Objectives

After completing EduVault, students should be able to:

- Understand fundamental relational database concepts.
- Recognize common database security risks.
- Explain the relationship between web applications and databases.
- Understand the importance of input validation.
- Explain the security implications of SQL injection vulnerabilities.
- Understand database authentication and authorization.
- Identify appropriate data protection measures.
- Explain the importance of parameterized queries.
- Apply the principle of least privilege to database access.

## 5. Prerequisite Knowledge

Students are recommended to have basic knowledge of:

- Relational databases.
- Structured Query Language (SQL).
- Database tables and relationships.
- Web application architecture.
- HTTP request and response concepts.
- Authentication and authorization.
- Fundamental information security principles.

## 6. Lab Architecture

```mermaid
flowchart TD
    A[Student] --> B[EduVault Web Interface]
    B --> C[Simulated Educational System]
    C --> D[Practice Lab Backend]
    D --> E[Virtual Educational Resources]
    D --> F[Challenge Evaluation]
    D --> G[Practice Data Management]
    G --> H[(PostgreSQL Database)]
    F --> I[Progress and Completion]
    I --> B
```

EduVault separates the educational simulation from the Cyber Range platform's operational database resources.

### Architecture Components

| Component | Responsibility |
|---|---|
| Web Interface | Provides the interactive learning workspace |
| Educational System | Represents the fictional academic application |
| Simulated Resources | Provide controlled educational data |
| Backend Services | Process supported application interactions |
| Challenge Evaluation | Evaluates learning objectives |
| Database | Stores platform practice information |

## 7. Security Concepts

EduVault introduces several important database security concepts.

### 7.1. Database Confidentiality

Confidentiality ensures that sensitive information is accessible only to authorized users.

Educational information systems must protect personal records and academic information from unauthorized disclosure.

### 7.2. Database Integrity

Database integrity ensures that information remains accurate, consistent, and protected against unauthorized modification.

### 7.3. SQL Injection Awareness

SQL injection is a vulnerability that occurs when an application improperly separates user-controlled input from database query instructions.

EduVault demonstrates the security significance of this vulnerability within a controlled educational context.

### 7.4. Authentication and Authorization

Authentication establishes a user's identity, while authorization determines which resources and operations that user is permitted to access.

Both mechanisms are essential for protecting database-backed applications.

### 7.5. Principle of Least Privilege

Applications and database accounts should receive only the permissions necessary to perform their intended responsibilities.

Restricting unnecessary privileges reduces the potential impact of security failures.

## 8. Interactive Learning Workflow

Students interact with the EduVault environment through a structured educational workflow.

```mermaid
flowchart TD
    A[Start Investigation] --> B[Review Application Context]
    B --> C[Examine Simulated Resources]
    C --> D[Analyze Security Properties]
    D --> E[Complete Learning Objectives]
    E --> F[Validate Progress]
    F --> G[Review Completion]
```

The learning process emphasizes understanding security weaknesses, evaluating their consequences, and identifying appropriate defensive controls.

Challenge solutions, validation conditions, and flags are intentionally excluded from this documentation.

## 9. Defensive Security Recommendations

EduVault reinforces the following secure development practices:

| Security Control | Purpose |
|---|---|
| Parameterized Queries | Maintain separation between SQL instructions and input data |
| Input Validation | Enforce expected input formats and constraints |
| Access Control | Restrict access to authorized resources |
| Least Privilege | Limit unnecessary database permissions |
| Secure Error Handling | Prevent unnecessary disclosure of internal information |
| Audit Logging | Support accountability and security monitoring |
| Data Protection | Protect sensitive information during storage and transmission |

These controls should be applied together as part of a defense-in-depth strategy.

## 10. Challenge Evaluation

The Cyber Range platform evaluates student activity according to the learning objectives and completion conditions defined for EduVault.

The evaluation process supports:

- Recording student practice activity.
- Evaluating challenge submissions.
- Maintaining practice progress.
- Registering successful completion.

The backend maintains authoritative evaluation information independently of the frontend presentation.

## 11. How to Access

1. Start the Cyber Range platform.
2. Sign in using a Student account.
3. Select **Practice Labs** from the navigation menu.
4. Open the **Database Security** category.
5. Select **EduVault**.
6. Start or continue the practice lab.

### Category URL

```text
http://localhost:5173/practice-labs/categories/database-security
```

For local network deployments, replace `localhost` with the appropriate server address.

## 12. Technical Implementation

### Technology Stack

| Technology | Purpose |
|---|---|
| React | Interactive frontend interface |
| TypeScript | Frontend application logic |
| Java 21 | Backend application logic |
| Spring Boot | Application services |
| REST API | Frontend-backend communication |
| PostgreSQL | Persistent data storage |
| JWT | Authentication and access control |

### Frontend Source Location

```text
frontend/src/features/practice-labs/eduvault/
```

### Security Boundaries

EduVault is designed as a controlled educational simulation.

The lab uses fictional educational resources and does not require access to real institutional databases or external systems.

The simulation must remain isolated from sensitive Cyber Range platform resources.

### Limitations

- The environment represents selected database security concepts.
- The simulated educational system does not represent a complete production academic management system.
- Challenge completion measures performance within predefined educational objectives.
- Real-world database security requires additional assessment, monitoring, and secure configuration.

## 13. Conclusion

EduVault provides an interactive approach to learning database security through a fictional educational information system.

By combining structured challenges with database security concepts, the lab helps students understand application-level security risks, sensitive data protection, and secure database development practices.

EduVault contributes to the Cyber Range platform's objective of connecting theoretical cybersecurity knowledge with controlled practical learning experiences.

---

[Back to Practice Labs Documentation](./README.md)
