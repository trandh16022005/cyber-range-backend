# TLSVault - The Broken Handshake

> Cyber Range | Practice Labs | Cryptography

## 1. Overview

TLSVault is an interactive cryptography and secure communication practice lab designed to introduce students to HTTPS, Transport Layer Security (TLS), asymmetric cryptography, authenticated encryption, message integrity, and digital certificate validation.

The lab presents a fictional enterprise security incident in which students investigate communication anomalies, examine cryptographic artifacts, and evaluate secure communication policies.

Unlike AESVault, which focuses primarily on symmetric encryption, TLSVault combines multiple cryptographic concepts into three sequential missions within a unified educational workspace.

Each practice attempt generates its own training dataset, while mission progression, scoring, hint usage, and challenge completion are controlled by the backend.

TLSVault emphasizes the relationship between cryptographic primitives and secure communication architecture rather than treating cryptography as an isolated mathematical exercise.

All activities operate on synthetic educational resources within the Cyber Range platform.

---

## 2. Lab Information

| Property | Description |
|---|---|
| Lab Name | TLSVault - The Broken Handshake |
| Lab Slug | `cryptography-tlsvault` |
| Category | Cryptography |
| Difficulty | INTERMEDIATE |
| Estimated Duration | 30 minutes |
| Maximum Score | 100 points |
| Lab Type | SIMULATION |
| Workspace Type | TLSVAULT |
| Workspace Version | 1 |
| Fictional Organization | NovaTrust Financial |
| Total Missions | 3 |
| Total Mission Keys | 3 |
| Total Flags | 1 |
| Total Hints | 9 |
| Hint Levels per Mission | 3 |
| Dynamic Challenge | Supported |
| Sequential Missions | Supported |
| Session Persistence | Supported |
| Session Reset | Supported |
| Time Limit | Disabled |
| External Access | Disabled |
| Scoring Mode | MISSION_BASED |
| Interface Theme | LIGHT |
| Publication Status | PUBLISHED |
| Target Audience | Intermediate cybersecurity students |

---

## 3. Scenario Background

NovaTrust Financial is a fictional financial organization that relies on secure digital communication to support its internal services and business operations.

A security review has identified anomalies within historical communication records, raising concerns about protocol configuration, cryptographic protection, and certificate trust.

The organization requires a structured investigation to evaluate the available evidence and restore confidence in its secure communication policies.

The student assumes responsibility for investigating the incident through three interconnected missions.

Each mission addresses a different aspect of secure communication:

- Communication protocol security.
- Cryptographic processing and message integrity.
- Certificate trust and defensive TLS configuration.

Successful completion of all three missions demonstrates the student's understanding of the fundamental components required to establish trustworthy digital communication.

### Student Role

The student assumes the role of a Cryptography Security Analyst responsible for:

- Reviewing historical communication records.
- Evaluating protocol security properties.
- Understanding asymmetric cryptographic operations.
- Processing authorized encrypted training resources.
- Verifying message integrity.
- Evaluating certificate trust information.
- Assessing defensive communication policies.

The entire investigation takes place within a controlled educational simulation.

---

## 4. Learning Objectives

After completing TLSVault, students should be able to:

- Explain the relationship between HTTP, HTTPS, and TLS.
- Understand the security properties provided by TLS.
- Recognize insecure communication configurations.
- Distinguish symmetric and asymmetric cryptography.
- Understand fundamental RSA mathematical operations.
- Explain the role of authenticated encryption.
- Understand AES-GCM encryption and authentication.
- Explain the purpose of SHA-256 message digests.
- Distinguish hashing from encryption.
- Understand digital certificate trust requirements.
- Evaluate certificate validity and hostname information.
- Explain the purpose of HTTP Strict Transport Security.
- Understand important security differences between TLS versions.
- Evaluate secure communication policies.
- Develop structured cryptographic investigation skills.

---

## 5. Prerequisite Knowledge

TLSVault is designed for intermediate-level cybersecurity students.

Recommended prerequisite knowledge includes:

- TCP/IP networking fundamentals.
- HTTP and HTTPS.
- Symmetric encryption.
- Asymmetric encryption.
- Basic modular arithmetic.
- Prime numbers.
- Cryptographic hashing.
- Digital certificates.
- Public Key Infrastructure (PKI).
- Information security fundamentals.

Students are encouraged to complete AESVault before starting TLSVault.

