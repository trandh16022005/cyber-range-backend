package com.cyberrange.backend.practice.dto;

import com.cyberrange.backend.practice.entity.PracticeLab;

import java.math.BigDecimal;
import java.util.Map;

public record PracticeLabDetailResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String categorySlug,
        String title,
        String slug,
        String description,
        String objectives,
        String theory,
        String instructions,
        String difficulty,
        Integer estimatedMinutes,
        BigDecimal maxScore,
        String labType,
        Integer displayOrder,
        String status,
        String workspaceType,
        Integer workspaceVersion
) {

    public static PracticeLabDetailResponse from(
            PracticeLab lab
    ) {
        Map<String, Object> configuration =
                lab.getConfiguration();

        return new PracticeLabDetailResponse(
                lab.getId(),
                lab.getCategory().getId(),
                lab.getCategory().getName(),
                lab.getCategory().getSlug(),
                lab.getTitle(),
                lab.getSlug(),
                lab.getDescription(),
                lab.getObjectives(),
                lab.getTheory(),
                lab.getInstructions(),
                lab.getDifficulty(),
                lab.getEstimatedMinutes(),
                lab.getMaxScore(),
                lab.getLabType(),
                lab.getDisplayOrder(),
                lab.getStatus(),
                resolveWorkspaceType(configuration),
                resolveWorkspaceVersion(configuration)
        );
    }

    private static String resolveWorkspaceType(
            Map<String, Object> configuration
    ) {
        if (configuration == null) {
            return null;
        }

        Object value = configuration.get("workspaceType");

        if (value instanceof String workspaceType
                && !workspaceType.isBlank()) {
            return workspaceType.trim();
        }

        return null;
    }

    private static Integer resolveWorkspaceVersion(
            Map<String, Object> configuration
    ) {
        if (configuration == null) {
            return null;
        }

        Object value = configuration.get("version");

        if (!(value instanceof Number number)) {
            return null;
        }

        try {
            int version = new BigDecimal(
                    number.toString()
            ).intValueExact();

            return version > 0 ? version : null;
        } catch (ArithmeticException | NumberFormatException ex) {
            return null;
        }
    }
}