# Cyber Range - Practice Labs Documentation

> Interactive Cybersecurity Education, Practical Training and Skill Assessment

## 1. Overview

Practice Labs is an independent educational module of the Cyber Range platform, designed to help students develop cybersecurity knowledge and practical skills through structured interactive exercises.

The module combines theoretical cybersecurity concepts with simulated environments, scenario-based learning, Capture The Flag (CTF) challenges, and backend-controlled evaluation mechanisms.

The current platform includes eight published Practice Labs distributed across seven cybersecurity categories.

Each lab provides a dedicated educational scenario, learning objectives, interactive workspace, and challenge completion mechanism.

---

## 2. Practice Labs Catalog

| No. | Practice Lab | Category | Primary Learning Focus | Documentation |
|---:|---|---|---|---|
| 01 | TechStore | Web Security | Web application security and input validation | [View Documentation](./01-techstore.md) |
| 02 | NetWatch | Network Security | Network traffic and security evidence analysis | [View Documentation](./02-netwatch.md) |
| 03 | RootQuest | Linux Security | Linux permissions and privilege management | [View Documentation](./03-rootquest.md) |
| 04 | EduVault | Database Security | Database protection and access control | [View Documentation](./04-eduvault.md) |
| 05 | WinWall | Windows Security | Windows Firewall and defensive configuration | [View Documentation](./05-winwall.md) |
| 06 | AESVault | Cryptography | AES-128 symmetric encryption | [View Documentation](./06-aesvault.md) |
| 07 | TLSVault | Cryptography | HTTPS, TLS, RSA, AES-GCM and digital certificates | [View Documentation](./07-tlsvault.md) |
| 08 | OSIVault | Security Fundamentals | Integrated seven-layer OSI investigation | [View Documentation](./08-osivault.md) |

---

## 3. Cybersecurity Categories

```mermaid
flowchart TD
    A[Cyber Range Practice Labs]

    A --> B[Web Security]
    A --> C[Network Security]
    A --> D[Linux Security]
    A --> E[Database Security]
    A --> F[Windows Security]
    A --> G[Cryptography]
    A --> H[Security Fundamentals]

    B --> B1[TechStore]
    C --> C1[NetWatch]
    D --> D1[RootQuest]
    E --> E1[EduVault]
    F --> F1[WinWall]

    G --> G1[AESVault]
    G --> G2[TLSVault]

    H --> H1[OSIVault]
```

| Category | Published Labs |
|---|---:|
| Web Security | 1 |
| Network Security | 1 |
| Linux Security | 1 |
| Database Security | 1 |
| Windows Security | 1 |
| Cryptography | 2 |
| Security Fundamentals | 1 |
| **Total** | **8** |

---

## 4. Practice Lab Descriptions

### 4.1. TechStore

**Category:** Web Security

TechStore introduces web application security through a fictional commercial application.

Students explore application security properties, input validation, and the importance of protecting web-based information systems.

#### Learning Focus

- Web application architecture.
- HTTP communication.
- Input validation.
- Application security awareness.
- Secure development principles.

[Read TechStore Documentation](./01-techstore.md)

### 4.2. NetWatch

**Category:** Network Security

NetWatch introduces network security investigation through simulated network observations and communication evidence.

Students develop skills in interpreting network information and recognizing security-related anomalies.

#### Learning Focus

- TCP/IP networking.
- Network communication analysis.
- Network protocols.
- Security evidence interpretation.
- Network security monitoring.

[Read NetWatch Documentation](./02-netwatch.md)

### 4.3. RootQuest

**Category:** Linux Security

RootQuest provides a simulated Linux workspace for learning filesystem organization, user identities, access permissions, and administrative security concepts.

#### Learning Focus

- Linux filesystem hierarchy.
- Users and groups.
- File ownership.
- Access permissions.
- Privilege management.
- Principle of least privilege.

[Read RootQuest Documentation](./03-rootquest.md)

### 4.4. EduVault

**Category:** Database Security

EduVault represents a fictional educational information system designed to demonstrate database security, sensitive data protection, and secure application development.

#### Learning Focus

- Relational database security.
- Data confidentiality.
- Data integrity.
- Database access control.
- SQL injection awareness.
- Secure database interactions.

The lab includes 16 virtual tables, 543 synthetic records, three missions, and educational remediation activities.

