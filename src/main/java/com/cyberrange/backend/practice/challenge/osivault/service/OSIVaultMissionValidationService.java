package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.data.OSIVaultMissionData;
import com.cyberrange.backend.practice.challenge.osivault.model.*;

import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class OSIVaultMissionValidationService {

    private final OSIVaultMissionContentService contentService;

    private final OSIVaultDependencyValidator dependencyValidator;

    private final Map<
            OSIVaultLayer,
            OSIVaultMissionValidator
            > validators;

    public OSIVaultMissionValidationService(
            OSIVaultMissionContentService contentService,
            OSIVaultDependencyValidator dependencyValidator,
            List<OSIVaultMissionValidator> missionValidators
    ) {

        this.contentService = contentService;
        this.dependencyValidator = dependencyValidator;

        Map<OSIVaultLayer, OSIVaultMissionValidator>
                registry = new EnumMap<>(OSIVaultLayer.class);

        for (OSIVaultMissionValidator validator :
                missionValidators) {

            if (registry.putIfAbsent(
                    validator.layer(),
                    validator
            ) != null) {

                throw new IllegalStateException(
                        "Duplicate mission validator."
                );
            }
        }

        this.validators = Map.copyOf(registry);
    }

    public OSIVaultValidationResult validate(
            OSIVaultDataset dataset,
            OSIVaultSession session,
            String missionId,
            OSIVaultMissionAnswer answer
    ) {

        Objects.requireNonNull(dataset);
        Objects.requireNonNull(session);
        Objects.requireNonNull(answer);

        OSIVaultMission mission =
                OSIVaultMissionData.require(missionId);

        OSIVaultMissionProgress progress =
                session.requireMission(missionId);

        if (progress.status() == OSIVaultMissionStatus.LOCKED) {

            throw new IllegalStateException(
                    "Mission is locked."
            );
        }

        if (progress.completed()) {

            throw new IllegalStateException(
                    "Mission has already been completed."
            );
        }

        if (session.completed()) {

            throw new IllegalStateException(
                    "Attempt has already been completed."
            );
        }

        OSIVaultArtifact parent =
                dependencyValidator.requireParent(
                        session,
                        mission
                );

        OSIVaultMissionContent content =
                contentService.getContent(
                        dataset,
                        session,
                        missionId
                );

        OSIVaultMissionValidator validator =
                validators.get(mission.layer());

        if (validator == null) {

            throw new IllegalStateException(
                    "Mission validator is unavailable."
            );
        }

        return validator.validate(
                dataset,
                mission,
                content,
                parent,
                answer
        );
    }

    public int registeredValidatorCount() {
        return validators.size();
    }
}
