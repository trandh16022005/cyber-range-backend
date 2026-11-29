package com.cyberrange.backend.lab.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.lab.dto.WebPractice.*;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Session;
import com.cyberrange.backend.lab.dto.WebSubmission.Review;
import com.cyberrange.backend.lab.dto.WebSubmission.Detail;
import com.cyberrange.backend.lab.repository.*;
import com.cyberrange.backend.lab.service.WebPracticeService;
import com.cyberrange.backend.lab.service.WebStudentWorkService;
import com.cyberrange.backend.lab.dto.WebStudentWork.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
public class WebPracticeController {
    private final com.cyberrange.backend.assessment.service.WebSubmissionService submissions;
    private final WebPracticeService service;
    private final WebPracticeRepository runs;
    private final WebSessionRepository labs;
    private final WebStudentWorkService studentWork;
    public WebPracticeController(WebPracticeService service, WebPracticeRepository runs, WebSessionRepository labs,
                                 com.cyberrange.backend.assessment.service.WebSubmissionService submissions,WebStudentWorkService studentWork) {
        this.submissions=submissions;
        this.studentWork=studentWork;
        this.service=service; this.runs=runs; this.labs=labs;
    }
    @GetMapping("/assessments/{id}/web-lab")
    public ApiResponse<Session> status(@PathVariable long id) { return ApiResponse.success("Web Lab",labs.latest(id)); }
    @PostMapping("/assessments/{id}/web-lab/start")
    public ApiResponse<Session> start(@PathVariable long id) { return ApiResponse.success("Start",service.start(id)); }
    @PostMapping("/assessments/{id}/web-lab/stop")
    public ApiResponse<Void> stop(@PathVariable long id) { service.stop(id); return ApiResponse.success("Stop requested"); }
    @PostMapping("/assessments/{id}/web-practice")
    public ApiResponse<UUID> approve(@PathVariable long id,@Valid @RequestBody Approval input,@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Approved",service.approve(id,input,actor(jwt)));
    }
    @GetMapping("/assessments/{id}/web-practice")
    public ApiResponse<List<Item>> list(@PathVariable long id) { return ApiResponse.success("Practice",runs.assessmentRuns(id)); }
    @GetMapping("/web-practice")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<Item>> assigned(@AuthenticationPrincipal Jwt jwt) { return ApiResponse.success("Assigned",runs.assigned(actor(jwt))); }
    @GetMapping("/web-practice/assignments")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<Assignment>> assignments(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Bài Web được phân công",service.assignments(actor(jwt)));
    }

    @GetMapping("/web-practice/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR','STUDENT')")
    public ApiResponse<Workspace> workspace(@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Workspace",service.workspace(id,actor(jwt),staff(jwt)));
    }
    @GetMapping("/web-practice/{id}/logs")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR','STUDENT')")
    public ApiResponse<List<Log>> logs(@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="0") int page,
                                       @Valid @ModelAttribute LogFilter filter) {
        return ApiResponse.success("Logs",service.logs(id,actor(jwt),staff(jwt),page,filter));
    }
    @PostMapping("/web-practice/{id}/{action:probe|activate|acknowledge}")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<Void> act(@PathVariable UUID id,@PathVariable String action,@AuthenticationPrincipal Jwt jwt) {
        service.action(id,actor(jwt),action); return ApiResponse.success("Đã ghi nhận");
    }
    @PutMapping("/web-practice/{id}/draft")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<Void> draft(@PathVariable UUID id,@RequestBody @Valid Draft draft,@AuthenticationPrincipal Jwt jwt) {
        service.draft(id,actor(jwt),draft); return ApiResponse.success("Đã lưu");
    }
    @GetMapping("/web-practice/{id}/result")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR','STUDENT')")
    public ApiResponse<Detail> result(@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Assessment",submissions.result(id,actor(jwt),staff(jwt)));
    }
    @PostMapping("/web-practice/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<Void> submit(@PathVariable UUID id,@RequestBody @Valid Draft draft,@AuthenticationPrincipal Jwt jwt) {
        submissions.submit(id,actor(jwt),draft); return ApiResponse.success("Đã nộp bài");
    }
    @PostMapping("/web-practice/{id}/review/{action:return|confirm|publish}")
    public ApiResponse<Void> review(@PathVariable UUID id,@PathVariable String action,@RequestBody @Valid Review input,@AuthenticationPrincipal Jwt jwt) {
        submissions.review(id,actor(jwt),action,input); return ApiResponse.success("Đã cập nhật đánh giá");
    }
    private static long actor(Jwt jwt) { return Long.parseLong(jwt.getSubject()); }
    @GetMapping("/web-practice/{id}/catalog")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<RedRead> catalog(@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Catalog",studentWork.read(id,actor(jwt),false));
    }
    @PostMapping("/web-practice/{id}/catalog")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<RedRead> requestCatalog(@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Đã tiếp nhận yêu cầu",studentWork.read(id,actor(jwt),true));
    }
    @GetMapping("/web-practice/{id}/observation")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR','STUDENT')")
    public ApiResponse<Observation> observation(@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Phiếu quan sát",studentWork.observation(id,actor(jwt),staff(jwt)));
    }
    @PutMapping("/web-practice/{id}/observation")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<Observation> saveObservation(@PathVariable UUID id,@Valid @RequestBody NoteInput input,
                                                    @AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Đã lưu nháp",studentWork.save(id,actor(jwt),input,false));
    }
    @PostMapping("/web-practice/{id}/observation/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<Observation> submitObservation(@PathVariable UUID id,@Valid @RequestBody NoteInput input,
                                                      @AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Đã nộp phiếu",studentWork.save(id,actor(jwt),input,true));
    }
    private static boolean staff(Jwt jwt) { return Set.of("INSTRUCTOR","ADMIN").contains(jwt.getClaimAsString("role")); }
}
