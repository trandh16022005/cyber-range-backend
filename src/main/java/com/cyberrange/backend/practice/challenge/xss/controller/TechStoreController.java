package com.cyberrange.backend.practice.challenge.xss.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.practice.challenge.xss.dto.TechStoreResponse;
import com.cyberrange.backend.practice.challenge.xss.dto.InvestigationRequest;
import com.cyberrange.backend.practice.challenge.xss.dto.InvestigationResponse;
import com.cyberrange.backend.practice.challenge.xss.dto.FlagSubmissionRequest;
import com.cyberrange.backend.practice.challenge.xss.dto.FlagSubmissionResponse;
import com.cyberrange.backend.practice.challenge.xss.service.TechStoreService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/practice/xss/techstore")
@PreAuthorize("hasRole('STUDENT')")
public class TechStoreController {

    private final TechStoreService techStoreService;

    public TechStoreController(
            TechStoreService techStoreService
    ) {
        this.techStoreService = techStoreService;
    }

    // ==================================================
    // GET CHALLENGE
    // ==================================================

    @GetMapping
    public ApiResponse<TechStoreResponse> getChallenge() {

        return ApiResponse.success(
                "TechStore challenge retrieved successfully",
                techStoreService.getChallenge()
        );
    }

    // ==================================================
    // GET HINT
    // ==================================================

    @GetMapping("/hints/{number}")
    public ApiResponse<String> getHint(
            @PathVariable("number") int number
    ) {

        return ApiResponse.success(
                "Challenge hint retrieved successfully",
                techStoreService.getHint(number)
        );
    }

    // ==================================================
    // VERIFY INVESTIGATION
    // ==================================================

    @PostMapping("/investigate")
    public ApiResponse<InvestigationResponse> investigate(
            @Valid @RequestBody InvestigationRequest request
    ) {

        InvestigationResponse response =
                techStoreService.investigate(request);

        return ApiResponse.success(
                response.message(),
                response
        );
    }

    // ==================================================
    // SUBMIT FLAG
    // ==================================================

    @PostMapping("/submit")
    public ApiResponse<FlagSubmissionResponse> submitFlag(
            @Valid @RequestBody FlagSubmissionRequest request
    ) {

        FlagSubmissionResponse response =
                techStoreService.submitFlag(request);

        return ApiResponse.success(
                response.message(),
                response
        );
    }
}