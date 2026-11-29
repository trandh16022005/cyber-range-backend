package com.cyberrange.backend.practice.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.practice.dto.PracticeLabDetailResponse;
import com.cyberrange.backend.practice.dto.PracticeLabResponse;
import com.cyberrange.backend.practice.service.PracticeLabService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/practice")
@PreAuthorize("hasRole('STUDENT')")
public class PracticeLabController {

    private final PracticeLabService practiceLabService;

    public PracticeLabController(
            PracticeLabService practiceLabService
    ) {
        this.practiceLabService = practiceLabService;
    }

    @GetMapping("/categories/{slug}/labs")
    public ApiResponse<List<PracticeLabResponse>> getLabsByCategory(
            @PathVariable("slug") String slug
    ) {
        return ApiResponse.success(
                "Practice labs retrieved successfully",
                practiceLabService.getLabsByCategory(slug)
        );
    }

    @GetMapping("/labs/{slug}")
    public ApiResponse<PracticeLabDetailResponse> getLabBySlug(
            @PathVariable("slug") String slug
    ) {
        return ApiResponse.success(
                "Practice lab retrieved successfully",
                practiceLabService.getLabBySlug(slug)
        );
    }
}