[Read EduVault Documentation](./04-eduvault.md)

### 4.5. WinWall - Windows Firewall Challenge

**Category:** Windows Security

WinWall provides an interactive simulated Windows Firewall workspace.

Students review firewall profiles, evaluate existing inbound rules, and apply defensive network access controls according to predefined challenge requirements.

#### Learning Focus

- Windows Firewall.
- Domain, Private and Public profiles.
- Inbound firewall rules.
- Network access control.
- Defensive configuration.

| Property | Value |
|---|---|
| Difficulty | BEGINNER |
| Estimated Duration | 10 minutes |
| Maximum Score | 100 points |
| Challenge Objectives | 4 |

[Read WinWall Documentation](./05-winwall.md)

### 4.6. AESVault - The Encrypted Secret

**Category:** Cryptography

AESVault introduces symmetric cryptography through an encrypted educational archive recovery scenario.

The lab combines cryptographic resource analysis, AES-128 encryption concepts, data representation, and controlled message recovery.

#### Learning Focus

- AES-128.
- Cipher Block Chaining.
- PKCS#7 padding.
- Initialization vectors.
- Base64 and hexadecimal encoding.
- Cryptographic key management.

| Property | Value |
|---|---|
| Difficulty | BEGINNER |
| Estimated Duration | 15 minutes |
| Maximum Score | 100 points |
| Challenge Objectives | 5 |
| Dynamic Challenge | Supported |

[Read AESVault Documentation](./06-aesvault.md)

### 4.7. TLSVault - The Broken Handshake

**Category:** Cryptography

TLSVault combines multiple cryptographic concepts within three sequential secure communication missions.

The lab introduces HTTPS and TLS analysis, educational RSA calculations, AES-GCM authenticated encryption, SHA-256 integrity verification, and certificate policy evaluation.

#### Learning Focus

- HTTPS and TLS.
- RSA asymmetric cryptography.
- AES-GCM authenticated encryption.
- SHA-256 hashing.
- Digital certificates.
- Certificate trust.
- Secure communication policies.

| Property | Value |
|---|---|
| Difficulty | INTERMEDIATE |
| Estimated Duration | 30 minutes |
| Maximum Score | 100 points |
| Total Missions | 3 |
| Mission Keys | 3 |
| Total Hints | 9 |
| Dynamic Dataset | Supported |

[Read TLSVault Documentation](./07-tlsvault.md)

### 4.8. OSIVault - The Last Signal

**Category:** Security Fundamentals

OSIVault is an advanced educational investigation based on the seven layers of the OSI reference model.

The lab connects network evidence, verified artifacts, Layer Keys, and sequential missions into a continuous fictional network recovery operation.

After completing the seven-layer investigation, students unlock the Final Vault.

#### Learning Focus

- Physical-layer communication.
- Data link communication.
- Logical addressing and routing.
- Transport-layer communication.
- Session management.
- Data representation and transformation.
- Application-layer communication.
- Cross-layer evidence correlation.

| Property | Value |
|---|---|
| Difficulty | ADVANCED |
| Estimated Duration | 150 minutes |
| Maximum Score | 1,000 points |
| Total OSI Layers | 7 |
| Total Layer Missions | 21 |
| Final Vault Phases | 3 |
| Total Layer Keys | 7 |
| Total Hints | 72 |
| Dynamic Dataset | Supported |
| Time Limit | Disabled |

[Read OSIVault Documentation](./08-osivault.md)

---

## 5. Recommended Learning Roadmap

The Practice Labs catalog supports progressive cybersecurity learning.

Students are encouraged to develop foundational knowledge before progressing to more complex investigations.

```mermaid
flowchart TD
    A[Cybersecurity Fundamentals]

    A --> B[TechStore]
    A --> C[NetWatch]
    A --> D[RootQuest]
    A --> E[EduVault]
    A --> F[WinWall]
    A --> G[AESVault]

    G --> H[TLSVault]

    B --> I[Integrated Security Knowledge]
    C --> I
    D --> I
    E --> I
    F --> I
    H --> I

    I --> J[OSIVault]
    J --> K[Advanced Cybersecurity Training]
```

### Foundational Learning

- Understand web application security.
- Develop networking knowledge.
- Understand operating system permissions.
- Review database protection concepts.
- Learn defensive firewall configuration.
- Understand fundamental cryptography.

