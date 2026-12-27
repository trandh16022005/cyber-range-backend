# AESVault - The Encrypted Secret

> Cyber Range | Practice Labs | Cryptography

## 1. Overview

AESVault is an interactive cryptography practice lab designed to introduce students to AES-128 symmetric encryption through a lightweight Capture The Flag (CTF) workspace.

The lab presents an encrypted training archive containing cryptographic resources and recovery information. Students examine the available artifacts, understand the encryption configuration, and recover the original training message using an integrated decryption workspace.

Unlike theoretical cryptography exercises, AESVault combines cryptographic concepts with interactive learning and backend-controlled challenge evaluation.

Each practice attempt generates its own cryptographic artifacts, providing a dynamic learning experience.

All encrypted resources are generated specifically for educational purposes within the Cyber Range platform.

---

## 2. Lab Information

| Property | Description |
|---|---|
| Lab Name | AESVault - The Encrypted Secret |
| Lab Slug | `cryptography-aesvault` |
| Category | Cryptography |
| Difficulty | BEGINNER |
| Estimated Duration | 15 minutes |
| Maximum Score | 100 points |
| Lab Type | SIMULATION |
| Workspace Type | AESVAULT |
| Workspace Version | 1 |
| Encryption Algorithm | AES-128 |
| Cipher Mode | CBC |
| Padding Scheme | PKCS#7 |
| Ciphertext Encoding | Base64 |
| Key Encoding | UTF-8 |
| IV Encoding | HEX |
| Key Length | 128 bits |
| Total Challenges | 1 |
| Total Objectives | 5 |
| Total Resources | 3 |
| Total Flags | 1 |
| Total Hints | 1 |
| Dynamic Challenge | Supported |
| Session Reset | Supported |
| Scoring Mode | FLAG_ONLY |
| Interface Theme | LIGHT |
| Publication Status | PUBLISHED |
| Target Audience | Cybersecurity students and beginners |

---

## 3. Scenario Background

AESVault presents a fictional encrypted archive recovery scenario.

An encrypted training message has been stored within an archive protected using AES-128 symmetric encryption.

The archive contains several cryptographic resources that provide information about the encryption configuration and authorized message recovery process.

The student is assigned to examine these resources, understand the cryptographic parameters, and recover the original educational message.

The scenario emphasizes the importance of correct cryptographic configuration, key management, and understanding the relationship between encryption parameters.

### Student Role

The student assumes the role of a Cryptography Security Analyst responsible for:

- Examining encrypted training resources.
- Understanding the encryption configuration.
- Interpreting cryptographic parameters.
- Analyzing authorized recovery information.
- Recovering the educational message.
- Validating challenge completion.

The scenario does not involve unauthorized access to third-party encrypted information.

---

## 4. Learning Objectives

After completing AESVault, students should be able to:

- Explain the fundamental principles of symmetric encryption.
- Understand the Advanced Encryption Standard.
- Distinguish AES key sizes from AES block sizes.
- Explain the role of block cipher modes.
- Understand Cipher Block Chaining.
- Explain the purpose of an initialization vector.
- Understand the purpose of cryptographic padding.
- Distinguish data encoding from encryption.
- Interpret cryptographic configuration information.
- Recognize the importance of secure key management.
- Understand the limitations of unauthenticated encryption.
- Complete a controlled cryptographic recovery exercise.

---

## 5. Prerequisite Knowledge

AESVault is designed for beginner-level students.

Basic familiarity with the following concepts is recommended:

- Information security fundamentals.
- Binary and hexadecimal representation.
- Bits and bytes.
- Plaintext and ciphertext.
- Symmetric encryption.
- Cryptographic keys.
- Basic data encoding concepts.

Advanced mathematical knowledge and external cryptographic software are not required.

The Cyber Range platform provides an integrated educational workspace for completing the challenge.

---

## 6. Lab Architecture

AESVault is integrated into the independent Practice Labs module of the Cyber Range platform.

The frontend provides an interactive cryptographic investigation workspace, while the backend supports challenge generation, cryptographic processing, session representation, and challenge evaluation.

```mermaid id="aesarch"
flowchart TD
    A[Student] --> B[AESVault Workspace]

    B --> C[Challenge Briefing]
    B --> D[Resource Viewer]
    B --> E[Decryption Workspace]
    B --> F[Flag Submission]

    D --> G[Attempt-Specific Artifacts]
    E --> H[Backend Cryptographic Processing]
    F --> I[Challenge Evaluation]

    J[Challenge Generator] --> G
    J --> K[Practice Session]

    K --> L[(PostgreSQL)]
    I --> M[Challenge Completion]
    M --> N[Score and Progress]
```

