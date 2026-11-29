package com.cyberrange.backend.practice.dto;

import com.cyberrange.backend.practice.entity.PracticeLab;

import java.math.BigDecimal;

public record PracticeLabResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String categorySlug,
        String title,
        String slug,
        String description,
        String difficulty,
        Integer estimatedMinutes,
        BigDecimal maxScore,
        String labType,
        Integer displayOrder,
        String status
) {

    public static PracticeLabResponse from(PracticeLab lab) {

        return new PracticeLabResponse(
                lab.getId(),
                lab.getCategory().getId(),
                lab.getCategory().getName(),
                lab.getCategory().getSlug(),
                lab.getTitle(),
                lab.getSlug(),
                lab.getDescription(),
                lab.getDifficulty(),
                lab.getEstimatedMinutes(),
                lab.getMaxScore(),
                lab.getLabType(),
                lab.getDisplayOrder(),
                lab.getStatus()
        );
    }
}