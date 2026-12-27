# OSIVault - The Last Signal

> Cyber Range | Practice Labs | Security Fundamentals

> Operation Last Signal — Beyond the Seven Layers

## 1. Overview

OSIVault is an advanced cybersecurity practice lab designed around the seven layers of the Open Systems Interconnection (OSI) reference model.

The lab combines network investigation, digital evidence analysis, protocol interpretation, information reconstruction, and Capture The Flag (CTF) concepts within a connected educational simulation.

Unlike conventional exercises that introduce each OSI layer independently, OSIVault organizes all seven layers into a continuous investigation.

Students must complete three missions at each layer, recover verified artifacts, obtain Layer Keys, and progress through the network recovery operation.

The recovered information from one layer contributes to the investigation at subsequent layers.

After completing all 21 layer missions, students unlock the Final Vault, which requires cross-layer evidence correlation, information reconstruction, and final challenge authorization.

OSIVault represents a comprehensive learning experience that connects theoretical networking knowledge with structured practical investigation.

---

## 2. Lab Information

| Property | Description |
|---|---|
| Lab Name | OSIVault - The Last Signal |
| Subtitle | Beyond the Seven Layers |
| Lab Slug | `osivault` |
| Category | Security Fundamentals |
| Difficulty | ADVANCED |
| Estimated Duration | 150 minutes |
| Recommended Duration | 90–180 minutes |
| Maximum Score | 1,000 points |
| Lab Type | SIMULATION |
| Workspace Type | OSIVAULT |
| Workspace Version | 1 |
| Dataset Version | 1 |
| Operation Name | Operation Last Signal |
| Fictional Organization | AETHER Research Corporation |
| Research Station | NEXUS-07 |
| Story Year | 2048 |
| Total OSI Layers | 7 |
| Total Layer Missions | 21 |
| Missions per Layer | 3 |
| Total Layer Keys | 7 |
| Final Vault Phases | 3 |
| Total Scored Activities | 24 |
| Total Final Flags | 1 |
| Total Hints | 72 |
| Dynamic Dataset | Supported |
| Sequential Progression | Supported |
| Session Persistence | Supported |
| Session Resume | Supported |
| Session Reset | Supported |
| Time Limit | Disabled |
| Scoring Mode | HINT_ADJUSTED |
| Workspace Theme | NETWORK_RECOVERY |
| Write-up | Supported |
| Publication Status | PUBLISHED |

---

## 3. Scenario Background

### Operation Last Signal

The year is 2048.

AETHER Research Corporation operates NEXUS-07, a fictional research station responsible for advanced communication and information processing.

A critical communication disruption has affected the station's network environment.

Important transmission information has become fragmented across multiple communication layers, preventing the complete reconstruction of the original message.

The remaining information is distributed among synthetic signal records, network frames, communication observations, session information, encoded resources, and application-layer evidence.

A structured recovery operation named Operation Last Signal has been initiated.

The objective is to investigate the communication environment, recover verified information from all seven OSI layers, and reconstruct the final transmission.

Each recovered layer artifact contributes to the next stage of the investigation.

The final recovery operation can only be completed after the required information from all seven layers has been collected and validated.

### Student Role

The student assumes the role of a Network Recovery Analyst responsible for:

- Investigating the communication disruption.
- Reviewing synthetic network evidence.
- Understanding communication behavior across OSI layers.
- Recovering relevant information from each layer.
- Validating recovered artifacts.
- Collecting Layer Keys.
- Correlating cross-layer evidence.
- Reconstructing the final educational message.
- Completing the Final Vault.
- Preparing an investigation write-up.

The entire scenario takes place within a fictional educational environment.

---

## 4. Learning Objectives

After completing OSIVault, students should be able to:

- Explain the seven layers of the OSI reference model.
- Understand the responsibilities of each communication layer.
- Distinguish physical, logical, and application-level communication properties.
- Understand the relationship between network protocols and data representation.
- Interpret synthetic network evidence.
- Analyze communication information across multiple layers.
- Understand the relationship between frames, packets, segments, and application data.
- Explain the importance of communication session management.
- Distinguish encoding, compression, encryption, and hashing.
- Understand the role of application-layer protocols.
- Correlate evidence collected from different communication layers.
- Reconstruct information through a structured investigation.
- Apply systematic analytical reasoning.
- Maintain investigation progress across multiple missions.
- Document technical findings through a structured write-up.

### Educational Approach

OSIVault combines several learning approaches.

| Learning Approach | Purpose |
|---|---|
| Scenario-Based Learning | Provides a continuous fictional investigation |
| Problem-Based Learning | Encourages analytical reasoning |
| Evidence-Based Investigation | Requires conclusions supported by available resources |
| Sequential Learning | Connects knowledge between communication layers |
| Gamification | Uses mission progression, keys, scores and rewards |
| Progressive Guidance | Provides optional hints with scoring adjustments |
| Reflective Learning | Supports final investigation documentation |

