package com.cyberrange.backend.competition.mission.service;

import com.cyberrange.backend.competition.mission.dto.*;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class MissionDatasetGenerator {

    private record Profile(
            String type,
            String instructions,
            String normal,
            String finding,
            String category
    ) {}

    public GeneratedMissionDataset generate(
            long matchId,
            UUID sessionId,
            String missionCode
    ) {
        Objects.requireNonNull(sessionId);
        Objects.requireNonNull(missionCode);

        if (matchId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid match ID");
        }

        Profile profile = profile(missionCode);

        long seed = sessionId.getMostSignificantBits()
                ^ sessionId.getLeastSignificantBits()
                ^ matchId
                ^ profile.type().hashCode();

        Random random = new Random(seed);

        int count = 8 + random.nextInt(5);
        int findingIndex = random.nextInt(count);

        List<Map<String, Object>> records =
                new ArrayList<>();

        String expectedRecordId = null;

        for (int i = 0; i < count; i++) {

            String recordId = String.format(
                    "%s-%04d",
                    profile.type(),
                    1000 + i
            );

            boolean finding = i == findingIndex;

            Map<String, Object> record =
                    new LinkedHashMap<>();

            record.put("recordId", recordId);

            record.put(
                    "asset",
                    "NEXUS-SIM-" + (100 + i)
            );

            record.put(
                    "department",
                    department(i)
            );

            record.put(
                    "observation",
                    finding
                            ? profile.finding()
                            : profile.normal()
            );

            record.put("simulated", true);

            records.add(
                    Collections.unmodifiableMap(record)
            );

            if (finding) {
                expectedRecordId = recordId;
            }
        }

        Collections.shuffle(records, random);

        MissionDataset dataset = new MissionDataset(
                missionCode,
                profile.type(),
                profile.instructions(),
                records,
                List.of(
                        "recordId",
                        "category",
                        "justification"
                )
        );

        Map<String, Object> validationData =
                Map.of(
                        "recordId", expectedRecordId,
                        "category", profile.category(),
                        "minimumJustificationLength", 30
                );

        return new GeneratedMissionDataset(
                dataset,
                validationData
        );
    }

    private String department(int index) {
        return switch (index % 5) {
            case 0 -> "Infrastructure";
            case 1 -> "Finance";
            case 2 -> "Operations";
            case 3 -> "Human Resources";
            default -> "Administration";
        };
    }

    private Profile profile(String code) {

        return switch (code) {

            case "R01" -> new Profile(
                "ASSET_INVENTORY",
                "Identify the asset with missing ownership.",
                "Asset owner and business purpose documented",
                "Asset ownership has not been documented",
                "ASSET_GOVERNANCE"
            );

            case "R02" -> new Profile(
                "SECURITY_BASELINE",
                "Identify the record requiring policy review.",
                "Approved security baseline confirmed",
                "Baseline review overdue",
                "POLICY_DEVIATION"
            );

            case "R03", "B01", "B02" -> new Profile(
                "AUTHENTICATION_RECORDS",
                "Review the simulated authentication records "
                    + "and identify the abnormal observation.",
                "Authentication activity within expected baseline",
                "Authentication anomaly reported by monitoring",
                "AUTHENTICATION_ANOMALY"
            );

            case "R04", "B03", "B04" -> new Profile(
                "IDENTITY_ALERTS",
                "Identify the account requiring investigation.",
                "Account activity reviewed and approved",
                "Account activity requires identity verification",
                "IDENTITY_RISK"
            );

            case "R05" -> new Profile(
                "ACCOUNT_POLICY",
                "Identify the account policy discrepancy.",
                "Account policy review completed",
                "Account policy review missing",
                "POLICY_DEVIATION"
            );

            case "R06", "B06", "B07" -> new Profile(
                "CONFIGURATION_RECORDS",
                "Identify the unapproved configuration change.",
                "Configuration matches approved baseline",
                "Configuration differs from approved baseline",
                "CONFIGURATION_DRIFT"
            );

            case "R07" -> new Profile(
                "CONTROL_RECORDS",
                "Identify the control requiring reassessment.",
                "Security control assessment completed",
                "Security control assessment overdue",
                "CONTROL_REVIEW"
            );

            case "R08" -> new Profile(
                "SERVICE_IMPACT",
                "Identify the affected business service.",
                "Business service operating normally",
                "Business service unavailable in simulation",
                "SERVICE_DISRUPTION"
            );

            case "R09" -> new Profile(
                "CORRELATION_RECORDS",
                "Identify the incident requiring coordinated review.",
                "No related incident identified",
                "Multiple related simulated alerts identified",
                "CORRELATED_INCIDENT"
            );

            case "R10" -> new Profile(
                "REMEDIATION_RECORDS",
                "Identify the unresolved remediation item.",
                "Remediation reviewed and completed",
                "Remediation remains unresolved",
                "REMEDIATION_REQUIRED"
            );

            case "R11" -> new Profile(
                "FINAL_ASSESSMENT",
                "Identify the outstanding assessment finding.",
                "Assessment finding resolved",
                "Assessment finding requires final review",
                "FINAL_REVIEW"
            );

            case "B05" -> new Profile(
                "IDENTITY_RESPONSE",
                "Identify the account requiring protective review.",
                "Account protection review completed",
                "Account protection review required",
                "IDENTITY_PROTECTION"
            );

            case "B08" -> new Profile(
                "CONFIGURATION_RESPONSE",
                "Identify the record requiring restoration "
                    + "of the approved baseline.",
                "Approved configuration confirmed",
                "Approved configuration restoration required",
                "BASELINE_RESTORATION"
            );

            case "B09" -> new Profile(
                "SERVICE_RECOVERY",
                "Identify the service requiring recovery validation.",
                "Service health validation completed",
                "Service recovery validation pending",
                "RECOVERY_REQUIRED"
            );

            case "B10" -> new Profile(
                "FINAL_INCIDENT_REPORT",
                "Identify the incident requiring final review.",
                "Incident review completed",
                "Incident closure review pending",
                "FINAL_REVIEW"
            );

            default -> throw new IllegalArgumentException(
                    "Unknown mission code: " + code
            );
        };
    }
}