### Recommended Previous Lab

[AESVault - The Encrypted Secret](./06-aesvault.md)

AESVault introduces symmetric encryption, cryptographic parameters, initialization vectors, and data encoding concepts that provide a foundation for TLSVault.

---

## 6. Lab Architecture

TLSVault is integrated into the independent Practice Labs module of the Cyber Range platform.

The architecture combines an interactive frontend workbench with backend-controlled dataset generation, mission evaluation, session persistence, hint management, and scoring.

```mermaid id="tlsarchitecture"
flowchart TD
    A[Student] --> B[TLSVault Workspace]

    B --> C[Mission Navigator]
    B --> D[Interactive Workbench]
    B --> E[Hint Panel]
    B --> F[Progress Dashboard]

    D --> G[Protocol Analyzer]
    D --> H[Cryptographic Workbench]
    D --> I[Certificate and Policy Workspace]

    G --> J[Backend Mission Evaluation]
    H --> J
    I --> J

    K[Dataset Generator] --> L[Attempt-Specific Dataset]
    L --> J

    J --> M[Mission Engine]
    E --> N[Hint Engine]

    M --> O[Session Management]
    N --> O

    O --> P[(PostgreSQL)]

    M --> Q[Mission Keys]
    Q --> R[Final Completion]
    R --> S[Final Debrief]
```

### Architectural Components

| Component | Responsibility |
|---|---|
| React Frontend | Interactive cryptographic investigation workspace |
| Spring Boot Backend | Challenge orchestration and evaluation |
| Dataset Generator | Produces attempt-specific educational resources |
| RSA Engine | Supports educational RSA calculations |
| AES Engine | Processes authenticated encryption artifacts |
| Hash Engine | Supports SHA-256 integrity verification |
| Mission Validator | Evaluates mission submissions |
| Mission Engine | Controls progression and scoring |
| Hint Engine | Manages progressive hints and penalties |
| Mission Key Engine | Generates mission completion rewards |
| Session Management | Maintains individual practice attempts |
| PostgreSQL | Stores practice attempts and progress |
| REST API | Frontend-backend communication |

The architecture does not require a separate Docker laboratory, live TLS interception, or external network access.

---

## 7. Mission Structure

TLSVault consists of three sequential missions.

Each mission introduces a different cryptographic or secure communication concept.

### Mission Overview

| Mission | Title | Primary Focus | Maximum Score |
|---|---|---|---:|
| 01 | The Broken Connection | HTTPS and TLS analysis | 25 |
| 02 | The RSA Secret | RSA, AES-GCM and SHA-256 | 45 |
| 03 | Restore the Trust | Certificate trust and TLS policy | 30 |
| | **Total** | | **100** |

### Mission Progression

```mermaid id="tlsmissions"
flowchart TD
    A[Start TLSVault]

    A --> B[Mission 01 - The Broken Connection]
    B --> K1[Mission Key 01]

    K1 --> C[Mission 02 - The RSA Secret]
    C --> K2[Mission Key 02]

    K2 --> D[Mission 03 - Restore the Trust]
    D --> K3[Mission Key 03]

    K3 --> E[All Missions Completed]
    E --> F[Final Flag]
    F --> G[Final Debrief]
```

Mission progression is sequential.

The backend prevents access to locked mission content until the preceding mission has been completed.

### 7.1. Mission 01 - The Broken Connection

**Maximum Score:** 25 points

The first mission introduces communication protocol analysis through synthetic historical connection records.

Students examine communication properties and evaluate changes in protocol configuration.

#### Learning Focus

- HTTP and HTTPS.
- TLS version identification.
- Secure communication properties.
- Protocol configuration analysis.
- Historical communication evidence.
- Security implications of legacy protocols.

#### Interactive Tool

Protocol Analyzer.

The workspace presents synthetic connection records for educational investigation.

Students submit their conclusions for backend validation.

The mission does not establish live network connections or reproduce real protocol downgrade attacks.

### 7.2. Mission 02 - The RSA Secret

**Maximum Score:** 45 points

The second mission introduces the relationship between asymmetric cryptography, symmetric encryption, and message integrity.

Students complete three complementary educational activities.

| Activity | Cryptographic Concept |
|---|---|
| RSA Workbench | Fundamental asymmetric cryptographic calculations |
| AES Workbench | Authenticated message recovery using AES-GCM |
| Hash Workbench | SHA-256 message digest verification |