---

## 5. Prerequisite Knowledge

OSIVault is designed for advanced cybersecurity students.

Recommended prerequisite knowledge includes:

- Networking fundamentals.
- TCP/IP architecture.
- The OSI reference model.
- Binary and hexadecimal representation.
- Ethernet communication.
- MAC and IP addresses.
- Routing fundamentals.
- TCP and UDP protocols.
- Communication session concepts.
- Data encoding.
- Cryptographic fundamentals.
- Application-layer protocols.
- Basic security incident investigation.

### Recommended Previous Practice Labs

| Practice Lab | Relevant Knowledge |
|---|---|
| [TechStore](./01-techstore.md) | HTTP and application-layer investigation |
| [NetWatch](./02-netwatch.md) | Network evidence and traffic analysis |
| [AESVault](./06-aesvault.md) | Symmetric encryption and data representation |
| [TLSVault](./07-tlsvault.md) | Secure communication and integrity verification |

Completing these labs is recommended but is not presented as a mandatory platform-enforced prerequisite.

---

## 6. OSI Reference Model

The OSI reference model divides network communication into seven conceptual layers.

Each layer represents a different set of communication responsibilities.

```mermaid
flowchart TD
    L7[Layer 7 - Application]
    L6[Layer 6 - Presentation]
    L5[Layer 5 - Session]
    L4[Layer 4 - Transport]
    L3[Layer 3 - Network]
    L2[Layer 2 - Data Link]
    L1[Layer 1 - Physical]

    L7 <--> L6
    L6 <--> L5
    L5 <--> L4
    L4 <--> L3
    L3 <--> L2
    L2 <--> L1
```

### OSI Layer Responsibilities

| Layer | Name | Primary Responsibility |
|---:|---|---|
| 7 | Application | Network services used by applications |
| 6 | Presentation | Data representation and transformation |
| 5 | Session | Communication session coordination |
| 4 | Transport | End-to-end data transport |
| 3 | Network | Logical addressing and routing |
| 2 | Data Link | Local network communication and framing |
| 1 | Physical | Transmission of signals and bits |

### Protocol Data Units

| Layer | Common Data Representation |
|---|---|
| Application | Data |
| Presentation | Data |
| Session | Data |
| Transport | TCP segments or UDP datagrams |
| Network | Packets |
| Data Link | Frames |
| Physical | Bits and signals |

These representations provide a conceptual foundation for understanding network communication.

Modern networking protocols do not always map exclusively to a single OSI layer.

OSIVault uses the reference model as an educational framework rather than claiming to reproduce every behavior of real networking systems.

---

## 7. Lab Architecture

OSIVault is integrated into the independent Practice Labs module of the Cyber Range platform.

The architecture combines an interactive investigation workspace with backend-controlled mission progression, dynamic dataset generation, artifact validation, persistent session management, and scoring.

```mermaid
flowchart TD
    A[Student] --> B[OSIVault Workspace]

    B --> C[Mission Navigator]
    B --> D[Investigation Workstation]
    B --> E[OSI Escape Room]
    B --> F[Hint System]
    B --> G[Progress Dashboard]

    D --> H[Layer Evidence]
    E --> I[Mission Submissions]

    J[Dataset Generator] --> K[Attempt-Specific Dataset]
    K --> H

    I --> L[Backend Mission Validation]
    L --> M[Artifact Validation]
    L --> N[Mission Progression]

    M --> O[Recovered Artifacts]
    N --> P[Layer Keys]

    O --> Q[Final Vault]
    P --> Q

    Q --> R[Final Flag Validation]
    R --> S[Final Debrief]

    F --> T[Hint and Scoring Engine]
    N --> T

    T --> U[Session Management]
    U --> V[(PostgreSQL)]
```

### Architectural Components

| Component | Responsibility |
|---|---|
| React Frontend | Interactive investigation workspace |
| Spring Boot Backend | Challenge orchestration and evaluation |
| Dataset Generator | Produces attempt-specific educational information |
| Mission Engine | Controls sequential mission progression |
| Mission Validator | Evaluates student submissions |
| Artifact Validation | Maintains verified recovery information |
| Layer Key Management | Represents completed OSI layers |
| Final Vault | Evaluates cross-layer recovery objectives |
| Hint Engine | Provides progressive educational guidance |
| Scoring Engine | Calculates hint-adjusted mission scores |
| Session Management | Maintains persistent practice attempts |
| PostgreSQL | Stores practice attempts and aggregated progress |
| REST API | Frontend-backend communication |

The architecture operates at the application simulation level.

A separate Docker laboratory, physical networking equipment, live network access, or an unrestricted operating system shell is not required.

---

## 8. Challenge Structure

OSIVault consists of seven OSI chapters followed by a Final Vault.

Each OSI chapter contains three missions.

### Overall Challenge Structure

