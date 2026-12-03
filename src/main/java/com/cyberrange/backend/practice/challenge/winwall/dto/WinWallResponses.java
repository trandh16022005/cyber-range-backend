package com.cyberrange.backend.practice.challenge.winwall.dto;

import com.cyberrange.backend.practice.challenge.winwall.model.WinWallRule;
import com.cyberrange.backend.practice.challenge.winwall.service.WinWallValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class WinWallResponses {

    private WinWallResponses() {
    }

    public record WorkspaceResponse(
            String labSlug,
            String workspaceType,
            int workspaceVersion,
            String challengeName,
            int estimatedMinutes,
            BigDecimal maxScore,
            boolean simulated,
            List<String> objectives
    ) {
    }

    public record SessionResponse(
            Long attemptId,
            String status,
            long revision,
            boolean started,
            boolean active,
            boolean completed,
            Map<WinWallRule.Profile, Boolean> profiles,
            List<WinWallRule> rules,
            boolean configurationChecked,
            boolean hintRevealed,
            String hint,
            BigDecimal score,
            BigDecimal maxScore
    ) {
    }

    public record ConfigurationResponse(
            boolean passed,
            List<WinWallValidator.Check> checks,
            SessionResponse session
    ) {
    }

    public record FlagResponse(
            String flag
    ) {
    }

    public record SubmissionResponse(
            boolean successful,
            String message,
            SessionResponse session
    ) {
    }
}