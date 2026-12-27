# NetWatch - Network Traffic Analysis

> Cyber Range | Practice Labs | Network Security

## 1. Overview

NetWatch is an investigation-based cybersecurity practice lab designed to introduce network traffic analysis, network security monitoring, and security incident investigation.

The lab places students in the role of a Network Security Analyst responsible for investigating suspicious outbound network activity within a fictional enterprise network.

Students examine simulated packet records, network connections, asset information, security alerts, and corporate network policies to identify unauthorized communication and establish an evidence-based security conclusion.

NetWatch emphasizes analytical reasoning and defensive security skills rather than executing attacks against network infrastructure.

---

## 2. Lab Information

| Property | Description |
|---|---|
| Lab Name | NetWatch - Network Traffic Analysis |
| Lab Slug | `network-traffic-netwatch` |
| Category | Network Security |
| Difficulty | BEGINNER |
| Estimated Duration | 30 minutes |
| Maximum Score | 100 points |
| Lab Type | SIMULATION |
| Security Topic | Network Traffic Analysis |
| Incident Type | Unauthorized Outbound Connection |
| Workspace Type | NETWORK_TRAFFIC_ANALYSIS |
| Workspace Version | 1 |
| Publication Status | PUBLISHED |
| Target Audience | Cybersecurity students and beginners |

---

## 3. Scenario Background

NovaTech is a fictional enterprise organization operating an internal network that supports business activities, employee workstations, and organizational services.

Suspicious outbound network activity has been identified within the enterprise environment. The available evidence includes network connection summaries, packet records, asset information, security alerts, and corporate network policies.

The student is assigned to investigate the suspicious activity, identify the affected network asset, examine relevant communication records, and determine whether the observed activity violates organizational security policies.

The investigation requires correlation between multiple evidence sources instead of relying on individual alerts or isolated network observations.

### Student Role

The student assumes the role of a Network Security Analyst responsible for:

- Reviewing enterprise network infrastructure.
- Identifying relevant network assets.
- Examining network communication records.
- Analyzing suspicious outbound activity.
- Correlating packet evidence and security alerts.
- Evaluating compliance with corporate network policies.
- Establishing an evidence-based incident classification.

---

## 4. Learning Objectives

After completing NetWatch, students should be able to:

- Explain fundamental network traffic analysis concepts.
- Understand the relationship between network devices and communication endpoints.
- Distinguish MAC addresses from IP addresses.
- Interpret basic network protocol information.
- Analyze source and destination information in network records.
- Understand the role of transport-layer port numbers.
- Identify potentially unauthorized network communication.
- Correlate network activity with security alerts.
- Evaluate network behavior against organizational security policies.
- Develop structured network incident investigation skills.

### Core Security Concepts

| Concept | Description |
|---|---|
| Network Topology | Logical relationships between network devices and infrastructure |
| Asset Identification | Association of network activity with organizational devices |
| Packet Analysis | Examination of recorded network communication |
| Connection Analysis | Review of communication between network endpoints |
| Security Monitoring | Identification and evaluation of suspicious activity |
| Evidence Correlation | Association of information from multiple security resources |
| Network Policy | Organizational rules governing permitted communication |
| Incident Classification | Evaluation of security findings based on available evidence |

---

## 5. Prerequisite Knowledge

NetWatch is designed for beginner-level students.

Basic familiarity with the following concepts is recommended:

- TCP/IP networking fundamentals.
- Ethernet communication.
- MAC addresses and IP addresses.
- TCP and UDP protocols.
- Network ports and services.
- DNS and HTTPS fundamentals.
- Network topology.
- Basic cybersecurity terminology.

Prior experience with professional packet analysis software is not required.

The workspace provides simulated network evidence directly through the Cyber Range interface.

---

## 6. Lab Architecture

NetWatch is integrated into the independent Practice Labs module of the Cyber Range platform.

The frontend provides a dedicated network investigation workspace, while the backend supports training resources and challenge-specific evaluation.

```mermaid
flowchart TD
    A[Student] --> B[NetWatch Workspace]

    B --> C[Network Investigation Resources]
    B --> D[Investigation Submission]

    C --> E[Network Topology]
    C --> F[Asset Inventory]
    C --> G[Packet Records]
    C --> H[Connection Records]
    C --> I[Security Alerts]
    C --> J[Network Policies]

    D --> K[Backend Evaluation]
    K --> L[Challenge Completion]
    L --> M[Challenge Result]
```

### Architectural Components

| Component | Responsibility |
|---|---|
| React Frontend | Interactive network investigation workspace |
| Spring Boot Backend | Challenge resources and evaluation |
| PostgreSQL | Practice Lab metadata and configuration |
| REST API | Frontend-backend communication |
| Network Dataset | Synthetic network communication records |
| Evaluation Service | Investigation and challenge validation |

