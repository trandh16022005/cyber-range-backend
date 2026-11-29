package com.cyberrange.backend.practice.service;

import com.cyberrange.backend.common.exception.ResourceNotFoundException;
import com.cyberrange.backend.practice.dto.PracticeLabDetailResponse;
import com.cyberrange.backend.practice.dto.PracticeLabResponse;
import com.cyberrange.backend.practice.entity.PracticeLab;
import com.cyberrange.backend.practice.repository.PracticeCategoryRepository;
import com.cyberrange.backend.practice.repository.PracticeLabRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PracticeLabService {

    private static final String ACTIVE_STATUS = "ACTIVE";
    private static final String PUBLISHED_STATUS = "PUBLISHED";

    private final PracticeLabRepository practiceLabRepository;
    private final PracticeCategoryRepository practiceCategoryRepository;

    public PracticeLabService(
            PracticeLabRepository practiceLabRepository,
            PracticeCategoryRepository practiceCategoryRepository
    ) {
        this.practiceLabRepository = practiceLabRepository;
        this.practiceCategoryRepository = practiceCategoryRepository;
    }

    public List<PracticeLabResponse> getLabsByCategory(
            String categorySlug
    ) {
        practiceCategoryRepository
                .findBySlugAndStatus(
                        categorySlug,
                        ACTIVE_STATUS
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Practice category not found: "
                                        + categorySlug
                        )
                );

        return practiceLabRepository
                .findByCategory_SlugAndCategory_StatusAndStatusOrderByDisplayOrderAscIdAsc(
                        categorySlug,
                        ACTIVE_STATUS,
                        PUBLISHED_STATUS
                )
                .stream()
                .map(PracticeLabResponse::from)
                .toList();
    }

    public PracticeLabDetailResponse getLabBySlug(
            String slug
    ) {
        PracticeLab lab = practiceLabRepository
                .findBySlugAndStatusAndCategory_Status(
                        slug,
                        PUBLISHED_STATUS,
                        ACTIVE_STATUS
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Practice lab not found: " + slug
                        )
                );

        return PracticeLabDetailResponse.from(lab);
    }
}