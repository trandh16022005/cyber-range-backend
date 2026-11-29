package com.cyberrange.backend.lab.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.event.dto.WebLogRecord;
import com.cyberrange.backend.event.service.WebObservationService;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Heartbeat;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Job;
import com.cyberrange.backend.lab.dto.WebLabRuntime.ProbeResult;
import com.cyberrange.backend.lab.repository.WebSessionRepository;
import com.cyberrange.backend.lab.service.SshRunnerCredential;
import com.cyberrange.backend.lab.repository.WebStudentWorkRepository;
import com.cyberrange.backend.lab.dto.WebStudentWork.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/lab-agent/web")
public class WebAgentController {
    private final SshRunnerCredential credentials;
    private final WebSessionRepository sessions;
    private final WebObservationService observations;
    private final WebStudentWorkRepository studentWork;
    private final com.cyberrange.backend.lab.repository.WebPracticeRepository runs;
    public WebAgentController(SshRunnerCredential credentials, WebSessionRepository sessions, WebObservationService observations,
                              com.cyberrange.backend.lab.repository.WebPracticeRepository runs, WebStudentWorkRepository studentWork) {
        this.runs=runs;
        this.studentWork=studentWork;
        this.credentials=credentials; this.sessions=sessions; this.observations=observations;
    }
    @GetMapping("/desired")
    public ApiResponse<List<Job>> jobs(@RequestHeader("X-Lab-Credential") String token) {
        credentials.requireRunner(token);
        return ApiResponse.success("Web jobs",sessions.jobs());
    }
    @PostMapping("/{id}/heartbeat")
    public ApiResponse<Void> heartbeat(@PathVariable UUID id,@RequestHeader("X-Lab-Credential") String token,
                                       @Valid @RequestBody Heartbeat heartbeat) {
        credentials.requireRunner(token);
        sessions.heartbeat(id,heartbeat);
        return ApiResponse.success("Heartbeat accepted");
    }
    @PostMapping("/{id}/probe/{request}")
    public ApiResponse<Void> probe(@PathVariable UUID id,@PathVariable UUID request,
            @RequestHeader("X-Lab-Credential") String token,@RequestBody @Valid ProbeResult result) {
        credentials.requireRunner(token);
        runs.recordProbe(id,request,result.success());
        return ApiResponse.success("Probe recorded");
    }
    @PostMapping("/{id}/events")
    public ApiResponse<List<String>> ingest(@PathVariable UUID id,@RequestHeader("X-Lab-Credential") String token,
            @RequestBody @Size(max=100) List<@Valid @NotNull WebLogRecord> records) {
        credentials.requireCollector(token);
        return ApiResponse.success("Records accepted",observations.ingest(id,records));
    }

    @GetMapping("/{id}/catalog")
    public ApiResponse<List<ReadJob>> catalog(@PathVariable UUID id,@RequestHeader("X-Lab-Credential") String token) {
        credentials.requireRunner(token);
        return ApiResponse.success("Catalog requests",studentWork.available()?studentWork.pending(id):List.of());
    }

    @PostMapping("/{id}/catalog/{request}")
    public ApiResponse<Void> catalogResult(@PathVariable UUID id,@PathVariable UUID request,
            @RequestHeader("X-Lab-Credential") String token,@Valid @RequestBody ReadResult result) {
        credentials.requireRunner(token);
        studentWork.complete(id,request,result.status());
        return ApiResponse.success("Catalog response recorded");
    }
}
