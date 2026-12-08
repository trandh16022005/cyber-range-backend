package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.*;

public interface OSIVaultMissionValidator {

    OSIVaultLayer layer();

    OSIVaultValidationResult validate(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultMissionContent content,
            OSIVaultArtifact parentArtifact,
            OSIVaultMissionAnswer answer
    );
}