#### RSA Learning Activity

The RSA workbench introduces fundamental mathematical concepts associated with public-key cryptography.

The exercise uses intentionally small educational parameters to make mathematical relationships understandable.

These parameters are not suitable for production cryptographic systems.

#### AES-GCM Learning Activity

The AES workbench introduces authenticated encryption through a challenge-provided encrypted message and authorized cryptographic resources.

Students examine the relationship between the encryption key, nonce, ciphertext, and authentication tag.

#### SHA-256 Learning Activity

The hash workbench introduces message integrity verification.

Students calculate a SHA-256 digest of recovered educational information and compare it with a trusted reference digest.

The mission combines mathematical reasoning, cryptographic processing, and integrity verification within a single learning workflow.

### 7.3. Mission 03 - Restore the Trust

**Maximum Score:** 30 points

The final mission introduces digital certificate trust and defensive communication policy evaluation.

Students examine synthetic certificate records and evaluate security policy requirements.

#### Learning Focus

- Certificate trust.
- Certificate validity.
- Hostname verification.
- Certificate chain validation.
- HTTPS enforcement.
- HTTP Strict Transport Security.
- TLS version policy.
- Legacy cryptographic configuration.

#### Interactive Tools

- Certificate Inspector.
- Security Policy Panel.

Students evaluate the available certificate information and submit their selected security controls for backend validation.

The workspace modifies simulated policy selections rather than actual enterprise TLS configurations.

---

## 8. Cryptographic and Secure Communication Concepts

### 8.1. HTTP, HTTPS and TLS

HTTP is an application-layer protocol used for web communication.

HTTPS uses HTTP over a TLS-protected connection.

TLS provides security properties including:

- Confidentiality.
- Communication integrity.
- Peer authentication when correctly configured.

TLS does not independently guarantee that an application is free from security vulnerabilities.

### 8.2. TLS Versions

Different TLS versions provide different security capabilities.

| Version | General Security Context |
|---|---|
| TLS 1.0 | Deprecated legacy protocol |
| TLS 1.1 | Deprecated legacy protocol |
| TLS 1.2 | Can remain secure with appropriate configuration |
| TLS 1.3 | Modern protocol with simplified and strengthened cryptographic design |

TLSVault introduces TLS version evaluation through synthetic communication records.

The lab's TLS 1.3 policy represents a scenario-specific security requirement rather than a claim that every TLS 1.2 deployment is insecure.

### 8.3. RSA Asymmetric Cryptography

RSA is a public-key cryptographic algorithm based on mathematical relationships involving large integers and prime numbers.

RSA can support digital signatures and, in appropriate historical or application-specific contexts, encryption and key transport.

TLSVault introduces RSA using simplified educational parameters.

The mathematical exercise is intended to demonstrate cryptographic relationships rather than reproduce production RSA implementations.

TLS 1.3 does not support RSA key transport, although RSA-based digital signatures can still be used for authentication.

### 8.4. AES-GCM Authenticated Encryption

Galois/Counter Mode (GCM) is an authenticated encryption mode that provides confidentiality and authentication of protected data.

The TLSVault educational AES-GCM envelope uses the following configuration.

| Property | Configuration |
|---|---|
| Algorithm | AES |
| Key Size | 128 bits |
| Cipher Mode | GCM |
| Nonce Length | 12 bytes |
| Authentication Tag | 128 bits |
| Binary Representation | Base64 |
| Additional Authenticated Data | Application-defined educational context |

AES-GCM demonstrates the importance of combining confidentiality with cryptographic integrity protection.

### 8.5. SHA-256

SHA-256 is a cryptographic hash function belonging to the SHA-2 family.

It produces a fixed-length digest of 256 bits, commonly represented as 64 hexadecimal characters.

```mermaid id="tlshash"
flowchart LR
    A[Educational Message] --> B[SHA-256]
    B --> C[Calculated Digest]
    C --> D[Digest Comparison]
    E[Trusted Reference Digest] --> D
    D --> F[Integrity Evaluation]
```

Hashing is not encryption.

A matching digest supports integrity verification when the reference digest is obtained from a trusted source.

An unkeyed hash alone does not establish the identity of the message sender.

### 8.6. Digital Certificates

Digital certificates associate public keys with identities through a trust infrastructure.

