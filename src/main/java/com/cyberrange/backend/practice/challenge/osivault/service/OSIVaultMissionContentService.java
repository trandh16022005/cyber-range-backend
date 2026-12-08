package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class OSIVaultMissionContentService {

    private final Map<
            OSIVaultLayer,
            OSIVaultLayerContentProvider
            > providers;

    private final OSIVaultDependencyValidator
            dependencyValidator;

    public OSIVaultMissionContentService(
            List<OSIVaultLayerContentProvider> contentProviders,
            OSIVaultDependencyValidator dependencyValidator
    ) {

        this.dependencyValidator = dependencyValidator;

        Map<OSIVaultLayer, OSIVaultLayerContentProvider>
                registry = new EnumMap<>(OSIVaultLayer.class);

        for (OSIVaultLayerContentProvider provider :
                contentProviders) {

            if (registry.putIfAbsent(
                    provider.layer(),
                    provider
            ) != null) {

                throw new IllegalStateException(
                        "Duplicate layer content provider."
                );
            }
        }

        this.providers = Map.copyOf(registry);
    }

    public OSIVaultMissionContent getContent(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            String missionId
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);

        OSIVaultMission mission =
                OSIVaultMissionData.require(missionId);

        OSIVaultMissionProgress progress =
                session.requireMission(missionId);

        if (progress.status()
                == OSIVaultMissionStatus.LOCKED) {

            throw new IllegalStateException(
                    "Mission is locked."
            );
        }

        OSIVaultArtifact parent =
                dependencyValidator.requireParent(
                        session,
                        mission
                );

        OSIVaultLayerContentProvider provider =
                providers.get(mission.layer());

        if (provider == null) {

            throw new IllegalStateException(
                    "Layer content provider is unavailable."
            );
        }

        return provider.createContent(
                dataset,
                mission,
                parent
        );
    }

    public boolean hasProvider(OSIVaultLayer layer) {

        return providers.containsKey(layer);
    }

    public int registeredProviderCount() {

        return providers.size();
    }
}