### Intermediate Learning

- Combine symmetric and asymmetric cryptography.
- Evaluate secure communication protocols.
- Understand message integrity and certificate trust.

### Advanced Learning

- Correlate information across multiple communication layers.
- Complete extended investigations.
- Interpret and reconstruct synthetic technical evidence.
- Document investigation results.

The recommended roadmap is educational guidance rather than a mandatory access restriction between separate Practice Labs.

---

## 6. Practice Labs Architecture

The Practice Labs module uses a shared application architecture with dedicated challenge implementations.

```mermaid
flowchart TD
    A[Student] --> B[React Frontend]

    B --> C[Practice Labs Catalog]
    C --> D[Lab Detail Page]
    D --> E[Dedicated Practice Workspace]

    E --> F[REST API]
    F --> G[Spring Boot Backend]

    G --> H[Practice Lab Management]
    G --> I[Challenge Evaluation]
    G --> J[Attempt Management]
    G --> K[Scoring and Progress]

    H --> L[(PostgreSQL)]
    J --> L
    K --> L
```

### Shared Components

| Component | Responsibility |
|---|---|
| Practice Labs Catalog | Organizes available educational labs |
| Lab Detail Page | Presents objectives and lab information |
| Dedicated Workspace | Provides lab-specific learning activities |
| Challenge Engine | Evaluates supported challenge interactions |
| Attempt Management | Maintains individual practice attempts |
| Scoring System | Records student assessment results |
| Progress Management | Tracks individual learning progress |
| Authentication | Associates protected interactions with platform users |
| PostgreSQL | Stores persistent practice information |

Individual labs implement different educational workspaces according to their specific requirements.

---

## 7. Scoring and Assessment

The Practice Labs module supports multiple assessment approaches.

### Flag-Based Scoring

A successful challenge flag submission determines the awarded score.

Examples:

- WinWall.
- AESVault.

### Mission-Based Scoring

Students receive scores for completing individual missions.

Examples:

- EduVault.
- TLSVault.

### Hint-Adjusted Scoring

Optional educational hints reduce the available score according to the corresponding lab's scoring policy.

Examples:

- TLSVault.
- OSIVault.

TLSVault uses fixed-point hint penalties, while OSIVault uses percentage-based hint penalties.

### Assessment Principles

- Challenge results are evaluated by the backend.
- Scores are associated with individual practice attempts.
- Student progress is maintained through the shared persistence architecture.
- Scoring policies depend on the corresponding lab.
- Lab completion does not independently represent professional cybersecurity certification.

Raw scores should be interpreted according to each lab's assessment design and maximum score.

---

## 8. Practice Attempt Lifecycle

The general practice lifecycle is illustrated below.

```mermaid
flowchart TD
    A[Select Practice Lab] --> B[Review Lab Information]
    B --> C[Initialize Practice Attempt]
    C --> D[Enter Learning Workspace]
    D --> E[Complete Learning Activities]
    E --> F[Submit Challenge Results]
    F --> G[Backend Evaluation]

    G --> H{Requirements Satisfied?}

    H -->|No| D
    H -->|Yes| I[Record Completion]
    I --> J[Update Student Progress]
    J --> K[Review Results]
```

Session initialization, restoration, reset, and completion behavior may differ between individual labs.

The dedicated documentation describes the corresponding lab-specific functionality.

---

## 9. Database Architecture

The Practice Labs module uses shared PostgreSQL database resources.

| Table | Responsibility |
|---|---|
| `practice_categories` | Stores cybersecurity categories |
| `practice_labs` | Stores lab definitions and configurations |
| `practice_lab_attempts` | Stores individual student attempts |
| `practice_lab_progress` | Stores aggregated student progress |

### Conceptual Entity Relationships

```mermaid
erDiagram
    PRACTICE_CATEGORIES ||--o{ PRACTICE_LABS : contains
    PRACTICE_LABS ||--o{ PRACTICE_LAB_ATTEMPTS : supports
    PRACTICE_LABS ||--o{ PRACTICE_LAB_PROGRESS : tracks
    USERS ||--o{ PRACTICE_LAB_ATTEMPTS : performs
    USERS ||--o{ PRACTICE_LAB_PROGRESS : maintains
```

Structured configuration and challenge result information can be maintained using PostgreSQL JSONB fields.

