package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultArtifact;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultDataset;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultLayer;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMission;
import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionContent;

public interface OSIVaultLayerContentProvider {

    OSIVaultLayer layer();

    OSIVaultMissionContent createContent(
            OSIVaultDataset dataset,
            OSIVaultMission mission,
            OSIVaultArtifact parentArtifact
    );
}
