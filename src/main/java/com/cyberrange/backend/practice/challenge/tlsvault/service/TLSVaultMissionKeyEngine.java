package com.cyberrange.backend.practice.challenge.tlsvault.service;

import org.springframework.stereotype.Component;

import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.Mission;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.MissionStatus;

@Component
public class TLSVaultMissionKeyEngine {

    public String missionKey(
            TLSVaultAttemptState state,
            Mission mission
    ) {
        if (state.missions().get(mission.ordinal()).status()
                != MissionStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Mission key is locked."
            );
        }

        return switch (mission) {
            case HTTPS_ANALYSIS -> "PROTOCOL_VERIFIED";
            case CRYPTOGRAPHIC_RECOVERY -> "CRYPTO_VERIFIED";
            case SECURE_COMMUNICATION -> "TRUST_RESTORED";
        };
    }

    public String finalFlag(TLSVaultAttemptState state) {

        if (!state.completed()) {
            throw new IllegalStateException(
                    "Complete all three missions first."
            );
        }

        return "FLAG{TLSVAULT_"
                + state.datasetId().toString()
                    .replace("-", "").toUpperCase()
                + "}";
    }
}
