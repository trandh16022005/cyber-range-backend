package com.cyberrange.backend.runtime;

import com.cyberrange.backend.common.response.ApiResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/runtime")
public class RuntimeStatusController {

    private final RuntimeStatusService service;

    public RuntimeStatusController(
            RuntimeStatusService service
    ) {
        this.service = service;
    }

    @GetMapping("/status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<RuntimeStatusResponse>>
    getStatus() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Runtime status retrieved successfully",
                        service.current()
                )
        );
    }

    @PostMapping("/refresh")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ResponseEntity<ApiResponse<RuntimeStatusResponse>>
    refreshStatus() {

        var status = service.refresh();

        if (!status.manualRefreshAvailable()) {
            return ResponseEntity.status(409).body(
                    new ApiResponse<>(
                            false,
                            "Managed runtime monitoring is disabled.",
                            status,
                            java.time.Instant.now()
                    )
            );
        }

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Runtime environment check completed",
                        status
                )
        );
    }
}