Certificate validation may involve:

- Trusted certification authorities.
- Certificate chain verification.
- Validity period checks.
- Hostname verification.
- Applicable certificate usage restrictions.

TLSVault represents selected certificate properties using synthetic certificate records.

The lab does not perform complete production X.509 certificate path validation.

### 8.7. HTTP Strict Transport Security

HTTP Strict Transport Security (HSTS) is a browser security mechanism that instructs supporting browsers to use HTTPS for subsequent communication with an applicable host.

HSTS helps reduce insecure HTTP communication when correctly deployed.

It does not independently enforce a particular TLS version or replace certificate validation.

---

## 9. Interactive Workspace

TLSVault provides a dedicated light-themed cryptography workbench.

### Workspace Components

| Component | Functionality |
|---|---|
| TLSVault Header | Displays challenge information and overall progress |
| Mission Navigator | Presents available, locked and completed missions |
| Protocol Analyzer | Displays synthetic communication records |
| RSA Workbench | Supports educational RSA calculations |
| AES Workbench | Processes authorized encrypted training messages |
| Hash Workbench | Calculates and compares SHA-256 digests |
| Certificate Inspector | Presents synthetic certificate information |
| Security Policy Panel | Supports defensive policy evaluation |
| Hint Panel | Provides progressive mission guidance |
| Final Debrief | Presents completion results and mission rewards |
| Session Controls | Supports refresh and reset operations |
| Back Navigation | Returns to the Cryptography category |

### Progress Information

The workspace presents information including:

- Current incident identifier.
- Total awarded score.
- Completed mission count.
- Recovered mission keys.
- Mission submission attempts.
- Hint usage.
- Hint penalties.
- Mission completion status.
- Final challenge completion.

### Mission Access Control

Mission content is associated with the current attempt and mission progression.

Locked mission content is not included in the normal session response until the relevant mission becomes available.

The backend maintains the authoritative progression state.

---

## 10. Scoring and Hint System

### 10.1. Mission-Based Scoring

Unlike flag-only challenges, TLSVault awards points independently for successfully completed missions.

| Mission | Maximum Score |
|---|---:|
| The Broken Connection | 25 |
| The RSA Secret | 45 |
| Restore the Trust | 30 |
| **Total** | **100** |

A mission receives its awarded score after successful backend validation.

The awarded score is reduced by the penalties associated with hints revealed for that mission.

### 10.2. Progressive Hint System

Each mission provides three progressive hint levels.

| Hint Level | Guidance Type | Additional Penalty | Cumulative Penalty |
|---|---|---:|---:|
| Level 1 | Conceptual Guidance | 1 point | 1 point |
| Level 2 | Analytical Guidance | 2 points | 3 points |
| Level 3 | Detailed Guidance | 3 points | 6 points |

Hints are revealed sequentially.

Repeated requests for an already revealed hint do not introduce an additional penalty.

### 10.3. Score Calculation

The awarded mission score is calculated as:

```text id="tlsscore"
Mission Score = Mission Maximum Score - Hint Penalty
```

The total challenge score is calculated as:

```text id="tlstotal"
Total Score = Mission 01 Score
            + Mission 02 Score
            + Mission 03 Score
```

### Scoring Examples

| Scenario | Final Score |
|---|---:|
| All missions completed without hints | 100 |
| One Level 1 hint used | 99 |
| All three hints used in one mission | 94 |
| All nine hints used across three missions | 82 |

Incorrect submissions increase the recorded submission count but do not independently deduct points.

### 10.4. Mission Keys

Each successfully completed mission unlocks a corresponding mission key.

Mission keys represent educational progression rewards.

They are distinct from the cryptographic keys used in the RSA and AES learning activities.

### 10.5. Final Flag

The final flag becomes available after successful completion of all three missions.

Unlike AESVault, TLSVault does not require a separate final flag submission to award the mission scores.

The final flag represents successful completion of the overall challenge.

---

## 11. Session Lifecycle and Data Persistence

TLSVault uses persistent practice attempts and backend-controlled session state.

### 11.1. Dynamic Dataset Generation

Each new practice attempt generates its own educational dataset.

The dataset includes:

- A unique dataset identifier.
- An incident identifier.
- Synthetic communication records.
- Educational RSA parameters.
- An AES-GCM encrypted message.
- A trusted SHA-256 reference digest.
- Synthetic certificate records.