The architecture separates the educational network environment from the actual host network.

Students interact with predefined training resources without requiring access to live enterprise infrastructure.

---

## 7. Investigation Structure

NetWatch is organized as a single network security investigation consisting of several analytical stages.

### Phase 1 - Mission Briefing

Students review the incident background, investigation objectives, and available network resources.

The briefing establishes the organizational context and expected investigation responsibilities.

### Phase 2 - Network Environment Analysis

Students examine the network topology and asset inventory to understand the enterprise environment.

This stage introduces the relationship between organizational assets and network communication.

### Phase 3 - Network Traffic Analysis

Students examine simulated packet records and connection summaries.

The objective is to understand communication patterns and identify evidence relevant to the reported incident.

### Phase 4 - Security Evidence Correlation

Students compare network observations with security alerts and corporate network policies.

The investigation must distinguish suspicious activity from confirmed policy violations.

### Phase 5 - Investigation Submission

Students submit their findings through the challenge-specific investigation interface.

The backend evaluates the submitted findings against the expected investigation criteria.

### Phase 6 - Challenge Completion

A successful investigation allows students to proceed to the flag validation stage and complete the challenge.

The completion result represents the student's ability to analyze the provided network security evidence.

---

## 8. Interactive Workspace

The NetWatch workspace combines several network investigation resources within a unified educational interface.

| Workspace Component | Functionality |
|---|---|
| Mission Briefing | Introduces the investigation scenario and objectives |
| Network Overview | Provides contextual information about the enterprise network |
| Network Topology | Presents relationships between network assets |
| Asset Inventory | Provides information about organizational network devices |
| Packet Records | Displays simulated network communication evidence |
| Connection Records | Presents communication summaries between network endpoints |
| Security Alerts | Provides recorded security monitoring observations |
| Network Policies | Defines organizational communication requirements |
| Investigation Interface | Allows students to submit investigation findings |
| Flag Submission | Supports challenge completion validation |

### Network Evidence

The workspace introduces students to several categories of network information:

- Network asset identifiers.
- Source and destination addresses.
- Network protocol information.
- Transport-layer communication information.
- Packet and connection observations.
- Security monitoring records.
- Organizational network policies.

The available evidence is intended to support structured investigation rather than unrestricted network exploration.

### Evidence Correlation

A central principle of NetWatch is that individual network observations do not necessarily establish a security incident.

For example:

- A common service port does not guarantee legitimate communication.
- Encrypted communication does not automatically indicate authorized activity.
- A security alert requires contextual investigation.
- Network addresses must be interpreted alongside asset information.
- Incident classification should consider organizational security policies.

Students are encouraged to evaluate the available evidence collectively before establishing a security conclusion.

---

## 9. Scoring and Challenge Evaluation

### Scoring Model

NetWatch uses a challenge-based evaluation model.

| Property | Value |
|---|---|
| Maximum Score | 100 points |
| Evaluation Type | Investigation-based |
| Challenge Completion | Flag validation |
| Evaluation Authority | Backend |

The backend evaluates investigation submissions and determines the challenge result.

Practice Lab scoring is independent of the Exercise Assessment scoring engine.

### Investigation Evaluation

The investigation evaluates the student's ability to:

- Identify the relevant network asset.
- Recognize suspicious network communication.
- Interpret relevant packet evidence.
- Correlate security monitoring information.
- Evaluate network policy compliance.
- Establish an appropriate incident classification.

The expected investigation findings and challenge flag are intentionally excluded from this documentation.

### Learning Guidance

Students should use the mission briefing, network resources, and organizational policies to develop their investigation.

The challenge encourages analytical reasoning instead of random answer submission.

Exact hint availability, hint penalties, and intermediate scoring behavior depend on the implemented challenge configuration.

---

## 10. Challenge Lifecycle and Data Persistence

The conceptual NetWatch investigation lifecycle consists of the following stages:

```mermaid
flowchart TD
    A[Challenge Initialization] --> B[Network Investigation]
    B --> C[Evidence Correlation]
    C --> D[Investigation Submission]
    D --> E{Investigation Valid?}

    E -->|No| B
    E -->|Yes| F[Flag Unlocked]

    F --> G[Flag Submission]
    G --> H{Flag Valid?}

    H -->|No| G
    H -->|Yes| I[Challenge Completed]
```

This diagram describes the educational workflow rather than an exact backend state machine.

### Data Persistence

The Practice Labs module stores lab metadata and workspace configuration in PostgreSQL.

The shared platform architecture also supports practice attempts and aggregated student progress.

However, challenge-specific persistence behavior must be verified against the current NetWatch implementation.