### Architectural Components

| Component | Responsibility |
|---|---|
| React Frontend | Interactive cryptography workspace |
| Spring Boot Backend | Challenge logic and cryptographic processing |
| Challenge Generator | Produces attempt-specific training artifacts |
| Resource Viewer | Presents educational cryptographic resources |
| Decryption Workspace | Supports controlled message recovery |
| Challenge Evaluation | Validates challenge completion |
| Session Management | Associates challenge information with practice attempts |
| PostgreSQL | Stores lab metadata and supported practice data |
| REST API | Frontend-backend communication |

The architecture separates educational cryptographic artifacts from operational Cyber Range security credentials and application secrets.

---

## 7. Cryptographic Concepts

### 7.1. Advanced Encryption Standard

The Advanced Encryption Standard (AES) is a symmetric block cipher standardized by the National Institute of Standards and Technology (NIST).

AES uses a fixed block size of 128 bits and supports three key sizes.

| Algorithm | Key Size | Block Size |
|---|---:|---:|
| AES-128 | 128 bits | 128 bits |
| AES-192 | 192 bits | 128 bits |
| AES-256 | 256 bits | 128 bits |

AESVault focuses specifically on AES-128.

### 7.2. Symmetric Encryption

Symmetric encryption uses a shared secret key for encryption and decryption.

```mermaid id="aessymmetric"
flowchart LR
    A[Plaintext] --> B[Encryption]
    B --> C[Ciphertext]
    C --> D[Decryption]
    D --> E[Recovered Plaintext]

    K[Shared Secret Key] --> B
    K --> D
```

The security of symmetric encryption depends on appropriate key generation, key protection, algorithm selection, and implementation.

### 7.3. Cipher Block Chaining

Cipher Block Chaining (CBC) is a block cipher mode that introduces a dependency between successive encrypted blocks.

CBC uses an initialization vector for the first block and incorporates preceding ciphertext blocks into subsequent encryption operations.

The mode demonstrates how a block cipher can process messages containing multiple blocks.

### 7.4. Initialization Vector

An initialization vector (IV) is a cryptographic parameter used by certain encryption modes.

For AES-CBC, the IV has a length of 128 bits, corresponding to the AES block size.

The IV does not need to remain secret, but secure CBC encryption requires an appropriately generated, unpredictable IV.

The IV and encryption key serve different cryptographic purposes.

### 7.5. PKCS#7 Padding

AES processes fixed-size blocks.

PKCS#7 padding allows messages whose lengths are not exact multiples of the block size to be represented as complete blocks.

Padding is removed during successful decryption.

Padding does not provide confidentiality, authentication, or integrity protection.

### 7.6. Data Encoding

AESVault introduces several data representation formats.

| Encoding | Purpose |
|---|---|
| Base64 | Represents binary ciphertext using printable characters |
| HEX | Represents binary initialization vector data |
| UTF-8 | Represents textual information as bytes |

Encoding and encryption are fundamentally different operations.

Encoding changes how information is represented, while encryption protects information using a cryptographic algorithm and key.

### 7.7. Cryptographic Integrity

AES-CBC provides confidentiality when implemented correctly but does not provide authentication or integrity protection by itself.

Modern applications should generally prefer authenticated encryption modes such as AES-GCM when appropriate.

AESVault uses CBC to introduce fundamental block cipher concepts rather than to recommend unauthenticated CBC as a modern production security design.

---

## 8. Interactive Workspace

The AESVault workspace combines educational cryptographic resources and challenge evaluation tools within a unified interface.

### Workspace Components

| Component | Functionality |
|---|---|
| Challenge Briefing | Introduces the encrypted archive scenario |
| Challenge Panel | Presents objectives and challenge information |
| Resource Viewer | Displays cryptographic training artifacts |
| Decryption Workspace | Supports authorized educational message recovery |
| Challenge Hint | Provides additional learning guidance |
| Flag Submission | Supports final challenge validation |
| Session Reset | Generates a new practice attempt |

### Training Resources

AESVault provides three primary educational resources.

| Resource | Description |
|---|---|
| Encrypted Message | Contains the encrypted training information |
| Cryptographic Configuration | Describes the encryption parameters |
| Archive Recovery Note | Provides authorized recovery information |

The resources are associated with the current practice attempt.

### Cryptographic Configuration