Some scenario characteristics and expected policy requirements remain consistent between attempts.

Dynamic generation does not imply that every resource or answer changes independently.

### 11.2. Mission States

TLSVault represents mission progression using the following states.

| State | Description |
|---|---|
| LOCKED | The preceding mission has not been completed |
| AVAILABLE | The mission is accessible |
| IN_PROGRESS | The mission contains active student activity |
| COMPLETED | The mission has been successfully validated |

### Mission Lifecycle

```mermaid id="tlsstate"
stateDiagram-v2
    [*] --> LOCKED

    LOCKED --> AVAILABLE: Previous Mission Completed
    AVAILABLE --> IN_PROGRESS: Mission Activity
    AVAILABLE --> COMPLETED: Successful Submission
    IN_PROGRESS --> COMPLETED: Successful Submission

    COMPLETED --> [*]
```

The first mission begins in the AVAILABLE state.

The remaining missions are initially locked.

### 11.3. Persistence Architecture

TLSVault reuses the shared Practice Labs persistence architecture.

| Database Resource | Responsibility |
|---|---|
| practice_categories | Practice Lab category information |
| practice_labs | Lab metadata and workspace configuration |
| practice_lab_attempts | Individual student practice attempts |
| practice_lab_progress | Aggregated student practice progress |

Structured TLSVault dataset and mission state information is stored using the existing JSONB result data mechanism.

A dedicated TLSVault database migration is not required by the documented implementation.

### 11.4. Revision Control

TLSVault uses session revision information to protect against stale state updates.

State-changing requests are associated with the current attempt and revision.

The backend validates attempt ownership and the expected revision before applying supported changes.

This mechanism helps maintain consistent mission progression when multiple requests or browser sessions interact with the same attempt.

### 11.5. Session Reset

Resetting TLSVault creates a new practice attempt with a newly generated educational dataset.

An existing active attempt is abandoned according to the backend lifecycle rules.

Resetting the current challenge does not intentionally erase previously recorded completion history or aggregated best-score information.

---

## 12. How to Access the Lab

### Requirements

- A running Cyber Range backend.
- A running Cyber Range frontend.
- An authenticated STUDENT account.
- An active Cryptography category.
- A published TLSVault Practice Lab.
- A modern browser supporting the required Web Crypto API features.

### Access Procedure

1. Open the Cyber Range application.
2. Sign in using a STUDENT account.
3. Navigate to the Practice Labs section.
4. Select the Cryptography category.
5. Locate TLSVault - The Broken Handshake.
6. Open the lab details.
7. Start or continue the practice session.
8. Complete the three sequential missions.
9. Review the recovered mission keys.
10. Review the final challenge debrief.

### Category URL

```text id="tlscategory"
http://localhost:5173/practice-labs/categories/cryptography
```

### Workspace URL

```text id="tlsworkspace"
http://localhost:5173/practice-labs/cryptography/tlsvault
```

### Browser Compatibility

The AES and SHA-256 frontend workbenches use the Web Crypto API.

Web Crypto operations require an appropriate secure browser context.

Localhost is generally treated as a trustworthy origin by modern browsers.

Access through a plain HTTP local network IP address may not provide the required cryptographic browser capabilities.

For remote deployments, an appropriately configured HTTPS origin is recommended.

---

## 13. Technical Implementation

### 13.1. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend application development |
| Spring Boot | REST API and challenge services |
| React | Interactive cryptography workspace |
| TypeScript | Frontend application logic |
| PostgreSQL | Practice attempt and progress persistence |
| JSONB | Structured dataset and session storage |
| Web Crypto API | Browser-side educational cryptographic processing |
| AES-GCM | Authenticated encryption |
| RSA | Educational asymmetric cryptography |
| SHA-256 | Message digest verification |
| JWT | Authentication and authorization |

### 13.2. Backend Source Structure

```text id="tlsbackend"
src/main/java/com/cyberrange/backend/
└── practice/
    └── challenge/
        └── tlsvault/
```

The TLSVault backend includes components responsible for:

- Cryptographic processing.
- Dataset generation.
- Mission validation.
- Mission progression.
- Hint management.
- Mission key generation.
- Session serialization.
- Attempt management.
- Application services.
- REST API integration.

### 13.3. Frontend Source Structure