| Chapter | Title | Missions | Maximum Score |
|---|---|---:|---:|
| Layer 1 | Echoes in the Noise | 3 | 100 |
| Layer 2 | The Shattered Frames | 3 | 100 |
| Layer 3 | The Lost Route | 3 | 100 |
| Layer 4 | Fragments of a Conversation | 3 | 100 |
| Layer 5 | The Forgotten Connection | 3 | 100 |
| Layer 6 | Behind the Cipher | 3 | 100 |
| Layer 7 | The Last Transmission | 3 | 100 |
| Final Vault | Beyond the Seven Layers | 3 phases | 300 |
| **Total** | | **24 scored activities** | **1,000** |

### Standard Layer Structure

Every OSI layer follows a three-stage educational structure.

| Mission Type | Purpose | Maximum Score |
|---|---|---:|
| Investigation | Review and identify relevant information | 20 |
| Analysis | Interpret evidence and communication properties | 30 |
| Reconstruction | Recover and validate required information | 50 |
| **Layer Total** | | **100** |

```mermaid
flowchart LR
    A[Layer Evidence] --> B[Investigation]
    B --> C[Analysis]
    C --> D[Reconstruction]
    D --> E[Verified Artifact]
    D --> F[Layer Key]
    E --> G[Next Layer]
    F --> G
```

The three-stage structure encourages students to investigate available evidence before establishing conclusions.

The mission descriptions below summarize educational focus rather than reproduce exact mission questions or solutions.

---

## 9. Seven-Layer Investigation

### 9.1. Layer 1 - Echoes in the Noise

> Physical Layer

**Maximum Score:** 100 points

The first chapter introduces the physical representation of network communication.

Students investigate synthetic signal information and examine how digital information can be represented through communication signals.

#### Learning Focus

- Physical communication fundamentals.
- Binary information.
- Signal representation.
- Transmission characteristics.
- Communication disturbances.
- Recovery of digital information.

#### Mission Structure

| Activity | Maximum Score |
|---|---:|
| Physical Evidence Investigation | 20 |
| Signal Information Analysis | 30 |
| Information Reconstruction | 50 |

The chapter establishes the initial recovery context for subsequent layers.

Successful completion provides the first Layer Key and verified recovery artifact.

---

### 9.2. Layer 2 - The Shattered Frames

> Data Link Layer

**Maximum Score:** 100 points

The second chapter introduces local network communication and frame-level information.

Students examine synthetic data link evidence and investigate the relationship between local network devices and transmitted frames.

#### Learning Focus

- Ethernet communication.
- MAC addresses.
- Network frames.
- Local network delivery.
- Frame structure.
- Data link evidence correlation.

#### Mission Structure

| Activity | Maximum Score |
|---|---:|
| Frame Evidence Investigation | 20 |
| Data Link Analysis | 30 |
| Frame Information Reconstruction | 50 |

The chapter connects physical communication information with logical frame-level representation.

---

### 9.3. Layer 3 - The Lost Route

> Network Layer

**Maximum Score:** 100 points

The third chapter focuses on logical network addressing and communication paths.

Students examine synthetic network-layer information and investigate how communication is represented across interconnected networks.

#### Learning Focus

- IP addressing.
- Network packets.
- Logical communication endpoints.
- Routing fundamentals.
- Network path interpretation.
- Network-layer evidence correlation.

#### Mission Structure

| Activity | Maximum Score |
|---|---:|
| Network Evidence Investigation | 20 |
| Network Communication Analysis | 30 |
| Network Information Reconstruction | 50 |

The chapter introduces the relationship between local network delivery and communication across logical networks.

---

### 9.4. Layer 4 - Fragments of a Conversation

> Transport Layer

**Maximum Score:** 100 points

The fourth chapter introduces end-to-end transport communication.

Students investigate synthetic transport-layer observations and examine how communication information can be organized and reconstructed.

#### Learning Focus

- TCP and UDP.
- Transport-layer ports.
- Communication endpoints.
- Data segmentation.
- Communication ordering.
- Transport information reconstruction.

#### Mission Structure

| Activity | Maximum Score |
|---|---:|
| Transport Evidence Investigation | 20 |
| Transport Communication Analysis | 30 |
| Transport Information Reconstruction | 50 |

The chapter connects network-layer communication with the transport mechanisms used by applications.

---

### 9.5. Layer 5 - The Forgotten Connection

> Session Layer

**Maximum Score:** 100 points

The fifth chapter introduces communication session concepts.

Students examine synthetic session information and investigate relationships between communication activities.

#### Learning Focus

- Communication sessions.
- Session identification.
- Session continuity.
- Communication state.
- Session information correlation.
- Structured communication recovery.

#### Mission Structure

| Activity | Maximum Score |
|---|---:|
| Session Evidence Investigation | 20 |
| Session Information Analysis | 30 |
| Session Reconstruction | 50 |

The chapter emphasizes the importance of maintaining context throughout a communication process.

---

### 9.6. Layer 6 - Behind the Cipher