Persistent investigation state, submission history, hint usage, and session restoration should not be assumed solely from the existence of shared Practice Lab database tables.

---

## 11. How to Access the Lab

### Requirements

- A running Cyber Range backend.
- A running Cyber Range frontend.
- An authenticated STUDENT account.
- An active Network Security category.
- A published NetWatch Practice Lab.

### Access Procedure

1. Open the Cyber Range application.
2. Sign in using a STUDENT account.
3. Navigate to the independent Practice Labs section.
4. Select the Network Security category.
5. Locate NetWatch - Network Traffic Analysis.
6. Open the lab details.
7. Launch the NetWatch workspace.
8. Review the mission briefing.
9. Investigate the available network evidence.
10. Submit the investigation findings and complete the challenge.

### Category URL

```text
http://localhost:5173/practice-labs/categories/network-security
```

### Workspace URL

```text
http://localhost:5173/practice-labs/network-security/netwatch
```

The application must be running locally for the default localhost URLs to be accessible.

---

## 12. Technical Implementation and Limitations

### Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend application development |
| Spring Boot | REST API and challenge services |
| React | Interactive network investigation workspace |
| TypeScript | Frontend application logic |
| PostgreSQL | Lab metadata and configuration |
| JSONB | Workspace configuration storage |

### Workspace Configuration

NetWatch is registered through the shared Practice Labs configuration mechanism.

The documented configuration includes:

| Configuration Property | Value |
|---|---|
| Version | 1 |
| Workspace Type | NETWORK_TRAFFIC_ANALYSIS |
| Topic | NETWORK_TRAFFIC_ANALYSIS |
| Challenge | NETWATCH |
| Incident Type | UNAUTHORIZED_OUTBOUND_CONNECTION |

This configuration allows the Practice Labs catalog to associate NetWatch with its dedicated network investigation workspace.

### Backend Responsibilities

The challenge backend supports:

- Provision of synthetic network training resources.
- Challenge-specific configuration.
- Investigation evaluation.
- Challenge completion validation.
- Score determination.

### Frontend Responsibilities

The frontend is responsible for:

- Presenting the investigation scenario.
- Displaying network topology and asset information.
- Rendering packet and connection records.
- Presenting security alerts and network policies.
- Collecting student investigation submissions.
- Displaying challenge evaluation results.

### Security and Educational Boundaries

NetWatch is designed exclusively for controlled cybersecurity education.

The lab does not require:

- Capturing traffic from external networks.
- Accessing unauthorized network devices.
- Performing active network scanning.
- Intercepting real user communication.
- Modifying host network configurations.
- Connecting to live enterprise infrastructure.

All network evidence represents synthetic educational data.

The workspace is not intended to replace professional network monitoring or packet analysis software.

### Current Limitations

- The lab focuses on a predefined network security investigation.
- Network communication records are simulated rather than captured from live infrastructure.
- The workspace does not reproduce every network protocol behavior.
- The investigation does not represent a complete enterprise SOC environment.
- Real-time packet capture is outside the documented scope.
- Challenge-specific persistence and detailed scoring behavior require implementation verification.
- Full end-to-end regression testing should be performed after significant platform updates.

### Future Improvements

Potential improvements include:

- Additional network investigation scenarios.
- Dynamic synthetic traffic datasets.
- Expanded protocol analysis resources.
- More detailed network visualization.
- Enhanced security alert correlation.
- Improved investigation feedback.
- Integration with additional defensive training scenarios.
- Expanded practice progress and assessment reporting.

### Security References

- [NIST SP 800-94 - Guide to Intrusion Detection and Prevention Systems](https://csrc.nist.gov/pubs/sp/800/94/final)
- [NIST SP 800-61 Rev. 3 - Incident Response Recommendations and Considerations for Cybersecurity Risk Management](https://csrc.nist.gov/pubs/sp/800/61/r3/final)
- [RFC 9293 - Transmission Control Protocol](https://www.rfc-editor.org/rfc/rfc9293)
- [RFC 768 - User Datagram Protocol](https://www.rfc-editor.org/rfc/rfc768)
- [Wireshark User's Guide](https://www.wireshark.org/docs/wsug_html_chunked/)

---

## Conclusion

NetWatch introduces students to network security through a structured investigation of suspicious outbound communication within a simulated enterprise environment.

By combining network topology, asset information, packet records, connection summaries, security alerts, and corporate policies, the lab develops foundational network monitoring and incident investigation skills.

NetWatch serves as an introductory Network Security Practice Lab within the Cyber Range platform and prepares students for more advanced defensive security and incident response activities.

---

> This document intentionally excludes challenge answers, flags, and complete solutions to preserve the educational value of the Practice Lab.

[Back to Practice Labs Documentation](./README.md)