```text id="tlsfrontend"
frontend/src/features/practice-labs/tlsvault/
├── components/
│   ├── TLSVaultHeader.tsx
│   ├── MissionNavigator.tsx
│   ├── ProtocolAnalyzer.tsx
│   ├── RSAWorkbench.tsx
│   ├── AESWorkbench.tsx
│   ├── HashWorkbench.tsx
│   ├── CryptoMission.tsx
│   ├── CertificateInspector.tsx
│   ├── SecurityPolicyPanel.tsx
│   ├── PolicyMission.tsx
│   ├── HintPanel.tsx
│   └── FinalDebrief.tsx
├── hooks/
│   └── useTLSVaultSession.ts
├── TLSVaultPage.tsx
├── tlsvault.types.ts
├── tlsvaultService.ts
└── tlsvault.css
```

### 13.4. Configuration Source

```text id="tlsseed"
database/seeds/tlsvault_configuration.sql
```

The configuration seed registers TLSVault within the Cryptography category.

The original seed creates the lab in DRAFT status.

Publication is performed separately after deployment validation.

### 13.5. Workspace Configuration

| Configuration Property | Value |
|---|---|
| workspaceType | TLSVAULT |
| version | 1 |
| totalMissions | 3 |
| totalChallenges | 3 |
| totalFlags | 1 |
| totalMissionKeys | 3 |
| totalHints | 9 |
| dynamicChallenge | true |
| resetSupported | true |
| sequentialMissions | true |
| timeLimitEnabled | false |
| simulated | true |
| externalAccess | false |
| scoringMode | MISSION_BASED |
| theme | LIGHT |
| missionScores | 25, 45, 30 |
| hintPenalties | 1, 2, 3 |

### 13.6. Backend API

TLSVault provides dedicated authenticated REST endpoints under:

```text id="tlsapi"
 /api/v1/practice/cryptography/tlsvault
```

| Method | Endpoint | Responsibility |
|---|---|---|
| GET | `/workspace` | Retrieve workspace information |
| GET | `/session` | Retrieve current practice session |
| POST | `/start` | Initialize or retrieve a practice attempt |
| POST | `/reset` | Reset the current challenge |
| POST | `/missions/{mission}/submit` | Evaluate a mission submission |
| POST | `/missions/{mission}/hint` | Reveal a mission hint |

The endpoints are restricted to authenticated STUDENT accounts.

Attempt ownership, mission progression, and supported state transitions are evaluated by the backend.

---

## 14. Security and Educational Boundaries

TLSVault is designed exclusively for controlled cybersecurity education.

The lab does not require:

- Intercepting live HTTPS communication.
- Performing real TLS downgrade attacks.
- Accessing unauthorized encrypted information.
- Attacking external cryptographic systems.
- Recovering third-party private keys.
- Modifying actual certificate trust stores.
- Changing production TLS configurations.
- Connecting to external enterprise services.

All communication records, encrypted messages, certificate information, and security policy scenarios are generated specifically for educational use.

The small RSA parameters used in the mathematical workbench are intentionally unsuitable for production security.

Mission keys and challenge flags are educational completion rewards rather than operational security credentials.

---

## 15. Current Limitations

TLSVault represents selected cryptographic and secure communication concepts.

Its current limitations include:

- Communication records are synthetic rather than captured from live networks.
- The workspace does not implement a complete TLS handshake.
- The RSA workbench uses simplified educational parameters.
- Certificate records do not represent full X.509 certificate objects.
- Certificate evaluation does not replace production PKI validation.
- Security policy selections do not modify actual TLS services.
- Some investigation characteristics remain consistent across attempts.
- Mission evaluation uses predefined challenge requirements.
- Browser-side cryptographic operations depend on secure context support.
- Full student end-to-end gameplay acceptance remains pending.
- Remote HTTP-based LAN gameplay requires additional compatibility verification.

These limitations define the intended educational scope of the current implementation.

---

## 16. Implementation and Validation Status

| Verification Item | Status |
|---|---|
| Backend Implementation | Implemented |
| Backend Compilation | Passed |
| Cryptographic and Mission Self-Tests | Passed |
| Frontend Implementation | Implemented |
| TypeScript Compilation | Passed |
| Frontend Production Build | Passed |
| Database Configuration Deployment | Passed |
| Lab Publication | Published |
| Backend Application Startup | Passed |
| Workspace Integration | Implemented |
| Category Back Navigation | Verified |
| Full Student E2E Gameplay | Pending |
| Remote LAN Cryptography Acceptance | Pending |