> Presentation Layer

**Maximum Score:** 100 points

The sixth chapter introduces data representation and transformation.

Students examine educational information artifacts and investigate how communication data can be represented in different formats.

#### Learning Focus

- Data representation.
- Character encoding.
- Binary and textual information.
- Data transformation.
- Cryptographic fundamentals.
- Information integrity.
- Authorized educational data recovery.

#### Mission Structure

| Activity | Maximum Score |
|---|---:|
| Presentation Evidence Investigation | 20 |
| Data Representation Analysis | 30 |
| Information Reconstruction | 50 |

The chapter emphasizes the distinction between encoding, encryption, hashing, and other data transformation mechanisms.

---

### 9.7. Layer 7 - The Last Transmission

> Application Layer

**Maximum Score:** 100 points

The final OSI chapter introduces application-level communication and information interpretation.

Students examine synthetic application evidence and recover information required for the final investigation.

#### Learning Focus

- Application-layer communication.
- Application protocols.
- Structured messages.
- Application information interpretation.
- Cross-layer evidence relationships.
- Final transmission recovery.

#### Mission Structure

| Activity | Maximum Score |
|---|---:|
| Application Evidence Investigation | 20 |
| Application Information Analysis | 30 |
| Application Information Reconstruction | 50 |

Successful completion of this chapter completes the seven-layer investigation.

The Final Vault becomes available when all required missions, Layer Keys, and verified artifacts have been recovered.

---

## 10. Cross-Layer Dependency Architecture

A distinguishing feature of OSIVault is its connected investigation structure.

The seven layers are not presented as unrelated exercises.

Instead, recovered information contributes to the progression of the overall investigation.

```mermaid
flowchart TD
    L1[Physical Layer] --> A1[Layer 1 Artifact]
    A1 --> L2[Data Link Layer]

    L2 --> A2[Layer 2 Artifact]
    A2 --> L3[Network Layer]

    L3 --> A3[Layer 3 Artifact]
    A3 --> L4[Transport Layer]

    L4 --> A4[Layer 4 Artifact]
    A4 --> L5[Session Layer]

    L5 --> A5[Layer 5 Artifact]
    A5 --> L6[Presentation Layer]

    L6 --> A6[Layer 6 Artifact]
    A6 --> L7[Application Layer]

    L7 --> A7[Layer 7 Artifact]
    A7 --> F[Final Vault]
```

### Verified Artifacts

A verified artifact represents educational information recovered through successful mission completion.

Artifacts contribute to:

- Maintaining investigation continuity.
- Connecting information between OSI layers.
- Supporting subsequent mission progression.
- Preserving validated recovery information.
- Supporting Final Vault evaluation.

### Layer Keys

Each completed OSI layer provides a Layer Key.

| Layer | Completion Reward |
|---|---|
| Physical | Layer Key 1 |
| Data Link | Layer Key 2 |
| Network | Layer Key 3 |
| Transport | Layer Key 4 |
| Session | Layer Key 5 |
| Presentation | Layer Key 6 |
| Application | Layer Key 7 |

Layer Keys are educational progression rewards.

They do not represent production encryption keys, authentication credentials, or operating system privileges.

The backend maintains authoritative mission completion and artifact validation information.

---

## 11. Final Vault - Beyond the Seven Layers

The Final Vault represents the concluding stage of Operation Last Signal.

It becomes available only after successful completion of the seven-layer investigation.

### Unlock Requirements

The student must recover:

- All 21 completed layer missions.
- All seven Layer Keys.
- All seven verified layer artifacts.

### Final Vault Structure

| Phase | Name | Maximum Score |
|---|---|---:|
| Phase 1 | Artifact Correlation | 75 |
| Phase 2 | Recovery Manifest | 100 |
| Phase 3 | Vault Authorization | 125 |
| **Total** | | **300** |

### Final Vault Progression

```mermaid
flowchart TD
    A[21 Missions Completed] --> D[Final Vault Unlocked]
    B[7 Layer Keys Recovered] --> D
    C[7 Artifacts Verified] --> D

    D --> E[Phase 1 - Artifact Correlation]
    E --> F[Phase 2 - Recovery Manifest]
    F --> G[Phase 3 - Vault Authorization]

    G --> H[Final Flag]
    H --> I[Final Flag Verification]
    I --> J[Challenge Completed]
    J --> K[Final Debrief]
```

### 11.1. Phase 1 - Artifact Correlation

**Maximum Score:** 75 points

The first phase evaluates the student's ability to correlate information recovered throughout the seven-layer investigation.

The phase emphasizes consistency and cross-layer integrity verification.

### 11.2. Phase 2 - Recovery Manifest

**Maximum Score:** 100 points

The second phase focuses on organizing and reconstructing recovered educational information.

Students demonstrate their understanding of the relationships between previously validated artifacts.

### 11.3. Phase 3 - Vault Authorization

**Maximum Score:** 125 points

