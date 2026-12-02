package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.common.exception.ResourceNotFoundException;
import com.cyberrange.backend.practice.challenge.eduvault.data.*;
import com.cyberrange.backend.practice.challenge.eduvault.dto.EduVaultResponses.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultMission;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EduVaultWorkspaceService {

    private final EduVaultService eduVaultService;

    public EduVaultWorkspaceService(
            EduVaultService eduVaultService
    ) {
        this.eduVaultService = eduVaultService;
    }

    public WorkspaceResponse getWorkspace(Long userId) {

        eduVaultService.getSession(userId);

        return new WorkspaceResponse(
                EduVaultData.LAB_SLUG,
                EduVaultData.CATEGORY_SLUG,
                EduVaultData.WORKSPACE_TYPE,
                EduVaultData.WORKSPACE_VERSION,
                EduVaultData.CHALLENGE_NAME,
                EduVaultData.UNIVERSITY_NAME,
                EduVaultData.SYSTEM_NAME,
                EduVaultData.DATABASE_NAME,
                EduVaultData.DATABASE_ENGINE,
                EduVaultData.ACADEMIC_YEAR,
                EduVaultData.CURRENT_SEMESTER,
                EduVaultData.DIFFICULTY,
                EduVaultData.ESTIMATED_MINUTES,
                EduVaultData.TOTAL_MISSIONS,
                EduVaultData.TOTAL_HINTS,
                EduVaultVirtualDatabase.totalTables(),
                EduVaultVirtualDatabase.totalRecords(),
                EduVaultData.MAX_SCORE,
                true
        );
    }

    public List<MissionResponse> getMissions(
            Long userId
    ) {

        eduVaultService.getSession(userId);

        return EduVaultMissionData.missions()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public MissionResponse getMission(
            Long userId,
            int missionNumber
    ) {

        eduVaultService.getSession(userId);

        return EduVaultMissionData
                .findByNumber(missionNumber)
                .map(this::toResponse)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "EduVault mission not found."
                        )
                );
    }

    private MissionResponse toResponse(
            EduVaultMission mission
    ) {

        return new MissionResponse(
                mission.missionNumber(),
                mission.missionType().name(),
                mission.missionCode(),
                mission.title(),
                mission.description(),
                mission.objective(),
                mission.severity(),
                mission.relatedTables(),
                mission.investigationObjectives(),
                mission.validationObjectives()
        );
    }
}