The diagram represents conceptual relationships rather than a complete physical database schema.

---

## 10. Technology Stack

| Technology | Application |
|---|---|
| Java 21 | Backend application development |
| Spring Boot | REST API and educational challenge services |
| Spring Security | Authentication and authorization |
| React | Interactive educational interfaces |
| TypeScript | Frontend application logic |
| Vite | Frontend development and production builds |
| PostgreSQL | Persistent data storage |
| JSONB | Structured challenge information |
| JWT | Platform authentication |
| Mermaid | Technical documentation diagrams |
| Markdown | Project documentation |
| Git and GitHub | Source code version control |

---

## 11. Security and Educational Boundaries

Practice Labs are designed for controlled cybersecurity education.

The individual lab documentation describes the intended simulation boundaries and educational resources.

The module emphasizes:

- Authorized educational activity.
- Synthetic training information.
- Student-associated practice attempts.
- Backend-controlled challenge evaluation.
- Defensive security principles.
- Responsible cybersecurity learning.

Simulated configurations and educational challenge artifacts must remain independent of operational platform credentials and external production environments.

Challenge answers, flags, private recovery values, and complete solutions are intentionally excluded from public documentation.

---

## 12. Accessing Practice Labs

### Requirements

- A running Cyber Range backend.
- A running Cyber Range frontend.
- An authorized student account.
- An active Practice Labs category.
- A published Practice Lab.

### Access Procedure

1. Open the Cyber Range application.
2. Sign in using a STUDENT account.
3. Select Practice Labs from the sidebar.
4. Choose a cybersecurity category.
5. Select a published lab.
6. Review its description and learning objectives.
7. Start or continue the supported practice session.

### Local Application URL

```text
http://localhost:5173
```

### Practice Labs URL

```text
http://localhost:5173/practice-labs
```

For local network deployments, replace `localhost` with the configured server address.

Browser-side cryptographic features may require a secure context. HTTPS deployment is recommended when remote browser capabilities require it.

---

## 13. Documentation Structure

```text
docs/
└── practice-labs/
    ├── README.md
    ├── 01-techstore.md
    ├── 02-netwatch.md
    ├── 03-rootquest.md
    ├── 04-eduvault.md
    ├── 05-winwall.md
    ├── 06-aesvault.md
    ├── 07-tlsvault.md
    └── 08-osivault.md
```

Each document describes:

- Lab overview.
- Educational scenario.
- Learning objectives.
- Prerequisite knowledge.
- Lab architecture.
- Challenge structure.
- Interactive workspace.
- Assessment mechanisms.
- Technical implementation.
- Security boundaries.
- Current limitations.

Additional sections are included where required by the complexity of an individual lab.

---

## 14. Implementation and Verification Status

| Component | Status |
|---|---|
| Cybersecurity Categories | 7 active categories |
| Published Practice Labs | 8 |
| Practice Labs Catalog | Implemented |
| Dedicated Learning Workspaces | Implemented |
| Backend Challenge Evaluation | Implemented |
| Practice Attempt Architecture | Implemented |
| Student Progress Tracking | Implemented |
| Individual Lab Documentation | Available |
| Comprehensive E2E Acceptance | Pending |
| Full Security Regression Acceptance | Pending |

The documented implementation status reflects the reported project development checkpoints.

Successful compilation, application startup, and database publication do not independently establish complete runtime, security, or end-to-end acceptance.

---

## 15. Future Development

Potential future improvements include:

- Additional cybersecurity categories.
- Expanded educational scenarios.
- Adaptive challenge difficulty.
- Additional dynamic training datasets.
- Instructor-oriented learning analytics.
- Detailed competency assessment.
- Enhanced investigation reporting.
- Automated end-to-end regression testing.
- Improved session recovery verification.
- Additional accessibility improvements.
- Expanded secure remote deployment support.

---

## Conclusion

The Practice Labs module provides a structured cybersecurity learning environment that combines theoretical knowledge with interactive educational activities.

Through eight published labs covering seven cybersecurity categories, the Cyber Range platform supports learning across web security, network security, operating system security, database security, cryptography, and networking fundamentals.

The module contributes to the platform's broader objective of supporting cybersecurity education, practical training, and skill assessment through controlled and reproducible learning experiences.

---

[Back to Project README](../../README.md)
