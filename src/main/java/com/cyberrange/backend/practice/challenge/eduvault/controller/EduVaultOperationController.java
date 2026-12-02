package com.cyberrange.backend.practice.challenge.eduvault.controller;

import com.cyberrange.backend.common.response.ApiResponse;
import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.practice.challenge.eduvault.data.*;
import com.cyberrange.backend.practice.challenge.eduvault.dto.EduVaultRequests.*;
import com.cyberrange.backend.practice.challenge.eduvault.dto.EduVaultResponses.*;
import com.cyberrange.backend.practice.challenge.eduvault.model.*;
import com.cyberrange.backend.practice.challenge.eduvault.service.*;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/practice/database-security/eduvault")
@PreAuthorize("hasRole('STUDENT')")
public class EduVaultOperationController {

    private final EduVaultService service;
    private final EduVaultSessionMapper mapper;
    private final EduVaultWorkspaceAccessService access;

    private final EduVaultInvestigationEngine investigationEngine =
            new EduVaultInvestigationEngine();

    private final EduVaultValidationEngine validationEngine =
            new EduVaultValidationEngine();

    public EduVaultOperationController(
            EduVaultService service,
            EduVaultSessionMapper mapper,
            EduVaultWorkspaceAccessService access
    ) {
        this.service = service;
        this.mapper = mapper;
        this.access = access;
    }

    @GetMapping("/database/tables")
    public ApiResponse<List<EduVaultTableSchema>> getTables(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.success(
                "Database tables retrieved.",
                access.getTables(userId(jwt))
        );
    }

    @GetMapping("/database/tables/{table}")
    public ApiResponse<EduVaultTableSchema> getSchema(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("table") String table
    ) {
        return ApiResponse.success(
                "Table schema retrieved.",
                access.getSchema(userId(jwt), table)
        );
    }

