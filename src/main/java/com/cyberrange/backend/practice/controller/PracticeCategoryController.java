package com.cyberrange.backend.practice.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.practice.dto.PracticeCategoryResponse;
import com.cyberrange.backend.practice.service.PracticeCategoryService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/practice/categories")
@PreAuthorize("hasRole('STUDENT')")
public class PracticeCategoryController {

    private final PracticeCategoryService practiceCategoryService;

    public PracticeCategoryController(
            PracticeCategoryService practiceCategoryService
    ) {
        this.practiceCategoryService = practiceCategoryService;
    }

    @GetMapping
    public ApiResponse<List<PracticeCategoryResponse>> getCategories() {

        return ApiResponse.success(
                "Practice categories retrieved successfully",
                practiceCategoryService.getActiveCategories()
        );
    }
}