| Parameter | Configuration |
|---|---|
| Algorithm | AES |
| Key Size | 128 bits |
| Key Length | 16 bytes |
| Block Size | 16 bytes |
| Cipher Mode | CBC |
| Padding | PKCS#7 |
| Ciphertext Representation | Base64 |
| Key Representation | UTF-8 |
| IV Representation | HEX |
| IV Length | 16 bytes |

Challenge-specific keys, recovery clues, ciphertext values, and flags are intentionally excluded from this documentation.

---

## 9. Challenge Structure and Scoring

AESVault consists of one challenge containing five learning objectives.

### Challenge Objectives

| Objective | Learning Focus |
|---|---|
| Objective 1 | Understanding AES-128 symmetric encryption |
| Objective 2 | Understanding cipher modes and padding |
| Objective 3 | Understanding initialization vectors |
| Objective 4 | Analyzing educational cryptographic artifacts |
| Objective 5 | Completing authorized message recovery and challenge validation |

### Challenge Workflow

```mermaid id="aesworkflow"
flowchart TD
    A[Start Practice Session] --> B[Generate Training Artifacts]
    B --> C[Review Challenge Resources]
    C --> D[Analyze Cryptographic Information]
    D --> E[Educational Message Recovery]
    E --> F[Challenge Submission]
    F --> G{Submission Valid?}

    G -->|No| C
    G -->|Yes| H[Challenge Completed]
    H --> I[100 Points Awarded]
```

The workflow represents the educational challenge structure without disclosing its solution.

### Scoring Model

AESVault uses a flag-only scoring model.

| Challenge Property | Value |
|---|---|
| Maximum Score | 100 points |
| Scoring Mode | FLAG_ONLY |
| Successful Flag Validation | 100 points |
| Evaluation Authority | Backend |

Intermediate investigation activities are intended to support learning rather than award independent mission scores.

### Hint System

AESVault provides one challenge hint.

The hint supports students who encounter difficulties while interpreting the available cryptographic resources.

Students are encouraged to examine the challenge briefing and training artifacts before requesting additional guidance.

---

## 10. Session Lifecycle and Dynamic Challenge Generation

A distinguishing feature of AESVault is its attempt-specific cryptographic artifact generation.

Each practice attempt is designed to generate its own:

- Encrypted training message.
- Initialization vector.
- Recovery information.
- Challenge flag.

This approach reduces dependence on a single fixed challenge answer and encourages students to understand the underlying cryptographic concepts.

### Conceptual Session Lifecycle

```mermaid id="aeslifecycle"
flowchart TD
    A[Start Session] --> B[Create Practice Attempt]
    B --> C[Generate Cryptographic Artifacts]
    C --> D[Active Challenge]
    D --> E[Challenge Validation]
    E --> F[Completion]

    D --> G[Reset Challenge]
    F --> G
    G --> B
```

The diagram represents the conceptual practice lifecycle rather than exact backend state enumeration values.

### Session Reset

Resetting AESVault generates a new practice attempt with new educational cryptographic artifacts.

The reset mechanism allows students to repeat the challenge without relying exclusively on information from a previous attempt.

### Data Persistence

AESVault is integrated with the shared Practice Labs architecture.

The platform provides database structures for:

- Practice Lab metadata.
- Individual practice attempts.
- Structured challenge result data.
- Aggregated student progress.

Detailed session restoration, historical attempt retention, and progress aggregation behavior should be verified against the current backend implementation.

---

## 11. How to Access the Lab

### Requirements

- A running Cyber Range backend.
- A running Cyber Range frontend.
- An authenticated STUDENT account.
- An active Cryptography category.
- A published AESVault Practice Lab.

### Access Procedure

1. Open the Cyber Range application.
2. Sign in using a STUDENT account.
3. Navigate to the Practice Labs section.
4. Select the Cryptography category.
5. Locate AESVault - The Encrypted Secret.
6. Open the lab details.
7. Start or continue the practice session.
8. Review the available educational resources.
9. Complete the cryptographic challenge.
10. Submit the challenge result for backend validation.

### Category URL

```text id="aesurl"
http://localhost:5173/practice-labs/categories/cryptography
```

For local network deployments, replace `localhost` with the appropriate Cyber Range server address.

---

## 12. Technical Implementation and Limitations

### Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend application development |
| Spring Boot | REST API and challenge services |
| React | Interactive cryptography workspace |
| TypeScript | Frontend application logic |
| PostgreSQL | Practice metadata and session-related data |
| JSONB | Structured workspace configuration |
| AES-128 | Educational symmetric encryption |
| JWT | Platform authentication and authorization |