The final phase evaluates the required educational recovery conditions.

Successful validation allows the student to obtain the final challenge flag.

Vault Authorization represents an application-controlled educational checkpoint rather than authorization to access an external system.

### 11.4. Final Flag Verification

The student must submit the final challenge flag for backend validation.

Successful flag verification completes the overall practice attempt.

The final flag does not award additional points beyond the 1,000-point mission and phase scoring model.

---

## 12. Interactive Workspace

OSIVault combines an investigation workstation with an OSI Escape Room progression model.

### Investigation Workstation

The workstation provides access to synthetic educational evidence associated with the current mission.

Its educational functions include:

- Reviewing mission information.
- Examining available evidence.
- Interpreting structured records.
- Analyzing recovered information.
- Submitting investigation findings.
- Reviewing validation feedback.

### OSI Escape Room

The Escape Room progression model represents the seven-layer recovery operation.

Students progress through the investigation by completing missions and recovering required educational artifacts.

### Functional Workspace Areas

| Workspace Area | Functionality |
|---|---|
| Operation Briefing | Introduces the NEXUS-07 recovery scenario |
| Progress Dashboard | Displays overall challenge progress |
| Layer Navigator | Presents the seven OSI chapters |
| Mission Navigator | Presents mission availability and completion |
| Investigation Workstation | Provides educational evidence |
| Artifact Collection | Represents recovered and verified information |
| Layer Key Collection | Displays completed layer rewards |
| Hint System | Provides progressive mission guidance |
| Final Vault | Supports the final recovery operation |
| Final Debrief | Presents challenge results |
| Write-up | Supports investigation documentation |
| Session Controls | Supports session initialization, resume and reset |

These functional areas describe the educational workspace rather than guarantee exact frontend component names.

---

## 13. Scoring System

OSIVault uses a hint-adjusted scoring model.

The maximum challenge score is 1,000 points.

### 13.1. Score Distribution

| Challenge Component | Maximum Score | Percentage |
|---|---:|---:|
| Physical Layer | 100 | 10% |
| Data Link Layer | 100 | 10% |
| Network Layer | 100 | 10% |
| Transport Layer | 100 | 10% |
| Session Layer | 100 | 10% |
| Presentation Layer | 100 | 10% |
| Application Layer | 100 | 10% |
| Final Vault | 300 | 30% |
| **Total** | **1,000** | **100%** |

### 13.2. Mission Scoring

Each OSI layer contains three independently scored missions.

```text
Investigation Mission  = 20 points
Analysis Mission       = 30 points
Reconstruction Mission = 50 points

Maximum Layer Score    = 100 points
```

The seven OSI layers provide a combined maximum score of 700 points.

### 13.3. Final Vault Scoring

```text
Artifact Correlation = 75 points
Recovery Manifest    = 100 points
Vault Authorization  = 125 points

Maximum Final Score  = 300 points
```

### 13.4. Overall Score

```text
Total Score = Sum of Layer Mission Scores
            + Sum of Final Vault Phase Scores

Maximum Total Score = 700 + 300
                    = 1000 points
```

The backend calculates the authoritative score according to successful mission completion and applicable hint penalties.

Incorrect submissions do not directly deduct points.

---

## 14. Progressive Hint System

OSIVault provides three optional hint levels for every layer mission and Final Vault phase.

### 14.1. Hint Distribution

| Challenge Component | Activities | Hints per Activity | Total Hints |
|---|---:|---:|---:|
| Physical Layer | 3 | 3 | 9 |
| Data Link Layer | 3 | 3 | 9 |
| Network Layer | 3 | 3 | 9 |
| Transport Layer | 3 | 3 | 9 |
| Session Layer | 3 | 3 | 9 |
| Presentation Layer | 3 | 3 | 9 |
| Application Layer | 3 | 3 | 9 |
| Final Vault | 3 | 3 | 9 |
| **Total** | **24** | | **72** |

### 14.2. Hint Levels

| Hint Level | Guidance Type | Cumulative Score Reduction |
|---|---|---:|
| Level 1 | Conceptual Guidance | 10% |
| Level 2 | Analytical Guidance | 30% |
| Level 3 | Detailed Guidance | 60% |

The hint system encourages independent investigation while providing additional support when required.

Hint penalties apply to the corresponding mission or Final Vault phase rather than the entire challenge.

### 14.3. Hint-Adjusted Score

The conceptual score calculation is:

```text
Awarded Score = Maximum Activity Score
              × (1 - Cumulative Hint Penalty)
```

The backend determines the final numerical score according to its implemented calculation and rounding rules.

### Scoring Example

For a reconstruction mission worth 50 points:

| Hint Usage | Available Score |
|---|---:|
| No Hints | 50 |
| Level 1 | 45 |
| Level 2 | 35 |
| Level 3 | 20 |

For an investigation mission worth 20 points:

| Hint Usage | Available Score |
|---|---:|
| No Hints | 20 |
| Level 1 | 18 |
| Level 2 | 14 |
| Level 3 | 8 |

The system rewards successful independent investigation while allowing students to continue learning through optional guidance.

---

## 15. Session Lifecycle and Data Persistence

OSIVault supports persistent individual practice attempts.

The session architecture is designed to maintain investigation continuity across multiple learning sessions.

### 15.1. Attempt-Specific Dataset

Each new practice attempt generates an educational dataset associated with the current investigation.

The dataset supports:

- Synthetic communication evidence.
- Layer-specific mission resources.
- Recovery information.
- Artifact validation.
- Layer Key progression.
- Final Vault evaluation.

The overall storyline and mission architecture remain consistent.

Dynamic dataset generation allows educational values to vary between attempts without changing the fundamental learning objectives.

### 15.2. Session Lifecycle

```mermaid
flowchart TD
    A[Start Practice Lab] --> B[Create Practice Attempt]
    B --> C[Generate Educational Dataset]
    C --> D[Initialize Mission Progress]

    D --> E[Seven-Layer Investigation]
    E --> F[Recover Artifacts and Layer Keys]

    F --> G{All Layer Requirements Completed?}

    G -->|No| E
    G -->|Yes| H[Unlock Final Vault]

    H --> I[Complete Final Vault Phases]
    I --> J[Final Flag Verification]
    J --> K[Complete Practice Attempt]
    K --> L[Final Debrief and Write-up]
```

The diagram describes the conceptual challenge lifecycle rather than exact backend status enumeration values.

### 15.3. Session Resume

Students can resume supported practice progress without completing the entire investigation in a single session.

Persistent session information allows the platform to maintain the documented mission progression and recovery state.

### 15.4. Session Reset

The reset mechanism allows students to restart the investigation using a new practice attempt.

Resetting the educational workspace does not modify external network resources or actual operating system configurations.

### 15.5. Revision Control

OSIVault uses session revision information to maintain consistent challenge state.

Revision validation helps prevent outdated submissions from overwriting more recent mission progress.

The backend remains responsible for validating supported state changes.

### 15.6. Time Management

OSIVault does not enforce a mandatory time limit.

The official estimated duration is 150 minutes, with a recommended learning range of approximately 90–180 minutes.

Students may complete the investigation across multiple sessions according to their learning pace.

---

## 16. Database Integration

OSIVault reuses the shared Practice Labs persistence architecture.

### Database Resources

| Table | Responsibility |
|---|---|
| `practice_categories` | Practice Lab category information |
| `practice_labs` | Lab metadata and workspace configuration |
| `practice_lab_attempts` | Individual practice attempts |
| `practice_lab_progress` | Aggregated student practice progress |

Structured challenge information is maintained through the existing practice attempt data mechanism.

The implementation does not require dedicated OSIVault-specific database tables.

### Conceptual Data Relationships

```mermaid
erDiagram
    PRACTICE_CATEGORIES ||--o{ PRACTICE_LABS : contains
    PRACTICE_LABS ||--o{ PRACTICE_LAB_ATTEMPTS : supports
    PRACTICE_LABS ||--o{ PRACTICE_LAB_PROGRESS : tracks
    USERS ||--o{ PRACTICE_LAB_ATTEMPTS : performs
    USERS ||--o{ PRACTICE_LAB_PROGRESS : maintains
```

The diagram presents the shared Practice Labs relationships rather than a complete physical database schema.

---

## 17. Final Debrief and Write-up

After completing the Final Vault and validating the final flag, students can review the investigation results.

### Final Debrief

The final debrief provides a summary of challenge performance.

The documented evaluation information includes:

- Total awarded score.
- Completed layer missions.
- Recovered Layer Keys.
- Final Vault progress.
- Overall challenge completion.

### Investigation Write-up

OSIVault supports a local investigation write-up draft.

The write-up encourages students to reflect on their investigation process and explain the relationships between recovered information.

A recommended write-up structure includes:

1. Investigation background.
2. Physical-layer findings.
3. Data link-layer findings.
4. Network-layer findings.
5. Transport-layer findings.
6. Session-layer findings.
7. Presentation-layer findings.
8. Application-layer findings.
9. Cross-layer evidence correlation.
10. Final recovery conclusions.
11. Lessons learned.

The write-up is a learning and documentation feature.

It is not independently graded by the documented backend scoring engine.

---

## 18. How to Access the Lab

### Requirements

- A running Cyber Range backend.
- A running Cyber Range frontend.
- An authenticated STUDENT account.
- An active Security Fundamentals category.
- A published OSIVault Practice Lab.
- A compatible modern web browser.

### Access Procedure

1. Open the Cyber Range application.
2. Sign in using a STUDENT account.
3. Navigate to the Practice Labs section.
4. Select the Security Fundamentals category.
5. Locate OSIVault - The Last Signal.
6. Open the lab details.
7. Start or continue the practice session.
8. Review Operation Last Signal.
9. Complete the seven-layer investigation.
10. Recover all required Layer Keys and artifacts.
11. Complete the Final Vault.
12. Submit the final challenge flag.
13. Review the final debrief.
14. Prepare an investigation write-up.

