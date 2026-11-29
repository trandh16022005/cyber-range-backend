package com.cyberrange.backend.practice.service;

import com.cyberrange.backend.practice.dto.PracticeCategoryResponse;
import com.cyberrange.backend.practice.repository.PracticeCategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PracticeCategoryService {

    private static final String ACTIVE_STATUS = "ACTIVE";

    private final PracticeCategoryRepository practiceCategoryRepository;

    public PracticeCategoryService(
            PracticeCategoryRepository practiceCategoryRepository
    ) {
        this.practiceCategoryRepository = practiceCategoryRepository;
    }

    public List<PracticeCategoryResponse> getActiveCategories() {

        return practiceCategoryRepository
                .findByStatusOrderByDisplayOrderAsc(ACTIVE_STATUS)
                .stream()
                .map(PracticeCategoryResponse::from)
                .toList();
    }
}