### Workspace Configuration

AESVault is registered through the shared Practice Labs configuration mechanism.

| Configuration Property | Value |
|---|---|
| workspaceType | AESVAULT |
| version | 1 |
| totalChallenges | 1 |
| totalObjectives | 5 |
| totalFlags | 1 |
| totalHints | 1 |
| totalResources | 3 |
| algorithm | AES-128 |
| mode | CBC |
| padding | PKCS#7 |
| encoding | Base64 |
| keyEncoding | UTF-8 |
| ivEncoding | HEX |
| keyLengthBytes | 16 |
| ivLengthBytes | 16 |
| dynamicChallenge | true |
| resetSupported | true |
| simulated | true |
| scoringMode | FLAG_ONLY |
| theme | LIGHT |

### Configuration Source

```text id="aesseed"
database/seeds/aesvault_configuration.sql
```

### Backend Responsibilities

The AESVault backend supports:

- Challenge initialization.
- Generation of educational cryptographic artifacts.
- Cryptographic processing.
- Practice session representation.
- Challenge evaluation.
- Flag validation.
- Score determination.
- Challenge reset.

### Frontend Responsibilities

The frontend provides:

- Challenge information and objectives.
- Cryptographic resource visualization.
- An integrated decryption workspace.
- Educational guidance.
- Challenge submission interfaces.
- Evaluation feedback.
- Session lifecycle controls.

### Security and Educational Boundaries

AESVault is designed exclusively for controlled cryptography education.

The lab does not require:

- Accessing third-party encrypted information.
- Recovering unauthorized credentials.
- Attacking external cryptographic systems.
- Intercepting real network communication.
- Accessing operational Cyber Range secrets.
- Performing exhaustive AES key searches.

All cryptographic artifacts are generated specifically for the educational challenge.

Recovering an educational key from intentionally provided recovery information does not constitute breaking the AES algorithm.

### Current Limitations

- The challenge focuses on AES-128 symmetric encryption.
- CBC is used for educational purposes.
- The challenge contains one predefined learning workflow.
- The lab does not represent a comprehensive cryptographic analysis platform.
- Advanced cryptographic attack techniques are outside its scope.
- CBC does not provide authenticated encryption by itself.
- Detailed persistence and session restoration behavior require implementation verification.
- Full student end-to-end acceptance remains a separate verification activity.

### Future Improvements

Potential improvements include:

- Additional symmetric encryption exercises.
- Expanded authenticated encryption concepts.
- Comparative analysis of encryption modes.
- Enhanced cryptographic visualization.
- Additional educational key management scenarios.
- More detailed challenge feedback.
- Expanded practice assessment and progress reporting.

### Cryptography References

- [NIST FIPS 197 - Advanced Encryption Standard](https://csrc.nist.gov/pubs/fips/197/final)
- [NIST SP 800-38A - Recommendation for Block Cipher Modes of Operation](https://csrc.nist.gov/pubs/sp/800/38/a/final)
- [NIST SP 800-38D - Galois/Counter Mode](https://csrc.nist.gov/pubs/sp/800/38/d/final)
- [RFC 4648 - Base-N Encodings](https://www.rfc-editor.org/rfc/rfc4648)
- [RFC 5652 - Cryptographic Message Syntax](https://www.rfc-editor.org/rfc/rfc5652)

---

## 13. Relationship with Other Cryptography Labs

AESVault serves as the introductory cryptography challenge within the Cyber Range platform.

The Cryptography category contains complementary educational labs.

| Practice Lab | Primary Focus | Difficulty |
|---|---|---|
| AESVault | AES-128, symmetric encryption, encoding and message recovery | BEGINNER |
| TLSVault | HTTPS, TLS, RSA, authenticated encryption and integrity verification | INTERMEDIATE |

Students are encouraged to complete AESVault before progressing to TLSVault.

[Explore TLSVault - The Broken Handshake](./07-tlsvault.md)

---

## Conclusion

AESVault provides an interactive introduction to symmetric cryptography through a dynamic encrypted archive recovery challenge.

By combining AES-128, cryptographic configuration analysis, attempt-specific artifacts, an integrated decryption workspace, and backend-controlled evaluation, the lab connects theoretical cryptography knowledge with practical educational activities.

AESVault establishes a foundation for more advanced cryptography and secure communication exercises within the Cyber Range platform.

---

> This document intentionally excludes challenge answers, recovery keys, flags, and complete solutions to preserve the educational value of the Practice Lab.

[Back to Practice Labs Documentation](./README.md)
