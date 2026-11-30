package com.cyberrange.backend.practice.challenge.netwatch.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetWatchResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.InvestigationRequest;
import com.cyberrange.backend.practice.challenge.netwatch.dto.InvestigationResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.FlagSubmissionRequest;
import com.cyberrange.backend.practice.challenge.netwatch.dto.FlagSubmissionResponse;
import com.cyberrange.backend.practice.challenge.netwatch.service.NetWatchService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/practice/network/netwatch")
@PreAuthorize("hasRole('STUDENT')")
public class NetWatchController {

    private final NetWatchService netWatchService;

    public NetWatchController(
            NetWatchService netWatchService
    ) {
        this.netWatchService = netWatchService;
    }

    // ==================================================
    // GET CHALLENGE
    // ==================================================

    @GetMapping
    public ApiResponse<NetWatchResponse> getChallenge() {

        return ApiResponse.success(
                "NetWatch challenge retrieved successfully",
                netWatchService.getChallenge()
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
                netWatchService.getHint(number)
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
                netWatchService.investigate(request);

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
                netWatchService.submitFlag(request);

        return ApiResponse.success(
                response.message(),
                response
        );
    }
}