    @GetMapping("/database/tables/{table}/records")
    public ApiResponse<EduVaultTablePage> browse(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("table") String table,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "") String search
    ) {
        return ApiResponse.success(
                "Table records retrieved.",
                access.browse(
                        userId(jwt),
                        table,
                        page,
                        size,
                        search
                )
        );
    }

    @GetMapping("/database/tables/{table}/records/{id}")
    public ApiResponse<Map<String, Object>> getRecord(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("table") String table,
            @PathVariable("id") long id
    ) {
        return ApiResponse.success(
                "Record retrieved.",
                access.getRecord(userId(jwt), table, id)
        );
    }

    @PostMapping("/evidence")
    public ApiResponse<SessionResponse> collectEvidence(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody EvidenceRequest request
    ) {

        Long userId = userId(jwt);

        access.getRecord(
                userId,
                request.tableName(),
                request.recordId()
        );

        return sessionResponse(
                "Evidence collected.",
                service.collectEvidence(
                        userId,
                        request.attemptId(),
                        request.revision(),
                        request.missionNumber(),
                        request.tableName(),
                        request.recordId(),
                        request.observation()
                )
        );
    }

    @PostMapping("/evidence/{id}/remove")
    public ApiResponse<SessionResponse> removeEvidence(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("id") String id,
            @Valid @RequestBody AttemptRequest request
    ) {

        if (id.isBlank() || id.length() > 200) {
            throw new BusinessException(
                    "Invalid evidence identifier."
            );
        }

        return sessionResponse(
                "Evidence removed.",
                service.removeEvidence(
                        userId(jwt),
                        request.attemptId(),
                        request.revision(),
                        id
                )
        );
    }

    @GetMapping("/missions/{number}/investigation")
    public ApiResponse<EduVaultInvestigationResult> investigate(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number
    ) {

        requireMission(number);

        EduVaultSession session =
                service.getSession(userId(jwt)).session();

        return ApiResponse.success(
                "Investigation results retrieved.",
                investigationEngine.investigate(
                        number,
                        session.evidence()
                )
        );
    }

    @GetMapping("/missions/{number}/remediation")
    public ApiResponse<List<EduVaultRemediationAction>> remediation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number
    ) {

        requireMission(number);
        service.getSession(userId(jwt));

        return ApiResponse.success(
                "Remediation actions retrieved.",
                EduVaultRemediationData.actionsForMission(number)
        );
    }

    @PostMapping("/remediation/apply")
    public ApiResponse<SessionResponse> apply(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RemediationRequest request
    ) {
        return sessionResponse(
                "Remediation applied.",
                service.applyRemediation(
                        userId(jwt),
                        request.attemptId(),
                        request.revision(),
                        request.actionCode()
                )
        );
    }

    @PostMapping("/remediation/revert")
    public ApiResponse<SessionResponse> revert(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RemediationRequest request
    ) {
        return sessionResponse(
                "Remediation reverted.",
                service.revertRemediation(
                        userId(jwt),
                        request.attemptId(),
                        request.revision(),
                        request.actionCode()
                )
        );
    }

    @GetMapping("/missions/{number}/validation")
    public ApiResponse<EduVaultValidationResult> getValidation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number
    ) {

        requireMission(number);

        EduVaultSession session =
                service.getSession(userId(jwt)).session();

        return ApiResponse.success(
                "Validation results retrieved.",
                validationEngine.validateMission(
                        number,
                        session.evidence(),
                        session.remediationStates()
                )
        );
    }

    @PostMapping("/missions/{number}/validate")
    public ApiResponse<SessionResponse> validate(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number,
            @Valid @RequestBody AttemptRequest request
    ) {

        requireMission(number);

        return sessionResponse(
                "Mission validation processed.",
                service.validateMission(
                        userId(jwt),
                        request.attemptId(),
                        request.revision(),
                        number
                )
        );
    }

    @PostMapping("/missions/{number}/flag/issue")
    public ApiResponse<FlagIssueResponse> issueFlag(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number,
            @Valid @RequestBody AttemptRequest request
    ) {

        requireMission(number);

        String flag = service.issueFlag(
                userId(jwt),
                request.attemptId(),
                request.revision(),
                number
        );

        return ApiResponse.success(
                "Mission flag issued.",
                new FlagIssueResponse(number, flag)
        );
    }

    @PostMapping("/missions/{number}/flag/submit")
    public ApiResponse<FlagSubmissionResponse> submitFlag(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number,
            @Valid @RequestBody FlagRequest request
    ) {

        requireMission(number);

        var result = service.submitFlag(
                userId(jwt),
                request.attemptId(),
                request.revision(),
                number,
                request.flag()
        );

        return ApiResponse.success(
                result.message(),
                mapper.toFlagResponse(result)
        );
    }

    @PostMapping("/missions/{number}/reset")
    public ApiResponse<SessionResponse> resetMission(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number,
            @Valid @RequestBody AttemptRequest request
    ) {

        requireMission(number);

        return sessionResponse(
                "Mission reset.",
                service.resetMission(
                        userId(jwt),
                        request.attemptId(),
                        request.revision(),
                        number
                )
        );
    }

    @PostMapping("/hints/{number}")
    public ApiResponse<SessionResponse> revealHint(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("number") int number,
            @Valid @RequestBody AttemptRequest request
    ) {

        if (number < 1 || number > EduVaultData.TOTAL_HINTS) {
            throw new BusinessException(
                    "Invalid hint number."
            );
        }

        return sessionResponse(
                "Hint unlocked.",
                service.revealHint(
                        userId(jwt),
                        request.attemptId(),
                        request.revision(),
                        number
                )
        );
    }

    @GetMapping("/audit")
    public ApiResponse<List<AuditResponse>> getAudit(
            @AuthenticationPrincipal Jwt jwt
    ) {

        var snapshot = service.getSession(userId(jwt));

        return ApiResponse.success(
                "Session audit retrieved.",
                snapshot.session()
                        .remediationAudit()
                        .stream()
                        .map(mapper::toAuditResponse)
                        .toList()
        );
    }

    private ApiResponse<SessionResponse> sessionResponse(
            String message,
            EduVaultService.SessionSnapshot snapshot
    ) {
        return ApiResponse.success(
                message,
                mapper.toResponse(snapshot)
        );
    }

    private void requireMission(int number) {

        if (number < 1 || number > EduVaultData.TOTAL_MISSIONS) {
            throw new BusinessException(
                    "Invalid mission number."
            );
        }
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}