### Category URL

```text
http://localhost:5173/practice-labs/categories/security-fundamentals
```

For local network deployments, replace `localhost` with the appropriate Cyber Range server address.

---

## 19. Technical Implementation

### 19.1. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend application development |
| Spring Boot | REST API and challenge services |
| React | Interactive investigation workspace |
| TypeScript | Frontend application logic |
| PostgreSQL | Practice metadata and persistent session storage |
| JSONB | Structured challenge configuration and result data |
| JWT | Platform authentication and authorization |
| Mermaid | Technical architecture documentation |

### 19.2. Backend Source Structure

```text
src/main/java/com/cyberrange/backend/
└── practice/
    └── challenge/
        └── osivault/
```

The OSIVault backend contains functionality associated with:

- Dataset generation.
- Mission definition.
- Mission validation.
- Mission progression.
- Artifact recovery.
- Layer Key management.
- Final Vault evaluation.
- Hint management.
- Score calculation.
- Session persistence.
- Revision validation.
- Practice attempt management.
- REST API integration.

### 19.3. Frontend Source Structure

```text
frontend/src/features/practice-labs/osivault/
```

The frontend integrates the OSIVault challenge with the Practice Labs catalog, lab detail page, protected application routing, and dedicated investigation workspace.

### 19.4. Workspace Configuration

| Configuration Property | Value |
|---|---|
| workspaceType | OSIVAULT |
| version | 1 |
| datasetVersion | 1 |
| challengeName | OSIVault - The Last Signal |
| subtitle | Beyond the Seven Layers |
| topic | OSI Reference Model |
| theme | NETWORK_RECOVERY |
| operationName | Operation Last Signal |
| stationName | NEXUS-07 |
| organizationName | AETHER Research Corporation |
| storyYear | 2048 |
| simulated | true |
| dynamicChallenge | true |
| resetSupported | true |
| resumeSupported | true |
| timeLimitEnabled | false |
| totalLayers | 7 |
| totalMissions | 21 |
| totalLayerKeys | 7 |
| totalFinalPhases | 3 |
| totalFlags | 1 |
| missionHints | 63 |
| finalHints | 9 |
| totalHints | 72 |
| maxHintsPerMission | 3 |
| maxHintsPerFinalPhase | 3 |
| missionMaxScore | 700 |
| finalMaxScore | 300 |
| maxScore | 1000 |
| scoringMode | HINT_ADJUSTED |
| writeUpSupported | true |

### 19.5. Backend Responsibilities

The backend maintains authoritative control over:

- Practice attempt initialization.
- Educational dataset generation.
- Student-associated session state.
- Mission availability.
- Mission submission validation.
- Artifact validation.
- Layer Key recovery.
- Final Vault unlocking.
- Hint usage and penalties.
- Score calculation.
- Final flag verification.
- Challenge completion.

### 19.6. Frontend Responsibilities

The frontend provides:

- Scenario presentation.
- Interactive investigation interfaces.
- Mission navigation.
- Educational evidence visualization.
- Artifact and Layer Key presentation.
- Progress visualization.
- Hint interaction.
- Mission submission interfaces.
- Evaluation feedback.
- Final Vault interaction.
- Final debrief presentation.
- Local investigation write-up support.

---

## 20. Security and Educational Boundaries

OSIVault is designed exclusively for controlled cybersecurity education.

All communication records, investigation resources, recovered artifacts, Layer Keys, and challenge flags are associated with a fictional educational simulation.

The lab does not require:

- Accessing external network infrastructure.
- Capturing real user communication.
- Intercepting third-party network traffic.
- Accessing unauthorized systems.
- Modifying physical network equipment.
- Changing host operating system configurations.
- Recovering third-party credentials.
- Executing attacks against production services.

The workspace does not provide unrestricted access to the host operating system.

Challenge artifacts and Layer Keys are educational resources rather than operational security credentials.

The fictional NEXUS-07 research station does not represent a real organization or operational network environment.

---

## 21. Current Limitations

OSIVault represents a structured educational interpretation of the OSI reference model.

Its current limitations include:

- The communication environment is simulated.
- Network evidence is generated specifically for educational purposes.
- The workspace does not reproduce every networking protocol behavior.
- The OSI layer mapping is conceptual and educational.
- The investigation follows a predefined narrative.
- Dynamic datasets operate within predefined mission structures.
- The lab does not replace professional network analysis tools.
- The write-up is a local draft rather than a backend-graded assessment.
- Full student end-to-end gameplay acceptance remains a separate verification activity.
- Persistence and security regression acceptance require additional testing.

These limitations define the educational scope of the current implementation.

---

## 22. Implementation and Validation Status

