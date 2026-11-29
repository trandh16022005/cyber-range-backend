package com.cyberrange.backend.practice.dto;

import com.cyberrange.backend.practice.entity.PracticeCategory;

public record PracticeCategoryResponse(
        Long id,
        String name,
        String slug,
        String description,
        String icon,
        Integer displayOrder,
        String status
) {

    public static PracticeCategoryResponse from(
            PracticeCategory category
    ) {
        return new PracticeCategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getIcon(),
                category.getDisplayOrder(),
                category.getStatus()
        );
    }
}