The implementation is integrated into the Cyber Range platform.

Successful compilation, component self-tests, database deployment, and application startup do not independently establish complete end-to-end gameplay acceptance.

---

## 17. Future Improvements

Potential improvements include:

- Expanded dynamic communication datasets.
- Additional cryptographic investigation scenarios.
- More detailed TLS handshake visualization.
- Enhanced educational certificate chain visualization.
- Additional authenticated encryption exercises.
- Expanded cryptographic integrity analysis.
- More detailed mission evaluation feedback.
- Enhanced browser compatibility handling.
- HTTPS-enabled remote laboratory deployment.
- Automated end-to-end regression testing.
- Expanded student competency reporting.

---

## 18. Cryptography and Security References

- [RFC 8446 - The Transport Layer Security Protocol Version 1.3](https://www.rfc-editor.org/rfc/rfc8446)
- [RFC 5246 - The Transport Layer Security Protocol Version 1.2](https://www.rfc-editor.org/rfc/rfc5246)
- [RFC 8996 - Deprecating TLS 1.0 and TLS 1.1](https://www.rfc-editor.org/rfc/rfc8996)
- [RFC 8017 - PKCS #1: RSA Cryptography Specifications](https://www.rfc-editor.org/rfc/rfc8017)
- [RFC 5280 - Internet X.509 Public Key Infrastructure](https://www.rfc-editor.org/rfc/rfc5280)
- [RFC 6797 - HTTP Strict Transport Security](https://www.rfc-editor.org/rfc/rfc6797)
- [NIST FIPS 197 - Advanced Encryption Standard](https://csrc.nist.gov/pubs/fips/197/final)
- [NIST SP 800-38D - Galois/Counter Mode](https://csrc.nist.gov/pubs/sp/800/38/d/final)
- [NIST FIPS 180-4 - Secure Hash Standard](https://csrc.nist.gov/pubs/fips/180-4/upd1/final)
- [OWASP Transport Layer Security Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Transport_Layer_Security_Cheat_Sheet.html)
- [MDN Web Docs - Web Crypto API](https://developer.mozilla.org/en-US/docs/Web/API/Web_Crypto_API)

---

## 19. Relationship with AESVault

TLSVault extends the cryptographic learning foundation introduced by AESVault.

| Feature | AESVault | TLSVault |
|---|---|---|
| Difficulty | BEGINNER | INTERMEDIATE |
| Estimated Duration | 15 minutes | 30 minutes |
| Maximum Score | 100 | 100 |
| Primary Focus | Symmetric Encryption | Secure Communication |
| AES Mode | CBC | GCM |
| RSA | Not Included | Included |
| SHA-256 Workbench | Not Included | Included |
| TLS Analysis | Not Included | Included |
| Certificate Evaluation | Not Included | Included |
| Challenge Structure | Single Challenge | Three Sequential Missions |
| Scoring Model | FLAG_ONLY | MISSION_BASED |
| Progressive Hints | 1 Hint | 9 Hints |
| Mission Keys | Not Included | 3 Keys |
| Final Flag | 1 | 1 |
| Dynamic Dataset | Supported | Supported |
| Session Reset | Supported | Supported |

Together, AESVault and TLSVault provide a progressive educational pathway from fundamental symmetric encryption to integrated cryptographic and secure communication concepts.

[Explore AESVault - The Encrypted Secret](./06-aesvault.md)

---

## Conclusion

TLSVault provides a comprehensive educational introduction to cryptography and secure communication through three interconnected missions.

By combining HTTPS and TLS analysis, RSA mathematical exercises, AES-GCM authenticated encryption, SHA-256 integrity verification, certificate evaluation, and defensive communication policies, the lab demonstrates how different cryptographic components contribute to trustworthy digital communication.

Its dynamic datasets, persistent sessions, sequential mission progression, progressive hints, and backend-controlled scoring provide a structured learning experience within the Cyber Range platform.

TLSVault represents an intermediate step between foundational cryptography exercises and more advanced cybersecurity training activities.

---

> This document intentionally excludes challenge answers, cryptographic recovery values, mission keys, flags, and complete solutions to preserve the educational value of the Practice Lab.

[Back to Practice Labs Documentation](./README.md)
