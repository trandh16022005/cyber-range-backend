package com.cyberrange.backend.arena.scenario;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class SshScenarioCatalog {

    private static final List<ArenaScenarioDefinition>
            SCENARIOS = List.of(

            new ArenaScenarioDefinition(
                    "SSH-01",
                    "Enterprise Operations Baseline",
                    ArenaScenarioCategory.BASELINE,
                    "Normal enterprise administration activity.",
                    List.of(
                            "Identify legitimate activity",
                            "Establish authentication baseline",
                            "Avoid unnecessary service disruption"
                    ),
                    true
            ),

            new ArenaScenarioDefinition(
                    "SSH-02",
                    "Authentication Anomaly",
                    ArenaScenarioCategory.AUTHENTICATION_MONITORING,
                    "Synthetic authentication anomaly records.",
                    List.of(
                            "Detect abnormal authentication records",
                            "Correlate related security events",
                            "Document investigation findings"
                    ),
                    true
            ),

            new ArenaScenarioDefinition(
                    "SSH-03",
                    "Identity Security Alert",
                    ArenaScenarioCategory.IDENTITY_INVESTIGATION,
                    "Simulated identity security notification.",
                    List.of(
                            "Review account activity",
                            "Assess alert credibility",
                            "Recommend appropriate account protection"
                    ),
                    true
            ),

            new ArenaScenarioDefinition(
                    "SSH-04",
                    "Configuration Integrity Alert",
                    ArenaScenarioCategory.CONFIGURATION_INTEGRITY,
                    "Simulated configuration integrity discrepancy.",
                    List.of(
                            "Compare approved configuration records",
                            "Identify unexpected changes",
                            "Document remediation recommendations"
                    ),
                    true
            ),

            new ArenaScenarioDefinition(
                    "SSH-05",
                    "Service Continuity Incident",
                    ArenaScenarioCategory.SERVICE_CONTINUITY,
                    "Simulated service availability degradation.",
                    List.of(
                            "Identify service degradation",
                            "Assess business impact",
                            "Recommend service recovery"
                    ),
                    true
            ),

            new ArenaScenarioDefinition(
                    "SSH-06",
                    "Enterprise Incident Response",
                    ArenaScenarioCategory.INCIDENT_RESPONSE,
                    "Combined simulated enterprise security incident.",
                    List.of(
                            "Correlate multiple security alerts",
                            "Prioritize incident response",
                            "Preserve investigation evidence",
                            "Evaluate service continuity",
                            "Prepare incident report"
                    ),
                    true
            )
    );

    public List<ArenaScenarioDefinition> list() {
        return SCENARIOS;
    }

    public Optional<ArenaScenarioDefinition> find(
            String code
    ) {
        return SCENARIOS.stream()
                .filter(item -> item.code().equals(code))
                .findFirst();
    }
}