| Verification Item | Status |
|---|---|
| Seven-Layer Challenge Architecture | Implemented |
| 21 Layer Missions | Implemented |
| Three Final Vault Phases | Implemented |
| Dynamic Dataset Generation | Implemented |
| Sequential Mission Progression | Implemented |
| Artifact and Layer Key Management | Implemented |
| Progressive Hint System | Implemented |
| Hint-Adjusted Scoring | Implemented |
| Session Persistence Architecture | Implemented |
| Frontend Workspace | Implemented |
| Practice Labs Integration | Implemented |
| Backend Compilation | Passed at development checkpoint |
| Frontend Compilation | Passed at development checkpoint |
| Database Configuration Deployment | Reported successful |
| Lab Publication | Published |
| Application Startup | Reported successful |
| Full Student E2E Gameplay | Pending acceptance |
| Persistence Regression Testing | Pending acceptance |
| Security Acceptance Testing | Pending acceptance |

The implementation is integrated into the Cyber Range platform.

Successful compilation, database deployment, and application startup do not independently establish complete end-to-end gameplay acceptance.

---

## 23. Future Improvements

Potential improvements include:

- Additional investigation narratives.
- Expanded synthetic communication datasets.
- More detailed network protocol visualization.
- Enhanced cross-layer evidence correlation.
- Additional educational reconstruction exercises.
- Adaptive mission difficulty.
- Expanded investigation feedback.
- Enhanced artifact visualization.
- Persistent investigation write-up storage.
- Instructor-oriented progress reporting.
- Expanded competency assessment.
- Automated end-to-end regression testing.
- Additional network recovery scenarios.

---

## 24. Relationship with Other Practice Labs

OSIVault integrates concepts introduced throughout the Cyber Range Practice Labs catalog.

| Practice Lab | Primary Educational Focus |
|---|---|
| TechStore | Web application security |
| NetWatch | Network traffic analysis |
| RootQuest | Linux security and access control |
| EduVault | Database security |
| WinWall | Windows firewall configuration |
| AESVault | Symmetric cryptography |
| TLSVault | Cryptography and secure communication |
| OSIVault | Integrated seven-layer investigation |

### Recommended Learning Progression

```mermaid
flowchart TD
    A[Cybersecurity Fundamentals] --> B[TechStore]
    A --> C[NetWatch]
    A --> D[RootQuest]
    A --> E[EduVault]
    A --> F[WinWall]
    A --> G[AESVault]

    G --> H[TLSVault]

    B --> I[OSIVault]
    C --> I
    D --> I
    E --> I
    F --> I
    H --> I

    I --> J[Advanced Cybersecurity Training]
```

OSIVault can serve as a comprehensive concluding exercise after students have developed foundational knowledge through other Practice Labs.

This learning progression is a recommendation rather than a mandatory unlocking dependency between separate labs.

---

## 25. Technical References

- [ISO/IEC 7498-1 - Open Systems Interconnection Basic Reference Model](https://www.iso.org/standard/20269.html)
- [ITU-T X.200 - Open Systems Interconnection Basic Reference Model](https://www.itu.int/rec/T-REC-X.200)
- [RFC 1122 - Requirements for Internet Hosts: Communication Layers](https://www.rfc-editor.org/rfc/rfc1122)
- [RFC 8200 - Internet Protocol Version 6 Specification](https://www.rfc-editor.org/rfc/rfc8200)
- [RFC 9293 - Transmission Control Protocol](https://www.rfc-editor.org/rfc/rfc9293)
- [RFC 768 - User Datagram Protocol](https://www.rfc-editor.org/rfc/rfc768)
- [RFC 4648 - Base-N Encodings](https://www.rfc-editor.org/rfc/rfc4648)
- [RFC 9110 - HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110)
- [NIST FIPS 197 - Advanced Encryption Standard](https://csrc.nist.gov/pubs/fips/197/final)
- [Wireshark User's Guide](https://www.wireshark.org/docs/wsug_html_chunked/)

---

## Conclusion

OSIVault - The Last Signal provides an advanced educational environment for understanding network communication through the seven layers of the OSI reference model.

By combining 21 layer missions, seven verified artifacts, seven Layer Keys, three Final Vault phases, dynamic datasets, persistent sessions, and progressive hints, the lab transforms independent networking concepts into a continuous investigation.

Its cross-layer dependency architecture encourages students to understand the relationships between communication layers rather than treating them as isolated theoretical topics.

The 1,000-point scoring system and 72 optional hints support structured progression, independent reasoning, and guided learning.

Through Operation Last Signal, OSIVault demonstrates the Cyber Range platform's ability to integrate networking fundamentals, cybersecurity education, gamification, and evidence-based practical investigation within a unified learning experience.

---

> This document intentionally excludes mission answers, recovered artifact values, Layer Keys, final flags, and complete solutions to preserve the educational value of the Practice Lab.

[Back to Practice Labs Documentation](./README.md)
