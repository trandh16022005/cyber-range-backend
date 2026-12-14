package com.cyberrange.backend.exercise.sshinteractive;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class SshDefensiveCaseLibrary {

    private static final List<SshDefensiveCase> CASES =
            List.of(

                    new SshDefensiveCase(

                            "SSH-01",

                            "Authentication Review",

                            SshDefensiveCaseCategory
                                    .AUTHENTICATION_REVIEW,

                            "Review synthetic authentication records "
                                    + "and distinguish normal errors "
                                    + "from events requiring investigation.",

                            List.of(
                                    "Interpret authentication outcomes",
                                    "Compare relevant observations",
                                    "Document investigation findings"
                            ),

                            List.of(
                                    "Relevant evidence selected",
                                    "Classification justified",
                                    "Uncertainty acknowledged"
                            )
                    ),

                    new SshDefensiveCase(

                            "SSH-02",

                            "Account Activity Review",

                            SshDefensiveCaseCategory
                                    .ACCOUNT_REVIEW,

                            "Review fictional account activity "
                                    + "and determine whether additional "
                                    + "verification is necessary.",

                            List.of(
                                    "Review account history",
                                    "Identify relevant records",
                                    "Avoid unsupported conclusions"
                            ),

                            List.of(
                                    "Account evidence referenced",
                                    "Reasoning documented",
                                    "Legitimate access considered"
                            )
                    ),

                    new SshDefensiveCase(

                            "SSH-03",

                            "Source Activity Review",

                            SshDefensiveCaseCategory
                                    .SOURCE_REVIEW,

                            "Investigate source labels in an "
                                    + "isolated synthetic dataset.",

                            List.of(
                                    "Filter observations by source",
                                    "Compare authentication outcomes",
                                    "Assess evidence quality"
                            ),

                            List.of(
                                    "Correct records referenced",
                                    "Classification supported",
                                    "False-positive risk considered"
                            )
                    ),

                    new SshDefensiveCase(

                            "SSH-04",

                            "Authentication Policy Review",

                            SshDefensiveCaseCategory
                                    .POLICY_REVIEW,

                            "Evaluate fictional authentication "
                                    + "policy alerts and recommend "
                                    + "appropriate defensive review.",

                            List.of(
                                    "Interpret policy alerts",
                                    "Review supporting evidence",
                                    "Recommend proportionate controls"
                            ),

                            List.of(
                                    "Policy concern explained",
                                    "Recommendation justified",
                                    "Business impact considered"
                            )
                    ),

                    new SshDefensiveCase(

                            "SSH-05",

                            "Evidence Correlation",

                            SshDefensiveCaseCategory
                                    .EVIDENCE_CORRELATION,

                            "Combine multiple synthetic observations "
                                    + "into a documented security finding.",

                            List.of(
                                    "Compare related observations",
                                    "Construct an evidence timeline",
                                    "Distinguish facts from assumptions"
                            ),

                            List.of(
                                    "Evidence belongs to the session",
                                    "Timeline is consistent",
                                    "Conclusion is evidence-based"
                            )
                    ),

                    new SshDefensiveCase(

                            "SSH-06",

                            "Service Impact Review",

                            SshDefensiveCaseCategory
                                    .SERVICE_IMPACT_REVIEW,

                            "Evaluate a fictional security incident "
                                    + "while considering service availability "
                                    + "and legitimate user access.",

                            List.of(
                                    "Evaluate defensive decisions",
                                    "Consider service continuity",
                                    "Document recovery recommendations"
                            ),

                            List.of(
                                    "Service impact considered",
                                    "Legitimate access considered",
                                    "Recovery recommendation documented"
                            )
                    )
            );

    public List<SshDefensiveCase> findAll() {

        return CASES;
    }

    public Optional<SshDefensiveCase> findByCode(
            String code
    ) {

        if (code == null || code.isBlank()) {
            return Optional.empty();
        }

        return CASES.stream()
                .filter(item -> item.code().equals(code))
                .findFirst();
    }

    public int count() {

        return CASES.size();
    }
}
